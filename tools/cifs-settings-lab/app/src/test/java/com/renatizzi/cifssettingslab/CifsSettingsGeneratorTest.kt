package com.renatizzi.cifssettingslab

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CifsSettingsGeneratorTest {

    @Test
    fun buildSettings_roundTripDecrypt_outerLayer() {
        val input = CifsSettingsGenerator.Input(
            connectionName = "LabPC",
            host = "192.168.1.20",
            port = "445",
            user = "MINIPC\\MyMedia",
            password = "Secret1",
            folder = "MyMedia",
            connectionId = "11111111-1111-1111-1111-111111111111",
            modifiedDateMs = 1L,
        )
        val filePw = "mm-lab-test"
        val body = CifsSettingsGenerator.buildSettingsFileContent(input, filePw)
        val plain = CifsSettingsGenerator.decryptSettingsFileContent(body, filePw)
        val arr = JSONArray(plain)
        assertEquals(1, arr.length())
        val entity = arr.getJSONObject(0)
        assertEquals("LabPC", entity.getString("name"))
        assertEquals("JCIFS", entity.getString("type"))
        assertEquals("smb://192.168.1.20/MyMedia/", entity.getString("uri"))
        val inner = EncryptUtils.decrypt(entity.getString("data"), CifsSettingsGenerator.INNER_KEY, false)
        assertTrue(inner.contains("StorageConnection.Cifs"))
        assertTrue(inner.contains("192.168.1.20"))
        assertTrue(inner.contains("MINIPC\\\\MyMedia") || inner.contains("MINIPC\\MyMedia"))
    }

    @Test
    fun buildUri_nasFolder() {
        assertEquals(
            "smb://nas.local/photos/",
            CifsSettingsGenerator.buildUri("nas.local", "photos"),
        )
    }
}
