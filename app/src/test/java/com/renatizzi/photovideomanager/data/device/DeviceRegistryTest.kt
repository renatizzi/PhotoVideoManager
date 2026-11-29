package com.renatizzi.photovideomanager.data.device

import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceClassificationReason
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** LOCK F1 #2: registry passivo + dedup rootKey. */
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
        val a = reg.upsertByRootKey(
            rootKey = "cifs|uuid-root",
            displayName = "Pictures",
            classification = pcClass,
            nowEpochMs = 1000L,
            idGenerator = { "id-1" },
        )
        val b = reg.upsertByRootKey(
            rootKey = "cifs|uuid-root",
            displayName = "Users/renato/Documents",
            classification = pcClass,
            nowEpochMs = 2000L,
            idGenerator = { "id-should-not-appear" },
        )
        assertEquals(a.id, b.id)
        assertEquals(1, reg.listProfiles().size)
        assertEquals("Users/renato/Documents", b.displayName)
        assertEquals(2000L, b.updatedAtEpochMs)
        assertEquals(1000L, b.createdAtEpochMs)
    }

    @Test
    fun differentRootKeys_createDistinctProfiles() {
        val reg = DeviceRegistry()
        val pc = reg.upsertByRootKey("auth|pc-root", "Pictures", pcClass, 1L) { "pc" }
        val nas = reg.upsertByRootKey("auth|nas-root", "MediaManager(sda1)", nasClass, 2L) { "nas" }
        assertNotEquals(pc.id, nas.id)
        assertEquals(2, reg.listProfiles().size)
        assertEquals(DeviceKind.PC_WINDOWS, reg.findByRootKey("auth|pc-root")!!.kind)
        assertEquals(DeviceKind.NAS, reg.findByRootKey("auth|nas-root")!!.kind)
    }

    @Test
    fun jsonRoundTrip_preservesReason() {
        val reg = DeviceRegistry()
        reg.upsertByRootKey("k1", "Pictures", pcClass, 42L) { "x" }
        val restored = DeviceRegistry.fromJson(reg.toJson())
        val p = restored.findByRootKey("k1")!!
        assertEquals(DeviceKind.PC_WINDOWS, p.kind)
        assertEquals(DeviceClassificationReason.WINDOWS_USER_FOLDER, p.classificationReason)
        assertEquals(42L, p.createdAtEpochMs)
        assertTrue(restored.toJson().contains("WINDOWS_USER_FOLDER"))
    }
}
