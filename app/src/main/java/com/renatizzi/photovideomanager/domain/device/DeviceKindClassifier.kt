package com.renatizzi.photovideomanager.domain.device

/**
 * Policy unica di classificazione PC vs NAS (LOCK F0 #1).
 * Pure Kotlin, senza Android Context — riusabile da unit test e da store.
 *
 * Ordine di priorità (primo match vince):
 * 1. Segnali Windows user folder / Users path → PC_WINDOWS
 * 2. Pattern volume MediaManager(sdXN) → NAS
 * 3. Hint authority NAS → NAS
 * 4. Hint authority PC → PC_WINDOWS
 * 5. Fallback UNKNOWN
 */
object DeviceKindClassifier {

    private val windowsUserFolders = setOf(
        "pictures", "desktop", "documents", "downloads", "videos", "music",
    )

    private val usersPathRegex = Regex("""(?:^|[\\/])Users[\\/][^\\/]+""", RegexOption.IGNORE_CASE)

    /** Allineato a SafPathLabels / SourceRegistry: MediaManager(sda1), MediaManager(sdb2), … */
    private val nasVolumeRegex = Regex("""MediaManager\s*\(\s*sd[a-z]\d+\s*\)""", RegexOption.IGNORE_CASE)

    private val nasHints = listOf(
        "nas", "synology", "qnap", "truenas", "freenas", "openmediavault", "omv",
        "netgear", "readyNas", "mycloud", "diskstation",
    )

    private val pcHints = listOf(
        "pc-", "pc_", "desktop-", "desktop_", "laptop-", "laptop_", "win-", "win_",
        "windows", "workstation",
    )

    fun classify(
        displayName: String? = null,
        treeIdOrPath: String? = null,
        authority: String? = null,
        volumeLabel: String? = null,
    ): DeviceClassification {
        val name = displayName.orEmpty()
        val path = treeIdOrPath.orEmpty()
        val auth = authority.orEmpty()
        val volume = volumeLabel.orEmpty()
        val haystack = listOf(name, path, auth, volume).joinToString("\n")

        // 1a. Cartella utente Windows tipica (Pictures, Desktop, …) — spesso ultimo segmento path
        val lastSegment = lastPathSegment(name).ifBlank { lastPathSegment(path) }
        if (lastSegment.isNotBlank() && lastSegment.lowercase() in windowsUserFolders) {
            return DeviceClassification(DeviceKind.PC_WINDOWS, DeviceClassificationReason.WINDOWS_USER_FOLDER)
        }
        // Anche se il displayName è esattamente "Pictures" ecc.
        if (name.isNotBlank() && name.trim().lowercase() in windowsUserFolders) {
            return DeviceClassification(DeviceKind.PC_WINDOWS, DeviceClassificationReason.WINDOWS_USER_FOLDER)
        }

        // 1b. Path Users\Nome
        if (usersPathRegex.containsMatchIn(path) || usersPathRegex.containsMatchIn(name)) {
            return DeviceClassification(DeviceKind.PC_WINDOWS, DeviceClassificationReason.WINDOWS_USERS_PATH)
        }

        // 2. Volume NAS MediaManager(sdXN)
        if (nasVolumeRegex.containsMatchIn(haystack)) {
            return DeviceClassification(DeviceKind.NAS, DeviceClassificationReason.NAS_VOLUME_PATTERN)
        }

        // 3. Hint NAS in authority / nome
        val lowerHay = haystack.lowercase()
        if (nasHints.any { lowerHay.contains(it.lowercase()) }) {
            return DeviceClassification(DeviceKind.NAS, DeviceClassificationReason.NAS_AUTHORITY_HINT)
        }

        // 4. Hint PC
        if (pcHints.any { lowerHay.contains(it.lowercase()) }) {
            return DeviceClassification(DeviceKind.PC_WINDOWS, DeviceClassificationReason.PC_AUTHORITY_HINT)
        }

        return DeviceClassification(DeviceKind.UNKNOWN, DeviceClassificationReason.UNKNOWN)
    }

    /**
     * Classificazione da sede Catalogo già scelta dall'utente (PC / NAS).
     * Ha priorità semantica sul path quando si salva la sede.
     */
    fun fromCatalogSeatKind(isPc: Boolean): DeviceClassification =
        if (isPc) {
            DeviceClassification(DeviceKind.PC_WINDOWS, DeviceClassificationReason.CATALOG_SEAT_PC)
        } else {
            DeviceClassification(DeviceKind.NAS, DeviceClassificationReason.CATALOG_SEAT_NAS)
        }

    fun fromLegacyPcDiskBinding(): DeviceClassification =
        DeviceClassification(DeviceKind.PC_WINDOWS, DeviceClassificationReason.LEGACY_PC_DISK_BINDING)

    fun safTreeGeneric(): DeviceClassification =
        DeviceClassification(DeviceKind.UNKNOWN, DeviceClassificationReason.SAF_TREE_GENERIC)

    private fun lastPathSegment(raw: String): String {
        val trimmed = raw.trim().trimEnd('/', '\\')
        if (trimmed.isEmpty()) return ""
        val idx = trimmed.indexOfLast { it == '/' || it == '\\' }
        return if (idx >= 0 && idx < trimmed.lastIndex) trimmed.substring(idx + 1) else trimmed
    }
}
