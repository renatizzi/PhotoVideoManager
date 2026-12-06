package com.renatizzi.photovideomanager.data.device

import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceClassificationReason
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceProfile
import com.renatizzi.photovideomanager.domain.device.DeviceReconnect
import java.util.UUID

/**
 * Nucleo in-memory del Device Registry.
 * Dedup preferito: [DeviceProfile.logicalKey]; fallback [DeviceProfile.rootKey].
 * JSON senza `org.json` (unit test JVM).
 */
class DeviceRegistry(
    initial: List<DeviceProfile> = emptyList(),
) {
    private val profiles = initial.toMutableList()

    fun listProfiles(): List<DeviceProfile> = profiles.toList()

    fun findByRootKey(rootKey: String): DeviceProfile? {
        if (rootKey.isBlank()) return null
        return profiles.firstOrNull { it.rootKey == rootKey }
    }

    fun findByLogicalKey(logicalKey: String): DeviceProfile? {
        if (logicalKey.isBlank()) return null
        return profiles.firstOrNull { it.logicalKey == logicalKey }
    }

    fun findById(id: String): DeviceProfile? =
        profiles.firstOrNull { it.id == id }

    fun upsertByRootKey(
        rootKey: String?,
        displayName: String,
        classification: DeviceClassification,
        lastTreeUri: String? = null,
        logicalKey: String? = null,
        hostHint: String? = null,
        shareName: String? = null,
        diskLetter: String? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
        idGenerator: () -> String = { UUID.randomUUID().toString() },
    ): DeviceProfile {
        val byLogical = if (!logicalKey.isNullOrBlank()) {
            profiles.indexOfFirst { it.logicalKey == logicalKey }
        } else {
            -1
        }
        val byRoot = if (byLogical < 0 && !rootKey.isNullOrBlank()) {
            profiles.indexOfFirst { it.rootKey == rootKey }
        } else {
            -1
        }
        val existingIdx = if (byLogical >= 0) byLogical else byRoot
        val profile = if (existingIdx >= 0) {
            val old = profiles[existingIdx]
            val keepStrongKind =
                classification.kind == DeviceKind.UNKNOWN &&
                    (old.kind == DeviceKind.PC_WINDOWS || old.kind == DeviceKind.NAS)
            val mergedKind = if (keepStrongKind) old.kind else classification.kind
            val mergedReason = if (keepStrongKind) old.classificationReason else classification.reason
            old.copy(
                displayName = displayName.ifBlank { old.displayName },
                kind = mergedKind,
                classificationReason = mergedReason,
                rootKey = rootKey?.takeIf { it.isNotBlank() } ?: old.rootKey,
                lastTreeUri = lastTreeUri?.takeIf { it.isNotBlank() } ?: old.lastTreeUri,
                logicalKey = logicalKey?.takeIf { it.isNotBlank() } ?: old.logicalKey,
                hostHint = hostHint?.takeIf { it.isNotBlank() } ?: old.hostHint,
                shareName = shareName?.takeIf { it.isNotBlank() } ?: old.shareName,
                diskLetter = diskLetter?.takeIf { it.isNotBlank() }?.uppercase()?.take(1)
                    ?: old.diskLetter,
                updatedAtEpochMs = nowEpochMs,
            ).also { profiles[existingIdx] = it }
        } else {
            DeviceProfile(
                id = idGenerator(),
                displayName = displayName.ifBlank { "Dispositivo" },
                kind = classification.kind,
                classificationReason = classification.reason,
                rootKey = rootKey?.takeIf { it.isNotBlank() },
                lastTreeUri = lastTreeUri?.takeIf { it.isNotBlank() },
                logicalKey = logicalKey?.takeIf { it.isNotBlank() },
                hostHint = hostHint?.takeIf { it.isNotBlank() },
                shareName = shareName?.takeIf { it.isNotBlank() },
                diskLetter = diskLetter?.takeIf { it.isNotBlank() }?.uppercase()?.take(1),
                createdAtEpochMs = nowEpochMs,
                updatedAtEpochMs = nowEpochMs,
            ).also { profiles.add(it) }
        }
        return profile
    }

    /** LOCK #8: aggiorna UUID/tree/IP senza creare un secondo profilo. */
    fun reconnect(
        profileId: String,
        newRootKey: String?,
        newTreeUri: String?,
        newHostHint: String? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): DeviceProfile? {
        val idx = profiles.indexOfFirst { it.id == profileId }
        if (idx < 0) return null
        val updated = DeviceReconnect.applyTechnicalBridge(
            profile = profiles[idx],
            newRootKey = newRootKey,
            newTreeUri = newTreeUri,
            newHostHint = newHostHint,
            nowEpochMs = nowEpochMs,
        )
        profiles[idx] = updated
        return updated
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
                appendNullableString("rootKey", p.rootKey)
                appendNullableString("lastTreeUri", p.lastTreeUri)
                appendNullableString("logicalKey", p.logicalKey)
                appendNullableString("hostHint", p.hostHint)
                appendNullableString("shareName", p.shareName)
                appendNullableString("diskLetter", p.diskLetter)
                append("\"createdAtEpochMs\":").append(p.createdAtEpochMs).append(',')
                append("\"updatedAtEpochMs\":").append(p.updatedAtEpochMs)
                append('}')
            }
        }
    }

    private fun StringBuilder.appendNullableString(key: String, value: String?) {
        if (value != null) {
            append('"').append(key).append("\":\"").append(escape(value)).append("\",")
        } else {
            append('"').append(key).append("\":null,")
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
                    out.add(
                        DeviceProfile(
                            id = id,
                            displayName = displayName,
                            kind = kind,
                            classificationReason = reason,
                            rootKey = stringField(obj, "rootKey")?.takeIf { it.isNotBlank() },
                            lastTreeUri = stringField(obj, "lastTreeUri")?.takeIf { it.isNotBlank() },
                            logicalKey = stringField(obj, "logicalKey")?.takeIf { it.isNotBlank() },
                            hostHint = stringField(obj, "hostHint")?.takeIf { it.isNotBlank() },
                            shareName = stringField(obj, "shareName")?.takeIf { it.isNotBlank() },
                            diskLetter = stringField(obj, "diskLetter")?.takeIf { it.isNotBlank() }
                                ?.uppercase()?.take(1),
                            createdAtEpochMs = longField(obj, "createdAtEpochMs") ?: 0L,
                            updatedAtEpochMs = longField(obj, "updatedAtEpochMs") ?: 0L,
                        ),
                    )
                }
                DeviceRegistry(out)
            }.getOrDefault(DeviceRegistry())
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

        private fun unescape(s: String): String =
            s.replace("\\\"", "\"").replace("\\\\", "\\")
    }
}
