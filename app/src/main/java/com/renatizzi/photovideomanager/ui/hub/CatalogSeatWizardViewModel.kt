package com.renatizzi.photovideomanager.ui.hub

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.renatizzi.photovideomanager.BuildConfig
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
import com.renatizzi.photovideomanager.data.storage.SafTreeIdentity
import com.renatizzi.photovideomanager.data.storage.SafTreeStorageAdapter
import com.renatizzi.photovideomanager.domain.device.AcquisisciKnownDevices
import com.renatizzi.photovideomanager.domain.device.DeviceClassification
import com.renatizzi.photovideomanager.domain.device.DeviceClassificationReason
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceProfile
import com.renatizzi.photovideomanager.domain.device.PcAskChoice
import com.renatizzi.photovideomanager.domain.hub.CatalogSeat
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKindLabels
import com.renatizzi.photovideomanager.domain.model.Availability
import com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind
import com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog
import com.renatizzi.photovideomanager.domain.setup.SetupPlan
import com.renatizzi.photovideomanager.domain.setup.SetupPlanCodec
import com.renatizzi.photovideomanager.domain.setup.SetupPlanInstance
import com.renatizzi.photovideomanager.domain.setup.SetupPlanValidator
import com.renatizzi.photovideomanager.domain.setup.SetupResourceStatus
import com.renatizzi.photovideomanager.domain.storage.SafCifsConnectionGate
import com.renatizzi.photovideomanager.domain.storage.SafCifsGateDecision
import android.net.Uri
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
    /** Piano F1–F6 (V1.5b). */
    val setupPlan: com.renatizzi.photovideomanager.domain.setup.SetupPlan =
        com.renatizzi.photovideomanager.domain.setup.SetupPlan(),
    /** Dialogo PC-ASK visibile. */
    val showPcAsk: Boolean = false,
    /** Dialogo exit A/B. */
    val showExitA: Boolean = false,
    val showExitB: Boolean = false,
    /** Flag BuildConfig.SETUP_V15B attivo in questa sessione. */
    val setupV15b: Boolean = false,
    /**
     * F7 Fonti: kind della Fonte in corso di pick SAF (LOCAL/PC).
     * Null = pick sede / altri flussi.
     */
    val pendingF7SourceKind: SetupInstanceKind? = null,
    val pendingF7SourceUri: String? = null,
    val pendingF7SourceLabel: String = "",
    val casoASourceFolder: String = "",
    val casoASeatOnline: Boolean = true,
    val showCasoACancelDialog: Boolean = false,
    val casoARestartFirstAcquire: Boolean = false,
)

/**
 * Passi Wizard — filiera PC allineata al PPT (passi 0–5).
 * Enum legacy restano per bozze vecchie e si rimappano in [normalizeLegacyStep].
 */
enum class WizardStep {
    S0_START,
    /** V1.5b P-IN — ingresso Setup (flag setup.v15b). */
    P_IN,
    /** V1.5b F1 — censimento istanze. */
    F1_INSTANCES,
    /** V1.5b P-F1-PC-ASK. */
    F1_PC_ASK,
    /** V1.5b F2 — scelta sede. */
    F2_SEAT,
    /** V1.5b F3 — checkpoint dopo F1+F2. */
    F3_CK1,
    /** V1.5b F4 — dati comuni. */
    F4_COMMON,
    /** V1.5b F5 — dettagli sede. */
    F5_DETAILS,
    /** V1.5b F6 — checkpoint prima di F7. */
    F6_CK2,
    /** V1.5b F7-SRC — registrazione Fonti dopo sede. */
    F7_SOURCES,
    /** V1.5b P-SUM / exit. */
    P_SUM,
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
        val v15b = BuildConfig.SETUP_V15B
        val plan = SetupPlanCodec.decode(draft?.setupPlanEncoded)
        val casoAResumeSteps = setOf(
            WizardStep.P_IN,
            WizardStep.W1_CONFIRM,
            WizardStep.F7_SOURCES,
            WizardStep.P_SUM,
        )
        val entryStep = when {
            v15b && canResume && resumeStep != null && resumeStep in casoAResumeSteps &&
                resumeStep != WizardStep.P_IN -> resumeStep
            v15b && canResume && resumeStep != null && isV15bStep(resumeStep) ->
                WizardStep.P_IN
            v15b && !seat.isConfigured -> WizardStep.P_IN
            else -> WizardStep.S0_START
        }
        _state.update {
            it.copy(
                step = entryStep,
                seatConfigured = seat.isConfigured,
                seatLabel = seat.displayLabel,
                catalogName = if (seat.isConfigured) {
                    seat.effectiveCatalogName
                } else {
                    plan.catalogName.ifBlank { CatalogSeat.DEFAULT_CATALOG_NAME }
                },
                deviceModel = seat.deviceModel.ifBlank {
                    if (seat.isConfigured) {
                        CatalogSeatKindLabels.shortDevice(seat.kind)
                    } else {
                        plan.deviceLabel.ifBlank { suggestedDeviceModel() }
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
                setupPlan = plan,
                setupV15b = v15b,
            )
        }
        if (entryStep == WizardStep.P_SUM) {
            goToSummary()
        }
    }

    private fun isV15bStep(step: WizardStep): Boolean = when (step) {
        WizardStep.P_IN,
        WizardStep.F1_INSTANCES,
        WizardStep.F1_PC_ASK,
        WizardStep.F2_SEAT,
        WizardStep.F3_CK1,
        WizardStep.F4_COMMON,
        WizardStep.F5_DETAILS,
        WizardStep.F6_CK2,
        WizardStep.F7_SOURCES,
        WizardStep.P_SUM,
        WizardStep.W1_CONFIRM,
        -> true
        else -> false
    }

    /** Passi della procedura lunga PC/USB/CIFS (non DEVICE_KNOWN). */
    private fun isLongSetupDraftStep(stepName: String): Boolean {
        val step = runCatching { WizardStep.valueOf(stepName) }.getOrNull() ?: return false
        return when (normalizeLegacyStep(step)) {
            WizardStep.DEVICE_KNOWN,
            WizardStep.S0_START,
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
        val v15b = BuildConfig.SETUP_V15B
        _state.update {
            it.copy(
                setupMode = SetupMode.CREATE,
                step = if (v15b) WizardStep.P_IN else WizardStep.S0_START,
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
                setupPlan = SetupPlan(deviceLabel = suggestedDeviceModel()),
                setupV15b = v15b,
                showPcAsk = false,
                showExitA = false,
                showExitB = false,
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
        val entry = if (BuildConfig.SETUP_V15B) WizardStep.P_IN else WizardStep.S0_START
        _state.update {
            it.copy(
                step = entry,
                canResumeDraft = false,
                resumeStepLabel = "",
                errorMessage = null,
                statusMessage = null,
                completedSeat = null,
                busy = false,
                setupPlan = SetupPlan(),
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
        // P_IN senza piano attivo: non persistere ancora (salvo sospensione A già marcata).
        val casoAV15b = s.setupV15b && (
            s.step == WizardStep.P_IN ||
                s.step == WizardStep.W1_CONFIRM ||
                s.step == WizardStep.F7_SOURCES ||
                s.step == WizardStep.P_SUM
            )
        if (!casoAV15b && (
            s.step == WizardStep.S0_START ||
            s.step == WizardStep.DONE ||
            s.step == WizardStep.W1_CONFIRM ||
            s.step == WizardStep.W3_GUIDE ||
            (s.step == WizardStep.P_IN && !s.setupPlan.suspensionA && s.setupPlan.instances.isEmpty())
            )
        ) {
            if (s.step == WizardStep.DONE ||
                s.step == WizardStep.W1_CONFIRM ||
                s.step == WizardStep.W3_GUIDE
            ) {
                draftStore.clear()
            }
            return
        }
        if (casoAV15b && s.step == WizardStep.P_IN && s.setupPlan.instances.isEmpty()) {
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
                setupPlanEncoded = SetupPlanCodec.encode(s.setupPlan),
            ),
        )
    }

    // region Setup V1.5b (T2–T6)

    fun startV15bFromPin() {
        _state.update {
            it.copy(
                step = WizardStep.F1_INSTANCES,
                errorMessage = null,
                setupPlan = it.setupPlan.copy(suspensionA = false),
            )
        }
        persistDraft()
    }

    fun backToPin() {
        _state.update { it.copy(step = WizardStep.P_IN, errorMessage = null) }
    }

    fun resumeV15bFromPin() {
        val draft = draftStore.load() ?: return
        val step = runCatching { WizardStep.valueOf(draft.stepName) }.getOrNull() ?: return
        val plan = SetupPlanCodec.decode(draft.setupPlanEncoded)
        val target = when {
            !plan.checkpoint2Saved && plan.checkpoint1Saved -> WizardStep.F4_COMMON
            !plan.checkpoint1Saved && plan.instances.isNotEmpty() -> WizardStep.F2_SEAT
            plan.checkpoint2Saved && plan.seatBranch.isNotBlank() ->
                resumeAfterF6(plan)
            plan.checkpoint2Saved -> WizardStep.F6_CK2
            isV15bStep(step) && step != WizardStep.P_IN -> step
            else -> WizardStep.F1_INSTANCES
        }
        _state.update {
            it.copy(
                step = target,
                setupPlan = plan,
                catalogName = plan.catalogName.ifBlank { it.catalogName },
                deviceModel = plan.deviceLabel.ifBlank { it.deviceModel },
                folderPath = plan.pcFolderPath.ifBlank { it.folderPath },
                shareName = plan.pcShareName.ifBlank { it.shareName },
                userName = plan.pcUserName.ifBlank { it.userName },
                pcHostIp = plan.pcHostIp.ifBlank { it.pcHostIp },
                errorMessage = null,
                statusMessage = SetupMessageCatalog.MSG_RESUME_01,
            )
        }
    }

    private fun resumeAfterF6(plan: SetupPlan): WizardStep {
        val seat = plan.seatInstance() ?: return WizardStep.F7_SOURCES
        return when (seat.kind) {
            SetupInstanceKind.LOCAL -> WizardStep.W1_CONFIRM
            SetupInstanceKind.PC -> when (plan.seatBranch) {
                "B1" -> WizardStep.DEVICE_KNOWN
                "B2" -> WizardStep.W2_CIFS_INSTALL
                else -> WizardStep.PC_AVAILABILITY // B3
            }
            SetupInstanceKind.NAS -> when (plan.seatBranch) {
                "C2" -> WizardStep.F5_DETAILS
                else -> WizardStep.W4_GUIDE
            }
            SetupInstanceKind.CLOUD -> WizardStep.W3_GUIDE
        }
    }

    fun addSetupInstance(kind: SetupInstanceKind, label: String = "") {
        val current = _state.value
        if (kind == SetupInstanceKind.LOCAL &&
            current.setupPlan.instances.any { it.kind == SetupInstanceKind.LOCAL }
        ) {
            _state.update { it.copy(errorMessage = SetupMessageCatalog.MSG_F1_03) }
            return
        }
        if (kind == SetupInstanceKind.PC && current.setupPlan.pcInstances().isNotEmpty()) {
            _state.update { it.copy(showPcAsk = true, errorMessage = null) }
            return
        }
        materializeAndAddInstance(kind, label.ifBlank { defaultLabel(kind) })
    }

    fun resolveF1PcAsk(choice: PcAskChoice, existingSlotId: String? = null) {
        when (choice) {
            PcAskChoice.CANCEL -> {
                _state.update { it.copy(showPcAsk = false) }
            }
            PcAskChoice.EXISTING_SLOT -> {
                val id = existingSlotId ?: return
                val planInst = _state.value.setupPlan.instances.firstOrNull { it.id == id }
                if (planInst != null) {
                    _state.update { it.copy(showPcAsk = false, errorMessage = null) }
                    return
                }
                val slot = catalogFacade.listPcSlots().firstOrNull { it.id == id }
                    ?: catalogFacade.resolvePcAsk(PcAskChoice.EXISTING_SLOT, existingSlotId = id)
                if (slot != null &&
                    _state.value.setupPlan.instances.none { it.id == slot.id }
                ) {
                    appendInstance(
                        SetupPlanInstance(
                            id = slot.id,
                            kind = SetupInstanceKind.PC,
                            label = slot.displayName,
                            deviceProfileId = slot.id,
                        ),
                    )
                }
                _state.update { it.copy(showPcAsk = false) }
            }
            PcAskChoice.DISTINCT_PC -> {
                materializeAndAddInstance(SetupInstanceKind.PC, "PC")
                _state.update { it.copy(showPcAsk = false) }
            }
        }
    }

    private fun defaultLabel(kind: SetupInstanceKind): String = when (kind) {
        SetupInstanceKind.LOCAL -> "Questo dispositivo"
        SetupInstanceKind.PC -> "PC"
        SetupInstanceKind.NAS -> "NAS"
        SetupInstanceKind.CLOUD -> "Cloud"
    }

    private fun materializeAndAddInstance(kind: SetupInstanceKind, label: String) {
        val profileId = when (kind) {
            SetupInstanceKind.PC -> {
                val created = catalogFacade.createCensusSlot(
                    displayName = label,
                    classification = DeviceClassification(
                        DeviceKind.PC_WINDOWS,
                        DeviceClassificationReason.CATALOG_SEAT_PC,
                    ),
                )
                created?.id
            }
            SetupInstanceKind.NAS -> {
                catalogFacade.createCensusSlot(
                    displayName = label,
                    classification = DeviceClassification(
                        DeviceKind.NAS,
                        DeviceClassificationReason.CATALOG_SEAT_NAS,
                    ),
                )?.id
            }
            else -> null
        }
        val id = profileId ?: UUID.randomUUID().toString()
        appendInstance(
            SetupPlanInstance(
                id = id,
                kind = kind,
                label = label,
                deviceProfileId = profileId,
            ),
        )
    }

    private fun appendInstance(inst: SetupPlanInstance) {
        _state.update {
            val plan = it.setupPlan.copy(instances = it.setupPlan.instances + inst)
            it.copy(setupPlan = plan, errorMessage = null)
        }
        persistDraft()
    }

    fun updateInstanceLabel(id: String, label: String) {
        _state.update { st ->
            st.copy(
                setupPlan = st.setupPlan.copy(
                    instances = st.setupPlan.instances.map {
                        if (it.id == id) it.copy(label = label) else it
                    },
                ),
                errorMessage = null,
            )
        }
        persistDraft()
    }

    fun removeSetupInstance(id: String) {
        _state.update { st ->
            val next = st.setupPlan.instances.filterNot { it.id == id }
            st.copy(
                setupPlan = st.setupPlan.copy(
                    instances = next,
                    seatInstanceId = st.setupPlan.seatInstanceId?.takeIf { sid ->
                        next.any { it.id == sid }
                    },
                ),
            )
        }
        persistDraft()
    }

    fun continueFromF1() {
        val v = SetupPlanValidator.validateF1(_state.value.setupPlan)
        if (!v.ok) {
            _state.update { it.copy(errorMessage = v.message) }
            return
        }
        _state.update { it.copy(step = WizardStep.F2_SEAT, errorMessage = null) }
        persistDraft()
    }

    fun selectSeatInstance(id: String) {
        _state.update {
            it.copy(
                setupPlan = it.setupPlan.copy(seatInstanceId = id),
                errorMessage = null,
            )
        }
        persistDraft()
    }

    fun continueFromF2() {
        val v = SetupPlanValidator.validateF2(_state.value.setupPlan)
        if (!v.ok) {
            _state.update { it.copy(errorMessage = v.message) }
            return
        }
        _state.update { it.copy(step = WizardStep.F3_CK1, errorMessage = null) }
        persistDraft()
        runCheckpoint1()
    }

    fun runCheckpoint1() {
        val ok = runCatching {
            persistDraft()
            draftStore.load() != null
        }.getOrDefault(false)
        if (!ok) {
            _state.update {
                it.copy(
                    errorMessage = SetupMessageCatalog.MSG_CK1_FAIL_01,
                    step = WizardStep.F3_CK1,
                )
            }
            return
        }
        _state.update {
            it.copy(
                setupPlan = it.setupPlan.copy(checkpoint1Saved = true),
                step = WizardStep.F4_COMMON,
                errorMessage = null,
            )
        }
        persistDraft()
    }

    fun updateSetupCatalogName(name: String) {
        _state.update {
            it.copy(
                catalogName = name,
                setupPlan = it.setupPlan.copy(catalogName = name),
                errorMessage = null,
            )
        }
    }

    fun updateSetupDeviceLabel(label: String) {
        _state.update {
            it.copy(
                deviceModel = label,
                setupPlan = it.setupPlan.copy(deviceLabel = label),
                errorMessage = null,
            )
        }
    }

    fun continueFromF4() {
        val plan = _state.value.setupPlan
        val seatPc = plan.seatInstance()?.kind == SetupInstanceKind.PC
        val nameErr = WindowsCatalogSetupScript.validateCatalogNameForPc(
            plan.catalogName.ifBlank { _state.value.catalogName },
        )
        val v = SetupPlanValidator.validateF4(
            catalogName = plan.catalogName.ifBlank { _state.value.catalogName },
            deviceLabel = plan.deviceLabel.ifBlank { _state.value.deviceModel },
            seatIsPc = seatPc,
            catalogNameErrorFromScript = nameErr,
        )
        if (!v.ok) {
            _state.update { it.copy(errorMessage = v.message) }
            return
        }
        val seat = plan.seatInstance()
        if (seat != null) {
            _state.update {
                it.copy(
                    selectedKind = when (seat.kind) {
                        SetupInstanceKind.LOCAL -> CatalogSeatKind.LOCAL_DEVICE
                        SetupInstanceKind.PC -> CatalogSeatKind.PC_NOTEBOOK
                        SetupInstanceKind.NAS -> CatalogSeatKind.NETWORK_NAS
                        SetupInstanceKind.CLOUD -> CatalogSeatKind.CLOUD_DRIVE
                    },
                    step = WizardStep.F5_DETAILS,
                    errorMessage = null,
                )
            }
        } else {
            _state.update { it.copy(step = WizardStep.F5_DETAILS, errorMessage = null) }
        }
        persistDraft()
    }

    fun updateF5NasHost(v: String) {
        _state.update { it.copy(setupPlan = it.setupPlan.copy(nasHost = v), errorMessage = null) }
    }

    fun updateF5NasShare(v: String) {
        _state.update { it.copy(setupPlan = it.setupPlan.copy(nasShare = v), errorMessage = null) }
    }

    fun updateF5NasUser(v: String) {
        _state.update { it.copy(setupPlan = it.setupPlan.copy(nasUser = v), errorMessage = null) }
    }

    fun updateF5PcFolder(v: String) {
        _state.update {
            it.copy(
                folderPath = v,
                setupPlan = it.setupPlan.copy(pcFolderPath = v),
                errorMessage = null,
            )
        }
    }

    fun selectSeatBranch(branch: String) {
        _state.update {
            it.copy(setupPlan = it.setupPlan.copy(seatBranch = branch), errorMessage = null)
        }
    }

    fun continueFromF5() {
        val plan = _state.value.setupPlan
        val seat = plan.seatInstance()
        if (seat?.kind == SetupInstanceKind.NAS &&
            plan.seatBranch != "C2" &&
            (plan.nasHost.isBlank() || plan.nasShare.isBlank() || plan.nasUser.isBlank())
        ) {
            _state.update { it.copy(errorMessage = SetupMessageCatalog.MSG_NAS_D1_01) }
            return
        }
        if (seat?.kind == SetupInstanceKind.PC && plan.seatBranch.isBlank()) {
            // Default B3 se non scelto (filiera USB documentata).
            _state.update { it.copy(setupPlan = it.setupPlan.copy(seatBranch = "B3")) }
        }
        if (seat?.kind == SetupInstanceKind.NAS && plan.seatBranch.isBlank()) {
            _state.update { it.copy(setupPlan = it.setupPlan.copy(seatBranch = "C1")) }
        }
        _state.update { it.copy(step = WizardStep.F6_CK2, errorMessage = null) }
        persistDraft()
        runCheckpoint2()
    }

    fun runCheckpoint2() {
        val ok = runCatching {
            persistDraft()
            draftStore.load() != null
        }.getOrDefault(false)
        if (!ok) {
            _state.update {
                it.copy(
                    errorMessage = SetupMessageCatalog.MSG_CK2_FAIL_01,
                    step = WizardStep.F6_CK2,
                )
            }
            return
        }
        val plan = _state.value.setupPlan.copy(checkpoint2Saved = true)
        val next = enterF7Seat(plan)
        _state.update {
            it.copy(
                setupPlan = plan,
                step = next,
                catalogName = plan.catalogName.ifBlank { it.catalogName },
                deviceModel = plan.deviceLabel.ifBlank { it.deviceModel },
                shareName = plan.catalogName.ifBlank { it.shareName },
                userName = plan.catalogName.ifBlank { it.userName },
                folderPath = plan.pcFolderPath.ifBlank { it.folderPath },
                errorMessage = null,
            )
        }
        persistDraft()
    }

    private fun enterF7Seat(plan: SetupPlan): WizardStep {
        val seat = plan.seatInstance() ?: return WizardStep.P_SUM
        return when (seat.kind) {
            SetupInstanceKind.LOCAL -> WizardStep.W1_CONFIRM
            SetupInstanceKind.PC -> when (plan.seatBranch) {
                "B1" -> WizardStep.DEVICE_KNOWN
                "B2" -> WizardStep.W2_CIFS_INSTALL
                "B3" -> WizardStep.PC_AVAILABILITY
                else -> WizardStep.PC_AVAILABILITY
            }
            SetupInstanceKind.NAS -> when (plan.seatBranch) {
                "C2" -> {
                    // blocked_external: resta in dettagli con status
                    WizardStep.F5_DETAILS
                }
                else -> WizardStep.W4_GUIDE
            }
            SetupInstanceKind.CLOUD -> WizardStep.W3_GUIDE
        }
    }

    fun goToF7Sources() {
        _state.update {
            it.copy(
                step = WizardStep.F7_SOURCES,
                statusMessage = null,
                errorMessage = null,
            )
        }
        persistDraft()
    }

    /** Indietro da Attiva sede Locale: torna a Setup prima acquisizione con piano, non Avvio legacy. */
    fun backFromLocalActivate() {
        _state.update {
            it.copy(
                step = WizardStep.P_IN,
                errorMessage = null,
                pendingTreeUri = null,
                pendingLabel = "",
                needsAllFilesAccess = false,
            )
        }
        persistDraft()
    }

    /** Avvia pick SAF per Fonte F7 (casi A/B). */
    fun beginF7SourcePick(sourceKind: SetupInstanceKind) {
        _state.update {
            it.copy(
                pendingF7SourceKind = sourceKind,
                errorMessage = null,
                statusMessage = null,
            )
        }
    }

    /**
     * F7 Fonti (casi A/B): registra Fonte esplicita da SAF.
     * [sourceKind] LOCAL o PC; non auto-Fonte dalla sede.
     */
    fun registerF7SourceFromSaf(uri: String, label: String, sourceKind: SetupInstanceKind) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, errorMessage = null) }
            val parsed = runCatching { Uri.parse(uri) }.getOrNull()
            if (parsed == null) {
                _state.update {
                    it.copy(busy = false, errorMessage = SetupMessageCatalog.MSG_PC_B1_03)
                }
                return@launch
            }
            val addKind = when (sourceKind) {
                SetupInstanceKind.PC ->
                    com.renatizzi.photovideomanager.domain.model.AcquisisciAddKind.PC_WINDOWS
                SetupInstanceKind.LOCAL ->
                    com.renatizzi.photovideomanager.domain.model.AcquisisciAddKind.THIS_DEVICE
                else ->
                    com.renatizzi.photovideomanager.domain.model.AcquisisciAddKind.UNKNOWN
            }
            val l0 = _state.value.setupPlan.instances
                .firstOrNull { it.kind == sourceKind }
                ?.deviceProfileId
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    catalogFacade.registerSafFolder(parsed, label, addKind, l0)
                }
            }
            result.onSuccess {
                _state.update {
                    it.copy(
                        busy = false,
                        statusMessage = "Fonte registrata: $label",
                        errorMessage = null,
                        setupPlan = it.setupPlan.copy(
                            incompleteSourceIds = it.setupPlan.incompleteSourceIds
                                .filterNot { id -> id == label },
                        ),
                    )
                }
                persistDraft()
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        busy = false,
                        errorMessage = err.message
                            ?: SetupMessageCatalog.MSG_PC_B1_03,
                    )
                }
            }
        }
    }

    fun goToSummary() {
        viewModelScope.launch {
            val sources = withContext(Dispatchers.IO) {
                runCatching { catalogFacade.listSources(refresh = false) }.getOrDefault(emptyList())
            }
            val folder = sources.firstOrNull { !it.isBuiltInPersonal }?.displayName.orEmpty()
            val online = withContext(Dispatchers.IO) {
                runCatching { catalogFacade.catalogSeatReachable() }.getOrDefault(true)
            }
            _state.update {
                it.copy(
                    step = WizardStep.P_SUM,
                    statusMessage = null,
                    errorMessage = null,
                    casoASourceFolder = folder.ifBlank { it.casoASourceFolder },
                    casoASeatOnline = online,
                    showCasoACancelDialog = false,
                )
            }
            persistDraft()
        }
    }

    fun saveCasoAFonte() {
        val uri = _state.value.pendingF7SourceUri
        val label = _state.value.pendingF7SourceLabel
        if (uri.isNullOrBlank()) {
            _state.update {
                it.copy(
                    errorMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_CATALOG_NO_SOURCE,
                    statusMessage = null,
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            val parsed = runCatching { android.net.Uri.parse(uri) }.getOrNull()
            if (parsed == null) {
                _state.update {
                    it.copy(
                        busy = false,
                        errorMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_FAIL,
                    )
                }
                return@launch
            }
            val seatUri = catalogFacade.catalogSeat().treeUri
            if (!seatUri.isNullOrBlank() &&
                com.renatizzi.photovideomanager.data.storage.SafTreeIdentity.sameTree(seatUri, uri)
            ) {
                _state.update {
                    it.copy(
                        busy = false,
                        errorMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_SAME_FOLDER,
                    )
                }
                return@launch
            }
            val l0 = _state.value.setupPlan.instances
                .firstOrNull { it.kind == SetupInstanceKind.LOCAL }
                ?.deviceProfileId
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    catalogFacade.registerSafFolder(
                        parsed,
                        label,
                        com.renatizzi.photovideomanager.domain.model.AcquisisciAddKind.THIS_DEVICE,
                        l0,
                    )
                }
            }
            result.onSuccess { registered ->
                if (registered.alreadyPresent) {
                    val alreadyShown = _state.value.statusMessage ==
                        com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_ALREADY
                    _state.update {
                        it.copy(
                            busy = false,
                            errorMessage = null,
                            statusMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_ALREADY,
                            casoASourceFolder = registered.source.displayName,
                        )
                    }
                    persistDraft()
                    if (alreadyShown) {
                        goToSummary()
                    }
                } else {
                    _state.update {
                        it.copy(
                            busy = false,
                            statusMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_ADDED,
                            errorMessage = null,
                            casoASourceFolder = registered.source.displayName.ifBlank { label },
                            pendingF7SourceUri = null,
                            pendingF7SourceLabel = "",
                        )
                    }
                    persistDraft()
                    goToSummary()
                }
            }.onFailure { err ->
                val raw = err.message.orEmpty()
                val auth = raw.contains("permission", ignoreCase = true) ||
                    raw.contains("autorizz", ignoreCase = true) ||
                    err is SecurityException
                _state.update {
                    it.copy(
                        busy = false,
                        errorMessage = if (auth) {
                            com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_AUTH
                        } else {
                            com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_FAIL
                        },
                    )
                }
            }
        }
    }

    fun requestCasoACancel() {
        _state.update { it.copy(showCasoACancelDialog = true) }
    }

    fun dismissCasoACancel() {
        _state.update { it.copy(showCasoACancelDialog = false) }
    }

    fun confirmCasoACancel() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    catalogFacade.listSources(refresh = false)
                        .filterNot { it.isBuiltInPersonal }
                        .forEach { catalogFacade.removeSource(it.locationId) }
                }
                runCatching { catalogFacade.clearCatalogSeat() }
            }
            draftStore.clear()
            _state.update {
                it.copy(
                    showCasoACancelDialog = false,
                    setupPlan = SetupPlan(),
                    seatConfigured = false,
                    completedSeat = null,
                    pendingTreeUri = null,
                    pendingLabel = "",
                    pendingF7SourceUri = null,
                    pendingF7SourceLabel = "",
                    casoASourceFolder = "",
                    casoARestartFirstAcquire = true,
                    step = WizardStep.P_IN,
                    errorMessage = null,
                    statusMessage = null,
                    canResumeDraft = false,
                )
            }
        }
    }

    fun consumeCasoARestart() {
        _state.update { it.copy(casoARestartFirstAcquire = false) }
    }

    fun modifyCasoAFromSummary() {
        _state.update {
            it.copy(
                step = WizardStep.P_IN,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
    }

    fun prepareCasoASummaryReturn() {
        _state.update { it.copy(step = WizardStep.P_SUM, errorMessage = null, statusMessage = null) }
        persistDraft()
    }

    private fun casoASeatError(raw: String, unreachable: Boolean): String {
        val m = raw.lowercase()
        return when {
            m.contains("permission") || m.contains("autorizz") || m.contains("security") ->
                com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_AUTH
            unreachable || m.contains("scriv") || m.contains("read only") || m.contains("writable") ->
                com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_NOT_WRITABLE
            else ->
                com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_VERIFY
        }
    }

    fun requestExitA() {
        _state.update { it.copy(showExitA = true) }
    }

    fun requestExitB() {
        _state.update { it.copy(showExitB = true) }
    }

    fun dismissExitDialogs() {
        _state.update { it.copy(showExitA = false, showExitB = false) }
    }

    /** T6 sospensione A: bozza resta; persistenti intatti. */
    fun confirmExitA() {
        _state.update {
            it.copy(
                showExitA = false,
                setupPlan = it.setupPlan.copy(suspensionA = true),
                step = WizardStep.P_IN,
                canResumeDraft = true,
                statusMessage = SetupMessageCatalog.MSG_IN_01,
            )
        }
        persistDraft()
    }

    /**
     * T6 chiusura B: clear solo bozza/pianificazione incompleta.
     * DeviceRegistry / sede / Fonti già materializzate restano.
     */
    fun confirmExitB() {
        draftStore.clear()
        _state.update {
            it.copy(
                showExitB = false,
                setupPlan = SetupPlan(),
                canResumeDraft = false,
                step = WizardStep.P_SUM,
                statusMessage = SetupMessageCatalog.MSG_SUM_01,
                completedSeat = catalogFacade.catalogSeat().takeIf { s -> s.isConfigured },
            )
        }
    }

    fun markNasC2Blocked() {
        _state.update { st ->
            val seatId = st.setupPlan.seatInstanceId
            st.copy(
                setupPlan = st.setupPlan.copy(
                    seatBranch = "C2",
                    instances = st.setupPlan.instances.map {
                        if (it.id == seatId) {
                            it.copy(status = SetupResourceStatus.BLOCKED_EXTERNAL)
                        } else {
                            it
                        }
                    },
                ),
                errorMessage = SetupMessageCatalog.MSG_NAS_C2_01,
            )
        }
        persistDraft()
    }

    // endregion Setup V1.5b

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

    /**
     * Gate CIFS→SAF (punto 3) prima di [OpenDocumentTree].
     * [onAllowed] riceve l’URI iniziale (o null) solo se il picker è consentito.
     */
    fun requestOpenSaf(onAllowed: (Uri?) -> Unit) {
        viewModelScope.launch {
            val s = _state.value
            val isNas = s.selectedKind == CatalogSeatKind.NETWORK_NAS
            val configured = configuredTreeUriString()
            if (configured.isNullOrBlank()) {
                onAllowed(null)
                return@launch
            }
            val treeUri = runCatching { Uri.parse(configured) }.getOrNull()
            if (treeUri == null) {
                onAllowed(null)
                return@launch
            }
            val hasPerm = withContext(Dispatchers.IO) { hasPersistableAccess(treeUri) }
            val avail = if (hasPerm) {
                withContext(Dispatchers.IO) {
                    SafTreeStorageAdapter(appContext, treeUri).availability()
                }
            } else {
                null
            }
            val decision = SafCifsConnectionGate.decide(
                persistedTreeUri = configured,
                hasPersistablePermission = hasPerm,
                availability = avail,
            )
            val msg = SafCifsConnectionGate.messageId(decision, isNas = isNas)
            when (decision) {
                SafCifsGateDecision.BLOCK_UNREACHABLE -> {
                    _state.update {
                        it.copy(
                            errorMessage = msg,
                            statusMessage = null,
                        )
                    }
                }
                SafCifsGateDecision.ALLOW_REAUTH_GRANT_REVOKED -> {
                    _state.update {
                        it.copy(errorMessage = msg, statusMessage = null)
                    }
                    onAllowed(null)
                }
                SafCifsGateDecision.ALLOW_CONFIGURED_OK -> {
                    _state.update { it.copy(errorMessage = null) }
                    onAllowed(treeUri)
                }
                SafCifsGateDecision.ALLOW_FIRST_CONNECTION -> {
                    onAllowed(null)
                }
            }
        }
    }

    /**
     * Memorizza la cartella scelta; su URI CIFS verifica availability subito dopo il grant.
     * Il salvataggio L2 avviene con [confirmPendingSeat] (Salva) solo se ancora AVAILABLE.
     */
    fun onFolderPicked(uri: String, label: String) {
        viewModelScope.launch {
            val f7Kind = _state.value.pendingF7SourceKind
            if (_state.value.step == WizardStep.F7_SOURCES && f7Kind != null) {
                val seatUri = catalogFacade.catalogSeat().treeUri
                val sameAsSeat = !seatUri.isNullOrBlank() &&
                    com.renatizzi.photovideomanager.data.storage.SafTreeIdentity.sameTree(seatUri, uri)
                _state.update {
                    it.copy(
                        pendingF7SourceKind = null,
                        pendingF7SourceUri = if (sameAsSeat) null else uri,
                        pendingF7SourceLabel = if (sameAsSeat) "" else label,
                        errorMessage = if (sameAsSeat) {
                            com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.C_SAME_FOLDER
                        } else {
                            null
                        },
                        statusMessage = null,
                    )
                }
                persistDraft()
                return@launch
            }
            _state.update {
                it.copy(
                    busy = true,
                    pendingTreeUri = uri,
                    pendingLabel = label,
                    errorMessage = null,
                    statusMessage = null,
                    verification = SeatVerificationUi.IN_PROGRESS,
                    awaitAccessOutcome = false,
                )
            }
            val parsed = runCatching { Uri.parse(uri) }.getOrNull()
            if (parsed != null && SafPathLabels.isCifsDocumentsProviderUri(uri)) {
                val avail = withContext(Dispatchers.IO) {
                    SafTreeStorageAdapter(appContext, parsed).availability()
                }
                if (avail != Availability.AVAILABLE) {
                    val isNas = _state.value.selectedKind == CatalogSeatKind.NETWORK_NAS
                    _state.update {
                        it.copy(
                            busy = false,
                            pendingTreeUri = null,
                            pendingLabel = "",
                            verification = SeatVerificationUi.UNREACHABLE,
                            errorMessage = if (isNas) {
                                SetupMessageCatalog.MSG_NAS_CHECK_01
                            } else {
                                SetupMessageCatalog.MSG_PC_B1_01
                            },
                        )
                    }
                    return@launch
                }
            }
            _state.update {
                it.copy(
                    busy = false,
                    pendingTreeUri = uri,
                    pendingLabel = label,
                    verification = SeatVerificationUi.NONE,
                    errorMessage = null,
                    selectedKind = if (it.step == WizardStep.W1_CONFIRM) {
                        CatalogSeatKind.LOCAL_DEVICE
                    } else {
                        it.selectedKind
                    },
                )
            }
            // Anteprima A3: dopo SAF su sede Locale, attiva subito (grant+probe in confirmSeat).
            if (_state.value.step == WizardStep.W1_CONFIRM) {
                confirmLocalSeat()
            }
        }
    }

    private fun configuredTreeUriString(): String? {
        val fromProfile = _state.value.knownDeviceProfile?.lastTreeUri?.takeIf { it.isNotBlank() }
        if (!fromProfile.isNullOrBlank()) return fromProfile
        val seatUri = runCatching { catalogFacade.catalogSeat().treeUri }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
        return seatUri
    }

    private fun hasPersistableAccess(treeUri: Uri): Boolean {
        val wanted = SafTreeIdentity.canonicalKey(treeUri)
        return appContext.contentResolver.persistedUriPermissions.any { perm ->
            perm.isReadPermission &&
                SafTreeIdentity.canonicalKey(perm.uri) == wanted
        }
    }

    /**
     * LOCK casi A/B · anteprima A3: sede Locale solo via SAF.
     * Se manca pendingTreeUri, l’UI deve aprire il selettore cartelle (niente All-files).
     * Con URI: grant (in configureSeat) + probe → Attiva.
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
                        errorMessage = SetupMessageCatalog.MSG_F4_01,
                    )
                }
                return@launch
            }
            val pending = _state.value.pendingTreeUri
            if (pending.isNullOrBlank()) {
                _state.update {
                    it.copy(
                        catalogName = name,
                        busy = false,
                        needsAllFilesAccess = false,
                        errorMessage = null,
                        statusMessage = "Scegli la cartella del Catalogo con il selettore Android.",
                        awaitAccessOutcome = true,
                    )
                }
                return@launch
            }
            _state.update {
                it.copy(
                    catalogName = name,
                    needsAllFilesAccess = false,
                    errorMessage = null,
                )
            }
            confirmSeat(
                kind = CatalogSeatKind.LOCAL_DEVICE,
                treeUri = pending,
                label = _state.value.pendingLabel.ifBlank { name },
            )
        }
    }

    /**
     * Conferma pagina «Setup prima acquisizione» (casi A/B): costruisce piano,
     * checkpoint, entra in F7 sede Locale senza passare da F1–F6 multi-pagina.
     */
    fun confirmPrimaAcquisizione(
        selectedKinds: Set<SetupInstanceKind>,
        seatKind: SetupInstanceKind?,
        catalogName: String,
        deviceLabel: String,
    ) {
        if (selectedKinds.isEmpty()) {
            _state.update {
                it.copy(errorMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_NO_DEVICE)
            }
            return
        }
        if (seatKind == null || seatKind !in selectedKinds) {
            _state.update {
                it.copy(errorMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_NO_SEAT)
            }
            return
        }
        // Questa versione: Catalogo e Fonte solo su questo dispositivo.
        if (seatKind != SetupInstanceKind.LOCAL || SetupInstanceKind.LOCAL !in selectedKinds) {
            return
        }
        val name = catalogName.trim()
        val device = deviceLabel.trim()
        if (device.isBlank()) {
            _state.update {
                it.copy(errorMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_DEVICE_NAME)
            }
            return
        }
        if (!com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.catalogNameValid(name)) {
            _state.update {
                it.copy(errorMessage = com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy.ERR_CATALOG_NAME)
            }
            return
        }
        val instances = mutableListOf<SetupPlanInstance>()
        for (kind in selectedKinds) {
            if (kind == SetupInstanceKind.LOCAL &&
                instances.any { it.kind == SetupInstanceKind.LOCAL }
            ) {
                continue
            }
            val id = java.util.UUID.randomUUID().toString()
            instances.add(
                SetupPlanInstance(
                    id = id,
                    kind = kind,
                    label = defaultLabel(kind).let { base ->
                        if (kind == SetupInstanceKind.LOCAL) {
                            device.ifBlank { base }
                        } else {
                            base
                        }
                    },
                ),
            )
        }
        val seatId = instances.first { it.kind == SetupInstanceKind.LOCAL }.id
        val plan = SetupPlan(
            instances = instances,
            seatInstanceId = seatId,
            catalogName = name,
            deviceLabel = device,
            seatBranch = "LOC",
            checkpoint1Saved = true,
            checkpoint2Saved = true,
        )
        _state.update {
            it.copy(
                setupPlan = plan,
                catalogName = name,
                deviceModel = device,
                selectedKind = CatalogSeatKind.LOCAL_DEVICE,
                step = WizardStep.W1_CONFIRM,
                pendingTreeUri = null,
                pendingLabel = "",
                needsAllFilesAccess = false,
                errorMessage = null,
                statusMessage = null,
            )
        }
        persistDraft()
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
                val v15b = _state.value.setupV15b
                if (!v15b) {
                    draftStore.clear()
                }
                _state.update {
                    val plan = if (v15b) {
                        it.setupPlan.copy(
                            instances = it.setupPlan.instances.map { inst ->
                                if (inst.id == it.setupPlan.seatInstanceId) {
                                    inst.copy(status = SetupResourceStatus.DONE)
                                } else {
                                    inst
                                }
                            },
                        )
                    } else {
                        it.setupPlan
                    }
                    it.copy(
                        busy = false,
                        completedSeat = result.getOrNull(),
                        step = if (v15b) WizardStep.F7_SOURCES else WizardStep.DONE,
                        seatConfigured = true,
                        seatLabel = label,
                        verification = SeatVerificationUi.VERIFIED,
                        awaitAccessOutcome = false,
                        errorMessage = null,
                        statusMessage = null,
                        setupPlan = plan,
                    )
                }
                if (v15b) persistDraft()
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
                        errorMessage = if (_state.value.setupV15b &&
                            kind == CatalogSeatKind.LOCAL_DEVICE
                        ) {
                            casoASeatError(raw, unreachable)
                        } else {
                            friendlySeatError(raw, unreachable)
                        },
                        statusMessage = null,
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
