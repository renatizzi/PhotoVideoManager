package com.renatizzi.photovideomanager.ui.hub

import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import org.junit.Assert.assertEquals
import org.junit.Test

class SetupKnownDeviceStepsTest {

    @Test
    fun entryAfterAvvio_pcKnown_goesToDeviceKnown() {
        assertEquals(
            WizardStep.DEVICE_KNOWN,
            SetupKnownDeviceSteps.entryAfterAvvio(CatalogSeatKind.PC_NOTEBOOK, knownPresent = true),
        )
    }

    @Test
    fun entryAfterAvvio_pcUnknown_goesToAvailability() {
        assertEquals(
            WizardStep.PC_AVAILABILITY,
            SetupKnownDeviceSteps.entryAfterAvvio(CatalogSeatKind.PC_NOTEBOOK, knownPresent = false),
        )
    }

    @Test
    fun entryAfterAvvio_nasKnown_goesToDeviceKnown() {
        assertEquals(
            WizardStep.DEVICE_KNOWN,
            SetupKnownDeviceSteps.entryAfterAvvio(CatalogSeatKind.NETWORK_NAS, knownPresent = true),
        )
    }

    @Test
    fun entryAfterAvvio_nasUnknown_goesToNasGuide() {
        assertEquals(
            WizardStep.W4_GUIDE,
            SetupKnownDeviceSteps.entryAfterAvvio(CatalogSeatKind.NETWORK_NAS, knownPresent = false),
        )
    }

    @Test
    fun newProcedure_clearsKnownBranch() {
        assertEquals(
            WizardStep.PC_AVAILABILITY,
            SetupKnownDeviceSteps.newProcedureStep(CatalogSeatKind.PC_NOTEBOOK),
        )
        assertEquals(
            WizardStep.W4_GUIDE,
            SetupKnownDeviceSteps.newProcedureStep(CatalogSeatKind.NETWORK_NAS),
        )
    }
}
