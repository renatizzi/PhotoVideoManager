package com.renatizzi.photovideomanager.data.device

import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceClassificationReason
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.MissingL0SlotException
import com.renatizzi.photovideomanager.domain.device.PcAskChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** T1 — T08a–e, T02c–d (API L0/PC-ASK). */
class DeviceRegistryL0Test {

    private val pcClass = DeviceClassification(
        DeviceKind.PC_WINDOWS,
        DeviceClassificationReason.CATALOG_SEAT_PC,
    )

    @Test
    fun t08a_twoFoldersSameSlot_oneProfile() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC Casa", pcClass, nowEpochMs = 1L, idGenerator = { "slot-1" })
        reg.bindConnectionToSlot(slot.id, "cifs|disk-c", "content://tree/c", nowEpochMs = 2L)
        reg.bindConnectionToSlot(slot.id, "cifs|disk-d", "content://tree/d", nowEpochMs = 3L)
        assertEquals(1, reg.listProfiles().size)
        val p = reg.findById("slot-1")!!
        assertEquals(2, p.allConnectionKeys().size)
        assertTrue(p.allConnectionKeys().contains("cifs|disk-c"))
        assertTrue(p.allConnectionKeys().contains("cifs|disk-d"))
    }

    @Test
    fun t08b_twoDistinctCifsSameSlot_oneProfile() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC", pcClass, idGenerator = { "s" })
        reg.bindConnectionToSlot(slot.id, "cifs|root-a", nowEpochMs = 1L)
        reg.bindConnectionToSlot(slot.id, "cifs|root-b", nowEpochMs = 2L)
        assertEquals(1, reg.listProfiles().size)
        assertNotNull(reg.findByRootKey("cifs|root-a"))
        assertEquals("s", reg.findByRootKey("cifs|root-b")!!.id)
    }

    @Test
    fun t08c_twoPcSlots_twoProfiles() {
        val reg = DeviceRegistry()
        val a = reg.createCensusSlot("PC1", pcClass, idGenerator = { "a" })
        val b = reg.createCensusSlot("PC2", pcClass, idGenerator = { "b" })
        assertNotEquals(a.id, b.id)
        assertEquals(2, reg.listPcSlots().size)
    }

    @Test
    fun t08e_newPcRootKeyWithoutSlot_throws() {
        val reg = DeviceRegistry()
        reg.createCensusSlot("PC esistente", pcClass, idGenerator = { "exist" })
        try {
            reg.upsertByRootKey(
                rootKey = "cifs|brand-new",
                displayName = "Pictures",
                classification = pcClass,
            )
            fail("atteso MissingL0SlotException")
        } catch (_: MissingL0SlotException) {
            // ok
        }
        assertEquals(1, reg.listProfiles().size)
        assertNull(reg.findByRootKey("cifs|brand-new"))
    }

    @Test
    fun t08e_newPcRootKeyWithSlot_binds() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC", pcClass, idGenerator = { "s1" })
        val p = reg.upsertByRootKey(
            rootKey = "cifs|new",
            displayName = "Docs",
            classification = pcClass,
            l0SlotId = slot.id,
        )
        assertEquals("s1", p.id)
        assertEquals(1, reg.listProfiles().size)
    }

    @Test
    fun t02c_pcAsk_distinctCreatesSlot_existingReuses() {
        val reg = DeviceRegistry()
        val first = reg.resolvePcAsk(
            PcAskChoice.DISTINCT_PC,
            newDisplayName = "PC A",
            idGenerator = { "pc-a" },
        )!!
        assertEquals("pc-a", first.id)
        assertEquals(1, reg.listPcSlots().size)

        val reused = reg.resolvePcAsk(
            PcAskChoice.EXISTING_SLOT,
            existingSlotId = "pc-a",
        )
        assertEquals("pc-a", reused!!.id)
        assertEquals(1, reg.listPcSlots().size)

        val second = reg.resolvePcAsk(
            PcAskChoice.DISTINCT_PC,
            newDisplayName = "PC B",
            idGenerator = { "pc-b" },
        )!!
        assertEquals(2, reg.listPcSlots().size)
        assertNotEquals(first.id, second.id)
    }

    @Test
    fun t02c_pcAsk_cancel_createsNothing() {
        val reg = DeviceRegistry()
        assertNull(reg.resolvePcAsk(PcAskChoice.CANCEL))
        assertTrue(reg.listProfiles().isEmpty())
    }

    @Test
    fun t02d_noAutoMerge_sameSuggestedKeyStillNeedsChoice() {
        // Anche con rootKey «suggerito», senza PC-ASK/slot non si crea profilo PC.
        val reg = DeviceRegistry()
        reg.createCensusSlot("PC1", pcClass, idGenerator = { "1" })
        try {
            reg.upsertByRootKey(
                rootKey = "cifs|same-ip-hint",
                displayName = "Altro",
                classification = pcClass,
            )
            fail()
        } catch (_: MissingL0SlotException) {
        }
        assertEquals(1, reg.listProfiles().size)
    }

    @Test
    fun json_roundTrip_preservesConnectionKeys() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC", pcClass, nowEpochMs = 10L, idGenerator = { "x" })
        reg.bindConnectionToSlot(slot.id, "k1", nowEpochMs = 11L)
        reg.bindConnectionToSlot(slot.id, "k2", nowEpochMs = 12L)
        val restored = DeviceRegistry.fromJson(reg.toJson())
        assertEquals(1, restored.listProfiles().size)
        assertEquals(setOf("k1", "k2"), restored.findById("x")!!.allConnectionKeys().toSet())
        assertTrue(restored.findById("x")!!.isCensusSlot)
    }

    @Test
    fun nas_newRootKey_stillCreatesWithoutSlot() {
        val reg = DeviceRegistry()
        val nas = DeviceClassification(DeviceKind.NAS, DeviceClassificationReason.NAS_VOLUME_PATTERN)
        val p = reg.upsertByRootKey("nas|vol", "Share", nas, idGenerator = { "n" })
        assertEquals("n", p.id)
        assertEquals(1, reg.listProfiles().size)
    }

    @Test
    fun registerFromSafFolder_firstPcWithoutSlot_throws_noProfile() {
        val reg = DeviceRegistry()
        try {
            reg.registerFromSafFolder(
                displayName = "Pictures",
                cifsRootKey = "cifs|pc-first",
                treeIdOrPath = "smb://pc/Pictures",
                authority = "com.waheedghangroo.cifsdocumentsprovider.documents",
                treeUriString = "content://cifs/tree/pc-first",
                isLegacyPcDisk = true,
            )
            fail("atteso MissingL0SlotException")
        } catch (_: MissingL0SlotException) {
            // ok
        }
        assertTrue(reg.listProfiles().isEmpty())
        assertNull(reg.findByRootKey("cifs|pc-first"))
    }

    @Test
    fun registerFromSafFolder_afterDistinctPc_bind_oneProfile() {
        val reg = DeviceRegistry()
        val slot = reg.resolvePcAsk(
            PcAskChoice.DISTINCT_PC,
            newDisplayName = "PC Casa",
            idGenerator = { "pc-1" },
        )!!
        val bound = reg.registerFromSafFolder(
            displayName = "Pictures",
            cifsRootKey = "cifs|pc-disk",
            treeIdOrPath = "Users/me/Pictures",
            authority = "com.waheedghangroo.cifsdocumentsprovider.documents",
            treeUriString = "content://cifs/tree/pc-disk",
            isLegacyPcDisk = true,
            l0SlotId = slot.id,
        )
        assertEquals("pc-1", bound.id)
        assertEquals(1, reg.listProfiles().size)
        assertEquals("cifs|pc-disk", bound.rootKey ?: bound.connectionRootKeys.first())
        assertTrue(bound.allConnectionKeys().contains("cifs|pc-disk"))
    }

    @Test
    fun registerFromSafFolder_cancelPath_pcAskCreatesNothing() {
        val reg = DeviceRegistry()
        assertNull(reg.resolvePcAsk(PcAskChoice.CANCEL))
        try {
            reg.registerFromSafFolder(
                displayName = "Pictures",
                cifsRootKey = "cifs|orphan",
                treeIdOrPath = null,
                authority = null,
                isLegacyPcDisk = true,
            )
            fail()
        } catch (_: MissingL0SlotException) {
        }
        assertTrue(reg.listProfiles().isEmpty())
    }

    @Test
    fun registerFromSafFolder_sameRootKey_updatesWithoutNewL0() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC", pcClass, idGenerator = { "s" })
        reg.registerFromSafFolder(
            displayName = "Pictures",
            cifsRootKey = "cifs|same",
            treeIdOrPath = "Pictures",
            authority = "cifs",
            isLegacyPcDisk = true,
            l0SlotId = slot.id,
        )
        val again = reg.registerFromSafFolder(
            displayName = "Pictures2",
            cifsRootKey = "cifs|same",
            treeIdOrPath = "Pictures",
            authority = "cifs",
            isLegacyPcDisk = true,
        )
        assertEquals("s", again.id)
        assertEquals(1, reg.listProfiles().size)
    }
}
