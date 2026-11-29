package com.renatizzi.photovideomanager.di

import android.content.Context
import com.renatizzi.photovideomanager.application.AcquisitionService
import com.renatizzi.photovideomanager.application.ArchiveService
import com.renatizzi.photovideomanager.application.CatalogFacade
import com.renatizzi.photovideomanager.application.CatalogHubService
import com.renatizzi.photovideomanager.application.CensusService
import com.renatizzi.photovideomanager.application.DedupService
import com.renatizzi.photovideomanager.application.ExportService
import com.renatizzi.photovideomanager.application.SearchService
import com.renatizzi.photovideomanager.application.SourceRegistry
import com.renatizzi.photovideomanager.application.TrashService
import com.renatizzi.photovideomanager.data.SourceLabelStore
import com.renatizzi.photovideomanager.data.catalog.CatalogDatabase
import com.renatizzi.photovideomanager.data.catalog.RoomCatalogStore
import com.renatizzi.photovideomanager.data.hub.CatalogSeatStore
import com.renatizzi.photovideomanager.data.device.DeviceRegistryStore
import com.renatizzi.photovideomanager.data.hub.HubPackageIo
import com.renatizzi.photovideomanager.data.storage.LocalFilesystemStorageAdapter
import com.renatizzi.photovideomanager.data.storage.StorageAdapterFactory
import com.renatizzi.photovideomanager.domain.policy.DisabledSyncPort
import com.renatizzi.photovideomanager.domain.policy.LocalOwnerPermissionGate
import com.renatizzi.photovideomanager.domain.policy.LocalTrustAuthPort
import com.renatizzi.photovideomanager.domain.port.AuthPort
import com.renatizzi.photovideomanager.domain.port.CatalogStore
import com.renatizzi.photovideomanager.domain.port.PermissionGate
import com.renatizzi.photovideomanager.domain.port.StorageAdapter
import com.renatizzi.photovideomanager.domain.port.SyncPort
import com.renatizzi.photovideomanager.ui.common.ThumbnailResolver
import com.renatizzi.photovideomanager.ui.theme.ThemePreferences
import java.io.File

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val personalRoot = File(appContext.filesDir, "personal_archive")
    private val catalogHubRoot = File(appContext.filesDir, "catalog_hub")

    val database: CatalogDatabase = CatalogDatabase.create(appContext)
    val catalogStore: CatalogStore = RoomCatalogStore(database)
    val deviceRegistryStore: DeviceRegistryStore = DeviceRegistryStore(appContext)
    val catalogSeatStore: CatalogSeatStore = CatalogSeatStore(
        appContext,
        deviceRegistryStore = deviceRegistryStore,
    )
    val hubPackageIo: HubPackageIo = HubPackageIo(appContext, catalogHubRoot)

    init {
        // LOCK #6/#8: ripristina share Catalogo PC così Acquisisci etichetta «PC Windows»
        // anche dopo cold-start (es. MyCatalog, non solo MyMedia legacy).
        com.renatizzi.photovideomanager.data.storage.SafPathLabels.bindPcCatalogShareStore(appContext)
        val seat = catalogSeatStore.seat()
        if (seat.kind == com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind.PC_NOTEBOOK) {
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcCatalogShare(seat.effectiveCatalogName)
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcCatalogShareFromTreeUri(seat.treeUri)
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcSeatConnection(seat.treeUri, seat.windowsFolderPath)
        }
        // LOCK F1: seed passivo da sede già configurata (cold start).
        if (seat.kind == com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind.PC_NOTEBOOK ||
            seat.kind == com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind.NETWORK_NAS
        ) {
            val rootHint = com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .cifsConnectionRootKey(seat.treeUri)
                ?: seat.treeUri?.takeIf { it.isNotBlank() }?.let { "catalogSeatUri:${it.hashCode()}" }
            runCatching {
                deviceRegistryStore.registerFromCatalogSeat(
                    seatId = catalogSeatStore.deviceId(),
                    label = seat.displayLabel.ifBlank { seat.effectiveCatalogName },
                    isPcSeat = seat.kind ==
                        com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind.PC_NOTEBOOK,
                    treeUriString = seat.treeUri,
                    rootKeyHint = rootHint,
                )
            }
        }
    }
    val adapterFactory: StorageAdapterFactory = StorageAdapterFactory(
        context = appContext,
        personalRoot = personalRoot,
    )
    val localStorage: StorageAdapter = LocalFilesystemStorageAdapter(personalRoot)
    val permissionGate: PermissionGate = LocalOwnerPermissionGate()
    val authPort: AuthPort = LocalTrustAuthPort()
    val syncPort: SyncPort = DisabledSyncPort()

    val thumbnailResolver: ThumbnailResolver = ThumbnailResolver(
        appContext = appContext,
        catalogStore = catalogStore,
        personalRoot = personalRoot,
    )
    val sourceLabelStore: SourceLabelStore = SourceLabelStore(appContext)

    val sourceRegistry: SourceRegistry = SourceRegistry(
        appContext = appContext,
        catalogStore = catalogStore,
        adapterFactory = adapterFactory,
        permissionGate = permissionGate,
        personalRoot = personalRoot,
        labelStore = sourceLabelStore,
        catalogSeatLabel = { catalogSeatStore.seat().displayLabel },
        catalogSeatDeviceModel = { catalogSeatStore.seat().deviceModel },
        catalogSeatTreeUri = { catalogSeatStore.seat().treeUri },
        catalogSeatIsPc = {
            catalogSeatStore.seat().kind ==
                com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind.PC_NOTEBOOK
        },
        catalogSeatCatalogName = { catalogSeatStore.seat().effectiveCatalogName },
        catalogSeatPathForDisplay = { catalogSeatStore.seat().seatPathForDisplay },
        deviceRegistryStore = deviceRegistryStore,
    )

    val censusService: CensusService = CensusService(
        catalogStore = catalogStore,
        adapterFactory = adapterFactory,
        permissionGate = permissionGate,
    )

    val acquisitionService: AcquisitionService = AcquisitionService(
        appContext = appContext,
        catalogStore = catalogStore,
        adapterFactory = adapterFactory,
        permissionGate = permissionGate,
        localDeviceLabel = { sourceRegistry.deviceAliasOrDefault() },
    )

    val dedupService: DedupService = DedupService(
        appContext = appContext,
        catalogStore = catalogStore,
        adapterFactory = adapterFactory,
        permissionGate = permissionGate,
        localDeviceLabel = { sourceRegistry.deviceAliasOrDefault() },
    )

    val trashService: TrashService = TrashService(
        catalogStore = catalogStore,
        adapterFactory = adapterFactory,
        permissionGate = permissionGate,
    )

    val archiveService: ArchiveService = ArchiveService(
        catalogStore = catalogStore,
        permissionGate = permissionGate,
    )

    val searchService: SearchService = SearchService(
        appContext = appContext,
        catalogStore = catalogStore,
        permissionGate = permissionGate,
        localDeviceLabel = { sourceRegistry.deviceAliasOrDefault() },
    )

    val exportService: ExportService = ExportService(
        appContext = appContext,
        catalogStore = catalogStore,
        adapterFactory = adapterFactory,
        permissionGate = permissionGate,
    )

    val catalogHubService: CatalogHubService = CatalogHubService(
        appContext = appContext,
        catalogStore = catalogStore,
        seatStore = catalogSeatStore,
        packageIo = hubPackageIo,
        permissionGate = permissionGate,
    )

    val themePreferences: ThemePreferences = ThemePreferences(appContext)

    val catalogFacade: CatalogFacade = CatalogFacade(
        sourceRegistry = sourceRegistry,
        censusService = censusService,
        acquisitionService = acquisitionService,
        dedupService = dedupService,
        trashService = trashService,
        archiveService = archiveService,
        searchService = searchService,
        exportService = exportService,
        catalogHubService = catalogHubService,
        deviceRegistryStore = deviceRegistryStore,
    )
}
