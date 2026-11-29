package com.renatizzi.photovideomanager.application

import com.renatizzi.photovideomanager.data.storage.SafPathLabels
import com.renatizzi.photovideomanager.domain.hub.CatalogListRowFormat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatRowFormatter
import com.renatizzi.photovideomanager.domain.model.Availability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * LOCK 103 crash investigation: helpers used on Acquisisci open must not throw
 * on adversarial path/URI samples; one failing row must not abort the whole list.
 */
class AcquisisciOpenCrashHardeningTest {

    @Test
    fun looksLikeWindowsUserProfilePath_neverThrows_onAdversarial() {
        val samples = listOf(
            "",
            "\\",
            "Users",
            "Users\\",
            "Users\\\\",
            "Users\\Dell XPS 15 7590\\Pictures",
            "users/dell/pictures",
            "MediaManager(sda1)",
            "C:\\Users\\x\\Pictures",
            "\u0000Users\\x",
            "Users\u0000\\x",
            "a".repeat(10_000),
        )
        for (s in samples) {
            SafPathLabels.looksLikeWindowsUserProfilePath(s)
        }
        assertTrue(SafPathLabels.looksLikeWindowsUserProfilePath("C:\\Users\\Dell\\Pictures"))
        assertTrue(SafPathLabels.looksLikeWindowsUserProfilePath("Users\\Dell\\Pictures"))
        assertFalse(SafPathLabels.looksLikeWindowsUserProfilePath("MediaManager(sda1)"))
    }

    @Test
    fun pathUnderName_keepsWindowsDriveLetterPaths() {
        assertEquals(
            "C:\\Users\\Dell XPS 15 7590\\Pictures",
            SafPathLabels.pathUnderName(
                path = "C:\\Users\\Dell XPS 15 7590\\Pictures",
                displayName = "Pictures",
                deviceLabel = "PC Windows",
            ),
        )
    }

    @Test
    fun displayPath_and_metaLine_neverThrow_onDriveLetterPaths() {
        val samples = listOf(
            "C:\\Users\\Dell XPS 15 7590\\Pictures",
            "C:",
            "C:\\",
            "c:/Users/x",
            "\\\\192.168.1.20\\share",
            "\\Users\\x",
            "Users\\Dell",
            "C:Users",
            "",
            "—",
            "%2fUsers%2fx",
        )
        for (s in samples) {
            val shown = CatalogSeatRowFormatter.displayPath(s)
            CatalogListRowFormat.metaLine(
                deviceLabel = "PC Windows",
                pathLabel = s,
                statusLabel = CatalogListRowFormat.availabilityLabel(Availability.AVAILABLE),
            )
            assertTrue(shown.isNotBlank())
        }
        assertEquals(
            "C:\\Users\\Dell XPS 15 7590\\Pictures",
            CatalogSeatRowFormatter.displayPath("C:\\Users\\Dell XPS 15 7590\\Pictures"),
        )
        assertFalse(
            CatalogSeatRowFormatter.displayPath("C:\\Users\\x").startsWith("\\C:"),
        )
    }

    @Test
    fun windowsPathForPcCifsFolder_and_rememberBinding_surviveEdgeCases() {
        SafPathLabels.clearPcDiskConnectionsForTests()
        val uri =
            "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/" +
                "deadbeef-0000-0000-0000-000000000001%3AUsers%2FBad%2FPictures"
        SafPathLabels.rememberPcDiskConnection(uri, "")
        SafPathLabels.rememberPcDiskConnection(uri, "C:\\MyMedia")
        SafPathLabels.rememberPcDiskConnection("not-a-uri", "C:\\")
        SafPathLabels.rememberPcDiskConnection(null, "C:\\")
        assertEquals(
            "C:\\Users\\Bad\\Pictures",
            SafPathLabels.windowsPathForPcCifsFolder("Users\\Bad\\Pictures", "C:\\MyMedia"),
        )
        assertEquals(
            "D:\\rel",
            SafPathLabels.windowsPathForPcCifsFolder("rel", "D:"),
        )
        SafPathLabels.clearPcDiskConnectionsForTests()
    }

    @Test
    fun listSourcesStyleMap_skipsThrowingRow_keepsOthers() {
        // Mirrors SourceRegistry.listSources per-item runCatching + mapNotNull.
        val rows = listOf("ok-a", "boom", "ok-b")
        val out = rows.mapNotNull { id ->
            runCatching {
                if (id == "boom") error("simulated bad SAF location")
                id.uppercase()
            }.getOrNull()
        }
        assertEquals(listOf("OK-A", "OK-B"), out)
    }
}
