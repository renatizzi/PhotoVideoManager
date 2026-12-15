package com.renatizzi.photovideomanager.data.device

import android.content.Context
import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceKindClassifier
import com.renatizzi.photovideomanager.domain.device.DeviceProfile
import com.renatizzi.photovideomanager.domain.device.MissingL0SlotException
import com.renatizzi.photovideomanager.domain.device.PcAskChoice

/**
 * Device Registry persistente — L0/L1 (T1).
 */
class DeviceRegistryStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun listProfiles(): List<DeviceProfile> = load().listProfiles()

    fun listPcSlots(): List<DeviceProfile> = load().listPcSlots()

    fun findByRootKey(rootKey: String): DeviceProfile? = load().findByRootKey(rootKey)

    fun findById(id: String): DeviceProfile? = load().findById(id)

    @Synchronized
    fun createCensusSlot(
        displayName: String,
        classification: DeviceClassification,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): DeviceProfile {
        val registry = load()
        val profile = registry.createCensusSlot(
            displayName = displayName,
            classification = classification,
            nowEpochMs = nowEpochMs,
        )
        persist(registry)
        return profile
    }

    @Synchronized
    fun resolvePcAsk(
        choice: PcAskChoice,
        existingSlotId: String? = null,
        newDisplayName: String = "PC",
        nowEpochMs: Long = System.currentTimeMillis(),
    ): DeviceProfile? {
        val registry = load()
        val profile = registry.resolvePcAsk(
            choice = choice,
            existingSlotId = existingSlotId,
            newDisplayName = newDisplayName,
            nowEpochMs = nowEpochMs,
        )
        if (profile != null && choice == PcAskChoice.DISTINCT_PC) {
            persist(registry)
        }
        return profile
    }

    @Synchronized
    fun bindConnectionToSlot(
        slotId: String,
        rootKey: String,
        lastTreeUri: String? = null,
        displayName: String? = null,
        classification: DeviceClassification? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): DeviceProfile {
        val registry = load()
        val profile = registry.bindConnectionToSlot(
            slotId = slotId,
            rootKey = rootKey,
            lastTreeUri = lastTreeUri,
            displayName = displayName,
            classification = classification,
            nowEpochMs = nowEpochMs,
        )
        persist(registry)
        return profile
    }

    @Synchronized
    fun upsertByRootKey(
        rootKey: String?,
        displayName: String,
        classification: DeviceClassification,
        lastTreeUri: String? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
        l0SlotId: String? = null,
    ): DeviceProfile {
        val registry = load()
        val profile = registry.upsertByRootKey(
            rootKey = rootKey,
            displayName = displayName,
            classification = classification,
            lastTreeUri = lastTreeUri,
            nowEpochMs = nowEpochMs,
            l0SlotId = l0SlotId,
        )
        persist(registry)
        return profile
    }

    /**
     * Dual-write sede: materializza L0+L1 per la sede (scelta sede = intento utente).
     */
    fun registerFromCatalogSeat(
        seatId: String,
        label: String,
        isPcSeat: Boolean,
        treeUriString: String?,
        rootKeyHint: String? = null,
    ): DeviceProfile {
        val seatClass = DeviceKindClassifier.fromCatalogSeatKind(isPcSeat)
        val rootKey = rootKeyHint
            ?: treeUriString?.let { "catalogSeat:$seatId" }
            ?: "catalogSeat:$seatId"
        val existing = findByRootKey(rootKey)
        if (existing != null) {
            return upsertByRootKey(
                rootKey = rootKey,
                displayName = label.ifBlank { existing.displayName },
                classification = seatClass,
                lastTreeUri = treeUriString,
                l0SlotId = existing.id,
            )
        }
        if (isPcSeat) {
            val slot = createCensusSlot(
                displayName = label.ifBlank { "PC" },
                classification = seatClass,
            )
            return bindConnectionToSlot(
                slotId = slot.id,
                rootKey = rootKey,
                lastTreeUri = treeUriString,
                displayName = label.ifBlank { "PC" },
                classification = seatClass,
            )
        }
        return upsertByRootKey(
            rootKey = rootKey,
            displayName = label.ifBlank { "NAS" },
            classification = seatClass,
            lastTreeUri = treeUriString,
        )
    }

    /**
     * Dual-write Fonte SAF.
     * PC + nuovo rootKey senza slot → [MissingL0SlotException] se esistono già slot PC (T08e).
     * Primo PC (nessuno slot): crea L0+L1 (equivalente «distinto» implicito finché F1 UI non è attiva).
     */
    fun registerFromSafFolder(
        displayName: String,
        cifsRootKey: String?,
        treeIdOrPath: String?,
        authority: String?,
        treeUriString: String? = null,
        isLegacyPcDisk: Boolean = false,
        l0SlotId: String? = null,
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
            )
        }
        if (classification.kind == DeviceKind.PC_WINDOWS) {
            val pcs = listPcSlots()
            if (pcs.isEmpty() && !cifsRootKey.isNullOrBlank()) {
                val slot = createCensusSlot(displayName = displayName.ifBlank { "PC" }, classification = classification)
                return bindConnectionToSlot(
                    slotId = slot.id,
                    rootKey = cifsRootKey,
                    lastTreeUri = treeUriString,
                    displayName = displayName,
                    classification = classification,
                )
            }
            throw MissingL0SlotException()
        }
        return upsertByRootKey(
            rootKey = cifsRootKey,
            displayName = displayName,
            classification = classification,
            lastTreeUri = treeUriString,
            l0SlotId = l0SlotId,
        )
    }

    private fun load(): DeviceRegistry =
        DeviceRegistry.fromJson(prefs.getString(KEY_PROFILES_JSON, null))

    private fun persist(registry: DeviceRegistry) {
        prefs.edit().putString(KEY_PROFILES_JSON, registry.toJson()).apply()
    }

    companion object {
        const val PREFS_NAME = "device_registry"
        const val KEY_PROFILES_JSON = "profiles_json"
    }
}
