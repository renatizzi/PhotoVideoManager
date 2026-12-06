package com.renatizzi.photovideomanager.domain.device

import com.renatizzi.photovideomanager.domain.hub.CatalogSeat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** LOCK F2/F3: selezione profilo censito per Acquisisci + / Setup. */
class AcquisisciKnownDevicesTest {

    private fun profile(
        id: String,
        kind: DeviceKind,
        rootKey: String?,
        updated: Long,
        name: String = id,
    ) = DeviceProfile(
        id = id,
        displayName = name,
        kind = kind,
        classificationReason = DeviceClassificationReason.UNKNOWN,
        rootKey = rootKey,
        lastTreeUri = "content://t/$id",
        createdAtEpochMs = updated,
        updatedAtEpochMs = updated,
    )

    @Test
    fun primary_prefersMostRecentlyUpdatedPc() {
        val profiles = listOf(
            profile("old", DeviceKind.PC_WINDOWS, "r1", 10L, "PC-old"),
            profile("new", DeviceKind.PC_WINDOWS, "r2", 99L, "PC-new"),
            profile("nas", DeviceKind.NAS, "n1", 200L, "NAS"),
        )
        val primary = AcquisisciKnownDevices.primary(profiles, DeviceKind.PC_WINDOWS)!!
        assertEquals("new", primary.id)
        assertEquals("PC-new", primary.displayName)
    }

    @Test
    fun primary_ignoresBlankRootKey() {
        val profiles = listOf(
            profile("bad", DeviceKind.PC_WINDOWS, null, 50L),
            profile("ok", DeviceKind.PC_WINDOWS, "root", 40L),
        )
        assertEquals("ok", AcquisisciKnownDevices.primary(profiles, DeviceKind.PC_WINDOWS)!!.id)
    }

    @Test
    fun hasKnown_falseWhenEmpty() {
        assertFalse(AcquisisciKnownDevices.hasKnown(emptyList(), DeviceKind.NAS))
        assertNull(AcquisisciKnownDevices.primary(emptyList(), DeviceKind.NAS))
        assertTrue(
            AcquisisciKnownDevices.hasKnown(
                listOf(profile("n", DeviceKind.NAS, "k", 1L)),
                DeviceKind.NAS,
            ),
        )
    }

    @Test
    fun lock107_hasReusableCifs_fromSeatOrProfile() {
        assertFalse(
            AcquisisciKnownDevices.hasReusableCifsConnection(
                profiles = emptyList(),
                seatTreeUri = null,
            ),
        )
        assertTrue(
            AcquisisciKnownDevices.hasReusableCifsConnection(
                profiles = emptyList(),
                seatTreeUri = "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/x",
            ),
        )
        assertTrue(
            AcquisisciKnownDevices.hasReusableCifsConnection(
                profiles = listOf(profile("pc", DeviceKind.PC_WINDOWS, "r", 1L)),
                seatTreeUri = null,
            ),
        )
    }

    @Test
    fun lockF3_knownForSetup_fallsBackToConfiguredPcSeat() {
        val seat = CatalogSeat(
            kind = CatalogSeatKind.PC_NOTEBOOK,
            treeUri = "content://cifs/tree/TEST",
            catalogName = "TEST",
            windowsFolderPath = "C:\\TEST",
            deviceProfileId = "",
        )
        val known = AcquisisciKnownDevices.knownForSetup(
            profiles = emptyList(),
            kind = DeviceKind.PC_WINDOWS,
            seat = seat,
        )!!
        assertEquals(DeviceKind.PC_WINDOWS, known.kind)
        assertEquals("content://cifs/tree/TEST", known.lastTreeUri)
        assertEquals("C:\\TEST", known.displayName)
        assertTrue(known.rootKey!!.isNotBlank())
    }

    @Test
    fun lockF3_knownForSetup_prefersRegistryOverSeat() {
        val seat = CatalogSeat(
            kind = CatalogSeatKind.PC_NOTEBOOK,
            treeUri = "content://cifs/tree/seat",
            catalogName = "TEST",
            windowsFolderPath = "C:\\TEST",
        )
        val known = AcquisisciKnownDevices.knownForSetup(
            profiles = listOf(profile("reg", DeviceKind.PC_WINDOWS, "root", 9L, "PC-reg")),
            kind = DeviceKind.PC_WINDOWS,
            seat = seat,
        )!!
        assertEquals("reg", known.id)
        assertEquals("PC-reg", known.displayName)
    }

    @Test
    fun knownForAcquire_listsAllPcDisks() {
        val profiles = listOf(
            profile("c", DeviceKind.PC_WINDOWS, "r-c", 10L, "C"),
            profile("d", DeviceKind.PC_WINDOWS, "r-d", 20L, "D"),
        )
        val known = AcquisisciKnownDevices.knownForAcquire(profiles, DeviceKind.PC_WINDOWS)
        assertEquals(2, known.size)
        assertEquals("d", known.first().id)
    }

    @Test
    fun diskLabel_includesLetter() {
        val p = DeviceProfile(
            id = "1",
            displayName = "MyMedia",
            kind = DeviceKind.PC_WINDOWS,
            classificationReason = DeviceClassificationReason.UNKNOWN,
            rootKey = "r",
            logicalKey = "pc:mymedia:c",
            diskLetter = "C",
            createdAtEpochMs = 1L,
            updatedAtEpochMs = 1L,
        )
        assertEquals("MyMedia · C:", AcquisisciKnownDevices.diskLabel(p))
    }
}
