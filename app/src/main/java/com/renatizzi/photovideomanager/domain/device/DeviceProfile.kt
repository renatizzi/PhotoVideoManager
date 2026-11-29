package com.renatizzi.photovideomanager.domain.device

/**
 * Profilo dispositivo nel Device Registry.
 * [rootKey] deduplica la connessione CIFS; [lastTreeUri] serve a F2 (EXTRA_INITIAL_URI SAF).
 */
data class DeviceProfile(
    val id: String,
    val displayName: String,
    val kind: DeviceKind,
    val classificationReason: DeviceClassificationReason,
    val rootKey: String?,
    val lastTreeUri: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)
