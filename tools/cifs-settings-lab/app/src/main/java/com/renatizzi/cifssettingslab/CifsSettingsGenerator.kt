package com.renatizzi.cifssettingslab

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Builds a CIFS Documents Provider `.settings` file payload (Ver.2.4.0 model).
 *
 * Inner JSON mirrors kotlinx.serialization default for sealed StorageConnection.Cifs
 * (discriminator field "type" = FQCN of the subclass).
 * If import fails on device, Phase A (export from CIFS) must refine the discriminator.
 */
object CifsSettingsGenerator {

    /** Same as CIFS domain BuildConfig.K (open source). */
    const val INNER_KEY = "com.wa2c.android"

    private const val CIFS_TYPE_DISCRIMINATOR =
        "com.wa2c.android.cifsdocumentsprovider.data.storage.interfaces.StorageConnection.Cifs"

    data class Input(
        val connectionName: String,
        val host: String,
        val port: String = "445",
        val domain: String? = null,
        val user: String?,
        val password: String?,
        val folder: String?,
        val storageType: String = "JCIFS",
        val enableDfs: Boolean = false,
        val enableEncryption: Boolean = false,
        val anonymous: Boolean = false,
        val connectionId: String = UUID.randomUUID().toString(),
        val sortOrder: Int = 1,
        val modifiedDateMs: Long = System.currentTimeMillis(),
    )

    fun buildUri(host: String, folder: String?): String {
        val f = folder?.trim()?.trim('/')
        return if (f.isNullOrEmpty()) {
            "smb://$host/"
        } else {
            "smb://$host/$f/"
        }
    }

    fun buildInnerConnectionJson(input: Input): String {
        val obj = JSONObject()
        obj.put("type", CIFS_TYPE_DISCRIMINATOR)
        obj.put("id", input.connectionId)
        obj.put("name", input.connectionName)
        obj.put("storage", input.storageType)
        obj.put("host", input.host)
        if (input.port.isNotBlank()) obj.put("port", input.port) else obj.put("port", JSONObject.NULL)
        if (input.folder.isNullOrBlank()) obj.put("folder", JSONObject.NULL) else obj.put("folder", input.folder)
        if (input.user.isNullOrBlank()) obj.put("user", JSONObject.NULL) else obj.put("user", input.user)
        if (input.password.isNullOrBlank()) {
            obj.put("password", JSONObject.NULL)
        } else {
            obj.put("password", input.password)
        }
        obj.put("anonymous", input.anonymous)
        obj.put("safeTransfer", false)
        obj.put("readOnly", false)
        obj.put("extension", false)
        obj.put("thumbnailTypes", JSONArray())
        if (input.domain.isNullOrBlank()) obj.put("domain", JSONObject.NULL) else obj.put("domain", input.domain)
        obj.put("enableDfs", input.enableDfs)
        obj.put("enableEncryption", input.enableEncryption)
        return obj.toString()
    }

    fun buildEntityJson(input: Input): JSONObject {
        val inner = buildInnerConnectionJson(input)
        val dataEnc = EncryptUtils.encrypt(inner, INNER_KEY, is256 = false)
        return JSONObject()
            .put("id", input.connectionId)
            .put("name", input.connectionName)
            .put("type", input.storageType)
            .put("uri", buildUri(input.host, input.folder))
            .put("data", dataEnc)
            .put("sortOrder", input.sortOrder)
            .put("modifiedDate", input.modifiedDateMs)
    }

    fun buildSettingsFileContent(input: Input, filePassword: String): String {
        require(filePassword.isNotEmpty()) { "filePassword required" }
        require(filePassword.length <= 32) { "filePassword max 32 chars (CIFS UI limit)" }
        require(input.host.isNotBlank()) { "host required" }
        require(input.connectionName.isNotBlank()) { "connectionName required" }
        val array = JSONArray().put(buildEntityJson(input))
        return EncryptUtils.encrypt(array.toString(), filePassword, is256 = true)
    }

    fun decryptSettingsFileContent(fileBody: String, filePassword: String): String =
        EncryptUtils.decrypt(fileBody, filePassword, is256 = true)
}
