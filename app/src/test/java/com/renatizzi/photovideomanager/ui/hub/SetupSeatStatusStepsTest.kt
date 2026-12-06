package com.renatizzi.photovideomanager.ui.hub

import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatReachability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupSeatStatusStepsTest {

    @Test
    fun entryStep_configured_landsOnSeatStatus() {
        assertEquals(WizardStep.SEAT_STATUS, SetupSeatStatusSteps.entryStep(seatConfigured = true))
        assertEquals(WizardStep.S0_START, SetupSeatStatusSteps.entryStep(seatConfigured = false))
    }

    @Test
    fun repeatFolder_pcAlways_localNever() {
        assertTrue(
            SetupSeatStatusSteps.showRepeatFolder(
                CatalogSeatKind.PC_NOTEBOOK,
                CatalogSeatReachability.REACHABLE,
            ),
        )
        assertTrue(
            SetupSeatStatusSteps.showRepeatFolder(
                CatalogSeatKind.NETWORK_NAS,
                CatalogSeatReachability.UNREACHABLE,
            ),
        )
        assertFalse(
            SetupSeatStatusSteps.showRepeatFolder(
                CatalogSeatKind.LOCAL_DEVICE,
                CatalogSeatReachability.REACHABLE,
            ),
        )
    }

    @Test
    fun openCifs_onlyWhenRemoteOffline() {
        assertTrue(
            SetupSeatStatusSteps.showOpenCifs(
                CatalogSeatKind.PC_NOTEBOOK,
                CatalogSeatReachability.UNREACHABLE,
            ),
        )
        assertFalse(
            SetupSeatStatusSteps.showOpenCifs(
                CatalogSeatKind.PC_NOTEBOOK,
                CatalogSeatReachability.REACHABLE,
            ),
        )
        assertFalse(
            SetupSeatStatusSteps.showOpenCifs(
                CatalogSeatKind.LOCAL_DEVICE,
                CatalogSeatReachability.UNREACHABLE,
            ),
        )
    }

    @Test
    fun repeatFolderStep_reusesKnownRouting() {
        assertEquals(
            WizardStep.DEVICE_KNOWN,
            SetupSeatStatusSteps.repeatFolderStep(CatalogSeatKind.PC_NOTEBOOK, knownPresent = true),
        )
        assertEquals(
            WizardStep.PC_AVAILABILITY,
            SetupSeatStatusSteps.repeatFolderStep(CatalogSeatKind.PC_NOTEBOOK, knownPresent = false),
        )
    }
}
