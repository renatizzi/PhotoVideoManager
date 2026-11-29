package com.renatizzi.photovideomanager.data.device

import android.content.Context
import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceKindClassifier
import com.renatizzi.photovideomanager.domain.device.DeviceProfile

/**
 * Device Registry (F1 passivo + F2 lettura UI).
 * Persistenza profili con [DeviceProfile.rootKey] / [DeviceProfile.lastTreeUri].
 */
class DeviceRegistryStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun listProfiles(): List<DeviceProfile> = load().listProfiles()

    fun findByRootKey(rootKey: String): DeviceProfile? = load().findByRootKey(rootKey)

    fun findById(id: String): DeviceProfile? = load().findById(id)

    @Synchronized
    fun upsertByRootKey(
        rootKey: String?,
        displayName: String,
        classification: DeviceClassification,
        lastTreeUri: String? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): DeviceProfile {
        val registry = load()
        val profile = registry.upsertByRootKey(
            rootKey = rootKey,
            displayName = displayName,
            classification = classification,
            lastTreeUri = lastTreeUri,
            nowEpochMs = nowEpochMs,
        )
        persist(registry)
        return profile
    }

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
        return upsertByRootKey(
            rootKey = rootKey,
            displayName = label.ifBlank { if (isPcSeat) "PC" else "NAS" },
            classification = seatClass,
            lastTreeUri = treeUriString,
        )
    }

    fun registerFromSafFolder(
        displayName: String,
        cifsRootKey: String?,
        treeIdOrPath: String?,
        authority: String?,
        treeUriString: String? = null,
        isLegacyPcDisk: Boolean = false,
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
        return upsertByRootKey(
            rootKey = cifsRootKey,
            displayName = displayName,
            classification = classification,
            lastTreeUri = treeUriString,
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
