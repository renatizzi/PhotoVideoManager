package com.renatizzi.photovideomanager.data.device

import android.content.Context
import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceClassificationReason
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceKindClassifier
import com.renatizzi.photovideomanager.domain.device.DeviceLogicalKeys
import com.renatizzi.photovideomanager.domain.device.DeviceProfile

/**
 * Device Registry (F1–F2 + censimento a monte).
 * Dedup preferito: [DeviceProfile.logicalKey]; fallback [DeviceProfile.rootKey].
 */
class DeviceRegistryStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun listProfiles(): List<DeviceProfile> = load().listProfiles()

    fun findByRootKey(rootKey: String): DeviceProfile? = load().findByRootKey(rootKey)

    fun findByLogicalKey(logicalKey: String): DeviceProfile? = load().findByLogicalKey(logicalKey)

    fun findById(id: String): DeviceProfile? = load().findById(id)

    @Synchronized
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
    ): DeviceProfile {
        val registry = load()
        val profile = registry.upsertByRootKey(
            rootKey = rootKey,
            displayName = displayName,
            classification = classification,
            lastTreeUri = lastTreeUri,
            logicalKey = logicalKey,
            hostHint = hostHint,
            shareName = shareName,
            diskLetter = diskLetter,
            nowEpochMs = nowEpochMs,
        )
        persist(registry)
        return profile
    }

    /** LOCK #8: aggiorna UUID/tree/IP senza creare un secondo profilo. */
    @Synchronized
    fun reconnect(
        profileId: String,
        newRootKey: String?,
        newTreeUri: String?,
        newHostHint: String? = null,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): DeviceProfile? {
        val registry = load()
        val updated = registry.reconnect(
            profileId = profileId,
            newRootKey = newRootKey,
            newTreeUri = newTreeUri,
            newHostHint = newHostHint,
            nowEpochMs = nowEpochMs,
        ) ?: return null
        persist(registry)
        return updated
    }

    fun registerFromCatalogSeat(
        seatId: String,
        label: String,
        isPcSeat: Boolean,
        treeUriString: String?,
        rootKeyHint: String? = null,
        windowsFolderPath: String? = null,
        catalogShareName: String? = null,
    ): DeviceProfile {
        val seatClass = DeviceKindClassifier.fromCatalogSeatKind(isPcSeat)
        val rootKey = rootKeyHint
            ?: treeUriString?.let { "catalogSeat:$seatId" }
            ?: "catalogSeat:$seatId"
        val share = catalogShareName?.takeIf { it.isNotBlank() }
            ?: label.takeIf { it.isNotBlank() }
            ?: if (isPcSeat) "pc" else "nas"
        val disk = DeviceLogicalKeys.diskLetterFromWindowsPath(windowsFolderPath.orEmpty())
        val logicalKey = if (isPcSeat) {
            DeviceLogicalKeys.pcDisk(share, disk ?: "C")
        } else {
            DeviceLogicalKeys.nas(share)
        }
        return upsertByRootKey(
            rootKey = rootKey,
            displayName = label.ifBlank { if (isPcSeat) "PC" else "NAS" },
            classification = seatClass,
            lastTreeUri = treeUriString,
            logicalKey = logicalKey,
            shareName = share,
            diskLetter = disk,
        )
    }

    fun registerFromSafFolder(
        displayName: String,
        cifsRootKey: String?,
        treeIdOrPath: String?,
        authority: String?,
        treeUriString: String? = null,
        isLegacyPcDisk: Boolean = false,
        windowsFolderPath: String? = null,
        smbShareName: String? = null,
        hostHint: String? = null,
        forceKind: DeviceKind? = null,
    ): DeviceProfile {
        val classification = when {
            forceKind == DeviceKind.TABLET ->
                DeviceClassification(DeviceKind.TABLET, DeviceClassificationReason.TABLET_MEETING_FOLDER)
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
        val share = smbShareName?.takeIf { it.isNotBlank() }
            ?: displayName.takeIf { it.isNotBlank() }
        val disk = DeviceLogicalKeys.diskLetterFromWindowsPath(windowsFolderPath.orEmpty())
        val logicalKey = when (classification.kind) {
            DeviceKind.PC_WINDOWS ->
                DeviceLogicalKeys.pcDisk(share ?: "pc", disk ?: "C")
            DeviceKind.NAS ->
                DeviceLogicalKeys.nas(share ?: "nas")
            DeviceKind.TABLET ->
                DeviceLogicalKeys.tablet(displayName)
            DeviceKind.PHONE ->
                DeviceLogicalKeys.tablet(displayName)
            else -> null
        }
        return upsertByRootKey(
            rootKey = cifsRootKey,
            displayName = displayName,
            classification = classification,
            lastTreeUri = treeUriString,
            logicalKey = logicalKey,
            hostHint = hostHint,
            shareName = share,
            diskLetter = disk,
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
