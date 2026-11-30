package com.renatizzi.photovideomanager.ui.hub

import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind

/**
 * LOCK F3: routing Setup dopo Avvio quando esiste (o no) un profilo Device Registry.
 * Pure Kotlin — unit-testabile senza Android.
 */
object SetupKnownDeviceSteps {

    fun entryAfterAvvio(kind: CatalogSeatKind, knownPresent: Boolean): WizardStep =
        when (kind) {
            CatalogSeatKind.LOCAL_DEVICE -> WizardStep.W1_CONFIRM
            CatalogSeatKind.PC_NOTEBOOK ->
                if (knownPresent) WizardStep.DEVICE_KNOWN else WizardStep.PC_AVAILABILITY
            CatalogSeatKind.NETWORK_NAS ->
                if (knownPresent) WizardStep.DEVICE_KNOWN else WizardStep.W4_GUIDE
            CatalogSeatKind.CLOUD_DRIVE -> WizardStep.W3_GUIDE
            CatalogSeatKind.NONE -> WizardStep.S0_START
        }

    fun newProcedureStep(kind: CatalogSeatKind): WizardStep =
        when (kind) {
            CatalogSeatKind.NETWORK_NAS -> WizardStep.W4_GUIDE
            CatalogSeatKind.PC_NOTEBOOK -> WizardStep.PC_AVAILABILITY
            else -> WizardStep.S0_START
        }
}
