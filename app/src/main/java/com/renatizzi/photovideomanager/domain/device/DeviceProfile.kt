package com.renatizzi.photovideomanager.domain.device

/**
 * Profilo dispositivo = slot **L0** (PC fisico / NAS / …).
 *
 * - [id] = census slot id (L0)
 * - [rootKey] = L1 primaria (compat); tutte le L1 in [connectionRootKeys]
 * - [lastTreeUri] = ultimo L2 (tree SAF)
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
    /** Tutte le connessioni L1 legate a questo L0 (include [rootKey] se presente). */
    val connectionRootKeys: List<String> = emptyList(),
    /** Creato come slot di censimento F1 (L0 esplicito). */
    val isCensusSlot: Boolean = false,
) {
    fun allConnectionKeys(): List<String> {
        val keys = LinkedHashSet<String>()
        rootKey?.takeIf { it.isNotBlank() }?.let { keys.add(it) }
        connectionRootKeys.forEach { k -> if (k.isNotBlank()) keys.add(k) }
        return keys.toList()
    }
}
