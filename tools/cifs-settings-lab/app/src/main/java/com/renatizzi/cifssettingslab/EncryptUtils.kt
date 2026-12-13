package com.renatizzi.cifssettingslab

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Mirror of wa2c CIFS Documents Provider EncryptUtils (Ver.2.4.0).
 * Keep behaviour identical: AES/CBC/PKCS5, IV=0, pad key with '0'.
 */
object EncryptUtils {
    private const val ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/CBC/PKCS5PADDING"
    private val spec = IvParameterSpec(ByteArray(16))

    fun encrypt(originalString: String, secretKey: String, is256: Boolean = false): String {
        val passwordLength = if (is256) 32 else 16
        val secretKeyBytes = secretKey.padEnd(passwordLength, '0').toByteArray()
        val secretKeySpec = SecretKeySpec(secretKeyBytes, ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, spec)
        val encryptBytes = cipher.doFinal(originalString.toByteArray())
        return String(Base64.encode(encryptBytes, Base64.DEFAULT))
    }

    fun decrypt(encryptBytesBase64String: String, secretKey: String, is256: Boolean = false): String {
        val encryptBytes = Base64.decode(encryptBytesBase64String, Base64.DEFAULT)
        val passwordLength = if (is256) 32 else 16
        val secretKeyBytes = secretKey.padEnd(passwordLength, '0').toByteArray()
        val secretKeySpec = SecretKeySpec(secretKeyBytes, ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, spec)
        return String(cipher.doFinal(encryptBytes))
    }
}
