package com.renatizzi.photovideomanager.data.device

import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceClassificationReason
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** LOCK F1/F2: registry + dedup rootKey + lastTreeUri. */
class DeviceRegistryTest {

    private val pcClass = DeviceClassification(
        DeviceKind.PC_WINDOWS,
        DeviceClassificationReason.WINDOWS_USER_FOLDER,
    )
    private val nasClass = DeviceClassification(
        DeviceKind.NAS,
        DeviceClassificationReason.NAS_VOLUME_PATTERN,
    )

    @Test
    fun upsertSameRootKey_doesNotCreateSecondProfile() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC", pcClass, nowEpochMs = 1000L, idGenerator = { "id-1" })
        val a = reg.bindConnectionToSlot(
            slotId = slot.id,
            rootKey = "cifs|uuid-root",
            displayName = "Pictures",
            classification = pcClass,
            lastTreeUri = "content://cifs/tree/a",
            nowEpochMs = 1000L,
        )
        val b = reg.upsertByRootKey(
            rootKey = "cifs|uuid-root",
            displayName = "Users/renato/Documents",
            classification = pcClass,
            lastTreeUri = "content://cifs/tree/b",
            nowEpochMs = 2000L,
            idGenerator = { "id-should-not-appear" },
        )
        assertEquals(a.id, b.id)
        assertEquals(1, reg.listProfiles().size)
        assertEquals("Users/renato/Documents", b.displayName)
        assertEquals("content://cifs/tree/b", b.lastTreeUri)
        assertEquals(2000L, b.updatedAtEpochMs)
        assertEquals(1000L, b.createdAtEpochMs)
    }

    @Test
    fun upsertWithoutNewUri_keepsPreviousLastTreeUri() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC", pcClass, nowEpochMs = 1L, idGenerator = { "x" })
        reg.bindConnectionToSlot(
            slotId = slot.id,
            rootKey = "k",
            displayName = "Pictures",
            classification = pcClass,
            lastTreeUri = "content://keep-me",
            nowEpochMs = 1L,
        )
        val b = reg.upsertByRootKey(
            rootKey = "k",
            displayName = "Pictures2",
            classification = pcClass,
            lastTreeUri = null,
            nowEpochMs = 2L,
        )
        assertEquals("content://keep-me", b.lastTreeUri)
    }

    @Test
    fun differentRootKeys_createDistinctProfiles() {
        val reg = DeviceRegistry()
        // T1: PC richiede slot L0; NAS può ancora crearsi da rootKey.
        val pcSlot = reg.createCensusSlot("PC", pcClass, nowEpochMs = 1L, idGenerator = { "pc" })
        val pc = reg.bindConnectionToSlot(
            slotId = pcSlot.id,
            rootKey = "auth|pc-root",
            displayName = "Pictures",
            classification = pcClass,
            nowEpochMs = 1L,
        )
        val nas = reg.upsertByRootKey(
            rootKey = "auth|nas-root",
            displayName = "MediaManager(sda1)",
            classification = nasClass,
            nowEpochMs = 2L,
            idGenerator = { "nas" },
        )
        assertNotEquals(pc.id, nas.id)
        assertEquals(2, reg.listProfiles().size)
        assertEquals(DeviceKind.PC_WINDOWS, reg.findByRootKey("auth|pc-root")!!.kind)
        assertEquals(DeviceKind.NAS, reg.findByRootKey("auth|nas-root")!!.kind)
    }

    @Test
    fun upsertUnknown_doesNotDemoteExistingPc() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot(
            "PC",
            DeviceClassification(DeviceKind.PC_WINDOWS, DeviceClassificationReason.CATALOG_SEAT_PC),
            nowEpochMs = 1L,
            idGenerator = { "pc" },
        )
        reg.bindConnectionToSlot(
            slotId = slot.id,
            rootKey = "same",
            displayName = "C:\\TEST",
            classification = DeviceClassification(
                DeviceKind.PC_WINDOWS,
                DeviceClassificationReason.CATALOG_SEAT_PC,
            ),
            lastTreeUri = "content://cifs/tree/a",
            nowEpochMs = 1L,
        )
        val after = reg.upsertByRootKey(
            rootKey = "same",
            displayName = "TEST",
            classification = DeviceClassification(
                DeviceKind.UNKNOWN,
                DeviceClassificationReason.UNKNOWN,
            ),
            lastTreeUri = "content://cifs/tree/b",
            nowEpochMs = 2L,
        )
        assertEquals(DeviceKind.PC_WINDOWS, after.kind)
        assertEquals(DeviceClassificationReason.CATALOG_SEAT_PC, after.classificationReason)
        assertEquals("content://cifs/tree/b", after.lastTreeUri)
    }

    @Test
    fun jsonRoundTrip_preservesReasonAndTreeUri() {
        val reg = DeviceRegistry()
        val slot = reg.createCensusSlot("PC", pcClass, nowEpochMs = 42L, idGenerator = { "x" })
        reg.bindConnectionToSlot(
            slotId = slot.id,
            rootKey = "k1",
            displayName = "Pictures",
            classification = pcClass,
            lastTreeUri = "content://cifs/tree/x",
            nowEpochMs = 42L,
        )
        val restored = DeviceRegistry.fromJson(reg.toJson())
        val p = restored.findByRootKey("k1")!!
        assertEquals(DeviceKind.PC_WINDOWS, p.kind)
        assertEquals(DeviceClassificationReason.WINDOWS_USER_FOLDER, p.classificationReason)
        assertEquals("content://cifs/tree/x", p.lastTreeUri)
        assertEquals(42L, p.createdAtEpochMs)
        assertTrue(restored.toJson().contains("WINDOWS_USER_FOLDER"))
    }
}
