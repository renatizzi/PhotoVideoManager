package com.renatizzi.photovideomanager.data.hub

import android.content.Context
import com.renatizzi.photovideomanager.data.device.DeviceRegistryStore
import com.renatizzi.photovideomanager.data.storage.SafPathLabels
import com.renatizzi.photovideomanager.domain.hub.CatalogSeat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import com.renatizzi.photovideomanager.domain.hub.HubDiffEngine
import org.json.JSONObject
import java.util.UUID

class CatalogSeatStore(
    context: Context,
    private val deviceRegistryStore: DeviceRegistryStore? = null,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun deviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_ID, id).apply()
        return id
    }

    fun seat(): CatalogSeat {
        val kind = runCatching {
            CatalogSeatKind.valueOf(prefs.getString(KEY_KIND, CatalogSeatKind.NONE.name)!!)
        }.getOrDefault(CatalogSeatKind.NONE)
        val label = prefs.getString(KEY_LABEL, "").orEmpty()
        // Migrazione: se manca catalogName, riusa displayLabel se sembra un nome corto, altrimenti default.
        val storedName = prefs.getString(KEY_CATALOG_NAME, null)
        val catalogName = when {
            !storedName.isNullOrBlank() -> storedName
            label.isNotBlank() && !label.contains('\\') && !label.contains('/') && label.length <= 48 -> label
            else -> CatalogSeat.DEFAULT_CATALOG_NAME
        }
        return CatalogSeat(
            kind = kind,
            treeUri = prefs.getString(KEY_URI, null),
            displayLabel = label,
            catalogName = catalogName,
            deviceModel = prefs.getString(KEY_DEVICE_MODEL, "").orEmpty(),
            memoryLabel = prefs.getString(KEY_MEMORY, "").orEmpty(),
            windowsFolderPath = prefs.getString(KEY_WINDOWS_FOLDER, "").orEmpty(),
            deviceProfileId = prefs.getString(KEY_DEVICE_PROFILE_ID, "").orEmpty(),
            configuredAtEpochMs = prefs.getLong(KEY_CONFIGURED_AT, 0L),
        )
    }

    fun saveSeat(seat: CatalogSeat) {
        val previous = seat()
        // LOCK 102 #3: prima di sovrascrivere con sede locale/cloud, ricorda tree/path PC.
        if (previous.kind == CatalogSeatKind.PC_NOTEBOOK &&
            seat.kind != CatalogSeatKind.PC_NOTEBOOK
        ) {
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcSeatConnection(previous.treeUri, previous.windowsFolderPath)
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcCatalogShare(previous.effectiveCatalogName)
        }
        // LOCK F1 #2b + F3 #3: dual-write Device Registry e collega deviceProfileId.
        var profileId = seat.deviceProfileId
        if (seat.kind == CatalogSeatKind.PC_NOTEBOOK || seat.kind == CatalogSeatKind.NETWORK_NAS) {
            val rootHint = SafPathLabels.cifsConnectionRootKey(seat.treeUri)
                ?: seat.treeUri?.takeIf { it.isNotBlank() }?.let { "catalogSeatUri:${it.hashCode()}" }
            val linked = runCatching {
                deviceRegistryStore?.registerFromCatalogSeat(
                    seatId = deviceId(),
                    label = seat.displayLabel.ifBlank { seat.effectiveCatalogName },
                    isPcSeat = seat.kind == CatalogSeatKind.PC_NOTEBOOK,
                    treeUriString = seat.treeUri,
                    rootKeyHint = rootHint,
                    windowsFolderPath = seat.windowsFolderPath,
                    catalogShareName = seat.effectiveCatalogName,
                )
            }.getOrNull()
            if (linked != null) {
                profileId = linked.id
            }
        } else if (seat.kind == CatalogSeatKind.LOCAL_DEVICE || seat.kind == CatalogSeatKind.CLOUD_DRIVE) {
            profileId = ""
        }
        prefs.edit()
            .putString(KEY_KIND, seat.kind.name)
            .putString(KEY_URI, seat.treeUri)
            .putString(KEY_LABEL, seat.displayLabel)
            .putString(KEY_CATALOG_NAME, seat.catalogName)
            .putString(KEY_DEVICE_MODEL, seat.deviceModel)
            .putString(KEY_MEMORY, seat.memoryLabel)
            .putString(KEY_WINDOWS_FOLDER, seat.windowsFolderPath)
            .putString(KEY_DEVICE_PROFILE_ID, profileId)
            .putLong(KEY_CONFIGURED_AT, seat.configuredAtEpochMs)
            .apply()
        // LOCK #6/#8 + LOCK 102 #3: subito dopo Attiva, Acquisisci etichetta «PC Windows»
        // e memorizza tree/path anche se poi la sede diventa locale.
        if (seat.kind == CatalogSeatKind.PC_NOTEBOOK) {
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcCatalogShare(seat.effectiveCatalogName)
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcCatalogShareFromTreeUri(seat.treeUri)
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcSeatConnection(seat.treeUri, seat.windowsFolderPath)
        }
    }

    fun clearSeat() {
        saveSeat(CatalogSeat(kind = CatalogSeatKind.NONE))
    }

    fun lastSynced(): Map<String, HubDiffEngine.SyncStamp> {
        val raw = prefs.getString(KEY_SYNC, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    val entry = obj.getJSONObject(id)
                    put(
                        id,
                        HubDiffEngine.SyncStamp(
                            updatedAtEpochMs = entry.getLong("at"),
                            updatedByDeviceId = entry.getString("by"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun putLastSynced(stamps: Map<String, HubDiffEngine.SyncStamp>) {
        val obj = JSONObject()
        stamps.forEach { (id, stamp) ->
            obj.put(
                id,
                JSONObject()
                    .put("at", stamp.updatedAtEpochMs)
                    .put("by", stamp.updatedByDeviceId),
            )
        }
        prefs.edit().putString(KEY_SYNC, obj.toString()).apply()
    }

    companion object {
        const val PREFS = "pvm_catalog_seat"
        private const val KEY_KIND = "seat_kind"
        private const val KEY_URI = "seat_uri"
        private const val KEY_LABEL = "seat_label"
        private const val KEY_CATALOG_NAME = "seat_catalog_name"
        private const val KEY_DEVICE_MODEL = "seat_device_model"
        private const val KEY_MEMORY = "seat_memory"
        private const val KEY_WINDOWS_FOLDER = "seat_windows_folder"
        private const val KEY_DEVICE_PROFILE_ID = "seat_device_profile_id"
        private const val KEY_CONFIGURED_AT = "seat_configured_at"
        private const val KEY_DEVICE_ID = "hub_device_id"
        private const val KEY_SYNC = "hub_last_synced"
    }
}
