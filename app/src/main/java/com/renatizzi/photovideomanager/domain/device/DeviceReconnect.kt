package com.renatizzi.photovideomanager.domain.device

/**
 * Pure helpers — Ricollega aggiorna solo il ponte tecnico, non l’identità logica.
 */
object DeviceReconnect {

    fun applyTechnicalBridge(
        profile: DeviceProfile,
        newRootKey: String?,
        newTreeUri: String?,
        newHostHint: String? = null,
        nowEpochMs: Long,
    ): DeviceProfile {
        require(profile.logicalKey.isNullOrBlank().not() || profile.id.isNotBlank()) {
            "Ricollega richiede un profilo già censito"
        }
        return profile.copy(
            rootKey = newRootKey?.takeIf { it.isNotBlank() } ?: profile.rootKey,
            lastTreeUri = newTreeUri?.takeIf { it.isNotBlank() } ?: profile.lastTreeUri,
            hostHint = newHostHint?.takeIf { it.isNotBlank() } ?: profile.hostHint,
            updatedAtEpochMs = nowEpochMs,
        )
    }

    /** Due dischi dello stesso PC = due logicalKey, non un solo “primary”. */
    fun samePcDifferentDisk(a: DeviceProfile, b: DeviceProfile): Boolean {
        val ka = a.logicalKey ?: return false
        val kb = b.logicalKey ?: return false
        if (!ka.startsWith("pc:") || !kb.startsWith("pc:")) return false
        val shareA = ka.split(":").getOrNull(1)
        val shareB = kb.split(":").getOrNull(1)
        val diskA = ka.split(":").getOrNull(2)
        val diskB = kb.split(":").getOrNull(2)
        return shareA == shareB && diskA != null && diskB != null && diskA != diskB
    }
}
