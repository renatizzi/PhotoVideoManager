package com.renatizzi.photovideomanager.domain.device

import com.renatizzi.photovideomanager.domain.hub.CatalogSeat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind

/**
 * Scelta del profilo censito da usare in Acquisisci + (LOCK F2)
 * e Setup Catalogo (LOCK F3).
 * Pure Kotlin — unit-testabile senza Android.
 */
object AcquisisciKnownDevices {

    fun profilesOfKind(profiles: List<DeviceProfile>, kind: DeviceKind): List<DeviceProfile> =
        profiles
            .filter { it.kind == kind && !it.rootKey.isNullOrBlank() }
            .sortedByDescending { it.updatedAtEpochMs }

    /** Profilo più recente del kind, se presente. */
    fun primary(profiles: List<DeviceProfile>, kind: DeviceKind): DeviceProfile? =
        profilesOfKind(profiles, kind).firstOrNull()

    fun hasKnown(profiles: List<DeviceProfile>, kind: DeviceKind): Boolean =
        primary(profiles, kind) != null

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

    /**
     * LOCK F3: profilo per Setup PC/NAS.
     * 1) Registry del kind richiesto.
     * 2) Fallback: sede Catalogo già attiva su quel kind (stesso telefono di Renato con TEST su C:).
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
        return DeviceProfile(
            id = seat.deviceProfileId.ifBlank { "configured-seat-${seatKind.name}" },
            displayName = label.ifBlank { if (kind == DeviceKind.PC_WINDOWS) "PC" else "NAS" },
            kind = kind,
            classificationReason = reason,
            rootKey = "configured-seat:${seatKind.name}:${tree.hashCode()}",
            lastTreeUri = tree,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
    }
}
