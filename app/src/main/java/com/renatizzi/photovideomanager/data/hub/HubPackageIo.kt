package com.renatizzi.photovideomanager.data.hub

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.renatizzi.photovideomanager.domain.hub.CatalogSeat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import com.renatizzi.photovideomanager.domain.hub.HubCard
import com.renatizzi.photovideomanager.domain.hub.HubPackage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.charset.Charset

class HubPackageIo(
    private val context: Context,
    private val localHubRoot: File,
) {
    fun read(seat: CatalogSeat): HubPackage? {
        val text = readRaw(seat) ?: return null
        return parse(text)
    }

    fun write(seat: CatalogSeat, pkg: HubPackage): Result<Unit> = runCatching {
        val json = toJson(pkg).toString(2)
        writeRaw(seat, json)
    }

    fun probeWritable(seat: CatalogSeat): Result<Unit> = runCatching {
        assertPcTreeNotShareEnumeration(seat)
        val probe = HubPackage(
            seatId = seat.treeUri ?: "local",
            updatedAtEpochMs = System.currentTimeMillis(),
            updatedByDeviceId = "probe",
            cards = emptyList(),
        )
        val existing = read(seat)
        write(seat, existing ?: probe).getOrThrow()
        if (existing == null && seat.kind == CatalogSeatKind.LOCAL_DEVICE) {
            // ok — created empty hub
        }
    }

    /**
     * Se la tree è ancora l’elenco share CIFS (Folder vuoto), la share Catalogo
     * compare come figlio → fallisci prima di tentare createDirectory sul host.
     */
    private fun assertPcTreeNotShareEnumeration(seat: CatalogSeat) {
        if (seat.kind != CatalogSeatKind.PC_NOTEBOOK) return
        val uri = seat.treeUri?.let(Uri::parse) ?: return
        val root = DocumentFile.fromTreeUri(context, uri) ?: return
        val names = root.listFiles().mapNotNull { it.name }
        val assessment = PcCatalogSeatGate.assessChildNames(
            childNames = names,
            expectedShare = seat.effectiveCatalogName,
        )
        if (!assessment.ok) {
            error(assessment.reason ?: PcCatalogSeatGate.writableProbeFailureHint(seat.effectiveCatalogName))
        }
    }

    private fun readRaw(seat: CatalogSeat): String? = when (seat.kind) {
        CatalogSeatKind.NONE -> null
        CatalogSeatKind.LOCAL_DEVICE -> {
            val file = localFile()
            if (!file.isFile) null else file.readText(Charsets.UTF_8)
        }
        CatalogSeatKind.PC_NOTEBOOK,
        CatalogSeatKind.CLOUD_DRIVE,
        CatalogSeatKind.NETWORK_NAS,
        -> {
            val doc = hubDocument(seat, createIfMissing = false) ?: return null
            context.contentResolver.openInputStream(doc.uri)?.use {
                it.readBytes().toString(Charset.forName("UTF-8"))
            }
        }
    }

    private fun writeRaw(seat: CatalogSeat, json: String) {
        when (seat.kind) {
            CatalogSeatKind.NONE -> error("Sede non configurata")
            CatalogSeatKind.LOCAL_DEVICE -> {
                val file = localFile()
                file.parentFile?.mkdirs()
                file.writeText(json, Charsets.UTF_8)
            }
            CatalogSeatKind.PC_NOTEBOOK,
            CatalogSeatKind.CLOUD_DRIVE,
            CatalogSeatKind.NETWORK_NAS,
            -> {
                val doc = hubDocument(seat, createIfMissing = true)
                    ?: error(
                        if (seat.kind == CatalogSeatKind.PC_NOTEBOOK) {
                            PcCatalogSeatGate.writableProbeFailureHint(seat.effectiveCatalogName)
                        } else {
                            "Impossibile creare il fascicolo nella sede"
                        },
                    )
                context.contentResolver.openOutputStream(doc.uri, "wt")?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: error(
                    if (seat.kind == CatalogSeatKind.PC_NOTEBOOK) {
                        PcCatalogSeatGate.writableProbeFailureHint(seat.effectiveCatalogName)
                    } else {
                        "Scrittura sede non disponibile"
                    },
                )
            }
        }
    }

    private fun localFile(): File {
        val rootFile = File(localHubRoot, HubPackage.FILE_NAME)
        if (rootFile.isFile) return rootFile
        val legacy = File(File(localHubRoot, HubPackage.LEGACY_RELATIVE_DIR), HubPackage.FILE_NAME)
        return if (legacy.isFile) legacy else rootFile
    }

    /**
     * Fascicolo in radice sede (LOCK senza MediaManager).
     * Lettura: radice, poi legacy `MediaManager/catalog_hub.json`.
     * Scrittura nuova: sempre in radice.
     */
    private fun hubDocument(seat: CatalogSeat, createIfMissing: Boolean): DocumentFile? {
        val uri = seat.treeUri?.let(Uri::parse) ?: return null
        val root = DocumentFile.fromTreeUri(context, uri) ?: return null
        val atRoot = root.findFile(HubPackage.FILE_NAME)
        if (atRoot != null && atRoot.isFile) return atRoot
        val legacyDir = root.findFile(HubPackage.LEGACY_RELATIVE_DIR)
        if (legacyDir != null && legacyDir.isDirectory) {
            val legacyFile = legacyDir.findFile(HubPackage.FILE_NAME)
            if (legacyFile != null && legacyFile.isFile) {
                // Migrazione leggera in lettura: se dobbiamo scrivere, preferisci radice.
                if (!createIfMissing) return legacyFile
            }
        }
        if (!createIfMissing) return null
        return root.createFile("application/json", HubPackage.FILE_NAME)
    }

    private fun parse(text: String): HubPackage {
        val obj = JSONObject(text)
        val cardsJson = obj.optJSONArray("cards") ?: JSONArray()
        val cards = buildList {
            for (i in 0 until cardsJson.length()) {
                val c = cardsJson.getJSONObject(i)
                add(
                    HubCard(
                        id = c.getString("id"),
                        kind = c.getString("kind"),
                        displayTitle = if (c.isNull("displayTitle")) {
                            null
                        } else {
                            c.optString("displayTitle").takeIf { it.isNotEmpty() }
                        },
                        updatedAtEpochMs = c.getLong("updatedAtEpochMs"),
                        updatedByDeviceId = c.getString("updatedByDeviceId"),
                        trashed = c.optBoolean("trashed", false),
                        sha256 = if (c.isNull("sha256")) {
                            null
                        } else {
                            c.optString("sha256").takeIf { it.isNotEmpty() }
                        },
                    ),
                )
            }
        }
        return HubPackage(
            formatVersion = obj.optInt("formatVersion", HubPackage.FORMAT_VERSION),
            seatId = obj.optString("seatId", ""),
            updatedAtEpochMs = obj.optLong("updatedAtEpochMs", 0L),
            updatedByDeviceId = obj.optString("updatedByDeviceId", ""),
            cards = cards,
        )
    }

    private fun toJson(pkg: HubPackage): JSONObject {
        val cards = JSONArray()
        pkg.cards.forEach { c ->
            cards.put(
                JSONObject()
                    .put("id", c.id)
                    .put("kind", c.kind)
                    .put("displayTitle", c.displayTitle)
                    .put("updatedAtEpochMs", c.updatedAtEpochMs)
                    .put("updatedByDeviceId", c.updatedByDeviceId)
                    .put("trashed", c.trashed)
                    .put("sha256", c.sha256),
            )
        }
        return JSONObject()
            .put("formatVersion", pkg.formatVersion)
            .put("seatId", pkg.seatId)
            .put("updatedAtEpochMs", pkg.updatedAtEpochMs)
            .put("updatedByDeviceId", pkg.updatedByDeviceId)
            .put("cards", cards)
    }
}
