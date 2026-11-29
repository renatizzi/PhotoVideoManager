package com.renatizzi.photovideomanager.domain.device

/**
 * Profilo dispositivo nel registry passivo (F1).
 * [rootKey] per CIFS è tipicamente lo stesso di [com.renatizzi.photovideomanager.data.source.SourceRegistry]
 * (authority + volumeId), così due cartelle sulla stessa connessione condividono un profilo.
 */
data class DeviceProfile(
    val id: String,
    val displayName: String,
    val kind: DeviceKind,
    val classificationReason: DeviceClassificationReason,
    val rootKey: String?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)
