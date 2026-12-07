package com.renatizzi.photovideomanager.domain.device

/**
 * Profilo dispositivo nel Device Registry.
 * [logicalKey] = identità stabile (PC+share+disco / NAS / Tablet); sopravvive al cambio IP.
 * [rootKey] / [lastTreeUri] = ponte tecnico CIFS/SAF (può morire → Ricollega).
 * [hostHint] = ultimo IP noto (solo aiuto, aggiornabile).
 */
data class DeviceProfile(
    val id: String,
    val displayName: String,
    val kind: DeviceKind,
    val classificationReason: DeviceClassificationReason,
    val rootKey: String?,
    val lastTreeUri: String? = null,
    val logicalKey: String? = null,
    val hostHint: String? = null,
    val shareName: String? = null,
    val diskLetter: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)
