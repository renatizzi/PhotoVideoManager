package com.renatizzi.photovideomanager.ui.hub

import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatReachability

/**
 * S1 — ingresso Setup quando la sede è già configurata.
 * Pure Kotlin — unit-testabile senza Android.
 */
object SetupSeatStatusSteps {

    /** Landing: sede configurata → Stato sede (mai Avvio/USB come prima schermata). */
    fun entryStep(seatConfigured: Boolean): WizardStep =
        if (seatConfigured) WizardStep.SEAT_STATUS else WizardStep.S0_START

    /** PC/NAS: ripeti scelta cartella anche Offline; locale Online: solo Esc/Cambia. */
    fun showRepeatFolder(
        kind: CatalogSeatKind,
        reachability: CatalogSeatReachability,
    ): Boolean = when (kind) {
        CatalogSeatKind.PC_NOTEBOOK,
        CatalogSeatKind.NETWORK_NAS,
        -> true
        CatalogSeatKind.CLOUD_DRIVE ->
            reachability == CatalogSeatReachability.UNREACHABLE ||
                reachability == CatalogSeatReachability.UNKNOWN
        CatalogSeatKind.LOCAL_DEVICE,
        CatalogSeatKind.NONE,
        -> false
    }

    fun showOpenCifs(
        kind: CatalogSeatKind,
        reachability: CatalogSeatReachability,
    ): Boolean =
        (kind == CatalogSeatKind.PC_NOTEBOOK || kind == CatalogSeatKind.NETWORK_NAS) &&
            reachability == CatalogSeatReachability.UNREACHABLE

    fun repeatFolderStep(kind: CatalogSeatKind, knownPresent: Boolean): WizardStep =
        SetupKnownDeviceSteps.entryAfterAvvio(kind, knownPresent)
}
