package com.renatizzi.photovideomanager.domain.device

import com.renatizzi.photovideomanager.domain.hub.CatalogSeat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind

/**
 * Scelta dei profili censiti da usare in Acquisisci + (LOCK F2 / censimento a monte)
 * e Setup Catalogo (LOCK F3).
 * Pure Kotlin — unit-testabile senza Android.
 *
 * Più dischi sullo stesso PC = più profili (logicalKey distinti); non collassare in uno.
 */
object AcquisisciKnownDevices {

    /**
     * Profili del kind con identità utilizzabile (rootKey tecnico e/o logicalKey).
     * Ordinati dal più recente.
     */
    fun profilesOfKind(profiles: List<DeviceProfile>, kind: DeviceKind): List<DeviceProfile> =
        profiles
            .filter {
                it.kind == kind &&
                    (!it.rootKey.isNullOrBlank() || !it.logicalKey.isNullOrBlank())
            }
            .sortedByDescending { it.updatedAtEpochMs }

    /** Alias esplicito per Acquisisci: elenco completo, non un solo “noto”. */
    fun knownForAcquire(profiles: List<DeviceProfile>, kind: DeviceKind): List<DeviceProfile> =
        profilesOfKind(profiles, kind)

    /** Profilo più recente del kind (Setup F3 / hint singolo). */
    fun primary(profiles: List<DeviceProfile>, kind: DeviceKind): DeviceProfile? =
        profilesOfKind(profiles, kind).firstOrNull()

    fun hasKnown(profiles: List<DeviceProfile>, kind: DeviceKind): Boolean =
        profilesOfKind(profiles, kind).isNotEmpty()

    /**
     * LOCK 107 CIFS #3: esiste già una tree URI (profilo o sede Catalogo) →
     * si può riusare CIFS con «Scegli cartella» senza pagina vuota.
     */
    fun hasReusableCifsConnection(
        profiles: List<DeviceProfile>,
        seatTreeUri: String?,
    ): Boolean {
        if (profiles.any { !it.lastTreeUri.isNullOrBlank() }) return true
        return !seatTreeUri.isNullOrBlank()
    }

    /** Etichetta UI per un disco PC censito (es. «PC · C:»). */
    fun diskLabel(profile: DeviceProfile): String {
        val disk = profile.diskLetter?.takeIf { it.isNotBlank() }
            ?: profile.logicalKey?.split(":")?.getOrNull(2)
        val base = profile.displayName.ifBlank {
            profile.shareName?.ifBlank { null } ?: "PC"
        }
        return if (!disk.isNullOrBlank()) "$base · $disk:" else base
    }

    /**
     * LOCK F3: profilo per Setup PC/NAS.
     * 1) Registry del kind richiesto.
     * 2) Fallback: sede Catalogo già attiva su quel kind.
     */
    fun knownForSetup(
        profiles: List<DeviceProfile>,
        kind: DeviceKind,
        seat: CatalogSeat?,
    ): DeviceProfile? {
        primary(profiles, kind)?.let { return it }
        val seatKind = when (kind) {
            DeviceKind.PC_WINDOWS -> CatalogSeatKind.PC_NOTEBOOK
            DeviceKind.NAS -> CatalogSeatKind.NETWORK_NAS
            else -> return null
        }
        if (seat == null || seat.kind != seatKind) return null
        val tree = seat.treeUri?.takeIf { it.isNotBlank() } ?: return null
        val label = when (seatKind) {
            CatalogSeatKind.PC_NOTEBOOK ->
                seat.seatPathForDisplay.ifBlank { seat.effectiveCatalogName }
            else ->
                seat.displayLabel.ifBlank { seat.effectiveCatalogName }
        }
        val reason = when (kind) {
            DeviceKind.PC_WINDOWS -> DeviceClassificationReason.CATALOG_SEAT_PC
            DeviceKind.NAS -> DeviceClassificationReason.CATALOG_SEAT_NAS
            else -> DeviceClassificationReason.UNKNOWN
        }
        val now = seat.configuredAtEpochMs.takeIf { it > 0L } ?: 1L
        val share = seat.effectiveCatalogName.ifBlank { label }
        val disk = DeviceLogicalKeys.diskLetterFromWindowsPath(seat.windowsFolderPath)
        val logicalKey = when (kind) {
            DeviceKind.PC_WINDOWS -> DeviceLogicalKeys.pcDisk(share, disk ?: "C")
            DeviceKind.NAS -> DeviceLogicalKeys.nas(share)
            else -> null
        }
        return DeviceProfile(
            id = seat.deviceProfileId.ifBlank { "configured-seat-${seatKind.name}" },
            displayName = label.ifBlank { if (kind == DeviceKind.PC_WINDOWS) "PC" else "NAS" },
            kind = kind,
            classificationReason = reason,
            rootKey = "configured-seat:${seatKind.name}:${tree.hashCode()}",
            lastTreeUri = tree,
            logicalKey = logicalKey,
            shareName = share.takeIf { it.isNotBlank() },
            diskLetter = disk,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
    }
}
