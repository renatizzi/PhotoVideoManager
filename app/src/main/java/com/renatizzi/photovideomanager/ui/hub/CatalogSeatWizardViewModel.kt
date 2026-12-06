package com.renatizzi.photovideomanager.ui.hub

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.renatizzi.photovideomanager.application.CatalogFacade
import com.renatizzi.photovideomanager.data.hub.PcCatalogSeatGate
import com.renatizzi.photovideomanager.data.hub.SetupCifsBundle
import com.renatizzi.photovideomanager.data.hub.SetupLanAnnounce
import com.renatizzi.photovideomanager.data.hub.WindowsCatalogSetupScript
import com.renatizzi.photovideomanager.data.hub.WindowsSetupExportResult
import com.renatizzi.photovideomanager.data.hub.WindowsSetupResult
import com.renatizzi.photovideomanager.data.hub.WindowsSetupResultParser
import com.renatizzi.photovideomanager.data.hub.WindowsSetupScriptExporter
import com.renatizzi.photovideomanager.data.hub.WizardDraftStore
import com.renatizzi.photovideomanager.data.storage.NetworkDriveAssistant
import com.renatizzi.photovideomanager.data.storage.SafPathLabels
import com.renatizzi.photovideomanager.domain.device.AcquisisciKnownDevices
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceProfile
import com.renatizzi.photovideomanager.domain.hub.CatalogSeat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatReachability
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatRowFormatter
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatStatus
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKindLabels
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SetupMode {
    CREATE,
    MODIFY,
}

/** PC/NAS: RAPIDA (default) o GUIDATA. */
enum class ProcedureMode {
    RAPIDA,
    GUIDATA,
}

/** Campi scheda CIFS — ordine form Connection (screenshot PPT V2). */
enum class CifsCopyField {
    NAME,
    STORAGE,
    HOST,
    PORT,
    USERNAME,
    PASSWORD,
    FOLDER,
}

/** Esito prova lettura/scrittura + fascicolo (S6). */
enum class SeatVerificationUi {
    NONE,
    IN_PROGRESS,
    VERIFIED,
    UNREACHABLE,
    FAILED,
}

data class CatalogSeatWizardUiState(
    val step: WizardStep = WizardStep.S0_START,
    val selectedKind: CatalogSeatKind = CatalogSeatKind.LOCAL_DEVICE,
    val setupMode: SetupMode = SetupMode.CREATE,
    val seatConfigured: Boolean = false,
    val seatLabel: String = "",
    /** Nome Catalogo (Avvio procedura). */
    val catalogName: String = CatalogSeat.DEFAULT_CATALOG_NAME,
    /** Modello dispositivo (Avvio procedura). */
    val deviceModel: String = "",
    /** Memoria locale Principale/Secondaria. */
    val memoryLabel: String = CatalogSeat.MEMORY_PRIMARY,
    /** PC/NAS: RAPIDA (default) o GUIDATA. */
    val procedureMode: ProcedureMode = ProcedureMode.RAPIDA,
    val canResumeDraft: Boolean = false,
    val resumeStepLabel: String = "",
    val pendingTreeUri: String? = null,
    val pendingLabel: String = "",
    val busy: Boolean = false,
    val errorMessage: String? = null,
    /** LOCK Catalogo: serve All-files per creare `<Nome>` su root. */
    val needsAllFilesAccess: Boolean = false,
    val completedSeat: CatalogSeat? = null,
    val folderPath: String = WindowsCatalogSetupScript.DEFAULT_FOLDER,
    val shareName: String = WindowsCatalogSetupScript.DEFAULT_SHARE,
    val userName: String = WindowsCatalogSetupScript.DEFAULT_USER,
    /** LOCK #7: disco PC interno (C:) o esterno (lettera scelta). */
    val pcDiskInternal: Boolean = true,
    /** Lettera disco esterno (D–Z), usata solo se [pcDiskInternal] = false. */
    val pcExternalDriveLetter: String = "D",
    val temporaryPassword: String = "",
    val scriptPrepared: Boolean = false,
    val usbCopiedDeclared: Boolean = false,
    val scriptRanDeclared: Boolean = false,
    val downloadsSaved: Boolean = false,
    val usbCopiedTo: String? = null,
    val statusMessage: String? = null,
    val cifsInstalled: Boolean = false,
    val verification: SeatVerificationUi = SeatVerificationUi.NONE,
    /** Dopo Scegli cartella: mostra domanda SI/NO (revisione4). */
    val awaitAccessOutcome: Boolean = false,
    /** Host/User recuperati a «Tutto pronto» (bundle BT / rete). */
    val pcHostIp: String = "",
    val cifsUserQualified: String = "",
    /** Nome PC dal bundle (es. DELLRS), per riepilogo import. */
    val pcComputerName: String = "",
    val setupResultImported: Boolean = false,
    val setupToken: String = "",
    /** Nome file bundle atteso (univoco per sessione). */
    val expectedBundleFileName: String = "",
    /** Ascolto rete in corso (fallback hotspot, non percorso felice). */
    val recoveringPcData: Boolean = false,
    /** Dopo export: UI deve aprire share Bluetooth prima di passare al passo 3. */
    val pendingShareScripts: Boolean = false,
    /** Percorso fisso USB (USB-only). Valori BT restano solo per bozze legacy. */
    val pcLinkMode: PcLinkMode = PcLinkMode.USB,
    /**
     * Porte guida USB (fasi 1–5): true quando la fase è completata.
     * 0=script creati, 1=inviati al PC, 2=script eseguito, 3=DATI_CIFS sul TEL,
     * 4=import OK → poi W2_CIFS_INSTALL (6/1) e W2_CIFS (6/2).
     */
    val guidePhaseDone: List<Boolean> = List(PcSetupGuideContent.PHASE_COUNT) { false },
    /** Ascolto MediaStore/LAN per DATI_CIFS.json. */
    val listeningForBundle: Boolean = false,
    /** File rilevato (non ancora applicato con «Usa questi dati»). */
    val bundleDetected: Boolean = false,
    /**
     * LOCK F3: profilo Device Registry noto per Setup PC/NAS
     * (null = flusso nuovo / procedura completa).
     */
    val knownDeviceProfile: DeviceProfile? = null,
    /** S1: probe sede sulla landing Stato sede. */
    val seatReachability: CatalogSeatReachability = CatalogSeatReachability.UNKNOWN,
    /** S1: riga dettaglio stile CatalogSeatRowFormatter. */
    val seatDetailLine: String = "",
)

/**
 * Passi Wizard — filiera PC allineata al PPT (passi 0–5).
 * Enum legacy restano per bozze vecchie e si rimappano in [normalizeLegacyStep].
 */
enum class WizardStep {
    S0_START,
    /**
     * S1: sede già configurata — Online/Offline, Esc / Cambia sede / Ripeti cartella.
     * Mai USB come prima schermata.
     */
    SEAT_STATUS,
    /** Passo 0 — Dove tenere il Catalogo (menu a tendina). */
    INTRO,
    W1_CONFIRM,
    /** Domanda contestuale: share già pronta? (F3) — prima dei passi 1–4. */
    PC_SHARE_READY,
    /**
     * LOCK F3: PC/NAS già censito → Scegli cartella senza rifare CIFS/script.
     * Secondaria: Nuovo → procedura attuale.
     */
    DEVICE_KNOWN,
    /** Passo 1 — Verifica disponibilità. */
    PC_AVAILABILITY,
    /** Collegamento fisico USB (ex scelta ramo BT; ora solo USB). */
    PC_LINK_MODE,
    /** Guida USB: fasi 1–5 (Pronto/Fatto) + checkpoint import. */
    PC_GUIDE,
    /** Passo 2 — Bluetooth + preparazione/invio CONFIGURA + sup. (legacy → PC_GUIDE) */
    PC_USB_PREPARE,
    /** Passo 3 — File sul Desktop del PC (dopo ricezione BT). (legacy → PC_GUIDE) */
    PC_COPY_FILES,
    /** Passo 4 — Avvio script (doppio clic + UAC + Tutto pronto). (legacy → PC_GUIDE) */
    PC_RUN_SCRIPT,
    /** Import DATI_CIFS.json (ex 4b). */
    PC_BT_DOWNLOAD_BUNDLE,
    /** Fase 6/1 — Installa/Apri CIFS Documents Provider. */
    W2_CIFS_INSTALL,
    /** Fase 6/2 — Copia campi CIFS (sola lettura) + Attiva Catalogo. */
    W2_CIFS,
    W2_PICK,
    W3_GUIDE,
    W4_GUIDE,
    DONE,
    // --- legacy (bozze pre-0.16.36) ---
    @Deprecated("legacy") W2_CHOICE,
    @Deprecated("legacy") W2_ROUTINE_PARAMS,
    @Deprecated("legacy") W2_ROUTINE_READY,
    @Deprecated("legacy") W2_SCRIPT_FIND,
    @Deprecated("legacy") W2_SCRIPT_LAUNCH,
    @Deprecated("legacy") W2_SCRIPT_RESULT,
    @Deprecated("legacy") W2_ROUTINE_CONFIRM,
    @Deprecated("legacy") W2_CIFS_BRIDGE,
    @Deprecated("legacy") W2_SUMMARY,
    @Deprecated("legacy") W2_PREPARE,
    @Deprecated("legacy") W2_CIFS_METHOD,
    @Deprecated("legacy") W2_HELP,
    @Deprecated("legacy") W2_PASSWORD_HELP,
}

class CatalogSeatWizardViewModel(
    private val catalogFacade: CatalogFacade,
    private val appContext: Context,
    private val exporter: WindowsSetupScriptExporter = WindowsSetupScriptExporter(appContext),
    private val draftStore: WizardDraftStore = WizardDraftStore(appContext),
) : ViewModel() {
    private val _state = MutableStateFlow(CatalogSeatWizardUiState())
    val state: StateFlow<CatalogSeatWizardUiState> = _state.asStateFlow()

    private var lastExport: WindowsSetupExportResult? = null
    /** Ascolto LAN già dal Passo 4 (mentre CONFIGURA gira sul PC). */
    private var lanCancel: AtomicBoolean? = null
    private val cachedLan = AtomicReference<SetupLanAnnounce.Payload?>(null)
    private var lanJob: Job? = null
    private var bundleWatchJob: Job? = null
    private var detectedBundle: SetupCifsBundle? = null

    init {
        refreshCifsInstalled()
        loadEntryState()
    }

    override fun onCleared() {
        stopBackgroundLanListen()
        stopBundleWatch()
        super.onCleared()
    }

    private fun loadEntryState() {
        val seat = catalogFacade.catalogSeat()
        var draft = draftStore.load()
        // LOCK F3: con sede PC/NAS già attiva, non riproporre bozze USB/script lunghe.
        if (draft != null &&
            seat.isConfigured &&
            (seat.kind == CatalogSeatKind.PC_NOTEBOOK || seat.kind == CatalogSeatKind.NETWORK_NAS) &&
            isLongSetupDraftStep(draft.stepName)
        ) {
            draftStore.clear()
            draft = null
        }
        val canResume = draft != null &&
            draft.stepName != WizardStep.S0_START.name &&
            draft.stepName != WizardStep.DONE.name
        val resumeStep = if (canResume) {
            runCatching { WizardStep.valueOf(draft!!.stepName) }.getOrNull()
        } else {
            null
        }
        if (seat.isConfigured && seat.kind == CatalogSeatKind.PC_NOTEBOOK) {
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcCatalogShare(seat.effectiveCatalogName)
        }
        val draftFolder = draft?.folderPath ?: WindowsCatalogSetupScript.DEFAULT_FOLDER
        val draftShare = draft?.shareName ?: WindowsCatalogSetupScript.DEFAULT_SHARE
        if (draftShare.isNotBlank()) {
            com.renatizzi.photovideomanager.data.storage.SafPathLabels
                .rememberPcCatalogShare(draftShare)
        }
        val letterFromPath = draftFolder.trim().take(1).uppercase()
        val diskInternal = letterFromPath.isEmpty() || letterFromPath == "C"
        _state.update {
            it.copy(
                step = SetupSeatStatusSteps.entryStep(seat.isConfigured),
                seatConfigured = seat.isConfigured,
                seatLabel = seat.displayLabel,
                seatReachability = if (seat.isConfigured) {
                    CatalogSeatReachability.UNKNOWN
                } else {
                    CatalogSeatReachability.NOT_CONFIGURED
                },
                seatDetailLine = "",
                catalogName = if (seat.isConfigured) {
                    seat.effectiveCatalogName
                } else {
                    CatalogSeat.DEFAULT_CATALOG_NAME
                },
                deviceModel = seat.deviceModel.ifBlank {
                    if (seat.isConfigured) {
                        CatalogSeatKindLabels.shortDevice(seat.kind)
                    } else {
                        suggestedDeviceModel()
                    }
                },
                memoryLabel = seat.memoryLabel.ifBlank { CatalogSeat.MEMORY_PRIMARY },
                procedureMode = ProcedureMode.RAPIDA,
                canResumeDraft = canResume && resumeStep != null,
                resumeStepLabel = resumeStep?.let { s -> humanStepLabel(s) }.orEmpty(),
                selectedKind = if (seat.isConfigured) seat.kind else CatalogSeatKind.LOCAL_DEVICE,
                setupMode = if (seat.isConfigured) SetupMode.MODIFY else SetupMode.CREATE,
                folderPath = draftFolder,
                shareName = draftShare,
                userName = draft?.userName ?: WindowsCatalogSetupScript.DEFAULT_USER,
                pcDiskInternal = diskInternal,
                pcExternalDriveLetter = if (diskInternal) "D" else letterFromPath.ifBlank { "D" },
                scriptPrepared = draft?.scriptPrepared == true,
                usbCopiedDeclared = draft?.usbCopiedDeclared == true,
                scriptRanDeclared = draft?.scriptRanDeclared == true,
                knownDeviceProfile = null,
            )
        }
        if (seat.isConfigured) {
            refreshConfiguredSeatStatus()
        }
    }

    /** Passi della procedura lunga PC/USB/CIFS (non DEVICE_KNOWN). */
    private fun isLongSetupDraftStep(stepName: String): Boolean {
        val step = runCatching { WizardStep.valueOf(stepName) }.getOrNull() ?: return false
        return when (normalizeLegacyStep(step)) {
            WizardStep.DEVICE_KNOWN,
            WizardStep.S0_START,
            WizardStep.SEAT_STATUS,
            WizardStep.DONE,
            WizardStep.W1_CONFIRM,
            WizardStep.W3_GUIDE,
            WizardStep.INTRO,
            WizardStep.PC_SHARE_READY,
            -> false
            else -> true
        }
    }

    /** Compat: avvia da landing già su S0 (Avvio procedura). */
    fun startCreate() {
        draftStore.clear()
        _state.update {
            it.copy(
                setupMode = SetupMode.CREATE,
                step = WizardStep.S0_START,
                selectedKind = CatalogSeatKind.LOCAL_DEVICE,
                catalogName = CatalogSeat.DEFAULT_CATALOG_NAME,
                deviceModel = suggestedDeviceModel(),
                memoryLabel = CatalogSeat.MEMORY_PRIMARY,
                procedureMode = ProcedureMode.RAPIDA,
                completedSeat = null,
                errorMessage = null,
                statusMessage = null,
                canResumeDraft = false,
                scriptPrepared = false,
                usbCopiedDeclared = false,
                scriptRanDeclared = false,
                temporaryPassword = "",
                folderPath = WindowsCatalogSetupScript.DEFAULT_FOLDER,
                shareName = WindowsCatalogSetupScript.DEFAULT_SHARE,
            )
        }
    }

    fun startModify() {
        val seat = catalogFacade.catalogSeat()
        _state.update {
            it.copy(
                setupMode = SetupMode.MODIFY,
                step = WizardStep.S0_START,
                selectedKind = if (seat.kind != CatalogSeatKind.NONE) seat.kind else CatalogSeatKind.LOCAL_DEVICE,
                catalogName = seat.effectiveCatalogName,
                deviceModel = seat.deviceModel,
                memoryLabel = seat.memoryLabel.ifBlank { CatalogSeat.MEMORY_PRIMARY },
                procedureMode = ProcedureMode.RAPIDA,
                completedSeat = null,
                errorMessage = null,
                statusMessage = null,
                canResumeDraft = false,
            )
        }
    }

    fun updateCatalogName(name: String) {
        _state.update { it.copy(catalogName = name, errorMessage = null) }
    }

    fun updateDeviceModel(model: String) {
        _state.update { it.copy(deviceModel = model, errorMessage = null) }
    }

    fun updateMemoryLabel(label: String) {
        _state.update { it.copy(memoryLabel = label, errorMessage = null) }
    }

    fun selectProcedureMode(mode: ProcedureMode) {
        _state.update { it.copy(procedureMode = mode, errorMessage = null) }
    }

    fun resumeDraft() {
        val draft = draftStore.load() ?: return
        val rawStep = runCatching { WizardStep.valueOf(draft.stepName) }.getOrNull() ?: return
        val step = normalizeLegacyStep(rawStep)
        val kind = runCatching { CatalogSeatKind.valueOf(draft.selectedKindName) }
            .getOrDefault(CatalogSeatKind.PC_NOTEBOOK)
        val mode = if (draft.setupMode == WizardDraftStore.MODE_MODIFY) {
            SetupMode.MODIFY
        } else {
            SetupMode.CREATE
        }
        if (step == WizardStep.W2_CIFS ||
            step == WizardStep.W2_CIFS_INSTALL ||
            step == WizardStep.W2_PICK ||
            step == WizardStep.W4_GUIDE
        ) {
            refreshCifsInstalled()
        }
        // LOCK F3: ripristina profilo noto se la bozza è sul ramo DEVICE_KNOWN.
        val seatNow = catalogFacade.catalogSeat()
        val profiles = catalogFacade.listDeviceProfiles()
        val knownOnResume = if (step == WizardStep.DEVICE_KNOWN) {
            when (kind) {
                CatalogSeatKind.PC_NOTEBOOK ->
                    AcquisisciKnownDevices.knownForSetup(
                        profiles,
                        DeviceKind.PC_WINDOWS,
                        seatNow,
                    )
                CatalogSeatKind.NETWORK_NAS ->
                    AcquisisciKnownDevices.knownForSetup(profiles, DeviceKind.NAS, seatNow)
                else -> null
            }
        } else {
            null
        }
        _state.update {
            it.copy(
                step = step,
                setupMode = mode,
                selectedKind = kind,
                pcLinkMode = PcLinkMode.USB,
                folderPath = draft.folderPath,
                shareName = draft.shareName,
                userName = draft.userName,
                scriptPrepared = draft.scriptPrepared,
                usbCopiedDeclared = draft.usbCopiedDeclared,
                scriptRanDeclared = draft.scriptRanDeclared,
                setupToken = draft.setupToken,
                pcHostIp = draft.pcHostIp,
                cifsUserQualified = draft.cifsUserQualified,
                setupResultImported = draft.pcHostIp.isNotBlank() || draft.cifsUserQualified.isNotBlank(),
                knownDeviceProfile = knownOnResume,
                guidePhaseDone = rebuildGuidePhaseDone(
                    scriptPrepared = draft.scriptPrepared,
                    usbCopiedDeclared = draft.usbCopiedDeclared,
                    scriptRanDeclared = draft.scriptRanDeclared,
                    setupResultImported = draft.pcHostIp.isNotBlank() ||
                        draft.cifsUserQualified.isNotBlank(),
                ),
                canResumeDraft = false,
                errorMessage = null,
                statusMessage = null,
                completedSeat = null,
            )
        }
        val needLan = draft.setupToken.isNotBlank() &&
            draft.pcHostIp.isBlank() &&
            (
                step == WizardStep.PC_RUN_SCRIPT ||
                    step == WizardStep.PC_GUIDE ||
                    step == WizardStep.W2_CIFS ||
                    step == WizardStep.W2_CIFS_INSTALL ||
                    step == WizardStep.W2_PICK
                )
        if (needLan) startBackgroundLanListen()
    }

    fun discardDraftAndStayOnS0() {
        draftStore.clear()
        loadEntryState()
        _state.update { it.copy(canResumeDraft = false, errorMessage = null) }
        resetProcedureTracking(keepIdentity = true)
    }

    /**
     * Annulla procedura (opzione B): azzera checkpoint/tracciamento e torna ad Avvio.
     * Non naviga a ritroso tra le fasi. I file già su Download/Desktop restano sul filesystem.
     */
    fun annullaProceduraToAvvio() {
        stopBackgroundLanListen()
        stopBundleWatch()
        draftStore.clear()
        resetProcedureTracking(keepIdentity = true)
        _state.update {
            it.copy(
                step = WizardStep.S0_START,
                canResumeDraft = false,
                resumeStepLabel = "",
                errorMessage = null,
                statusMessage = null,
                completedSeat = null,
                busy = false,
            )
        }
    }

    /** Checkpoint e stato USB: solo monitoraggio/avanzamento, non Indietro. */
    private fun resetProcedureTracking(keepIdentity: Boolean) {
        val identity = _state.value
        _state.update {
            it.copy(
                guidePhaseDone = List(PcSetupGuideContent.PHASE_COUNT) { false },
                scriptPrepared = false,
                usbCopiedDeclared = false,
                scriptRanDeclared = false,
                downloadsSaved = false,
                usbCopiedTo = null,
                setupResultImported = false,
                temporaryPassword = "",
                pcHostIp = "",
                cifsUserQualified = "",
                pcComputerName = "",
                setupToken = "",
                expectedBundleFileName = "",
                recoveringPcData = false,
                pendingShareScripts = false,
                listeningForBundle = false,
                bundleDetected = false,
                verification = SeatVerificationUi.NONE,
                awaitAccessOutcome = false,
                pendingTreeUri = null,
                pendingLabel = "",
                folderPath = WindowsCatalogSetupScript.DEFAULT_FOLDER,
                shareName = WindowsCatalogSetupScript.DEFAULT_SHARE,
                userName = WindowsCatalogSetupScript.DEFAULT_USER,
                pcLinkMode = PcLinkMode.USB,
                catalogName = if (keepIdentity) identity.catalogName else CatalogSeat.DEFAULT_CATALOG_NAME,
                selectedKind = if (keepIdentity) identity.selectedKind else CatalogSeatKind.LOCAL_DEVICE,
                deviceModel = if (keepIdentity) identity.deviceModel else suggestedDeviceModel(),
            )
        }
    }

    fun selectKind(kind: CatalogSeatKind) {
        _state.update { it.copy(selectedKind = kind, errorMessage = null) }
        persistDraft()
    }

    fun goIntro() {
        _state.update {
            it.copy(
                step = WizardStep.INTRO,
                errorMessage = null,
                completedSeat = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    fun goS0() {
        loadEntryState()
    }

    /**
     * CONTINUA da Avvio procedura: nome + dispositivo + modello → ramo locale/cloud/PC/NAS.
     * Salta INTRO (scelta dispositivo già fatta in landing).
     */
    fun continuaFromAvvio() {
        val current = _state.value
        val name = current.catalogName.trim().ifBlank { CatalogSeat.DEFAULT_CATALOG_NAME }
        val kind = current.selectedKind
        if (kind == CatalogSeatKind.NONE) {
            _state.update { it.copy(errorMessage = "Seleziona un dispositivo") }
            return
        }
        val model = current.deviceModel.trim().ifBlank {
            suggestedDeviceModel()
        }
        // LOCK test telefono #5/#7: nome Catalogo = share/CIFS; disco interno o esterno.
        val shareName: String
        val userName: String
        val folderPath: String
        if (kind == CatalogSeatKind.PC_NOTEBOOK) {
            // Un solo nome: Catalogo = share = account Windows = Name/Folder CIFS.
            val nameErr = WindowsCatalogSetupScript.validateCatalogNameForPc(name)
            if (nameErr != null) {
                _state.update {
                    it.copy(
                        errorMessage = "Nome Catalogo non valido per PC/CIFS: " +
                            "3–20 caratteri, inizia con una lettera, solo lettere/numeri/_/- " +
                            "(niente spazi, @, *, punti, accenti; es. MyMedia, FotoCasa).",
                    )
                }
                return
            }
            val letter = if (current.pcDiskInternal) {
                "C"
            } else {
                current.pcExternalDriveLetter.trim().uppercase().take(1).ifBlank { "D" }
            }
            if (!letter.matches(Regex("[A-Z]"))) {
                _state.update { it.copy(errorMessage = "Seleziona la lettera del disco esterno") }
                return
            }
            shareName = name
            userName = name
            folderPath = "$letter:\\$name"
            val pathErr = WindowsCatalogSetupScript.validateFolderPath(
                folderPath,
                requireDriveC = false,
            )
            if (pathErr != null) {
                _state.update { it.copy(errorMessage = pathErr) }
                return
            }
            com.renatizzi.photovideomanager.data.storage.SafPathLabels.rememberPcCatalogShare(shareName)
        } else {
            shareName = current.shareName
            userName = current.userName
            folderPath = current.folderPath
        }
        // LOCK F3: registry + fallback sede già PC/NAS (es. TEST su C:\ già attivo).
        val seatNow = catalogFacade.catalogSeat()
        val profiles = catalogFacade.listDeviceProfiles()
        val known = when (kind) {
            CatalogSeatKind.PC_NOTEBOOK ->
                AcquisisciKnownDevices.knownForSetup(profiles, DeviceKind.PC_WINDOWS, seatNow)
            CatalogSeatKind.NETWORK_NAS ->
                AcquisisciKnownDevices.knownForSetup(profiles, DeviceKind.NAS, seatNow)
            else -> null
        }
        val step = SetupKnownDeviceSteps.entryAfterAvvio(kind, known != null)
        draftStore.clear()
        _state.update {
            it.copy(
                catalogName = name,
                deviceModel = model,
                folderPath = folderPath,
                shareName = shareName,
                userName = userName,
                step = step,
                knownDeviceProfile = known,
                errorMessage = null,
                statusMessage = null,
                completedSeat = null,
                canResumeDraft = false,
                procedureMode = ProcedureMode.GUIDATA,
            )
        }
        persistDraft()
    }

    /** LOCK F3: ramo «Nuovo PC/NAS» — procedura Setup attuale. */
    fun onKnownDeviceNewProcedure() {
        val kind = _state.value.selectedKind
        _state.update {
            it.copy(
                step = SetupKnownDeviceSteps.newProcedureStep(kind),
                knownDeviceProfile = null,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    /** S1: probe Online/Offline sulla landing Stato sede. */
    fun refreshConfiguredSeatStatus() {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, errorMessage = null) }
            val status = runCatching { catalogFacade.catalogSeatStatus() }
                .getOrElse {
                    CatalogSeatStatus(
                        seat = catalogFacade.catalogSeat(),
                        reachability = CatalogSeatReachability.UNKNOWN,
                    )
                }
            _state.update {
                it.copy(
                    busy = false,
                    seatConfigured = status.configured,
                    seatLabel = status.seat.displayLabel,
                    seatReachability = status.reachability,
                    seatDetailLine = CatalogSeatRowFormatter.detailLine(status),
                    selectedKind = if (status.seat.kind != CatalogSeatKind.NONE) {
                        status.seat.kind
                    } else {
                        it.selectedKind
                    },
                    catalogName = status.seat.effectiveCatalogName.ifBlank { it.catalogName },
                )
            }
        }
    }

    /** S1: da Stato sede → ripeti scelta cartella (ramo corto noto se possibile). */
    fun onSeatStatusRepeatFolder() {
        val current = _state.value
        val kind = current.selectedKind
        val seatNow = catalogFacade.catalogSeat()
        val profiles = catalogFacade.listDeviceProfiles()
        val known = when (kind) {
            CatalogSeatKind.PC_NOTEBOOK ->
                AcquisisciKnownDevices.knownForSetup(profiles, DeviceKind.PC_WINDOWS, seatNow)
            CatalogSeatKind.NETWORK_NAS ->
                AcquisisciKnownDevices.knownForSetup(profiles, DeviceKind.NAS, seatNow)
            else -> null
        }
        val step = SetupSeatStatusSteps.repeatFolderStep(kind, known != null)
        _state.update {
            it.copy(
                step = step,
                knownDeviceProfile = known,
                setupMode = SetupMode.MODIFY,
                errorMessage = null,
                statusMessage = null,
                completedSeat = null,
            )
        }
        persistDraft()
    }

    /** S1: Cambia sede → Avvio procedura (CREATE). */
    fun onSeatStatusChangeSeat() {
        startCreate()
    }

    fun updatePcDiskInternal(internal: Boolean) {
        _state.update {
            it.copy(
                pcDiskInternal = internal,
                errorMessage = null,
                scriptPrepared = false,
            )
        }
    }

    fun updatePcExternalDriveLetter(letter: String) {
        val L = letter.trim().uppercase().take(1)
        _state.update {
            it.copy(
                pcExternalDriveLetter = L.ifBlank { it.pcExternalDriveLetter },
                errorMessage = null,
                scriptPrepared = false,
            )
        }
    }

    /** Compat: INTRO legacy (bozze) → stesso routing di Avvio. */
    fun avantiFromIntro() {
        continuaFromAvvio()
    }

    /** RAPIDA: subito a CIFS + pick (PC e NAS). */
    fun onPcShareAlreadyReady() {
        refreshCifsInstalled()
        _state.update {
            it.copy(
                procedureMode = ProcedureMode.RAPIDA,
                step = WizardStep.W2_CIFS,
                recoveringPcData = false,
                errorMessage = null,
                statusMessage = "Inserisci Host (IP) a mano e copia i dati in CIFS, poi scegli la cartella.",
            )
        }
        persistDraft()
    }

    /** GUIDATA: PC → passi 1–4; NAS → guida NAS poi CIFS. */
    fun onPcShareNeedsPrepare() {
        val kind = _state.value.selectedKind
        val step = when (kind) {
            CatalogSeatKind.NETWORK_NAS -> WizardStep.W4_GUIDE
            else -> WizardStep.PC_AVAILABILITY
        }
        _state.update {
            it.copy(
                procedureMode = ProcedureMode.GUIDATA,
                step = step,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    /** Avvia dalla combo RAPIDA/GUIDATA su PC_SHARE_READY. */
    fun avviaProcedure() {
        when (_state.value.procedureMode) {
            ProcedureMode.RAPIDA -> onPcShareAlreadyReady()
            ProcedureMode.GUIDATA -> onPcShareNeedsPrepare()
        }
    }

    /** Passo 1 → collegamento fisico USB. */
    fun confirmAvailabilityChecked() {
        _state.update {
            it.copy(
                step = WizardStep.PC_LINK_MODE,
                pcLinkMode = PcLinkMode.USB,
                guidePhaseDone = List(PcSetupGuideContent.PHASE_COUNT) { false },
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    fun selectPcLinkMode(@Suppress("UNUSED_PARAMETER") mode: PcLinkMode) {
        // USB-only: ignora rami BT; forza USB.
        _state.update {
            it.copy(
                pcLinkMode = PcLinkMode.USB,
                guidePhaseDone = List(PcSetupGuideContent.PHASE_COUNT) { false },
                errorMessage = null,
            )
        }
        persistDraft()
    }

    /** USB collegato → guida fasi 1–5. */
    fun confirmPcLinkMode() {
        _state.update {
            it.copy(
                step = WizardStep.PC_GUIDE,
                pcLinkMode = PcLinkMode.USB,
                guidePhaseDone = List(PcSetupGuideContent.PHASE_COUNT) { false },
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    /**
     * CTA fasi guida USB.
     * 0 = Pronto (crea script) · 1 = Fatto invio · 2 = Fatto script ·
     * 3 = Fatto invio DATI_CIFS · 4 = Fatto dopo import.
     */
    fun confirmGuidePhase(index: Int) {
        if (index !in 0 until PcSetupGuideContent.PHASE_COUNT) return
        val current = _state.value
        when (index) {
            0 -> {
                if (!current.scriptPrepared || !current.downloadsSaved) {
                    prepareWindowsScript(shareAfterExport = false)
                } else {
                    markGuidePhaseDone(0)
                }
            }
            1 -> markGuidePhaseDone(1)
            2 -> {
                markGuidePhaseDone(2)
                _state.update {
                    it.copy(
                        statusMessage = "In attesa di DATI_CIFS.json in Download",
                        errorMessage = null,
                        listeningForBundle = true,
                    )
                }
                startBundleWatch()
            }
            3 -> {
                markGuidePhaseDone(3)
                _state.update {
                    it.copy(
                        listeningForBundle = true,
                        statusMessage = "Cerca DATI_CIFS.json in Download…",
                        errorMessage = null,
                    )
                }
                startBundleWatch()
            }
            4 -> confirmPcGuide()
        }
    }

    /** Compat: avvia ascolto (legacy call sites). */
    fun openScriptInstructions() {
        markGuidePhaseDone(0)
        markGuidePhaseDone(1)
        markGuidePhaseDone(2)
        _state.update {
            it.copy(
                statusMessage = "In attesa di DATI_CIFS.json in Download",
                errorMessage = null,
                listeningForBundle = true,
            )
        }
        startBundleWatch()
        persistDraft()
    }

    private fun markGuidePhaseDone(index: Int) {
        _state.update { s ->
            val next = s.guidePhaseDone.toMutableList()
            if (index in next.indices) next[index] = true
            s.copy(
                guidePhaseDone = next,
                usbCopiedDeclared = next.getOrElse(1) { false },
                scriptRanDeclared = next.getOrElse(2) { false },
                // LOCK UX: non riportare lo status della fase precedente (es. Fase 2 in Fase 3).
                statusMessage = null,
                errorMessage = null,
            )
        }
        persistDraft()
    }

    /** Ricostruisce le porte fase 1–5 da bozza (guidePhaseDone non era persistito). */
    private fun rebuildGuidePhaseDone(
        scriptPrepared: Boolean,
        usbCopiedDeclared: Boolean,
        scriptRanDeclared: Boolean,
        setupResultImported: Boolean,
    ): List<Boolean> {
        // Se import OK, le fasi 1–4 si considerano già fatte (bozza ripresa a metà).
        val p0 = scriptPrepared || setupResultImported
        val p1 = usbCopiedDeclared || setupResultImported
        val p2 = scriptRanDeclared || setupResultImported
        val p3 = setupResultImported
        val p4 = false // Fase 5 Fatto porta a 6/1; in bozza resta da riconfermare se già su CIFS
        return listOf(p0, p1, p2, p3, p4)
    }

    /** Dopo import OK: Fase 6/1 (Installa/Apri CIFS). */
    fun confirmPcGuide() {
        val s = _state.value
        if (!s.setupResultImported) {
            _state.update {
                it.copy(errorMessage = UsbSetupCheckpointMessages.IMPORT_KO)
            }
            return
        }
        if (!s.guidePhaseDone.getOrElse(3) { false }) {
            markGuidePhaseDone(3)
        }
        markGuidePhaseDone(4)
        stopBundleWatch()
        // Sessione: DATI_CIFS non serve più — secondo scrub (MTP a volte tiene pending).
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { exporter.scrubSessionDatiCifsNow() }
        }
        _state.update {
            it.copy(
                step = WizardStep.W2_CIFS_INSTALL,
                listeningForBundle = false,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    /** Fase 6/1 → 6/2 dopo checkpoint app CIFS presente. */
    fun confirmCifsInstallStep() {
        refreshCifsInstalled()
        val installed = _state.value.cifsInstalled
        if (!installed) {
            _state.update {
                it.copy(errorMessage = UsbSetupCheckpointMessages.CIFS_APP_KO)
            }
            return
        }
        // Terzo scrub: a questo punto la sessione non riapre DATI_CIFS.
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { exporter.scrubSessionDatiCifsNow() }
        }
        _state.update {
            it.copy(
                step = WizardStep.W2_CIFS,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    fun retryBundleDetection() {
        detectedBundle = null
        _state.update {
            it.copy(
                bundleDetected = false,
                errorMessage = null,
                statusMessage = "In attesa dei dati dal PC",
                listeningForBundle = true,
            )
        }
        startBundleWatch()
    }

    fun useDetectedBundle() {
        val bundle = detectedBundle
        if (bundle == null || !bundle.isComplete) {
            _state.update {
                it.copy(
                    errorMessage = "Qualcosa è andata storta. Riprova",
                    bundleDetected = false,
                )
            }
            retryBundleDetection()
            return
        }
        cachedLan.set(SetupLanAnnounce.mergePayloads(cachedLan.get(), bundle.toLanPayload()))
        applyLanPayload(bundle.toLanPayload())
        stopBackgroundLanListen()
        stopBundleWatch()
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { exporter.scrubAfterSuccessfulImport() }
        }
        // Fase 5 resta attiva: Fatto (checkpoint) porta a 6/1.
        _state.update {
            it.copy(
                busy = false,
                recoveringPcData = false,
                setupResultImported = true,
                bundleDetected = true,
                listeningForBundle = false,
                pcComputerName = bundle.computerName.ifBlank { it.pcComputerName },
                statusMessage = "Import riuscito — tocca Fatto per continuare",
                errorMessage = null,
            )
        }
        persistDraft()
    }

    private fun startBundleWatch() {
        bundleWatchJob?.cancel()
        bundleWatchJob = viewModelScope.launch {
            _state.update { it.copy(listeningForBundle = true) }
            while (isActive && !_state.value.setupResultImported) {
                val token = _state.value.setupToken
                val found = withContext(Dispatchers.IO) {
                    runCatching { exporter.findCifsBundle(token) }.getOrNull()
                }
                if (found != null && found.isComplete) {
                    detectedBundle = found
                    _state.update {
                        it.copy(
                            bundleDetected = true,
                            listeningForBundle = true,
                            statusMessage = "DATI_CIFS.json trovato — tocca Importa Dati CIFS",
                            errorMessage = null,
                        )
                    }
                    break
                }
                // LAN silenziosa in parallelo (stesso Wi‑Fi).
                if (token.isNotBlank() && lanJob?.isActive != true) {
                    startBackgroundLanListen()
                }
                val lan = cachedLan.get()
                if (lan != null &&
                    lan.token == token &&
                    SetupLanAnnounce.isIpv4(lan.hostForCifs) &&
                    lan.password.isNotBlank()
                ) {
                    val fromLan = SetupCifsBundle.fromPayload(lan)
                    if (fromLan.isComplete) {
                        detectedBundle = fromLan
                        _state.update {
                            it.copy(
                                bundleDetected = true,
                                statusMessage = "Dati CIFS ricevuti",
                                errorMessage = null,
                            )
                        }
                        break
                    }
                }
                delay(2500)
            }
        }
    }

    private fun stopBundleWatch() {
        bundleWatchJob?.cancel()
        bundleWatchJob = null
    }

    /** USB-only: esporta CONFIGURA/sup in Download (niente share BT). */
    fun confirmUsbAndPrepareFiles() {
        prepareWindowsScript(shareAfterExport = false)
    }

    fun confirmBtAndPrepareFiles() = confirmUsbAndPrepareFiles()

    /** Chiamato dalla UI dopo aver lanciato (o scartato) il chooser Bluetooth. */
    fun onShareScriptsHandled() {
        val prepared = _state.value.scriptPrepared
        _state.update {
            if (!prepared) {
                it.copy(pendingShareScripts = false)
            } else {
                val onGuide = it.step == WizardStep.PC_GUIDE ||
                    it.step == WizardStep.PC_USB_PREPARE
                if (onGuide) {
                    val next = it.guidePhaseDone.toMutableList()
                    if (next.isNotEmpty()) next[0] = true
                    it.copy(
                        pendingShareScripts = false,
                        step = WizardStep.PC_GUIDE,
                        guidePhaseDone = next,
                        usbCopiedDeclared = true,
                        statusMessage =
                            "Set inviato dal Telefono. Sul PC: cartella di ricezione → copia sul Desktop " +
                                "(o avvia CONFIGURA da lì). Poi apri le istruzioni script.",
                        errorMessage = null,
                    )
                } else {
                    it.copy(
                        pendingShareScripts = false,
                        step = WizardStep.PC_COPY_FILES,
                        statusMessage =
                            "Set inviato. Sul PC copia i file sul Desktop (overwrite).",
                        errorMessage = null,
                    )
                }
            }
        }
        persistDraft()
        if (prepared &&
            (_state.value.step == WizardStep.PC_GUIDE ||
                _state.value.step == WizardStep.PC_USB_PREPARE)
        ) {
            // Non avviare ancora l’ascolto: l’utente apre le istruzioni script (porta Fase 2).
        }
    }

    fun consumePendingShareScripts() {
        _state.update { it.copy(pendingShareScripts = false) }
    }

    /** Passo 3 → 4. Checkpoint: script inviato e sul Desktop. */
    fun confirmCopyChecked() {
        if (!_state.value.scriptPrepared) {
            _state.update {
                it.copy(
                    errorMessage =
                        "Prima invia i file via Bluetooth (passo precedente): CONFIGURA e sup devono essere sul Desktop del PC.",
                )
            }
            return
        }
        _state.update {
            it.copy(
                usbCopiedDeclared = true,
                step = WizardStep.PC_RUN_SCRIPT,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
        // Nessun ascolto LAN qui: il bundle torna al passo 4b via Bluetooth (sequenza sincrona).
    }

    private fun startBackgroundLanListen() {
        val token = _state.value.setupToken.trim()
        if (token.isBlank()) return
        stopBackgroundLanListen()
        val cancel = AtomicBoolean(false)
        lanCancel = cancel
        lanJob = viewModelScope.launch(Dispatchers.IO) {
            // Continua finché non abbiamo IPv4 + utente (non fermarsi al solo User).
            while (isActive && !cancel.get() && cachedLan.get()?.isComplete != true) {
                val payload = runCatching {
                    SetupLanAnnounce.discover(
                        context = appContext,
                        expectedToken = token,
                        cancelled = cancel,
                        discoverMs = 45_000L,
                    )
                }.getOrNull()
                if (payload != null) {
                    val merged = SetupLanAnnounce.mergePayloads(cachedLan.get(), payload)
                    cachedLan.set(merged)
                    withContext(Dispatchers.Main.immediate) {
                        applyLanPayload(merged)
                    }
                    if (merged.isComplete) return@launch
                }
                if (cancel.get()) break
                delay(500)
            }
        }
    }

    private fun stopBackgroundLanListen() {
        lanCancel?.set(true)
        lanCancel = null
        lanJob?.cancel()
        lanJob = null
    }

    fun goStep(step: WizardStep) {
        val target = normalizeLegacyStep(step)
        if (target == WizardStep.W2_CIFS ||
            target == WizardStep.W2_CIFS_INSTALL ||
            target == WizardStep.W2_PICK ||
            target == WizardStep.W4_GUIDE
        ) {
            refreshCifsInstalled()
        }
        _state.update {
            it.copy(
                step = target,
                pcLinkMode = PcLinkMode.USB,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    @Suppress("DEPRECATION")
    fun normalizeLegacyStep(step: WizardStep): WizardStep = when (step) {
        WizardStep.W2_CHOICE,
        WizardStep.W2_ROUTINE_PARAMS,
        -> WizardStep.PC_AVAILABILITY
        WizardStep.PC_USB_PREPARE,
        WizardStep.PC_COPY_FILES,
        WizardStep.PC_RUN_SCRIPT,
        WizardStep.W2_ROUTINE_READY,
        WizardStep.W2_SCRIPT_FIND,
        WizardStep.W2_SCRIPT_LAUNCH,
        WizardStep.W2_SCRIPT_RESULT,
        WizardStep.W2_ROUTINE_CONFIRM,
        -> WizardStep.PC_GUIDE
        WizardStep.PC_BT_DOWNLOAD_BUNDLE,
        -> WizardStep.PC_GUIDE
        WizardStep.W2_CIFS_BRIDGE,
        WizardStep.W2_SUMMARY,
        WizardStep.W2_CIFS_METHOD,
        WizardStep.W2_PREPARE,
        WizardStep.W2_HELP,
        WizardStep.W2_PASSWORD_HELP,
        WizardStep.W2_PICK,
        -> WizardStep.W2_CIFS
        else -> step
    }

    private fun persistDraft() {
        val s = _state.value
        // D5: flusso corto locale/cloud (Avvio → cartella → Riepilogo) = pending solo in sessione.
        if (s.step == WizardStep.S0_START ||
            s.step == WizardStep.SEAT_STATUS ||
            s.step == WizardStep.DONE ||
            s.step == WizardStep.W1_CONFIRM ||
            s.step == WizardStep.W3_GUIDE
        ) {
            if (s.step == WizardStep.DONE ||
                s.step == WizardStep.W1_CONFIRM ||
                s.step == WizardStep.W3_GUIDE
            ) {
                draftStore.clear()
            }
            return
        }
        draftStore.save(
            WizardDraftStore.Draft(
                stepName = s.step.name,
                selectedKindName = s.selectedKind.name,
                folderPath = s.folderPath,
                shareName = s.shareName,
                userName = s.userName,
                scriptPrepared = s.scriptPrepared,
                usbCopiedDeclared = s.usbCopiedDeclared,
                scriptRanDeclared = s.scriptRanDeclared,
                setupMode = when (s.setupMode) {
                    SetupMode.MODIFY -> WizardDraftStore.MODE_MODIFY
                    SetupMode.CREATE -> WizardDraftStore.MODE_CREATE
                },
                setupToken = s.setupToken,
                pcHostIp = s.pcHostIp,
                cifsUserQualified = s.cifsUserQualified,
            ),
        )
    }

    private fun humanStepLabel(step: WizardStep): String =
        WizardStepChrome.subtitle(normalizeLegacyStep(step), CatalogSeatKind.PC_NOTEBOOK).text

    /** Solo password, per copia rapida allo step CIFS (usabilità senza tocco script). */
    fun passwordClipboardText(): String = _state.value.temporaryPassword

    fun fieldClipboardText(field: CifsCopyField): String {
        val s = _state.value
        // Solo valori definitivi: niente placeholder Host se bundle assente.
        return when (field) {
            CifsCopyField.NAME -> s.shareName.ifBlank { WindowsCatalogSetupScript.DEFAULT_SHARE }
            CifsCopyField.STORAGE -> SetupCifsBundle.STORAGE_VALUE
            CifsCopyField.HOST -> s.pcHostIp.trim()
            CifsCopyField.PORT -> "445"
            CifsCopyField.USERNAME -> s.cifsUserQualified.trim()
            CifsCopyField.PASSWORD -> s.temporaryPassword
            // Folder CIFS: pin sullo share (= nome Catalogo), non path Windows.
            CifsCopyField.FOLDER -> WindowsCatalogSetupScript.cifsFolderPin(
                s.shareName.ifBlank { s.catalogName.ifBlank { WindowsCatalogSetupScript.DEFAULT_SHARE } },
            )
        }
    }

    val cifsBundleComplete: Boolean
        get() {
            val s = _state.value
            return SetupLanAnnounce.isIpv4(s.pcHostIp) &&
                s.cifsUserQualified.contains('\\') &&
                s.temporaryPassword.isNotBlank() &&
                s.setupResultImported
        }

    /** Riprova ascolto Wi‑Fi (stesso token della sessione). Sempre invocabile (§D / F2). */
    fun retryRecoverPcData() {
        val token = _state.value.setupToken
        if (token.isBlank()) {
            _state.update {
                it.copy(
                    recoveringPcData = false,
                    errorMessage = "Nessun annuncio PC in corso. Digita l'IP del PC nel campo Host " +
                        "(modificabile), oppure torna indietro e completa «Tutto pronto» sul PC.",
                )
            }
            return
        }
        viewModelScope.launch { recoverPcDataAndOpenCifs(token, alreadyOnCifs = true) }
    }

    /** Host CIFS sempre modificabile a mano (§D) — sblocca Attiva anche senza LAN. */
    fun setPcHostIp(value: String) {
        val trimmed = value.trim()
        _state.update {
            it.copy(
                pcHostIp = trimmed,
                setupResultImported = SetupLanAnnounce.isIpv4(trimmed) &&
                    (it.cifsUserQualified.contains('\\') || it.cifsUserQualified.isNotBlank()),
                errorMessage = null,
            )
        }
        persistDraft()
    }

    /**
     * User CIFS editabile se il recupero automatico non arriva:
     * incolla da «Tutto pronto» il valore `COMPUTERNAME\NomeCatalogo`.
     */
    fun setCifsUserQualified(value: String) {
        val trimmed = value.trim()
        _state.update {
            it.copy(
                cifsUserQualified = trimmed,
                setupResultImported = SetupLanAnnounce.isIpv4(it.pcHostIp.trim()) &&
                    trimmed.isNotBlank(),
                errorMessage = null,
            )
        }
        persistDraft()
    }

    private fun applyLanPayload(payload: SetupLanAnnounce.Payload) {
        val ipv4 = payload.hostForCifs // solo IPv4, mai il solo nome PC
        val account = payload.shareName.ifBlank {
            _state.value.userName.ifBlank { WindowsCatalogSetupScript.DEFAULT_USER }
        }
        val user = payload.userQualified.ifBlank {
            if (payload.computerName.isNotBlank()) {
                "${payload.computerName}\\$account"
            } else {
                ""
            }
        }
        _state.update {
            val host = when {
                ipv4.isNotBlank() -> ipv4
                SetupLanAnnounce.isIpv4(it.pcHostIp) -> it.pcHostIp
                else -> "" // non usare DESKTOP-xxx come Host CIFS
            }
            val userOut = user.ifBlank { it.cifsUserQualified }
            val passwordOut = payload.password.ifBlank { it.temporaryPassword }
            val complete = SetupLanAnnounce.isIpv4(host) &&
                userOut.isNotBlank() &&
                passwordOut.isNotBlank()
            val shareOut = payload.shareName.ifBlank { it.shareName }
            if (shareOut.isNotBlank()) {
                com.renatizzi.photovideomanager.data.storage.SafPathLabels
                    .rememberPcCatalogShare(shareOut)
            }
            it.copy(
                cifsUserQualified = userOut,
                pcHostIp = host,
                pcComputerName = payload.computerName.ifBlank { it.pcComputerName },
                temporaryPassword = passwordOut,
                shareName = shareOut,
                // LOCK #5: un solo nome anche dopo import DATI_CIFS (User/Folder/share).
                userName = shareOut.ifBlank { it.userName },
                catalogName = shareOut.ifBlank { it.catalogName },
                setupResultImported = complete,
                recoveringPcData = !complete,
                errorMessage = null,
                statusMessage = when {
                    complete ->
                        "Dati CIFS ricevuti (IP, User, Password): usa Copia su tutti i campi."
                    userOut.isNotBlank() && host.isBlank() ->
                        "Utente ricevuto; manca l'IP — inseriscilo a mano nel campo Host oppure reinvia il bundle."
                    host.isNotBlank() && passwordOut.isBlank() ->
                        "Host ricevuto; manca ancora la password nel bundle dal PC…"
                    else -> null
                },
            )
        }
        persistDraft()
    }

    private fun applySetupResult(result: WindowsSetupResult) {
        val user = WindowsSetupResultParser.resolvedUser(result)
        val ip = result.primaryIpv4
        _state.update {
            it.copy(
                cifsUserQualified = user,
                pcHostIp = ip,
                pcComputerName = result.computerName.ifBlank { it.pcComputerName },
                shareName = result.shareName.ifBlank { it.shareName },
                setupResultImported = SetupLanAnnounce.isIpv4(ip) && user.isNotBlank(),
                recoveringPcData = false,
                errorMessage = if (ip.isBlank()) {
                    "IP non presente nel result: inseriscilo a mano nel campo Host."
                } else {
                    null
                },
                statusMessage = null,
            )
        }
        persistDraft()
    }

    fun refreshCifsInstalled() {
        val installed = NetworkDriveAssistant.isHelperInstalled(appContext)
        _state.update { it.copy(cifsInstalled = installed) }
    }

    /**
     * Passo 4 OK → passo 4b (scarica bundle via BT).
     * Non parte il recupero hotspot come percorso felice (asincrono rispetto al PC).
     */
    fun confirmScriptRanOnPc() {
        viewModelScope.launch {
            runCatching { withContext(Dispatchers.IO) { exporter.scrubDownloadsScripts() } }
            refreshCifsInstalled()
            markGuidePhaseDone(2)
            _state.update {
                it.copy(
                    busy = false,
                    recoveringPcData = false,
                    scriptRanDeclared = true,
                    step = WizardStep.PC_GUIDE,
                    listeningForBundle = true,
                    statusMessage = "In attesa di DATI_CIFS.json in Download",
                    errorMessage = null,
                )
            }
            startBundleWatch()
            persistDraft()
        }
    }

    /** Import bundle JSON ricevuto via Bluetooth (picker file sul telefono). */
    fun importCifsBundleFromUri(uri: android.net.Uri) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            val token = _state.value.setupToken
            val expectedName = _state.value.expectedBundleFileName
                .ifBlank { SetupCifsBundle.bundleFileNameForToken(token) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = appContext.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Impossibile leggere il file")
                    if (SetupCifsBundle.looksLikeSetupResultNotBundle(raw)) {
                        error(
                            "Hai selezionato no_pw.json (senza password). " +
                                "Dal Desktop del PC copia $expectedName in Download del Telefono e seleziona quello.",
                        )
                    }
                    val bundle = SetupCifsBundle.parse(raw, expectedToken = token.ifBlank { null })
                        ?: error(
                            "File non riconosciuto come bundle MediaManager. " +
                                "Serve $expectedName (non no_pw.json).",
                        )
                    if (!bundle.isComplete) {
                        val missing = buildList {
                            if (!SetupLanAnnounce.isIpv4(bundle.hostIp)) add("Host IPv4")
                            if (bundle.userQualified.isBlank()) add("User")
                            if (bundle.password.isBlank()) add("Password")
                        }.joinToString(", ")
                        error(
                            "Bundle incompleto (manca: $missing). " +
                                "Dal Desktop del PC copia di nuovo $expectedName in Download del Telefono.",
                        )
                    }
                    bundle
                }
            }
            result.fold(
                onSuccess = { bundle ->
                    cachedLan.set(
                        SetupLanAnnounce.mergePayloads(cachedLan.get(), bundle.toLanPayload()),
                    )
                    applyLanPayload(bundle.toLanPayload())
                    stopBackgroundLanListen()
                    stopBundleWatch()
                    detectedBundle = bundle
                    // Dopo import OK: elimina CONFIGURA/sup/QRCoder/DATI_CIFS e varianti (1)/(2)
                    // (sia "stem (n).ext" sia "name.ext (n)" da MTP Windows).
                    withContext(Dispatchers.IO) {
                        runCatching { exporter.scrubAfterSuccessfulImport() }
                    }
                    _state.update {
                        it.copy(
                            busy = false,
                            recoveringPcData = false,
                            setupResultImported = true,
                            bundleDetected = true,
                            listeningForBundle = false,
                            pcComputerName = bundle.computerName.ifBlank { it.pcComputerName },
                            // Resta in guida Fase 5; Fatto → 6/1.
                            step = WizardStep.PC_GUIDE,
                            statusMessage =
                                "Import riuscito — tocca Fatto per continuare",
                            errorMessage = null,
                        )
                    }
                    persistDraft()
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            busy = false,
                            setupResultImported = false,
                            bundleDetected = false,
                            errorMessage = e.message
                                ?: "Qualcosa è andata storta. Riprova",
                        )
                    }
                },
            )
        }
    }

    private suspend fun recoverPcDataAndOpenCifs(token: String, alreadyOnCifs: Boolean) {
        refreshCifsInstalled()
        _state.update {
            it.copy(
                busy = true,
                recoveringPcData = true,
                scriptRanDeclared = true,
                step = if (alreadyOnCifs) it.step else WizardStep.W2_CIFS,
                statusMessage = null,
                errorMessage = null,
            )
        }
        persistDraft()

        // Gia completo (QR/handoff o fast-path LAN) mentre eri al Passo 4?
        val early = cachedLan.get()
        if (early?.isComplete == true) {
            applyLanPayload(early)
            stopBackgroundLanListen()
            _state.update { it.copy(busy = false, recoveringPcData = false) }
            persistDraft()
            return
        }

        // Primario: announce bundle completo su hotspot telefono (topologia controllata).
        val cancelled = AtomicBoolean(false)
        val lan = if (token.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    SetupLanAnnounce.discover(
                        appContext,
                        token,
                        cancelled,
                        discoverMs = SetupLanAnnounce.DISCOVER_MS,
                    )
                }.getOrNull()
            }
        } else {
            null
        }

        if (lan != null) {
            val merged = SetupLanAnnounce.mergePayloads(cachedLan.get(), lan)
            cachedLan.set(merged)
            applyLanPayload(merged)
            if (merged.isComplete) {
                stopBackgroundLanListen()
                _state.update { it.copy(busy = false, recoveringPcData = false) }
                persistDraft()
                return
            }
        }

        // Riserva silenziosa: JSON in Download (senza chiedere copia al cliente).
        val fileResult = withContext(Dispatchers.IO) {
            runCatching { exporter.findSetupResultInDownloads() }.getOrNull()
        }
        if (fileResult != null && fileResult.isCompleted) {
            applySetupResult(fileResult)
            val ip = fileResult.primaryIpv4
            if (SetupLanAnnounce.isIpv4(ip)) {
                stopBackgroundLanListen()
                _state.update { it.copy(busy = false, recoveringPcData = false) }
                persistDraft()
                return
            }
        }

        // Piano B: bundle USB scritto dallo script sullo stesso volume di CONFIGURA.
        val usbBundle = withContext(Dispatchers.IO) {
            runCatching { exporter.findCifsBundle(token) }.getOrNull()
        }
        if (usbBundle != null && usbBundle.isComplete) {
            cachedLan.set(SetupLanAnnounce.mergePayloads(cachedLan.get(), usbBundle.toLanPayload()))
            applyLanPayload(usbBundle.toLanPayload())
            stopBackgroundLanListen()
            _state.update { it.copy(busy = false, recoveringPcData = false) }
            persistDraft()
            return
        }

        if (token.isNotBlank() && lanJob?.isActive != true) {
            startBackgroundLanListen()
        }
        _state.update {
            it.copy(
                busy = false,
                recoveringPcData = true,
                setupResultImported = false,
                errorMessage =
                    "Bundle CIFS non ricevuto. Verifica: 1) hotspot telefono ON e PC collegato a quell'SSID; " +
                        "2) finestra «Tutto pronto» ancora aperta. Oppure reinserisci la chiavetta USB " +
                        "da cui hai lanciato CONFIGURA e tocca «Leggi bundle dalla chiavetta».",
            )
        }
        persistDraft()
    }

    /** Piano B: rilegge [SetupCifsBundle.BUNDLE_FILE_NAME] da USB/Download. */
    fun importCifsBundleFromRemovable() {
        viewModelScope.launch {
            val token = _state.value.setupToken
            _state.update { it.copy(busy = true, errorMessage = null) }
            val bundle = withContext(Dispatchers.IO) {
                runCatching { exporter.findCifsBundle(token) }.getOrNull()
            }
            if (bundle == null || !bundle.isComplete) {
                _state.update {
                    it.copy(
                        busy = false,
                        errorMessage =
                            "Bundle non trovato. Reinserisci la chiavetta usata con CONFIGURA " +
                                "(file ${SetupCifsBundle.BUNDLE_FILE_NAME}) oppure ripeti con hotspot.",
                    )
                }
                return@launch
            }
            cachedLan.set(SetupLanAnnounce.mergePayloads(cachedLan.get(), bundle.toLanPayload()))
            applyLanPayload(bundle.toLanPayload())
            stopBackgroundLanListen()
            withContext(Dispatchers.IO) {
                runCatching { exporter.scrubAfterSuccessfulImport() }
            }
            _state.update {
                it.copy(
                    busy = false,
                    recoveringPcData = false,
                    setupResultImported = true,
                    bundleDetected = true,
                    statusMessage = "Import riuscito — tocca Fatto per continuare",
                    errorMessage = null,
                )
            }
            persistDraft()
        }
    }

    /** @deprecated QR bocciato; tenuto solo per bozze vecchie. Preferire bundle hotspot/USB. */
    fun applySetupHandoffRaw(raw: String) {
        val token = _state.value.setupToken
        val fromBundle = SetupCifsBundle.parse(raw, expectedToken = token)
        if (fromBundle != null && fromBundle.isComplete) {
            cachedLan.set(SetupLanAnnounce.mergePayloads(cachedLan.get(), fromBundle.toLanPayload()))
            applyLanPayload(fromBundle.toLanPayload())
            stopBackgroundLanListen()
            _state.update {
                it.copy(
                    recoveringPcData = false,
                    setupResultImported = true,
                    errorMessage = null,
                    statusMessage = "Bundle CIFS applicato (IP, User, Password).",
                )
            }
            persistDraft()
            return
        }
        _state.update {
            it.copy(
                errorMessage =
                    "Serve il bundle completo con password (hotspot o file USB), " +
                        "non il vecchio codice QR senza password.",
            )
        }
    }

    /** @deprecated bozze: usa [confirmCopyChecked]. */
    fun markUsbCopiedAndContinue() = confirmCopyChecked()

    fun continueToCifsForm() {
        refreshCifsInstalled()
        _state.update {
            it.copy(step = WizardStep.W2_CIFS, errorMessage = null, statusMessage = null)
        }
        persistDraft()
    }

    fun updateFolderPath(value: String) {
        _state.update { it.copy(folderPath = value, errorMessage = null, scriptPrepared = false) }
        persistDraft()
    }

    fun updateShareName(value: String) {
        _state.update { it.copy(shareName = value, errorMessage = null, scriptPrepared = false) }
        persistDraft()
    }

    fun prepareWindowsScript(shareAfterExport: Boolean = false) {
        viewModelScope.launch {
            val current = _state.value
            val pathErr = WindowsCatalogSetupScript.validateFolderPath(current.folderPath)
            val shareErr = WindowsCatalogSetupScript.validateShareName(current.shareName)
            val userErr = WindowsCatalogSetupScript.validateUserName(current.userName)
            if (pathErr != null || shareErr != null || userErr != null) {
                _state.update {
                    it.copy(errorMessage = pathErr ?: shareErr ?: userErr)
                }
                return@launch
            }

            _state.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            val password = current.temporaryPassword.ifBlank {
                WindowsCatalogSetupScript.generatePassword()
            }
            val setupToken = current.setupToken.ifBlank {
                UUID.randomUUID().toString().replace("-", "")
            }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val pkg = WindowsCatalogSetupScript.build(
                        WindowsCatalogSetupScript.Params(
                            folderPath = current.folderPath.trim(),
                            shareName = current.shareName.trim(),
                            userName = current.userName.trim(),
                            temporaryPassword = password,
                            setupToken = setupToken,
                        ),
                    )
                    exporter.export(pkg)
                }
            }
            result.fold(
                onSuccess = { export ->
                    lastExport = export
                    val bundleName = SetupCifsBundle.BUNDLE_FILE_NAME
                    val onGuide = current.step == WizardStep.PC_GUIDE ||
                        current.step == WizardStep.PC_LINK_MODE
                    val willShare = shareAfterExport && export.shareUris.isNotEmpty()
                    _state.update {
                        val savedOk = export.downloadsSaved
                        val prevUsbCopied = it.usbCopiedDeclared
                        val phaseDone = if (onGuide && !willShare && savedOk) {
                            it.guidePhaseDone.toMutableList().also { list ->
                                if (list.isNotEmpty()) list[0] = true
                            }
                        } else {
                            it.guidePhaseDone
                        }
                        it.copy(
                            busy = false,
                            temporaryPassword = password,
                            setupToken = setupToken,
                            expectedBundleFileName = bundleName,
                            scriptPrepared = savedOk || it.scriptPrepared,
                            downloadsSaved = export.downloadsSaved,
                            usbCopiedTo = export.usbCopiedTo,
                            setupResultImported = false,
                            pendingShareScripts = willShare,
                            guidePhaseDone = phaseDone,
                            // usbCopied = solo dopo Fase 2 (indice 1), non dopo creazione script.
                            usbCopiedDeclared = phaseDone.getOrElse(1) { false } || prevUsbCopied,
                            errorMessage = when {
                                onGuide && !willShare && !savedOk ->
                                    UsbSetupCheckpointMessages.SCRIPT_DOWNLOAD_KO
                                else -> null
                            },
                            statusMessage = when {
                                willShare ->
                                    "TELEFONO: nel menu Condividi scegli Bluetooth e il PC. " +
                                        "Poi torna a MediaManager (non restare su Invio/Ricevi)."
                                onGuide && savedOk ->
                                    "I file sono stati creati e sono pronti per essere copiati sul Desktop del PC"
                                else -> null
                            },
                            step = when {
                                onGuide -> WizardStep.PC_GUIDE
                                shareAfterExport -> WizardStep.PC_USB_PREPARE
                                else -> WizardStep.PC_COPY_FILES
                            },
                        )
                    }
                    persistDraft()
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            busy = false,
                            errorMessage = e.message ?: "Preparazione script non riuscita",
                        )
                    }
                },
            )
        }
    }

    fun shareScriptIntent(): Intent? {
        val export = lastExport ?: return null
        return exporter.shareIntent(export)
    }

    fun credentialsClipboardText(): String {
        val s = _state.value
        val share = s.shareName.ifBlank { WindowsCatalogSetupScript.DEFAULT_SHARE }
        val user = s.cifsUserQualified.trim().ifBlank {
            WindowsCatalogSetupScript.cifsUserCopyText(s.userName)
        }
        if (!cifsBundleComplete) return ""
        val host = s.pcHostIp.trim()
        return buildString {
            append("Name: $share\n")
            append("Storage: ${SetupCifsBundle.STORAGE_VALUE}\n")
            append("Domain: (lascia vuoto)\n")
            append("Host: $host\n")
            append("Port: 445\n")
            append("Enable DFS: (lascia deselezionato)\n")
            append("User: $user\n")
            append("Password: ${s.temporaryPassword}\n")
            append("Anonymous: (lascia deselezionato)\n")
            append("Folder: ${WindowsCatalogSetupScript.cifsFolderPin(share)}")
        }
    }

    /** Solo memorizza la cartella scelta; il salvataggio avviene con [confirmPendingSeat] (Salva). */
    fun onFolderPicked(uri: String, label: String) {
        _state.update {
            it.copy(
                pendingTreeUri = uri,
                pendingLabel = label,
                errorMessage = null,
                statusMessage = null,
                verification = SeatVerificationUi.NONE,
                awaitAccessOutcome = false,
            )
        }
    }

    /**
     * LOCK Catalogo senza MediaManager: Questo dispositivo — valida nome (criteri CIFS),
     * crea `<Nome>` sulla root primaria e attiva senza SAF.
     * Su Android 11+ la create su root richiede All-files (come diritti pieni sul PC).
     */
    fun confirmLocalSeat() {
        viewModelScope.launch {
            val name = _state.value.catalogName.trim()
                .ifBlank { CatalogSeat.DEFAULT_CATALOG_NAME }
            val nameErr = WindowsCatalogSetupScript.validateCatalogNameForPc(name)
            if (nameErr != null) {
                _state.update {
                    it.copy(
                        busy = false,
                        needsAllFilesAccess = false,
                        errorMessage =
                            "Nome non valido: 3–20 caratteri, inizia con una lettera, " +
                                "solo lettere/numeri/_/- (niente spazi o speciali).",
                    )
                }
                return@launch
            }
            _state.update {
                it.copy(
                    catalogName = name,
                    busy = true,
                    errorMessage = null,
                    statusMessage = null,
                    needsAllFilesAccess = false,
                )
            }
            val created = withContext(Dispatchers.IO) {
                createLocalCatalogFolder(name)
            }
            if (created == null) {
                val needsAccess = !hasAllFilesAccess()
                _state.update {
                    it.copy(
                        busy = false,
                        needsAllFilesAccess = needsAccess,
                        errorMessage = if (needsAccess) {
                            "Per creare $name sulla memoria del telefono " +
                                "serve l'accesso a tutti i file (come sul PC). " +
                                "Tocca Consenti, attiva l'opzione, poi riprova Attiva Catalogo."
                        } else {
                            "Impossibile creare la cartella del Catalogo. " +
                                "Riprova o controlla lo spazio di archiviazione."
                        },
                    )
                }
                return@launch
            }
            confirmSeat(
                kind = CatalogSeatKind.LOCAL_DEVICE,
                treeUri = null,
                label = created,
            )
        }
    }

    fun clearNeedsAllFilesAccess() {
        _state.update { it.copy(needsAllFilesAccess = false) }
    }

    /**
     * LOCK Catalogo senza MediaManager: `<NomeCatalogo>` sulla root primaria (non Documenti).
     * Restituisce l’etichetta percorso da mostrare.
     */
    private fun createLocalCatalogFolder(catalogName: String): String? {
        val safe = catalogName.trim().ifBlank { CatalogSeat.DEFAULT_CATALOG_NAME }
        @Suppress("DEPRECATION")
        val primaryRoot = android.os.Environment.getExternalStorageDirectory()
        runCatching {
            val catalogDir = java.io.File(primaryRoot, safe)
            if (!catalogDir.exists() && !catalogDir.mkdirs()) {
                return@runCatching null
            }
            if (catalogDir.isDirectory) {
                return safe
            }
        }
        return null
    }

    private fun hasAllFilesAccess(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            android.os.Environment.isExternalStorageManager()
        } else {
            true
        }
    }

    /** TO-BE: Salva — conferma la cartella in pending (cloud / CIFS / NAS). */
    fun confirmPendingSeat() {
        val s = _state.value
        if (s.selectedKind == CatalogSeatKind.LOCAL_DEVICE) {
            confirmLocalSeat()
            return
        }
        val uri = s.pendingTreeUri
        if (uri.isNullOrBlank()) {
            _state.update { it.copy(errorMessage = "Scegli prima la cartella del Catalogo") }
            return
        }
        confirmSeat(
            kind = s.selectedKind,
            treeUri = uri,
            label = s.pendingLabel.ifBlank {
                s.catalogName.ifBlank { CatalogSeat.DEFAULT_CATALOG_NAME }
            },
        )
    }

    /** Compat: stesso di [confirmPendingSeat]. */
    fun retryPendingFolderVerification() = confirmPendingSeat()

    private fun confirmSeat(kind: CatalogSeatKind, treeUri: String?, label: String) {
        // DocumentFile/CIFS listFiles+write fuori dal main: evita ANR su Salva.
        viewModelScope.launch {
            _state.update {
                it.copy(
                    busy = true,
                    errorMessage = null,
                    statusMessage = null,
                    verification = SeatVerificationUi.IN_PROGRESS,
                    awaitAccessOutcome = false,
                )
            }
            val ui = _state.value
            val catalogName = ui.catalogName.ifBlank { CatalogSeat.DEFAULT_CATALOG_NAME }
            if (kind == CatalogSeatKind.PC_NOTEBOOK) {
                com.renatizzi.photovideomanager.data.storage.SafPathLabels
                    .rememberPcCatalogShare(ui.shareName.ifBlank { catalogName })
                com.renatizzi.photovideomanager.data.storage.SafPathLabels
                    .rememberPcCatalogShareFromTreeUri(treeUri)
            }
            val windowsFolder = if (kind == CatalogSeatKind.PC_NOTEBOOK) {
                ui.folderPath.trim().ifBlank { "C:\\$catalogName" }
            } else {
                ""
            }
            val displayForSeat = if (kind == CatalogSeatKind.PC_NOTEBOOK) {
                windowsFolder.trimEnd('\\').ifBlank { "C:\\$catalogName" }
            } else {
                label.ifBlank { catalogName }
            }
            val seat = CatalogSeat(
                kind = kind,
                treeUri = treeUri,
                displayLabel = displayForSeat,
                catalogName = catalogName,
                deviceModel = ui.deviceModel.ifBlank { CatalogSeat.DEFAULT_DEVICE_MODEL },
                memoryLabel = if (kind == CatalogSeatKind.LOCAL_DEVICE) {
                    ui.memoryLabel.ifBlank { CatalogSeat.MEMORY_PRIMARY }
                } else {
                    ""
                },
                windowsFolderPath = windowsFolder,
                // LOCK F3 #3: collega sede al profilo noto (o dual-write in saveSeat).
                deviceProfileId = ui.knownDeviceProfile?.id.orEmpty(),
            )
            val result = withContext(Dispatchers.IO) {
                catalogFacade.configureCatalogSeat(seat)
            }
            if (result.isSuccess) {
                draftStore.clear()
                _state.update {
                    it.copy(
                        busy = false,
                        completedSeat = result.getOrNull(),
                        step = WizardStep.DONE,
                        seatConfigured = true,
                        seatLabel = label,
                        verification = SeatVerificationUi.VERIFIED,
                        awaitAccessOutcome = false,
                        errorMessage = null,
                        statusMessage = null,
                    )
                }
            } else {
                val raw = result.exceptionOrNull()?.message.orEmpty()
                val unreachable = isUnreachableSeatError(raw)
                // Ripristina Attiva Catalogo: azzera la scelta fallita così si può ritentare.
                _state.update {
                    it.copy(
                        busy = false,
                        pendingTreeUri = null,
                        pendingLabel = "",
                        verification = if (unreachable) {
                            SeatVerificationUi.UNREACHABLE
                        } else {
                            SeatVerificationUi.FAILED
                        },
                        awaitAccessOutcome = false,
                        errorMessage = friendlySeatError(raw, unreachable),
                        statusMessage = when (kind) {
                            CatalogSeatKind.LOCAL_DEVICE ->
                                "Attiva Catalogo di nuovo (la cartella si crea in automatico)."
                            else ->
                                "Attiva Catalogo di nuovo e scegli la cartella del Catalogo."
                        },
                        step = when {
                            kind == CatalogSeatKind.LOCAL_DEVICE -> WizardStep.W1_CONFIRM
                            kind == CatalogSeatKind.CLOUD_DRIVE -> WizardStep.W3_GUIDE
                            // LOCK F3: ripeti Scegli cartella sul device noto, senza CIFS card.
                            ui.knownDeviceProfile != null -> WizardStep.DEVICE_KNOWN
                            else -> WizardStep.W2_CIFS
                        },
                    )
                }
                persistDraft()
            }
        }
    }

    /** Compat legacy: porta all’esito DONE. */
    fun acceptAccessYes() {
        _state.update {
            it.copy(
                step = WizardStep.DONE,
                awaitAccessOutcome = false,
                errorMessage = null,
                statusMessage = null,
            )
        }
    }

    fun acceptAccessNo() {
        _state.update {
            it.copy(
                awaitAccessOutcome = false,
                statusMessage = null,
                errorMessage = null,
            )
        }
    }

    private fun isUnreachableSeatError(message: String): Boolean {
        val m = message.lowercase()
        return m.contains("fascicolo") ||
            m.contains("scrittura") ||
            m.contains("non disponibile") ||
            m.contains("permission") ||
            m.contains("eacces") ||
            m.contains("enoent") ||
            m.contains("not found") ||
            m.contains("elenco delle share") ||
            m.contains("admin$") ||
            m.contains("read only") ||
            m.contains("non scrivibile") ||
            m.contains("posizione del catalogo non scrivibile")
    }

    private fun friendlySeatError(raw: String, unreachable: Boolean): String {
        val share = _state.value.shareName.ifBlank { WindowsCatalogSetupScript.DEFAULT_SHARE }
        return when {
            // Messaggio specifico (elenco share / istruzioni): non sostituire.
            raw.contains("elenco delle share", ignoreCase = true) -> raw
            raw.contains("ADMIN$", ignoreCase = true) -> raw
            unreachable -> PcCatalogSeatGate.writableProbeFailureHint(share)
            else -> raw.ifBlank {
                "Verifica della Posizione del Catalogo non riuscita. Riprova o torna a CIFS."
            }
        }
    }

    /** Dopo Salva fallito: consente un nuovo Attiva Catalogo senza residui. */
    fun clearPendingFolderForRetry() {
        _state.update {
            it.copy(
                pendingTreeUri = null,
                pendingLabel = "",
                verification = SeatVerificationUi.NONE,
                errorMessage = null,
                statusMessage = null,
            )
        }
    }

    /** Nota bis: default modello = nome dispositivo di sistema se leggibile. */
    private fun suggestedDeviceModel(): String =
        SafPathLabels.deviceLabel(appContext).trim()
            .ifBlank { CatalogSeat.DEFAULT_DEVICE_MODEL }

    companion object {
        fun factory(catalogFacade: CatalogFacade, appContext: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CatalogSeatWizardViewModel(catalogFacade, appContext.applicationContext) as T
            }
    }
}
