package com.renatizzi.cifssettingslab

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.renatizzi.cifssettingslab.databinding.ActivityMainBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lab-only UI: generate a CIFS `.settings` file into Download.
 * Does not talk SMB and does not open CIFS Documents Provider APIs.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var lastFilePassword: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.filePassword.setText("mm-lab-test")
        binding.port.setText("445")
        binding.storageHint.text =
            "Lab 0.1.0 — genera .settings per import manuale in CIFS (Ignore/Append). " +
                "Non modifica MediaManager."

        binding.btnGenerate.setOnClickListener { generate() }
    }

    private fun generate() {
        val filePassword = binding.filePassword.text?.toString().orEmpty().trim()
        if (filePassword.isEmpty() || filePassword.length > 32) {
            toast("Password file: 1–32 caratteri")
            return
        }
        val host = binding.host.text?.toString().orEmpty().trim()
        val name = binding.connName.text?.toString().orEmpty().trim()
            .ifBlank { "MediaManagerLab" }
        if (host.isBlank()) {
            toast("Host obbligatorio")
            return
        }
        val input = CifsSettingsGenerator.Input(
            connectionName = name,
            host = host,
            port = binding.port.text?.toString().orEmpty().trim().ifBlank { "445" },
            domain = binding.domain.text?.toString()?.trim()?.ifBlank { null },
            user = binding.user.text?.toString()?.trim()?.ifBlank { null },
            password = binding.smbPassword.text?.toString()?.ifBlank { null },
            folder = binding.folder.text?.toString()?.trim()?.ifBlank { null },
        )
        val body = runCatching {
            CifsSettingsGenerator.buildSettingsFileContent(input, filePassword)
        }.getOrElse {
            toast("Errore: ${it.message}")
            return
        }
        lastFilePassword = filePassword
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "MediaManagerLab_${stamp}.settings"
        val ok = writeToDownload(fileName, body)
        if (ok) {
            binding.result.text =
                "Creato: Download/$fileName\n" +
                    "Password import CIFS: $filePassword\n" +
                    "In CIFS: Impostazioni → Import → scegli Ignore o Append (mai Replace).\n" +
                    "id=${input.connectionId}"
            toast("File creato in Download")
        } else {
            toast("Scrittura Download fallita — concedi permessi e riprova")
            requestLegacyWriteIfNeeded()
        }
    }

    private fun writeToDownload(fileName: String, body: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                    ?: return false
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                if (!hasLegacyWrite()) return false
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                File(dir, fileName).writeText(body, Charsets.UTF_8)
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun hasLegacyWrite(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
            PackageManager.PERMISSION_GRANTED

    private fun requestLegacyWriteIfNeeded() {
        if (Build.VERSION.SDK_INT < 29 && !hasLegacyWrite()) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                100,
            )
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
