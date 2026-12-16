package com.renatizzi.photovideomanager.domain.storage

import com.renatizzi.photovideomanager.domain.model.Availability
import com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SafCifsConnectionGateTest {

    @Test
    fun firstConnection_noUri_allowsSaf() {
        val d = SafCifsConnectionGate.decide(
            persistedTreeUri = null,
            hasPersistablePermission = false,
            availability = null,
        )
        assertEquals(SafCifsGateDecision.ALLOW_FIRST_CONNECTION, d)
        assertTrue(SafCifsConnectionGate.allowsSafPicker(d))
        assertNull(SafCifsConnectionGate.messageId(d, isNas = false))
    }

    @Test
    fun configuredAvailable_allowsSaf() {
        val d = SafCifsConnectionGate.decide(
            persistedTreeUri = "content://cifs/tree/1",
            hasPersistablePermission = true,
            availability = Availability.AVAILABLE,
        )
        assertEquals(SafCifsGateDecision.ALLOW_CONFIGURED_OK, d)
        assertTrue(SafCifsConnectionGate.allowsSafPicker(d))
    }

    @Test
    fun unreachable_withGrant_blocksSaf_pcMessage() {
        val d = SafCifsConnectionGate.decide(
            persistedTreeUri = "content://cifs/tree/1",
            hasPersistablePermission = true,
            availability = Availability.UNAVAILABLE,
        )
        assertEquals(SafCifsGateDecision.BLOCK_UNREACHABLE, d)
        assertFalse(SafCifsConnectionGate.allowsSafPicker(d))
        assertEquals(
            SetupMessageCatalog.MSG_PC_B1_01,
            SafCifsConnectionGate.messageId(d, isNas = false),
        )
        assertEquals(
            SetupMessageCatalog.MSG_NAS_CHECK_01,
            SafCifsConnectionGate.messageId(d, isNas = true),
        )
    }

    @Test
    fun grantRevoked_allowsReauthSaf() {
        val d = SafCifsConnectionGate.decide(
            persistedTreeUri = "content://cifs/tree/1",
            hasPersistablePermission = false,
            availability = Availability.UNAVAILABLE,
        )
        assertEquals(SafCifsGateDecision.ALLOW_REAUTH_GRANT_REVOKED, d)
        assertTrue(SafCifsConnectionGate.allowsSafPicker(d))
        assertEquals(
            SetupMessageCatalog.MSG_PC_B1_03,
            SafCifsConnectionGate.messageId(d, isNas = false),
        )
    }

    @Test
    fun unknownAvailability_withGrant_blocks() {
        val d = SafCifsConnectionGate.decide(
            persistedTreeUri = "content://cifs/tree/1",
            hasPersistablePermission = true,
            availability = Availability.UNKNOWN,
        )
        assertEquals(SafCifsGateDecision.BLOCK_UNREACHABLE, d)
        assertFalse(SafCifsConnectionGate.allowsSafPicker(d))
    }
}
