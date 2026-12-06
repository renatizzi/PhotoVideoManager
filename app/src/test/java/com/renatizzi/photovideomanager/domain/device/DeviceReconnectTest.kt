package com.renatizzi.photovideomanager.domain.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceReconnectTest {

    private fun pc(id: String, letter: String, root: String, tree: String) = DeviceProfile(
        id = id,
        displayName = "PC $letter",
        kind = DeviceKind.PC_WINDOWS,
        classificationReason = DeviceClassificationReason.CATALOG_SEAT_PC,
        rootKey = root,
        lastTreeUri = tree,
        logicalKey = DeviceLogicalKeys.pcDisk("share", letter),
        diskLetter = letter,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    @Test
    fun applyTechnicalBridge_keepsLogicalKey() {
        val old = pc("1", "C", "old-uuid", "content://old")
        val next = DeviceReconnect.applyTechnicalBridge(
            profile = old,
            newRootKey = "new-uuid",
            newTreeUri = "content://new",
            newHostHint = "192.168.1.50",
            nowEpochMs = 99L,
        )
        assertEquals(old.logicalKey, next.logicalKey)
        assertEquals(old.id, next.id)
        assertEquals("new-uuid", next.rootKey)
        assertEquals("content://new", next.lastTreeUri)
        assertEquals("192.168.1.50", next.hostHint)
        assertEquals(99L, next.updatedAtEpochMs)
    }

    @Test
    fun samePcDifferentDisk() {
        val c = pc("c", "C", "r1", "t1")
        val d = pc("d", "D", "r2", "t2")
        assertTrue(DeviceReconnect.samePcDifferentDisk(c, d))
        assertFalse(DeviceReconnect.samePcDifferentDisk(c, c.copy(id = "c2")))
    }
}
