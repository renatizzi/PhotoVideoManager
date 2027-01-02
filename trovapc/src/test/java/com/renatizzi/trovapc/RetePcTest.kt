package com.renatizzi.trovapc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetePcTest {
    @Test
    fun accettaNomeEIndirizzo() {
        assertTrue(RetePc.manualeValido("PC-STUDIO"))
        assertTrue(RetePc.manualeValido("192.168.1.20"))
        assertFalse(RetePc.manualeValido(""))
        assertFalse(RetePc.manualeValido("127.0.0.1"))
        assertFalse(RetePc.manualeValido("169.254.1.1"))
        assertFalse(RetePc.manualeValido("nome pc"))
    }

    @Test
    fun elencaHostSenzaIlTelefono() {
        val host = RetePc.hostDaPrefisso("192.168.1.10", 24)
        assertEquals(253, host.size)
        assertFalse(host.contains("192.168.1.10"))
        assertTrue(host.contains("192.168.1.1"))
        assertTrue(host.contains("192.168.1.20"))
        assertFalse(host.contains("192.168.1.0"))
        assertFalse(host.contains("192.168.1.255"))
    }
}
