package com.renatizzi.photovideomanager.application

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.renatizzi.photovideomanager.data.SourceLabelStore
import com.renatizzi.photovideomanager.data.storage.SafPathLabels
import com.renatizzi.photovideomanager.data.storage.SafTreeIdentity
import com.renatizzi.photovideomanager.data.storage.StorageAdapterFactory
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceKindClassifier
import com.renatizzi.photovideomanager.domain.model.AcquisisciAddKind
import com.renatizzi.photovideomanager.domain.model.ArchiveKind
import com.renatizzi.photovideomanager.domain.model.ArchiveRef
import com.renatizzi.photovideomanager.domain.model.Availability
import com.renatizzi.photovideomanager.domain.model.DomainScope
import com.renatizzi.photovideomanager.domain.model.MediaKind
import com.renatizzi.photovideomanager.domain.model.RegisterSourceResult
import com.renatizzi.photovideomanager.domain.model.SourceSummary
import com.renatizzi.photovideomanager.domain.model.StorageAdapterKind
import com.renatizzi.photovideomanager.domain.model.StorageLocation
import com.renatizzi.photovideomanager.domain.port.CatalogStore
import com.renatizzi.photovideomanager.domain.port.PermissionGate
import com.renatizzi.photovideomanager.domain.port.StorageAdapter
import java.util.ArrayDeque
import java.util.UUID

/**
 * Registro sorgenti/archivi: bootstrap personale, aggiunta cartelle SAF, refresh disponibilità.
 *
 * BL-10: nessuna fonte viene creata da permessi SAF di sistema o da altre app.
 * Solo [registerSafFolder] (UI «+» → OpenDocumentTree) aggiunge sorgenti esterne.
 */
class SourceRegistry(
    private val appContext: Context,
    private val catalogStore: CatalogStore,
    private val adapterFactory: StorageAdapterFactory,
    private val permissionGate: PermissionGate,
    private val personalRoot: java.io.File,
    private val labelStore: SourceLabelStore,
    /** Etichetta Posizione Catalogo: se coincide con l’alias tablet, non usarla come gruppo fonti. */
    private val catalogSeatLabel: () -> String = { "" },
    /** Modello dispositivo da Setup Catalogo (prevale sul nome sistema). */
    private val catalogSeatDeviceModel: () -> String = { "" },
    /** URI sede Catalogo PC (se configurata): forza etichetta PC Windows sulla stessa tree. */
    private val catalogSeatTreeUri: () -> String? = { null },
    private val catalogSeatIsPc: () -> Boolean = { false },
    /** Nome Catalogo sede PC (es. MyCatalog): match su displayName se Shared URI è UUID opaco. */
    private val catalogSeatCatalogName: () -> String = { "" },
    /** Path Windows sede PC (es. `C:\MyC\MediaManager`) per etichetta Acquisisci. */
    private val catalogSeatPathForDisplay: () -> String = { "" },
    /** LOCK F1: Device Registry passivo (dual-write su registerSafFolder CIFS). */
    private val deviceRegistryStore: com.renatizzi.photovideomanager.data.device.DeviceRegistryStore? = null,
) {
    suspend fun bootstrapPersonalArchiveIfNeeded() {
        require(permissionGate.canMutateCatalog(DomainScope.PERSONAL))
        val archives = catalogStore.listArchives()
        if (archives.none { it.id == PERSONAL_ARCHIVE_ID }) {
            catalogStore.upsertArchive(
                ArchiveRef(
                    id = PERSONAL_ARCHIVE_ID,
                    displayName = "Archivio personale locale",
                    kind = ArchiveKind.PERSONAL_LOCAL,
                    isSharedArchive = false,
                ),
            )
        }
        val existing = catalogStore.getStorageLocation(PERSONAL_LOCATION_ID)
        if (existing != null) {
            // Già presente: non riscrivere. (Con DAO @Upsert è sicuro, ma evitiamo I/O).
            return
        }
        val localAdapter = adapterFactory.create(
            StorageLocation(
                id = PERSONAL_LOCATION_ID,
                archiveId = PERSONAL_ARCHIVE_ID,
                displayName = "Catalogo",
                adapterKind = StorageAdapterKind.LOCAL_FS,
                opaqueLocator = "",
            ),
        )
        catalogStore.upsertStorageLocation(
            StorageLocation(
                id = PERSONAL_LOCATION_ID,
                archiveId = PERSONAL_ARCHIVE_ID,
                displayName = "Catalogo",
                adapterKind = StorageAdapterKind.LOCAL_FS,
                opaqueLocator = "",
                availability = localAdapter.availability(),
            ),
        )
    }

    suspend fun listSources(refreshAvailability: Boolean = true): List<SourceSummary> {
        // Bootstrap/collapse isolati: un fallire qui non deve chiudere Acquisisci.
        runCatching { bootstrapPersonalArchiveIfNeeded() }
        // LOCK #1: se restano figli registrati sotto un genitore, collassa a sole root.
        runCatching { collapseRegisteredSafDescendants() }
        val archives = runCatching { catalogStore.listArchives().associateBy { it.id } }
            .getOrDefault(emptyMap())
        // Dedup SAF: stessa cartella con URI stringa diversa non deve apparire due volte.
        val seenSafKeys = mutableSetOf<String>()
        val locations = runCatching { catalogStore.listStorageLocations() }
            .getOrDefault(emptyList())
            .filter { location ->
                if (location.adapterKind != StorageAdapterKind.SAF_TREE) return@filter true
                val key = SafTreeIdentity.canonicalKeyFromUriString(location.opaqueLocator)
                seenSafKeys.add(key)
            }
        // T15: incomplete della bozza Setup non compaiono come Fonti usabili.
        val incompleteIds = runCatching {
            com.renatizzi.photovideomanager.data.hub.WizardDraftStore(appContext)
                .loadPlan()
                .incompleteSourceIds
                .toSet()
        }.getOrDefault(emptySet())
        return locations.mapNotNull { location ->
            if (location.id in incompleteIds) return@mapNotNull null
            // Una sola location malformata non deve far fallire tutto Acquisisci.
            runCatching {
                val availability = if (refreshAvailability) {
                    runCatching { adapterFactory.create(location).availability() }
                        .getOrDefault(Availability.UNKNOWN)
                        .also { fresh ->
                            if (fresh != location.availability) {
                                runCatching {
                                    catalogStore.upsertStorageLocation(
                                        location.copy(availability = fresh),
                                    )
                                }
                            }
                        }
                } else {
                    location.availability
                }
                val archive = archives[location.archiveId]
                val rawPath = pathLabelFor(location)
                val displayName = resolveDisplayName(location, rawPath)
                val deviceLabel = deviceLabelFor(location)
                // Auto-ripara displayName in Catalogo se ancora un token SAF illegibile.
                if (displayName != location.displayName && looksIllegible(location.displayName)) {
                    runCatching {
                        catalogStore.upsertStorageLocation(location.copy(displayName = displayName))
                    }
                }
                // Sede PC: mostra path Windows (`C:\Nome\MediaManager`), non `\MediaManager` SAF.
                // Path già con lettera disco: non passare da pathUnderName (usa `/`).
                val pathLabel = when {
                    matchesCatalogSeatTree(location.opaqueLocator, location.displayName) -> rawPath
                    SafPathLabels.windowsDrivePrefix(rawPath) != null -> rawPath
                    else -> SafPathLabels.pathUnderName(rawPath, displayName, deviceLabel)
                }
                SourceSummary(
                    locationId = location.id,
                    archiveId = location.archiveId,
                    displayName = displayName,
                    deviceLabel = deviceLabel,
                    pathLabel = pathLabel,
                    adapterKind = location.adapterKind,
                    availability = availability,
                    isSharedArchive = archive?.isSharedArchive == true,
                    isBuiltInPersonal = location.id == PERSONAL_LOCATION_ID,
                    isSecondaryVolume = location.adapterKind == StorageAdapterKind.SAF_TREE &&
                        SafTreeIdentity.isMobileSecondaryVolume(location.opaqueLocator),
                )
            }.getOrNull()
        }
    }

    suspend fun registerSafFolder(
        treeUri: Uri,
        displayName: String,
        addKind: AcquisisciAddKind = AcquisisciAddKind.UNKNOWN,
        l0SlotId: String? = null,
    ): RegisterSourceResult {
        require(permissionGate.canMutateCatalog(DomainScope.PERSONAL))

        // Se il permesso persistente c’è già (stesso albero), non richiederlo di nuovo.
        if (!hasPersistableAccess(treeUri)) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(treeUri, flags)
            }.recoverCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }.getOrThrow()
        }

        // LOCK 103 #2: intento + → PC = binding disco (sede Catalogo può restare locale).
        // LOCK 107 CIFS #1: non bindare come PC i volume NAS (MediaManager(sda1)).
        val uriStr = treeUri.toString()
        val nasVolume = isCifsNasVolume(
            uriStr = uriStr,
            displayName = displayName,
        )
        if (nasVolume) {
            SafPathLabels.forgetPcDiskConnection(uriStr)
        }
        val isPcDiskIntent = addKind == AcquisisciAddKind.PC_WINDOWS &&
            SafPathLabels.isCifsDocumentsProviderUri(uriStr) &&
            !nasVolume
        if (isPcDiskIntent) {
            val win = SafPathLabels.rememberedPcDiskWindowsFolder(uriStr)
                ?: SafPathLabels.rememberedPcWindowsFolderPath().ifBlank { "C:\\" }
            SafPathLabels.rememberPcDiskConnection(uriStr, win)
        }

        // LOCK F1 #2c/#2d: dual-write Device Registry su CIFS (stesso rootKey → un profilo).
        // PC senza L0 → MissingL0SlotException: non creare Fonte (PC-ASK obbligatorio).
        if (SafPathLabels.isCifsDocumentsProviderUri(uriStr)) {
            val rootKey = SafPathLabels.cifsConnectionRootKey(uriStr)
            val auth = SafTreeIdentity.authorityOfLocator(uriStr)
            val doc = SafTreeIdentity.documentIdOfLocator(uriStr)
            val legacyPc = !nasVolume &&
                (isPcDiskIntent || SafPathLabels.isRememberedPcDiskConnection(uriStr))
            try {
                deviceRegistryStore?.registerFromSafFolder(
                    displayName = displayName.ifBlank { "CIFS" },
                    cifsRootKey = rootKey,
                    treeIdOrPath = doc,
                    authority = auth,
                    treeUriString = uriStr,
                    isLegacyPcDisk = legacyPc,
                    l0SlotId = l0SlotId,
                )
            } catch (e: com.renatizzi.photovideomanager.domain.device.MissingL0SlotException) {
                throw e
            } catch (_: Exception) {
                // Dual-write best-effort per errori non-L0.
            }
        }

        // LOCK Tab S9 #1: una scelta SAF = una sola riga (la cartella selezionata).
        // I media nelle sottocartelle restano nel census ricorsivo — non come fonti extra.
        val rootName = displayName.ifBlank {
            SafPathLabels.folderTitle(
                appContext,
                treeUri,
                SafPathLabels.humanPathOrCloud(appContext, treeUri),
            )
        }
        removeRegisteredDescendantSources(treeUri)
        val (summary, created) = registerOneSafTarget(treeUri, rootName)
        // Path Windows `Users\…` già in elenco / appena aggiunto → stesso binding PC.
        maybeRememberPcDiskFromWindowsPath(uriStr, summary.pathLabel)
        return RegisterSourceResult(
            source = summary,
            alreadyPresent = !created,
            additionalSources = emptyList(),
        )
    }

    /** Collassa tutte le sorgenti SAF discendenti sotto un genitore già collegato. */
    private suspend fun collapseRegisteredSafDescendants() {
        val saf = catalogStore.listStorageLocations()
            .filter {
                it.adapterKind == StorageAdapterKind.SAF_TREE && it.id != PERSONAL_LOCATION_ID
            }
            .sortedBy { SafTreeIdentity.documentIdOfLocator(it.opaqueLocator)?.length ?: Int.MAX_VALUE }
        for (loc in saf) {
            if (catalogStore.getStorageLocation(loc.id) == null) continue
            removeRegisteredDescendantSources(Uri.parse(loc.opaqueLocator))
        }
    }

    /**
     * Se l’utente collega un genitore già espanso in figli (es. Test1 + Duplicati),
     * toglie le sorgenti discendenti così in Acquisisci restano 2 root, non 4.
     */
    private suspend fun removeRegisteredDescendantSources(parentTreeUri: Uri) {
        val parentLocator = parentTreeUri.toString()
        val parentDoc = SafTreeIdentity.documentIdOfLocator(parentLocator) ?: return
        val parentAuth = SafTreeIdentity.authorityOfLocator(parentLocator) ?: return
        val parentKey = SafTreeIdentity.canonicalKey(parentTreeUri)
        val doomed = catalogStore.listStorageLocations().filter { loc ->
            if (loc.adapterKind != StorageAdapterKind.SAF_TREE) return@filter false
            if (loc.id == PERSONAL_LOCATION_ID) return@filter false
            val auth = SafTreeIdentity.authorityOfLocator(loc.opaqueLocator) ?: return@filter false
            if (auth != parentAuth) return@filter false
            val doc = SafTreeIdentity.documentIdOfLocator(loc.opaqueLocator) ?: return@filter false
            if (SafTreeIdentity.canonicalKeyFromUriString(loc.opaqueLocator) == parentKey) {
                return@filter false
            }
            SafTreeIdentity.isSameOrDescendantDocId(doc, parentDoc) && doc != parentDoc
        }
        for (loc in doomed) {
            runCatching { removeSource(loc.id) }
        }
    }

    /**
     * @return summary + true se appena creata, false se già presente.
     */
    private suspend fun registerOneSafTarget(
        targetUri: Uri,
        displayName: String,
    ): Pair<SourceSummary, Boolean> {
        val uriKey = targetUri.toString()
        val canonical = SafTreeIdentity.canonicalKey(targetUri)
        catalogStore.listStorageLocations()
            .firstOrNull {
                it.adapterKind == StorageAdapterKind.SAF_TREE &&
                    (
                        it.opaqueLocator == uriKey ||
                            SafTreeIdentity.sameTree(it.opaqueLocator, uriKey) ||
                            SafTreeIdentity.canonicalKeyFromUriString(it.opaqueLocator) == canonical
                        )
            }
            ?.let { existing ->
                // LOCK 102 #3: non rinfrescare disponibilità di tutte le sorgenti
                // solo perché Drive/SAF risulta già registrato (CIFS andava Offline).
                val summary = listSources(refreshAvailability = false)
                    .firstOrNull { it.locationId == existing.id }
                    ?: listSources(refreshAvailability = true)
                        .first { it.locationId == existing.id }
                return summary to false
            }

        val archiveId = "archive.external.${UUID.randomUUID()}"
        val locationId = "location.saf.${UUID.randomUUID()}"
        // Etichette: su document URI sotto tree usa il tree adapter (genitore) per query nome/path.
        val labelUri = SafTreeIdentity.adapterTreeUri(targetUri)
        val pathLabel = SafPathLabels.humanPathOrCloud(appContext, targetUri)
            ?: SafPathLabels.humanPathOrCloud(appContext, labelUri)
        val queriedName = SafPathLabels.queryTreeDisplayName(appContext, targetUri)
            ?: SafPathLabels.queryTreeDisplayName(appContext, labelUri)
        val name = when {
            displayName.isNotBlank() && !looksIllegible(displayName) &&
                !displayName.equals("primary", ignoreCase = true) -> displayName
            queriedName != null && !SafPathLabels.looksIllegible(queriedName) -> queriedName
            else -> SafPathLabels.folderTitle(appContext, labelUri, pathLabel)
        }

        catalogStore.upsertArchive(
            ArchiveRef(
                id = archiveId,
                displayName = name,
                kind = ArchiveKind.EXTERNAL_SOURCE,
                isSharedArchive = false,
            ),
        )
        val location = StorageLocation(
            id = locationId,
            archiveId = archiveId,
            displayName = name,
            adapterKind = StorageAdapterKind.SAF_TREE,
            opaqueLocator = uriKey,
            availability = Availability.UNKNOWN,
        )
        val availability = runCatching { adapterFactory.create(location).availability() }
            .getOrDefault(Availability.UNKNOWN)
        val saved = location.copy(availability = availability)
        catalogStore.upsertStorageLocation(saved)

        val device = deviceLabelFor(saved)
        val basePath = pathLabel ?: saved.displayName
        val rawPath = when {
            matchesCatalogSeatTree(uriKey, saved.displayName) ->
                effectivePcWindowsFolder().ifBlank { catalogSeatPathForDisplay() }
                    .ifBlank { basePath }
            matchesPcDiskCifsConnection(uriKey) -> {
                val win = effectivePcWindowsFolder()
                if (win.isNotBlank()) {
                    SafPathLabels.windowsPathForPcCifsFolder(basePath, win)
                } else {
                    basePath
                }
            }
            else -> basePath
        }
        val shownPath = if (
            matchesCatalogSeatTree(uriKey, saved.displayName) ||
            matchesPcDiskCifsConnection(uriKey)
        ) {
            rawPath
        } else {
            SafPathLabels.pathUnderName(rawPath, saved.displayName, device)
        }
        return SourceSummary(
            locationId = saved.id,
            archiveId = saved.archiveId,
            displayName = saved.displayName,
            deviceLabel = device,
            pathLabel = shownPath,
            adapterKind = saved.adapterKind,
            availability = saved.availability,
            isSharedArchive = false,
            isBuiltInPersonal = false,
            isSecondaryVolume = SafTreeIdentity.isMobileSecondaryVolume(uriKey),
        ) to true
    }

    suspend fun renameSource(locationId: String, newName: String) {
        require(locationId != PERSONAL_LOCATION_ID)
        val clean = newName.trim()
        require(clean.isNotEmpty()) { "Nome non valido" }
        val location = catalogStore.getStorageLocation(locationId) ?: return
        labelStore.setSourceAlias(locationId, clean)
        catalogStore.upsertStorageLocation(location.copy(displayName = clean))
        catalogStore.listArchives().firstOrNull { it.id == location.archiveId }?.let { archive ->
            catalogStore.upsertArchive(archive.copy(displayName = clean))
        }
    }

    fun setDeviceAlias(alias: String?) {
        labelStore.setDeviceAlias(alias)
    }

    fun deviceAliasOrDefault(): String = localDeviceLabelForGrouping()

    /**
     * Nome del **tablet/telefono** per i gruppi Acquisisci (non la Posizione del Catalogo).
     * Priorità: modello Setup Catalogo → alias utente → nome sistema.
     */
    fun localDeviceLabelForGrouping(): String {
        val seatModel = catalogSeatDeviceModel().trim()
        if (seatModel.isNotBlank()) return seatModel
        val system = SafPathLabels.deviceLabel(appContext).ifBlank { "Questo tablet" }
        val alias = labelStore.deviceAlias()
        if (alias.isNullOrBlank()) return system
        val seat = catalogSeatLabel().trim()
        if (seat.isNotBlank() && alias.equals(seat, ignoreCase = true)) return system
        return alias
    }

    /**
     * Anteprima live SAF (Dettaglio prima di Conferma): elenca foto/video senza censimento.
     */
    suspend fun listLiveMediaPreview(locationId: String, limit: Int = 500): List<LiveMediaPreview> {
        val location = catalogStore.getStorageLocation(locationId) ?: return emptyList()
        if (location.adapterKind != StorageAdapterKind.SAF_TREE) return emptyList()
        val adapter = runCatching { adapterFactory.create(location) }.getOrNull() ?: return emptyList()
        val otherSaf = catalogStore.listStorageLocations().filter {
            it.id != locationId && it.adapterKind == StorageAdapterKind.SAF_TREE
        }
        val out = ArrayList<LiveMediaPreview>(minOf(64, limit))
        val queue = ArrayDeque<String>()
        queue.add(location.opaqueLocator)
        var dirs = 0
        while (queue.isNotEmpty() && out.size < limit && dirs < 400) {
            val current = queue.removeFirst()
            dirs++
            val children = runCatching { adapter.listChildren(current) }.getOrDefault(emptyList())
            for (child in children) {
                if (child.isDirectory) {
                    val claimed = otherSaf.any { other ->
                        SafTreeIdentity.isRegisteredFolderRoot(
                            child.opaqueLocator,
                            other.opaqueLocator,
                        )
                    }
                    if (!claimed) queue.add(child.opaqueLocator)
                    continue
                }
                val kind = com.renatizzi.photovideomanager.domain.policy.MediaKindDetector.detect(
                    fileName = child.displayName,
                    mimeType = child.mimeType,
                    locatorHint = child.opaqueLocator,
                ) ?: continue
                out.add(
                    LiveMediaPreview(
                        displayName = child.displayName.ifBlank { "media" },
                        kind = kind,
                        opaqueLocator = child.opaqueLocator,
                        folderPathLabel = folderPathLabelForFile(
                            fileLocator = child.opaqueLocator,
                            sourceLocator = location.opaqueLocator,
                            sourceDisplayName = location.displayName,
                        ),
                    ),
                )
                if (out.size >= limit) break
            }
        }
        return out
    }

    suspend fun removeSource(locationId: String) {
        require(locationId != PERSONAL_LOCATION_ID) { "La sorgente personale integrata non è rimovibile" }
        val location = catalogStore.getStorageLocation(locationId) ?: return
        if (location.adapterKind == StorageAdapterKind.SAF_TREE) {
            // Mini-LOCK G1 / D-SEATSRC2: sede attiva (treeUri live) — no release/delete.
            // Non usare matchesCatalogSeatTree (euristiche etichetta PC).
            val seatUri = catalogSeatTreeUri()?.trim()?.takeIf { it.isNotEmpty() }
            if (CatalogSeatSourceGuard.isActiveSeatTree(location.opaqueLocator, seatUri)) {
                throw SeatProtectedSourceRemoval()
            }
            runCatching {
                val uri = Uri.parse(location.opaqueLocator)
                appContext.contentResolver.releasePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
        }
        labelStore.setSourceAlias(locationId, null)
        catalogStore.deleteStorageLocation(locationId)
        if (location.archiveId != PERSONAL_ARCHIVE_ID) {
            catalogStore.deleteArchive(location.archiveId)
        }
        // CASCADE cancella le MediaCopy; restano MediaItem orfani → cleanup.
        catalogStore.purgeOrphanMediaItems()
    }

    suspend fun mediaItemCount(): Long = catalogStore.countMediaItems()

    suspend fun countByKind(kind: MediaKind): Long = catalogStore.countMediaItemsByKind(kind)

    suspend fun countDeviceOriginalsByKind(kind: MediaKind): Long =
        catalogStore.countDeviceOriginalsByKind(kind, PERSONAL_LOCATION_ID)

    suspend fun purgeOrphanMediaItems(): Int = catalogStore.purgeOrphanMediaItems()

    suspend fun latestMediaUpdatedAtEpochMs(): Long? = catalogStore.latestMediaUpdatedAtEpochMs()

    suspend fun personalArchiveUsedBytes(): Long = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        if (!personalRoot.exists()) return@withContext 0L
        personalRoot.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    /**
     * Sottocartelle immediate della sorgente SAF (per verificare in Dettaglio
     * cosa è compreso nell’albero autorizzato con +, es. «famiglia»).
     */
    suspend fun listImmediateChildFolders(locationId: String): List<String> {
        val location = catalogStore.getStorageLocation(locationId) ?: return emptyList()
        if (location.adapterKind != StorageAdapterKind.SAF_TREE) return emptyList()
        return runCatching {
            val adapter = adapterFactory.create(location)
            adapter.listChildren(location.opaqueLocator)
                .filter { it.isDirectory }
                .map { it.displayName.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .sortedBy { it.lowercase() }
        }.getOrDefault(emptyList())
    }

    /** Tree URI sede PC attiva, oppure ultima sede PC ricordata (LOCK 102 #3). */
    private fun effectivePcSeatTreeUri(): String? {
        if (catalogSeatIsPc()) {
            catalogSeatTreeUri()?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        }
        return SafPathLabels.rememberedPcSeatTreeUri()
    }

    /** Path Windows sede PC attiva o ricordata (`C:\Nome` / hub). */
    private fun effectivePcWindowsFolder(): String {
        if (catalogSeatIsPc()) {
            val live = catalogSeatPathForDisplay().trim()
            if (live.isNotEmpty()) return live
        }
        return SafPathLabels.rememberedPcWindowsFolderPath()
    }

    private fun hasPcSeatContext(): Boolean =
        catalogSeatIsPc() ||
            !SafPathLabels.rememberedPcSeatTreeUri().isNullOrBlank() ||
            SafPathLabels.rememberedPcWindowsFolderPath().isNotBlank()

    /**
     * Stessa sede Catalogo PC: URI uguale/discendente, stesso share SMB, oppure
     * (URI CIFS opaco) displayName = nome Catalogo **o** cartella hub `MediaManager`.
     * Usa anche l’ultima sede PC ricordata (LOCK 102 #3).
     */
    private fun matchesCatalogSeatTree(
        locator: String?,
        displayName: String? = null,
    ): Boolean = runCatching {
        if (!hasPcSeatContext()) return@runCatching false
        if (locator.isNullOrBlank()) return@runCatching false
        val seatUri = effectivePcSeatTreeUri()
        if (!seatUri.isNullOrBlank()) {
            if (locator == seatUri || SafTreeIdentity.sameTree(locator, seatUri)) return@runCatching true
            val seatDoc = SafTreeIdentity.documentIdOfLocator(seatUri)
            val locDoc = SafTreeIdentity.documentIdOfLocator(locator)
            if (seatDoc != null && locDoc != null &&
                (
                    SafTreeIdentity.isSameOrDescendantDocId(locDoc, seatDoc) ||
                        SafTreeIdentity.isSameOrDescendantDocId(seatDoc, locDoc)
                    )
            ) {
                return@runCatching true
            }
        }
        val seatShare = seatUri?.let { SafPathLabels.extractSmbShareSegment(it) }
        val locShare = SafPathLabels.extractSmbShareSegment(locator)
        if (seatShare != null && locShare != null &&
            seatShare.equals(locShare, ignoreCase = true)
        ) {
            return@runCatching true
        }
        if (!SafPathLabels.isCifsDocumentsProviderUri(locator)) return@runCatching false
        val catalog = catalogSeatCatalogName().trim()
            .ifBlank { SafPathLabels.knownPcCatalogShares().firstOrNull().orEmpty() }
        val name = displayName?.trim().orEmpty()
        if (catalog.isNotEmpty() && name.equals(catalog, ignoreCase = true)) return@runCatching true
        // Attiva/selettore spesso apre la sottocartella hub, non la radice share.
        // Legacy pick su sottocartella hub (pre-0.16.109); sede nuova = nome Catalogo.
        if (name.equals(
                com.renatizzi.photovideomanager.domain.hub.HubPackage.LEGACY_RELATIVE_DIR,
                ignoreCase = true,
            )
        ) {
            return@runCatching true
        }
        // Share noto (MyC / MyMedia / …) anche se displayName ≠ catalogo.
        SafPathLabels.knownPcCatalogShares().any { share ->
            name.equals(share, ignoreCase = true)
        }
    }.getOrDefault(false)

    /**
     * Disco PC via CIFS: binding connessione (LOCK 103), sede/ricordo sede (LOCK 102),
     * oppure path profilo Windows `Users\…` (stesso formato atteso PC).
     */
    private fun matchesPcDiskCifsConnection(locator: String?): Boolean = runCatching {
        if (locator.isNullOrBlank()) return@runCatching false
        if (!SafPathLabels.isCifsDocumentsProviderUri(locator)) return@runCatching false
        // LOCK 107 CIFS #1: volume NAS non è mai «disco PC», anche se binding legacy presente.
        if (isCifsNasVolume(locator, displayName = null)) return@runCatching false
        if (SafPathLabels.isRememberedPcDiskConnection(locator)) return@runCatching true
        if (matchesCatalogSeatTree(locator, null)) return@runCatching true
        if (!hasPcSeatContext()) return@runCatching false
        val seatUri = effectivePcSeatTreeUri() ?: return@runCatching false
        if (!SafPathLabels.isCifsDocumentsProviderUri(seatUri)) return@runCatching false
        val seatAuth = SafTreeIdentity.authorityOfLocator(seatUri) ?: return@runCatching false
        val locAuth = SafTreeIdentity.authorityOfLocator(locator) ?: return@runCatching false
        if (seatAuth != locAuth) return@runCatching false
        val seatTree = SafTreeIdentity.documentIdOfLocator(seatUri) ?: return@runCatching false
        val locTree = SafTreeIdentity.documentIdOfLocator(locator) ?: return@runCatching false
        val seatRoot = seatTree.substringBefore(':').ifBlank { seatTree }
        val locRoot = locTree.substringBefore(':').ifBlank { locTree }
        if (seatRoot.isNotBlank() && seatRoot.equals(locRoot, ignoreCase = true)) return@runCatching true
        SafTreeIdentity.isSameOrDescendantDocId(locTree, seatTree) ||
            SafTreeIdentity.isSameOrDescendantDocId(seatTree, locTree)
    }.getOrDefault(false)

    /**
     * LOCK 107 CIFS #1: `MediaManager(sda1)` / host NAS → non PC Windows.
     * Usa DeviceKindClassifier (F0) + pattern share SMB.
     */
    private fun isCifsNasVolume(uriStr: String?, displayName: String?): Boolean {
        if (uriStr.isNullOrBlank()) return false
        if (!SafPathLabels.isCifsDocumentsProviderUri(uriStr)) return false
        if (SafPathLabels.looksLikeNasVolumeName(displayName)) return true
        val doc = SafTreeIdentity.documentIdOfLocator(uriStr).orEmpty()
        val share = SafPathLabels.extractSmbShareSegment(uriStr)
        if (SafPathLabels.looksLikeNasVolumeName(doc) ||
            SafPathLabels.looksLikeNasVolumeName(share)
        ) {
            return true
        }
        val classified = DeviceKindClassifier.classify(
            displayName = displayName,
            treeIdOrPath = doc.ifBlank { share },
            authority = SafTreeIdentity.authorityOfLocator(uriStr),
            volumeLabel = share ?: displayName,
        )
        return classified.kind == DeviceKind.NAS
    }

    /**
     * Solo in scrittura (register/Attiva): non chiamare da listSources.
     * Path Windows `Users\…` su CIFS → ricorda connessione con `C:`.
     */
    private fun maybeRememberPcDiskFromWindowsPath(locator: String?, safPath: String) {
        if (locator.isNullOrBlank()) return
        if (!SafPathLabels.isCifsDocumentsProviderUri(locator)) return
        if (!SafPathLabels.looksLikeWindowsUserProfilePath(safPath)) return
        if (SafPathLabels.isRememberedPcDiskConnection(locator)) return
        val win = SafPathLabels.rememberedPcWindowsFolderPath().ifBlank { "C:\\" }
        SafPathLabels.rememberPcDiskConnection(locator, win)
    }

    private fun deviceLabelFor(location: StorageLocation): String {
        val locator = location.opaqueLocator
        // LOCK 107 CIFS #1: NAS volume prima del binding PC / sede (F0 classifier).
        if (location.adapterKind == StorageAdapterKind.SAF_TREE &&
            isCifsNasVolume(locator, location.displayName)
        ) {
            return SafPathLabels.DEVICE_NETWORK_NAS
        }
        if (matchesCatalogSeatTree(locator, location.displayName) ||
            matchesPcDiskCifsConnection(locator)
        ) {
            return SafPathLabels.DEVICE_PC_NOTEBOOK
        }
        // LOCK 103 #2: profilo Users\… → etichetta PC in sola lettura (niente prefs qui).
        if (location.adapterKind == StorageAdapterKind.SAF_TREE && locator.isNotBlank()) {
            val safPath = runCatching {
                SafPathLabels.storagePathLabel(appContext, Uri.parse(locator))
            }.getOrDefault(location.displayName)
            if (SafPathLabels.isCifsDocumentsProviderUri(locator) &&
                SafPathLabels.looksLikeWindowsUserProfilePath(safPath)
            ) {
                return SafPathLabels.DEVICE_PC_NOTEBOOK
            }
        }
        return when (location.adapterKind) {
            StorageAdapterKind.LOCAL_FS -> "Catalogo"
            StorageAdapterKind.SAF_TREE -> {
                if (locator.isBlank()) {
                    localDeviceLabelForGrouping()
                } else {
                    runCatching {
                        val uri = Uri.parse(locator)
                        when (SafPathLabels.providerOf(uri)) {
                            SafPathLabels.SafProvider.NETWORK_NAS ->
                                SafPathLabels.networkDeviceLabel(uri, location.displayName)
                            else ->
                                SafPathLabels.deviceLabelForTree(
                                    appContext,
                                    uri,
                                    localDeviceLabelForGrouping(),
                                )
                        }
                    }.getOrDefault(localDeviceLabelForGrouping())
                }
            }
            StorageAdapterKind.MEDIA_STORE -> localDeviceLabelForGrouping()
            StorageAdapterKind.SMB -> SafPathLabels.networkDeviceLabelFromHints(
                displayHint = location.displayName,
                path = "",
                uriString = locator,
            )
        }
    }

    private fun pathLabelFor(location: StorageLocation): String {
        if (location.adapterKind == StorageAdapterKind.LOCAL_FS) {
            return personalRoot.absolutePath
        }
        if (matchesCatalogSeatTree(location.opaqueLocator, location.displayName)) {
            val seatPath = effectivePcWindowsFolder().ifBlank { catalogSeatPathForDisplay() }.trim()
            if (seatPath.isNotBlank()) return seatPath
        }
        if (location.opaqueLocator.isBlank()) return location.displayName
        val safPath = runCatching {
            val uri = Uri.parse(location.opaqueLocator)
            SafPathLabels.storagePathLabel(appContext, uri)
                .takeUnless { SafPathLabels.looksIllegible(it) }
                ?: location.displayName.takeUnless { looksIllegible(it) }
                ?: "Cartella dispositivo"
        }.getOrDefault(location.displayName)
        // LOCK 107 CIFS #1: NAS → path = nome connessione/host (es. test3_SDA1), non solo share.
        if (isCifsNasVolume(location.opaqueLocator, location.displayName)) {
            val host = SafPathLabels.extractNetworkHostHint(
                uriString = location.opaqueLocator,
                displayHint = location.displayName,
                path = safPath,
            )
            if (!host.isNullOrBlank() &&
                !SafPathLabels.looksLikeNasVolumeName(host) &&
                !SafPathLabels.looksIllegible(host)
            ) {
                return host
            }
        }
        val pcDisk = matchesPcDiskCifsConnection(location.opaqueLocator)
        val usersPath = SafPathLabels.isCifsDocumentsProviderUri(location.opaqueLocator) &&
            SafPathLabels.looksLikeWindowsUserProfilePath(safPath)
        // LOCK 103 #2: disco PC → `C:\Users\…` (sola lettura in list; binding in register).
        if (pcDisk || usersPath) {
            val win = SafPathLabels.rememberedPcDiskWindowsFolder(location.opaqueLocator)
                ?: effectivePcWindowsFolder().ifBlank { "C:\\" }
            if (win.isNotBlank()) {
                return SafPathLabels.windowsPathForPcCifsFolder(safPath, win)
            }
        }
        return safPath
    }

    private fun resolveDisplayName(location: StorageLocation, pathLabel: String): String =
        runCatching {
            labelStore.sourceAlias(location.id)?.let { return@runCatching it }
            if (location.adapterKind == StorageAdapterKind.SAF_TREE &&
                location.opaqueLocator.isNotBlank()
            ) {
                val uri = Uri.parse(location.opaqueLocator)
                val derived = SafPathLabels.folderTitle(appContext, uri, pathLabel)
                val stored = location.displayName
                val provider = SafPathLabels.providerOf(uri)
                val volumeOnly = provider == SafPathLabels.SafProvider.LOCAL_STORAGE &&
                    !pathLabel.contains('/') &&
                    SafPathLabels.windowsDrivePrefix(pathLabel) == null
                // Ripara etichette errate: illegibili, radice volume, o cloud mostrato come
                // «Tutta la memoria» / «Memoria principale».
                if (looksIllegible(stored) ||
                    stored == pathLabel ||
                    (volumeOnly && stored.equals(pathLabel, ignoreCase = true)) ||
                    stored.equals(SafPathLabels.volumeLabel("primary"), ignoreCase = true) ||
                    (provider != SafPathLabels.SafProvider.LOCAL_STORAGE &&
                        (stored.equals(SafPathLabels.ROOT_FOLDER_TITLE, ignoreCase = true) ||
                            stored.equals(
                                SafPathLabels.volumeLabel("primary"),
                                ignoreCase = true,
                            )))
                ) {
                    return@runCatching derived
                }
                return@runCatching stored
            }
            if (!looksIllegible(location.displayName)) return@runCatching location.displayName
            pathLabel.substringAfterLast('\\').substringAfterLast('/').ifBlank { pathLabel }
        }.getOrDefault(location.displayName.ifBlank { pathLabel })

    private fun looksIllegible(name: String): Boolean = SafPathLabels.looksIllegible(name)

    /** True se Android ha già un permesso persistente sullo stesso albero SAF. */
    private fun hasPersistableAccess(treeUri: Uri): Boolean {
        val wanted = SafTreeIdentity.canonicalKey(treeUri)
        return appContext.contentResolver.persistedUriPermissions.any { perm ->
            perm.isReadPermission &&
                SafTreeIdentity.canonicalKey(perm.uri) == wanted
        }
    }

    companion object {
        const val PERSONAL_ARCHIVE_ID = CatalogFacade.PERSONAL_ARCHIVE_ID
        const val PERSONAL_LOCATION_ID = CatalogFacade.PERSONAL_LOCATION_ID
    }
}

/**
 * Percorso cartella del file rispetto alla sorgente (LOCK path), es. `Test1/Duplicati`.
 * Mai stringhe Drive/`encoded=` (LOCK S25 #3).
 */
internal fun folderPathLabelForFile(
    fileLocator: String,
    sourceLocator: String,
    sourceDisplayName: String,
): String {
    val sourceLeaf = sourceDisplayName.trim()
    val fileDoc = SafTreeIdentity.documentIdOfLocator(fileLocator)
        ?: return sourceLeaf
    if (SafPathLabels.looksIllegible(fileDoc)) return sourceLeaf
    val parentDoc = fileDoc.substringBeforeLast('/').ifBlank { fileDoc }
    if (SafPathLabels.looksIllegible(parentDoc)) return sourceLeaf
    val sourceDoc = SafTreeIdentity.documentIdOfLocator(sourceLocator)
    if (sourceDoc.isNullOrBlank() || SafPathLabels.looksIllegible(sourceDoc)) {
        return sourceLeaf
    }
    val raw = when {
        parentDoc == sourceDoc -> sourceLeaf
        parentDoc.startsWith("$sourceDoc/") -> {
            val rest = parentDoc.removePrefix("$sourceDoc/")
            if (SafPathLabels.looksIllegible(rest)) sourceLeaf
            else if (sourceLeaf.isBlank()) rest
            else "$sourceLeaf/$rest"
        }
        else -> {
            val after = parentDoc.substringAfter(':', parentDoc).trim('/')
            if (after.isBlank() || SafPathLabels.looksIllegible(after)) sourceLeaf else after
        }
    }
    return sanitizeRelativeFolderPath(raw, sourceLeaf, sourceLocator)
}

/**
 * Toglie host/share ridondanti dal path UI (es. `MediaManager(sda1)/test3_SDA1` → cartella).
 */
internal fun sanitizeRelativeFolderPath(
    path: String,
    sourceDisplayName: String,
    sourceLocator: String,
): String {
    var p = path.trim().trim('/').replace('\\', '/')
    if (p.isBlank() || SafPathLabels.looksIllegible(p)) return sourceDisplayName.trim()
    // Solo host da URI SMB (non dal path cartella, altrimenti toglie «Test1/» legittimo).
    val host = SafPathLabels.extractNetworkHostHint(sourceLocator, displayHint = null, path = "")
        ?.trim().orEmpty()
    val leaf = sourceDisplayName.trim()
    if (host.isNotBlank()) {
        if (p.equals(host, ignoreCase = true)) return leaf.ifBlank { p }
        val hostSlash = "$host/"
        if (p.startsWith(hostSlash, ignoreCase = true)) {
            p = p.substring(hostSlash.length)
        }
        val slashHost = "/$host"
        if (p.endsWith(slashHost, ignoreCase = true)) {
            p = p.removeSuffix(slashHost).removeSuffix(slashHost.lowercase())
        }
        // `cartella/host` tipico CIFS invertito
        if (leaf.isNotBlank() && p.equals("$leaf/$host", ignoreCase = true)) {
            return leaf
        }
        if (leaf.isNotBlank() && p.equals("$host/$leaf", ignoreCase = true)) {
            return leaf
        }
    }
    p = p.trim('/')
    return when {
        p.isBlank() || SafPathLabels.looksIllegible(p) -> leaf.ifBlank { path.trim() }
        else -> p
    }
}

/** Anteprima media da SAF senza riga Catalogo (Dettaglio pre-Conferma). */
data class LiveMediaPreview(
    val displayName: String,
    val kind: MediaKind,
    val opaqueLocator: String,
    /** Cartella del file per meta riga Dettaglio (sempre valorizzata). */
    val folderPathLabel: String = "",
)
