package com.renatizzi.photovideomanager.data.device

import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceClassificationReason
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceKindClassifier
import com.renatizzi.photovideomanager.domain.device.DeviceProfile
import com.renatizzi.photovideomanager.domain.device.MissingL0SlotException
import com.renatizzi.photovideomanager.domain.device.PcAskChoice
import java.util.UUID

/**
 * Device Registry — L0 (slot) / L1 (connectionRootKey) / L2 (lastTreeUri).
 * T1: nessun profilo PC autonomo da solo rootKey nuovo (T08e).
 */
class DeviceRegistry(
    initial: List<DeviceProfile> = emptyList(),
) {
    private val profiles = initial.toMutableList()

    fun listProfiles(): List<DeviceProfile> = profiles.toList()

    fun listPcSlots(): List<DeviceProfile> =
        profiles.filter { it.kind == DeviceKind.PC_WINDOWS }

    fun findByRootKey(rootKey: String): DeviceProfile? {
        if (rootKey.isBlank()) return null
        return profiles.firstOrNull { p ->
            p.rootKey == rootKey || p.connectionRootKeys.any { it == rootKey }
        }
    }

    fun findById(id: String): DeviceProfile? =
        profiles.firstOrNull { it.id == id }

    /**
     * Crea slot L0 (F1 / «PC distinto»). Nessuna L1 obbligatoria.
     */
    fun createCensusSlot(
        displayName: String,
        classification: DeviceClassification,
        nowEpochMs: Long = System.currentTimeMillis(),
        idGenerator: () -> String = { UUID.randomUUID().toString() },
    ): DeviceProfile {
        val profile = DeviceProfile(
            id = idGenerator(),
            displayName = displayName.ifBlank { defaultName(classification.kind) },
            kind = classification.kind,
            classificationReason = classification.reason,
            rootKey = null,
            lastTreeUri = null,
            createdAtEpochMs = nowEpochMs,
            updatedAtEpochMs = nowEpochMs,
            connectionRootKeys = emptyList(),
            isCensusSlot = true,
        )
        profiles.add(profile)
        return profile
    }

    /**
     * PC-ASK: crea nuovo slot solo se [PcAskChoice.DISTINCT_PC];
     * [EXISTING_SLOT] richiede [existingSlotId]; [CANCEL] → null.
     */
    fun resolvePcAsk(
        choice: PcAskChoice,
        existingSlotId: String? = null,
        newDisplayName: String = "PC",
        nowEpochMs: Long = System.currentTimeMillis(),
        idGenerator: () -> String = { UUID.randomUUID().toString() },
    ): DeviceProfile? {
        return when (choice) {
            PcAskChoice.CANCEL -> null
            PcAskChoice.EXISTING_SLOT -> {
                val id = existingSlotId?.takeIf { it.isNotBlank() }
                    ?: error("existingSlotId obbligatorio per EXISTING_SLOT")
                findById(id) ?: error("Slot L0 non trovato: $id")
            }
            PcAskChoice.DISTINCT_PC -> createCensusSlot(
                displayName = newDisplayName,
                classification = DeviceClassification(
                    DeviceKind.PC_WINDOWS,
                    DeviceClassificationReason.CATALOG_SEAT_PC,
                ),
                nowEpochMs = nowEpochMs,
                idGenerator = idGenerator,
            )
        }
    }

    /**
     * Aggancia L1 (e opz. L2) a uno slot L0 esistente.
     */
    fun bindConnectionToSlot(
        slotId: String,
        rootKey: String,
        lastTreeUri: String? = null,
        displayName: String? = null,
        classification: DeviceClassification? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): DeviceProfile {
        require(rootKey.isNotBlank()) { "rootKey L1 obbligatorio" }
        val idx = profiles.indexOfFirst { it.id == slotId }
        require(idx >= 0) { "Slot L0 non trovato: $slotId" }
        // Se la L1 è già su un altro profilo, non fondere in automatico.
        val other = findByRootKey(rootKey)
        if (other != null && other.id != slotId) {
            error("rootKey già legato a un altro slot L0 (no merge automatico)")
        }
        val old = profiles[idx]
        val keys = LinkedHashSet(old.allConnectionKeys())
        keys.add(rootKey)
        val primary = old.rootKey?.takeIf { it.isNotBlank() } ?: rootKey
        val mergedKind = when {
            classification == null -> old.kind
            classification.kind == DeviceKind.UNKNOWN &&
                (old.kind == DeviceKind.PC_WINDOWS || old.kind == DeviceKind.NAS) -> old.kind
            else -> classification.kind
        }
        val mergedReason = when {
            classification == null -> old.classificationReason
            classification.kind == DeviceKind.UNKNOWN &&
                (old.kind == DeviceKind.PC_WINDOWS || old.kind == DeviceKind.NAS) ->
                old.classificationReason
            else -> classification.reason
        }
        val updated = old.copy(
            displayName = displayName?.takeIf { it.isNotBlank() } ?: old.displayName,
            kind = mergedKind,
            classificationReason = mergedReason,
            rootKey = primary,
            lastTreeUri = lastTreeUri?.takeIf { it.isNotBlank() } ?: old.lastTreeUri,
            updatedAtEpochMs = nowEpochMs,
            connectionRootKeys = keys.toList(),
            isCensusSlot = old.isCensusSlot || true,
        )
        profiles[idx] = updated
        return updated
    }

    /**
     * Upsert L1.
     * - rootKey già presente → aggiorna profilo (T08a stesso L1).
     * - rootKey nuovo + [l0SlotId] → bind allo slot (T08a/b).
     * - rootKey nuovo + PC senza slot → [MissingL0SlotException] (T08e).
     * - rootKey nuovo + non-PC → crea profilo (NAS/altro, compat).
     */
    fun upsertByRootKey(
        rootKey: String?,
        displayName: String,
        classification: DeviceClassification,
        lastTreeUri: String? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
        idGenerator: () -> String = { UUID.randomUUID().toString() },
        l0SlotId: String? = null,
    ): DeviceProfile {
        if (!rootKey.isNullOrBlank()) {
            val existingIdx = profiles.indexOfFirst { p ->
                p.rootKey == rootKey || p.connectionRootKeys.any { it == rootKey }
            }
            if (existingIdx >= 0) {
                val old = profiles[existingIdx]
                val keepStrongKind =
                    classification.kind == DeviceKind.UNKNOWN &&
                        (old.kind == DeviceKind.PC_WINDOWS || old.kind == DeviceKind.NAS)
                val mergedKind = if (keepStrongKind) old.kind else classification.kind
                val mergedReason =
                    if (keepStrongKind) old.classificationReason else classification.reason
                val keys = LinkedHashSet(old.allConnectionKeys())
                keys.add(rootKey)
                return old.copy(
                    displayName = displayName.ifBlank { old.displayName },
                    kind = mergedKind,
                    classificationReason = mergedReason,
                    lastTreeUri = lastTreeUri?.takeIf { it.isNotBlank() } ?: old.lastTreeUri,
                    updatedAtEpochMs = nowEpochMs,
                    connectionRootKeys = keys.toList(),
                ).also { profiles[existingIdx] = it }
            }
            if (!l0SlotId.isNullOrBlank()) {
                return bindConnectionToSlot(
                    slotId = l0SlotId,
                    rootKey = rootKey,
                    lastTreeUri = lastTreeUri,
                    displayName = displayName,
                    classification = classification,
                    nowEpochMs = nowEpochMs,
                )
            }
            if (classification.kind == DeviceKind.PC_WINDOWS) {
                throw MissingL0SlotException()
            }
        } else if (!l0SlotId.isNullOrBlank()) {
            // Aggiorna solo metadata/URI sullo slot senza nuova L1.
            val idx = profiles.indexOfFirst { it.id == l0SlotId }
            if (idx >= 0) {
                val old = profiles[idx]
                return old.copy(
                    displayName = displayName.ifBlank { old.displayName },
                    lastTreeUri = lastTreeUri?.takeIf { it.isNotBlank() } ?: old.lastTreeUri,
                    updatedAtEpochMs = nowEpochMs,
                ).also { profiles[idx] = it }
            }
        }

        // Non-PC (o legacy senza rootKey): crea profilo.
        val profile = DeviceProfile(
            id = idGenerator(),
            displayName = displayName.ifBlank { defaultName(classification.kind) },
            kind = classification.kind,
            classificationReason = classification.reason,
            rootKey = rootKey?.takeIf { it.isNotBlank() },
            lastTreeUri = lastTreeUri?.takeIf { it.isNotBlank() },
            createdAtEpochMs = nowEpochMs,
            updatedAtEpochMs = nowEpochMs,
            connectionRootKeys = listOfNotNull(rootKey?.takeIf { it.isNotBlank() }),
            isCensusSlot = false,
        )
        profiles.add(profile)
        return profile
    }

    /**
     * Dual-write Fonte SAF → L1.
     * PC + nuovo rootKey senza [l0SlotId] → sempre [MissingL0SlotException]
     * (nessuna creazione automatica L0 da SAF).
     */
    fun registerFromSafFolder(
        displayName: String,
        cifsRootKey: String?,
        treeIdOrPath: String?,
        authority: String?,
        treeUriString: String? = null,
        isLegacyPcDisk: Boolean = false,
        l0SlotId: String? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
        idGenerator: () -> String = { UUID.randomUUID().toString() },
    ): DeviceProfile {
        val classification = when {
            isLegacyPcDisk -> DeviceKindClassifier.fromLegacyPcDiskBinding()
            !cifsRootKey.isNullOrBlank() || !authority.isNullOrBlank() || !treeIdOrPath.isNullOrBlank() ->
                DeviceKindClassifier.classify(
                    displayName = displayName,
                    treeIdOrPath = treeIdOrPath,
                    authority = authority,
                    volumeLabel = displayName,
                )
            else -> DeviceKindClassifier.safTreeGeneric()
        }
        if (!cifsRootKey.isNullOrBlank()) {
            findByRootKey(cifsRootKey)?.let { existing ->
                return upsertByRootKey(
                    rootKey = cifsRootKey,
                    displayName = displayName,
                    classification = classification,
                    lastTreeUri = treeUriString,
                    nowEpochMs = nowEpochMs,
                    idGenerator = idGenerator,
                    l0SlotId = existing.id,
                )
            }
        }
        if (!l0SlotId.isNullOrBlank() && !cifsRootKey.isNullOrBlank()) {
            return bindConnectionToSlot(
                slotId = l0SlotId,
                rootKey = cifsRootKey,
                lastTreeUri = treeUriString,
                displayName = displayName,
                classification = classification,
                nowEpochMs = nowEpochMs,
            )
        }
        if (classification.kind == DeviceKind.PC_WINDOWS) {
            throw MissingL0SlotException()
        }
        return upsertByRootKey(
            rootKey = cifsRootKey,
            displayName = displayName,
            classification = classification,
            lastTreeUri = treeUriString,
            nowEpochMs = nowEpochMs,
            idGenerator = idGenerator,
            l0SlotId = l0SlotId,
        )
    }

    fun toJson(): String {
        if (profiles.isEmpty()) return "[]"
        return profiles.joinToString(prefix = "[", postfix = "]", separator = ",") { p ->
            buildString {
                append('{')
                append("\"id\":\"").append(escape(p.id)).append("\",")
                append("\"displayName\":\"").append(escape(p.displayName)).append("\",")
                append("\"kind\":\"").append(escape(p.kind.name)).append("\",")
                append("\"classificationReason\":\"").append(escape(p.classificationReason.name)).append("\",")
                if (p.rootKey != null) {
                    append("\"rootKey\":\"").append(escape(p.rootKey)).append("\",")
                } else {
                    append("\"rootKey\":null,")
                }
                if (p.lastTreeUri != null) {
                    append("\"lastTreeUri\":\"").append(escape(p.lastTreeUri)).append("\",")
                } else {
                    append("\"lastTreeUri\":null,")
                }
                append("\"createdAtEpochMs\":").append(p.createdAtEpochMs).append(',')
                append("\"updatedAtEpochMs\":").append(p.updatedAtEpochMs).append(',')
                append("\"isCensusSlot\":").append(p.isCensusSlot).append(',')
                append("\"connectionRootKeys\":[")
                append(
                    p.connectionRootKeys.joinToString(",") { k ->
                        "\"${escape(k)}\""
                    },
                )
                append(']')
                append('}')
            }
        }
    }

    companion object {
        fun fromJson(raw: String?): DeviceRegistry {
            if (raw.isNullOrBlank()) return DeviceRegistry()
            return runCatching {
                val body = raw.trim()
                if (!body.startsWith("[") || !body.endsWith("]")) return DeviceRegistry()
                val inner = body.substring(1, body.length - 1).trim()
                if (inner.isEmpty()) return DeviceRegistry()
                val objects = splitTopLevelObjects(inner)
                val out = ArrayList<DeviceProfile>(objects.size)
                for (obj in objects) {
                    val id = stringField(obj, "id")?.ifBlank { null } ?: UUID.randomUUID().toString()
                    val displayName = stringField(obj, "displayName")?.ifBlank { null } ?: "Dispositivo"
                    val kind = runCatching {
                        DeviceKind.valueOf(stringField(obj, "kind") ?: DeviceKind.UNKNOWN.name)
                    }.getOrDefault(DeviceKind.UNKNOWN)
                    val reason = runCatching {
                        DeviceClassificationReason.valueOf(
                            stringField(obj, "classificationReason")
                                ?: DeviceClassificationReason.UNKNOWN.name,
                        )
                    }.getOrDefault(DeviceClassificationReason.UNKNOWN)
                    val rootKey = stringField(obj, "rootKey")?.takeIf { it.isNotBlank() }
                    val lastTreeUri = stringField(obj, "lastTreeUri")?.takeIf { it.isNotBlank() }
                    val created = longField(obj, "createdAtEpochMs") ?: 0L
                    val updated = longField(obj, "updatedAtEpochMs") ?: 0L
                    val isCensus = booleanField(obj, "isCensusSlot") ?: (rootKey == null)
                    val connKeys = stringArrayField(obj, "connectionRootKeys")
                        .ifEmpty { listOfNotNull(rootKey) }
                    out.add(
                        DeviceProfile(
                            id = id,
                            displayName = displayName,
                            kind = kind,
                            classificationReason = reason,
                            rootKey = rootKey,
                            lastTreeUri = lastTreeUri,
                            createdAtEpochMs = created,
                            updatedAtEpochMs = updated,
                            connectionRootKeys = connKeys,
                            isCensusSlot = isCensus,
                        ),
                    )
                }
                DeviceRegistry(out)
            }.getOrDefault(DeviceRegistry())
        }

        private fun defaultName(kind: DeviceKind): String = when (kind) {
            DeviceKind.PC_WINDOWS -> "PC"
            DeviceKind.NAS -> "NAS"
            else -> "Dispositivo"
        }

        private fun escape(s: String): String =
            s.replace("\\", "\\\\").replace("\"", "\\\"")

        private fun splitTopLevelObjects(inner: String): List<String> {
            val out = ArrayList<String>()
            var depth = 0
            var start = -1
            var i = 0
            while (i < inner.length) {
                when (inner[i]) {
                    '{' -> {
                        if (depth == 0) start = i
                        depth++
                    }
                    '}' -> {
                        depth--
                        if (depth == 0 && start >= 0) {
                            out.add(inner.substring(start, i + 1))
                            start = -1
                        }
                    }
                }
                i++
            }
            return out
        }

        private fun stringField(obj: String, key: String): String? {
            val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*(\"((?:\\\\.|[^\"\\\\])*)\"|null)")
            val m = pattern.find(obj) ?: return null
            if (m.groupValues[1] == "null") return null
            return unescape(m.groupValues[2])
        }

        private fun longField(obj: String, key: String): Long? {
            val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*(-?\\d+)")
            return pattern.find(obj)?.groupValues?.get(1)?.toLongOrNull()
        }

        private fun booleanField(obj: String, key: String): Boolean? {
            val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*(true|false)")
            return pattern.find(obj)?.groupValues?.get(1)?.toBooleanStrictOrNull()
        }

        private fun stringArrayField(obj: String, key: String): List<String> {
            val pattern = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\\[(.*?)]", RegexOption.DOT_MATCHES_ALL)
            val m = pattern.find(obj) ?: return emptyList()
            val inner = m.groupValues[1]
            if (inner.isBlank()) return emptyList()
            return Regex("\"((?:\\\\.|[^\"\\\\])*)\"")
                .findAll(inner)
                .map { unescape(it.groupValues[1]) }
                .filter { it.isNotBlank() }
                .toList()
        }

        private fun unescape(s: String): String =
            s.replace("\\\"", "\"").replace("\\\\", "\\")
    }
}
