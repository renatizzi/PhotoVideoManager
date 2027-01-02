package com.renatizzi.photovideomanager.domain.setup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupCasoACopyTest {
    @Test
    fun approvedLiterals_matchInventory() {
        assertEquals("Setup prima acquisizione", SetupCasoACopy.A_TITLE)
        assertEquals("Sede: Questo dispositivo", SetupCasoACopy.B_TITLE)
        assertEquals("Aggiungi Fonti di acquisizione", SetupCasoACopy.C_TITLE)
        assertEquals("Riepilogo", SetupCasoACopy.D_TITLE)
        assertEquals("Conferma annullamento?", SetupCasoACopy.D_CANCEL_TITLE)
        assertEquals(
            "Se confermi, la configurazione sarà annullata e ripartirai dal primo Acquisisci.",
            SetupCasoACopy.D_CANCEL_BODY,
        )
        assertEquals("SÌ", SetupCasoACopy.D_YES)
        assertEquals("NO", SetupCasoACopy.D_NO)
        assertEquals("Acquisisci", SetupCasoACopy.E_TITLE)
        assertEquals("Catalogo personale", SetupCasoACopy.F_TITLE)
        assertEquals("L'intera guida può essere stampata qui", SetupCasoACopy.PRINT_TEXT)
        assertEquals("[stampa]", SetupCasoACopy.PRINT_ACTION)
    }

    @Test
    fun catalogName_rules() {
        assertTrue(SetupCasoACopy.catalogNameValid("MyMedia"))
        assertFalse(SetupCasoACopy.catalogNameValid("My Media"))
        assertFalse(SetupCasoACopy.catalogNameValid("1Media"))
        assertFalse(SetupCasoACopy.catalogNameValid("ab"))
    }

    @Test
    fun summaryRows_includeDeviceName() {
        assertEquals(
            "Sede: Questo dispositivo · S25 Ultra di RENATO — Online",
            SetupCasoACopy.seatRow("S25 Ultra di RENATO", true),
        )
        assertEquals(
            "Catalogo: MyMedia · S25 Ultra di RENATO",
            SetupCasoACopy.catalogRowWithDevice("MyMedia", "S25 Ultra di RENATO"),
        )
        assertEquals(
            "Questo dispositivo · S25 Ultra di RENATO · \\DCIM",
            SetupCasoACopy.homeDevicePath("S25 Ultra di RENATO", "\\DCIM"),
        )
    }
}
