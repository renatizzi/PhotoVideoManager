package com.renatizzi.photovideomanager.domain.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceLogicalKeysTest {

    @Test
    fun pcDisk_normalizesShareAndLetter() {
        assertEquals("pc:mymedia:C", DeviceLogicalKeys.pcDisk("MyMedia", "c"))
        assertEquals("pc:pc:D", DeviceLogicalKeys.pcDisk("  ", "D:"))
    }

    @Test
    fun nas_and_tablet_keys() {
        assertEquals("nas:media", DeviceLogicalKeys.nas("Media"))
        assertEquals("tablet:pad", DeviceLogicalKeys.tablet("Pad"))
    }

    @Test
    fun diskLetterFromWindowsPath() {
        assertEquals("C", DeviceLogicalKeys.diskLetterFromWindowsPath("C:\\TEST"))
        assertEquals("D", DeviceLogicalKeys.diskLetterFromWindowsPath("d:/foto"))
        assertNull(DeviceLogicalKeys.diskLetterFromWindowsPath("Users\\renato"))
    }
}
