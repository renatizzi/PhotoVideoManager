package com.renatizzi.photovideomanager.application

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * T0 / Mini-LOCK G1 — accettazione T04c / T04d (logica guard + contratto wiring).
 */
class CatalogSeatSourceGuardTest {

    private val seat =
        "content://com.android.externalstorage.documents/tree/primary%3AMediaManager"
    private val seatAltEncoding =
        "content://com.android.externalstorage.documents/tree/primary:MediaManager"
    private val otherFolder =
        "content://com.android.externalstorage.documents/tree/primary%3APictures"

    @Test
    fun t04c_sameUri_isProtected() {
        assertTrue(CatalogSeatSourceGuard.isActiveSeatTree(seat, seat))
    }

    @Test
    fun t04c_sameTreeCanonical_isProtected() {
        assertTrue(CatalogSeatSourceGuard.isActiveSeatTree(seatAltEncoding, seat))
    }

    @Test
    fun t04c_blankSeat_notProtected() {
        assertFalse(CatalogSeatSourceGuard.isActiveSeatTree(seat, null))
        assertFalse(CatalogSeatSourceGuard.isActiveSeatTree(seat, "  "))
        assertFalse(CatalogSeatSourceGuard.isActiveSeatTree(seat, ""))
    }

    @Test
    fun t04d_differentTree_notProtected() {
        assertFalse(CatalogSeatSourceGuard.isActiveSeatTree(otherFolder, seat))
    }

    @Test
    fun t04d_blankLocator_notProtected() {
        assertFalse(CatalogSeatSourceGuard.isActiveSeatTree(null, seat))
        assertFalse(CatalogSeatSourceGuard.isActiveSeatTree("  ", seat))
    }

    @Test
    fun ml2b_seatProtectedException_hasNullMessage_forGenericUiFallback() {
        val error: Throwable = SeatProtectedSourceRemoval()
        assertNull(error.message)
        val uiMessage = error.message ?: "Impossibile rimuovere la sorgente"
        assertEquals("Impossibile rimuovere la sorgente", uiMessage)
        assertFalse(uiMessage.contains("MSG-", ignoreCase = true))
        assertFalse(uiMessage.contains("SeatProtected", ignoreCase = true))
        assertFalse(uiMessage.contains("G1", ignoreCase = true))
    }

    @Test
    fun callSites_useGenericFallbackOnNullMessage() {
        val census = File(
            "src/main/java/com/renatizzi/photovideomanager/ui/census/CensusViewModel.kt",
        ).readText()
        val archive = File(
            "src/main/java/com/renatizzi/photovideomanager/ui/config/ArchiveSourcesViewModel.kt",
        ).readText()
        assertTrue(
            census.contains(
                """message = error.message ?: "Impossibile rimuovere la sorgente"""",
            ),
        )
        assertTrue(
            archive.contains(
                """message = error.message ?: "Impossibile rimuovere la sorgente"""",
            ),
        )
    }

    @Test
    fun removeSource_guardRunsBeforeGrantRelease() {
        val src = File(
            "src/main/java/com/renatizzi/photovideomanager/application/SourceRegistry.kt",
        ).readText()
        val removeIdx = src.indexOf("suspend fun removeSource")
        assertTrue(removeIdx >= 0)
        val removeBody = src.substring(removeIdx)
        val guardIdx = removeBody.indexOf("CatalogSeatSourceGuard.isActiveSeatTree")
        val releaseIdx = removeBody.indexOf("releasePersistableUriPermission")
        val deleteIdx = removeBody.indexOf("deleteStorageLocation")
        assertTrue("guard assente in removeSource", guardIdx >= 0)
        assertTrue("release assente", releaseIdx >= 0)
        assertTrue("delete assente", deleteIdx >= 0)
        assertTrue("guard deve precedere release", guardIdx < releaseIdx)
        assertTrue("guard deve precedere delete", guardIdx < deleteIdx)
        assertTrue(removeBody.contains("SeatProtectedSourceRemoval"))
        // Non riusare matching etichette PC come guard.
        val guardWindow = removeBody.substring(0, releaseIdx)
        assertFalse(guardWindow.contains("matchesCatalogSeatTree("))
    }
}
