package com.renatizzi.photovideomanager.ui.hub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.renatizzi.photovideomanager.R
import com.renatizzi.photovideomanager.data.hub.SetupCifsBundle
import com.renatizzi.photovideomanager.data.hub.SetupLanAnnounce
import com.renatizzi.photovideomanager.data.hub.WindowsCatalogSetupScript
import com.renatizzi.photovideomanager.data.storage.NetworkDriveAssistant
import com.renatizzi.photovideomanager.data.storage.OpenDocumentTreeAdvanced
import com.renatizzi.photovideomanager.data.storage.SafPathLabels
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun CatalogSeatWizardScreen(
    state: CatalogSeatWizardUiState,
    onStartCreate: () -> Unit,
    onStartModify: () -> Unit,
    onResumeDraft: () -> Unit,
    onDiscardDraft: () -> Unit,
    onSelectKind: (CatalogSeatKind) -> Unit,
    onCatalogNameChange: (String) -> Unit = {},
    onDeviceModelChange: (String) -> Unit = {},
    onPcDiskInternal: (Boolean) -> Unit = {},
    onPcExternalDriveLetter: (String) -> Unit = {},
    onProcedureMode: (ProcedureMode) -> Unit = {},
    onAvanti: () -> Unit,
    onContinuaAvvio: () -> Unit = onAvanti,
    onBackIntro: () -> Unit,
    onBackS0: () -> Unit,
    onGoStep: (WizardStep) -> Unit,
    onConfirmLocal: () -> Unit,
    onFolderPathChange: (String) -> Unit,
    onConfirmAvailability: () -> Unit,
    onPcShareAlreadyReady: () -> Unit,
    onPcShareNeedsPrepare: () -> Unit,
    /** LOCK F3: da DEVICE_KNOWN → procedura Setup nuova. */
    onKnownDeviceNewProcedure: () -> Unit = {},
    onSelectPcLinkMode: (PcLinkMode) -> Unit = {},
    onConfirmPcLinkMode: () -> Unit = {},
    onConfirmGuidePhase: (Int) -> Unit = {},
    onConfirmPcGuide: () -> Unit = {},
    onConfirmCifsInstall: () -> Unit = {},
    onUseDetectedBundle: () -> Unit = {},
    onRetryBundleDetection: () -> Unit = {},
    onConfirmUsbAndPrepare: () -> Unit,
    onConfirmCopy: () -> Unit,
    onConfirmScriptRan: () -> Unit,
    onShareScriptIntent: () -> Intent? = { null },
    onShareScriptsHandled: () -> Unit = {},
    onRetryRecoverPcData: () -> Unit,
    onImportCifsBundle: () -> Unit = {},
    onImportCifsBundleUri: (Uri) -> Unit = {},
    onApplySetupHandoff: (String) -> Unit = {},
    onPcHostIpChange: (String) -> Unit,
    onCifsUserChange: (String) -> Unit = {},
    onCredentialsText: () -> String,
    onPasswordText: () -> String,
    onFieldText: (CifsCopyField) -> String,
    onRefreshCifs: () -> Unit,
    onRetryVerify: () -> Unit,
    onFolderPicked: (uri: String, label: String) -> Unit,
    /** Gate CIFS→SAF: chiama [onAllowed] con URI iniziale solo se il picker è consentito. */
    onRequestOpenSaf: (onAllowed: (Uri?) -> Unit) -> Unit = { onAllowed -> onAllowed(null) },
    onAccessYes: () -> Unit,
    onAccessNo: () -> Unit,
    onDone: () -> Unit,
    onGoToAcquire: () -> Unit,
    onCancel: () -> Unit,
    /** Opzione B: azzera checkpoint e torna ad Avvio (non Indietro). */
    onAnnullaProcedura: () -> Unit = {},
    // Setup V1.5b (T2–T6)
    onV15bInizia: () -> Unit = {},
    onV15bCompleta: () -> Unit = {},
    onV15bAddInstance: (com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind) -> Unit = {},
    onV15bLabel: (String, String) -> Unit = { _, _ -> },
    onV15bRemove: (String) -> Unit = {},
    onV15bContinueF1: () -> Unit = {},
    onV15bPcAsk: (com.renatizzi.photovideomanager.domain.device.PcAskChoice, String?) -> Unit =
        { _, _ -> },
    onV15bSelectSeat: (String) -> Unit = {},
    onV15bContinueF2: () -> Unit = {},
    onV15bRetryCk1: () -> Unit = {},
    onV15bCatalogName: (String) -> Unit = {},
    onV15bDeviceLabel: (String) -> Unit = {},
    onV15bContinueF4: () -> Unit = {},
    onV15bNasHost: (String) -> Unit = {},
    onV15bNasShare: (String) -> Unit = {},
    onV15bNasUser: (String) -> Unit = {},
    onV15bPcFolder: (String) -> Unit = {},
    onV15bBranch: (String) -> Unit = {},
    onV15bMarkC2: () -> Unit = {},
    onV15bContinueF5: () -> Unit = {},
    onV15bRetryCk2: () -> Unit = {},
    onV15bSourcesToSum: () -> Unit = {},
    onV15bRequestExitA: () -> Unit = {},
    onV15bRequestExitB: () -> Unit = {},
    onV15bConfirmExitA: () -> Unit = {},
    onV15bConfirmExitB: () -> Unit = {},
    onV15bDismissExit: () -> Unit = {},
    onV15bBackToPin: () -> Unit = {},
    onV15bConfirmPrima: (
        selected: Set<com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind>,
        seat: com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind?,
        catalogName: String,
        deviceLabel: String,
    ) -> Unit = { _, _, _, _ -> },
    onV15bSaveFonte: () -> Unit = {},
    onV15bModifySummary: () -> Unit = {},
    onV15bRequestCancelSummary: () -> Unit = {},
    onV15bConfirmCancelSummary: () -> Unit = {},
    onV15bDismissCancelSummary: () -> Unit = {},
    onCasoARestartConsumed: () -> Unit = {},
    onV15bBackFromLocal: () -> Unit = {},
    onV15bBeginF7Source: (
        com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind,
    ) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    check(WizardUiContract.DEVICE_SELECTION_USES_DROPDOWN) {
        "Passo 0 deve usare un menu a tendina (WizardUiContract)"
    }
    val context = LocalContext.current
    var showAnnullaConfirm by remember { mutableStateOf(false) }
    val requestAnnullaProcedura: () -> Unit = { showAnnullaConfirm = true }
    val openTree = rememberLauncherForActivityResult(
        contract = OpenDocumentTreeAdvanced(),
    ) { uri: Uri? ->
        if (uri != null) {
            val label = SafPathLabels.folderTitle(
                context,
                uri,
                context.getString(R.string.hub_seat_folder_fallback),
            )
            onFolderPicked(uri.toString(), label)
        }
    }
    val openBundle = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) onImportCifsBundleUri(uri)
    }
    // Sequenza sincrona passo 2: share BT prima di avanzare al passo 3.
    LaunchedEffect(state.pendingShareScripts) {
        if (state.pendingShareScripts) {
            val intent = onShareScriptIntent()
            if (intent != null) {
                runCatching { context.startActivity(intent) }
            }
            onShareScriptsHandled()
        }
    }

    if (showAnnullaConfirm) {
        AlertDialog(
            onDismissRequest = { showAnnullaConfirm = false },
            title = { Text(stringResource(R.string.hub_pc_annulla_confirm_title)) },
            text = { Text(stringResource(R.string.hub_pc_annulla_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAnnullaConfirm = false
                        onAnnullaProcedura()
                    },
                ) {
                    Text(stringResource(R.string.hub_pc_guide_cancel))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnullaConfirm = false }) {
                    Text(stringResource(R.string.hub_pc_annulla_keep_going))
                }
            },
        )
    }
    if (state.showExitA && !isCasoAWizardStep(state)) {
        AlertDialog(
            onDismissRequest = onV15bDismissExit,
            title = { Text(com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.ACTION_ESCI_A) },
            text = { Text(com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.MSG_EXIT_A_01) },
            confirmButton = {
                TextButton(onClick = onV15bConfirmExitA) {
                    Text(com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.ACTION_ESCI_A)
                }
            },
            dismissButton = {
                TextButton(onClick = onV15bDismissExit) {
                    Text(com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.ACTION_ANNULLA)
                }
            },
        )
    }
    if (state.showExitB && !isCasoAWizardStep(state)) {
        val hasIncomplete = state.setupPlan.instances.any {
            it.status != com.renatizzi.photovideomanager.domain.setup.SetupResourceStatus.DONE
        } || state.setupPlan.incompleteSourceIds.isNotEmpty()
        AlertDialog(
            onDismissRequest = onV15bDismissExit,
            title = { Text(com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.ACTION_CHIUDI_B) },
            text = {
                Text(
                    if (hasIncomplete) {
                        com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.MSG_EXIT_B_01
                    } else {
                        com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.MSG_EXIT_B_02
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = onV15bConfirmExitB) {
                    Text(com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.ACTION_CHIUDI_B)
                }
            },
            dismissButton = {
                TextButton(onClick = onV15bDismissExit) {
                    Text(com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.ACTION_ANNULLA)
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val casoA = isCasoAWizardStep(state)
        if (!casoA) {
            Text(
                text = stringResource(R.string.hub_wizard_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            run {
                val sub = WizardStepChrome.subtitle(
                    state.step,
                    state.selectedKind,
                    state.pcLinkMode,
                    state.guidePhaseDone,
                )
                Text(
                    text = sub.text,
                    style = if (sub.isPhaseTitle) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontWeight = if (sub.isPhaseTitle) FontWeight.Bold else FontWeight.Normal,
                    color = if (sub.isPhaseTitle) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    },
                )
            }
        }

        // Chrome USB fisso: sola riga guida stampabile (strip numerica rimossa — REV4).
        if (UsbSetupCheckpointMessages.showsUsbChrome(state.step)) {
            UsbSetupPrintGuideRow(onOpenGuide = { openSetupGuidePdf(context) })
        }

        when (state.step) {
            WizardStep.P_IN -> SetupCasoAPinStep(
                state = state,
                onCancel = onCancel,
                onConfirm = onV15bConfirmPrima,
            )
            WizardStep.F1_INSTANCES, WizardStep.F1_PC_ASK -> SetupF1Step(
                state = state,
                onAdd = onV15bAddInstance,
                onLabel = onV15bLabel,
                onRemove = onV15bRemove,
                onContinue = onV15bContinueF1,
                onBack = onV15bBackToPin,
                onPcAsk = onV15bPcAsk,
            )
            WizardStep.F2_SEAT -> SetupF2Step(
                state = state,
                onSelect = onV15bSelectSeat,
                onContinue = onV15bContinueF2,
                onBack = { onGoStep(WizardStep.F1_INSTANCES) },
            )
            WizardStep.F3_CK1 -> SetupCheckpointStep(
                title = "Salvataggio pianificazione (F3)",
                busy = state.busy,
                error = state.errorMessage,
                onRetry = onV15bRetryCk1,
                onCancel = { onGoStep(WizardStep.F2_SEAT) },
            )
            WizardStep.F4_COMMON -> SetupF4Step(
                state = state,
                onCatalogName = onV15bCatalogName,
                onDeviceLabel = onV15bDeviceLabel,
                onContinue = onV15bContinueF4,
                onBack = { onGoStep(WizardStep.F2_SEAT) },
            )
            WizardStep.F5_DETAILS -> SetupF5Step(
                state = state,
                onNasHost = onV15bNasHost,
                onNasShare = onV15bNasShare,
                onNasUser = onV15bNasUser,
                onPcFolder = onV15bPcFolder,
                onBranch = onV15bBranch,
                onMarkC2 = onV15bMarkC2,
                onContinue = onV15bContinueF5,
                onBack = { onGoStep(WizardStep.F4_COMMON) },
            )
            WizardStep.F6_CK2 -> SetupCheckpointStep(
                title = "Salvataggio dati sede (F6)",
                busy = state.busy,
                error = state.errorMessage,
                onRetry = onV15bRetryCk2,
                onCancel = { onGoStep(WizardStep.F5_DETAILS) },
            )
            WizardStep.F7_SOURCES -> SetupCasoAFontiStep(
                state = state,
                onPickFolder = {
                    if (state.busy) return@SetupCasoAFontiStep
                    onV15bBeginF7Source(
                        com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind.LOCAL,
                    )
                    onRequestOpenSaf { initial -> openTree.launch(initial) }
                },
                onSaveFonte = onV15bSaveFonte,
            )
            WizardStep.P_SUM -> SetupCasoASummaryStep(
                state = state,
                online = state.casoASeatOnline,
                sourceFolder = state.casoASourceFolder,
                onContinue = onGoToAcquire,
                onModify = onV15bModifySummary,
                onCancel = onV15bRequestCancelSummary,
                onConfirmCancel = onV15bConfirmCancelSummary,
                onDismissCancel = onV15bDismissCancelSummary,
            )
            WizardStep.S0_START -> AvvioProceduraStep(
                state = state,
                onCatalogNameChange = onCatalogNameChange,
                onSelectKind = onSelectKind,
                onDeviceModelChange = onDeviceModelChange,
                onPcDiskInternal = onPcDiskInternal,
                onPcExternalDriveLetter = onPcExternalDriveLetter,
                onContinua = onContinuaAvvio,
                onResumeDraft = onResumeDraft,
                onDiscardDraft = onDiscardDraft,
                onCancel = onCancel,
                // compat unused
                onStartCreate = onStartCreate,
                onStartModify = onStartModify,
            )
            WizardStep.INTRO -> IntroStep(
                selected = state.selectedKind,
                folderPath = state.folderPath,
                onSelectKind = onSelectKind,
                onFolderPathChange = onFolderPathChange,
                onOk = onAvanti,
                onCancel = onBackS0,
                busy = state.busy,
            )
            WizardStep.W1_CONFIRM -> if (state.setupV15b) {
                SetupCasoASedeStep(
                    state = state,
                    onActivate = {
                        if (state.busy) return@SetupCasoASedeStep
                        onRequestOpenSaf { initial -> openTree.launch(initial) }
                    },
                    onBack = onV15bBackFromLocal,
                )
            } else {
                LocalActivateStep(
                    catalogName = state.catalogName.ifBlank {
                        com.renatizzi.photovideomanager.domain.hub.CatalogSeat.DEFAULT_CATALOG_NAME
                    },
                    busy = state.busy,
                    errorMessage = state.errorMessage,
                    statusMessage = state.statusMessage,
                    onCatalogNameChange = onCatalogNameChange,
                    onActivate = {
                        if (state.busy) return@LocalActivateStep
                        onRequestOpenSaf { initial -> openTree.launch(initial) }
                    },
                    onBack = onBackS0,
                )
            }
            WizardStep.PC_SHARE_READY -> PcShareReadyStep(
                kind = state.selectedKind,
                procedureMode = state.procedureMode,
                onProcedureMode = onProcedureMode,
                onAvvia = {
                    when (state.procedureMode) {
                        ProcedureMode.RAPIDA -> onPcShareAlreadyReady()
                        ProcedureMode.GUIDATA -> onPcShareNeedsPrepare()
                    }
                },
                onBack = onBackS0,
                busy = state.busy,
            )
            WizardStep.DEVICE_KNOWN -> DeviceKnownStep(
                kind = state.selectedKind,
                knownLabel = state.knownDeviceProfile?.displayName.orEmpty()
                    .ifBlank { state.catalogName.ifBlank { stringResource(R.string.hub_avvio_name_default) } },
                pendingLabel = state.pendingLabel,
                busy = state.busy,
                onChooseFolder = {
                    if (state.busy) return@DeviceKnownStep
                    onRequestOpenSaf { initial -> openTree.launch(initial) }
                },
                onNewProcedure = onKnownDeviceNewProcedure,
                onSalva = onConfirmLocal,
                onBack = onBackS0,
            )
            WizardStep.PC_AVAILABILITY,
            WizardStep.W2_CHOICE,
            WizardStep.W2_ROUTINE_PARAMS,
            -> AvailabilityChecklistStep(
                onOk = onConfirmAvailability,
                onAnnulla = requestAnnullaProcedura,
                busy = state.busy,
            )
            WizardStep.PC_LINK_MODE -> UsbConnectStep(
                onOk = onConfirmPcLinkMode,
                onAnnulla = requestAnnullaProcedura,
                busy = state.busy,
            )
            WizardStep.PC_GUIDE,
            WizardStep.PC_USB_PREPARE,
            WizardStep.PC_COPY_FILES,
            WizardStep.PC_RUN_SCRIPT,
            WizardStep.W2_ROUTINE_READY,
            WizardStep.W2_SCRIPT_FIND,
            WizardStep.W2_SCRIPT_LAUNCH,
            WizardStep.W2_SCRIPT_RESULT,
            WizardStep.W2_ROUTINE_CONFIRM,
            -> PcGuideStep(
                state = state,
                busy = state.busy,
                onConfirmPhase = onConfirmGuidePhase,
                onConfirmAll = onConfirmPcGuide,
                onImportCifs = {
                    when {
                        state.setupResultImported -> Unit
                        state.bundleDetected -> onUseDetectedBundle()
                        else -> openBundle.launch(
                            arrayOf(
                                "application/json",
                                "text/plain",
                                "application/octet-stream",
                                "*/*",
                            ),
                        )
                    }
                },
                onCancel = requestAnnullaProcedura,
            )
            // Legacy BT download: reindirizza alla guida USB (Fase 5) / 6.1.
            WizardStep.PC_BT_DOWNLOAD_BUNDLE -> {
                LaunchedEffect(Unit) {
                    onGoStep(
                        if (state.setupResultImported) {
                            WizardStep.W2_CIFS_INSTALL
                        } else {
                            WizardStep.PC_GUIDE
                        },
                    )
                }
            }
            WizardStep.W2_CIFS_INSTALL -> CifsInstallStep(
                state = state,
                onOpenCifs = {
                    onRefreshCifs()
                    NetworkDriveAssistant.openHelperOrStore(context)
                    onRefreshCifs()
                },
                onFatto = onConfirmCifsInstall,
                onAnnulla = requestAnnullaProcedura,
            )
            WizardStep.W2_CIFS,
            WizardStep.W2_PICK,
            WizardStep.W2_CIFS_BRIDGE,
            WizardStep.W2_SUMMARY,
            WizardStep.W2_CIFS_METHOD,
            WizardStep.W2_PREPARE,
            WizardStep.W2_HELP,
            WizardStep.W2_PASSWORD_HELP,
            -> CifsCardStep(
                state = state,
                onCopyField = { field ->
                    val value = onFieldText(field)
                    if (value.isNotBlank()) copyToClipboard(context, value)
                },
                onCopyPassword = {
                    val pwd = onPasswordText()
                    if (pwd.isNotBlank()) copyToClipboard(context, pwd)
                },
                onRetryRecoverPcData = onRetryRecoverPcData,
                onImportCifsBundle = onImportCifsBundle,
                onOpenCifs = {
                    onRefreshCifs()
                    NetworkDriveAssistant.openHelperOrStore(context)
                    onRefreshCifs()
                },
                onChooseFolder = {
                    if (!state.busy) onRequestOpenSaf { initial -> openTree.launch(initial) }
                },
                onRetry = onRetryVerify,
                onAccessYes = {
                    onAccessYes()
                    onGoToAcquire()
                },
                onAccessNo = onAccessNo,
                onSalva = onConfirmLocal,
                onBack = requestAnnullaProcedura,
            )
            WizardStep.W3_GUIDE -> AnalogGuideStep(
                phases = AnalogSetupGuideContent.cloudPhases(),
                pendingLabel = state.pendingLabel,
                busy = state.busy,
                showCifsButton = false,
                cifsInstalled = state.cifsInstalled,
                onOpenCifs = {},
                onChooseFolder = {
                    if (!state.busy) onRequestOpenSaf { initial -> openTree.launch(initial) }
                },
                onSalva = onConfirmLocal,
                onBack = onBackS0,
            )
            WizardStep.W4_GUIDE -> AnalogGuideStep(
                phases = AnalogSetupGuideContent.nasPhases(),
                pendingLabel = state.pendingLabel,
                busy = state.busy,
                showCifsButton = true,
                cifsInstalled = state.cifsInstalled,
                onOpenCifs = {
                    NetworkDriveAssistant.openHelperOrStore(context)
                    onRefreshCifs()
                },
                onChooseFolder = {
                    if (!state.busy) onRequestOpenSaf { initial -> openTree.launch(initial) }
                },
                onSalva = onConfirmLocal,
                onBack = onBackS0,
            )
            WizardStep.DONE -> W2DoneStep(
                state = state,
                onDone = onDone,
            )
        }

        if (!casoA) {
            state.statusMessage?.let { msg ->
                // Fase 3+: non mostrare residui della copia USB (Fase 2 già eseguita).
                val guideIdx = if (state.step == WizardStep.PC_GUIDE) {
                    PcSetupGuideContent.currentGuidePhaseIndex(state.guidePhaseDone)
                } else {
                    -1
                }
                val staleCopyHint = guideIdx >= 2 && (
                    msg.contains("pronti per essere copiati", ignoreCase = true) ||
                        msg.contains("Set inviato", ignoreCase = true) ||
                        msg.contains("copia sul Desktop", ignoreCase = true)
                    )
                if (!staleCopyHint) {
                    Text(msg, color = MaterialTheme.colorScheme.primary)
                }
            }
            // LOCK 103 #1: su W1 l’errore è già nel passo locale (niente doppio messaggio).
            if (state.step != WizardStep.W1_CONFIRM) {
                state.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
        if (state.busy) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun QuestionText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AvvioProceduraStep(
    state: CatalogSeatWizardUiState,
    onCatalogNameChange: (String) -> Unit,
    onSelectKind: (CatalogSeatKind) -> Unit,
    onDeviceModelChange: (String) -> Unit,
    onPcDiskInternal: (Boolean) -> Unit,
    onPcExternalDriveLetter: (String) -> Unit,
    onContinua: () -> Unit,
    onResumeDraft: () -> Unit,
    onDiscardDraft: () -> Unit,
    onCancel: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onStartCreate: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onStartModify: () -> Unit,
) {
    Text(
        text = stringResource(R.string.hub_avvio_desc),
        style = MaterialTheme.typography.bodyMedium,
    )
    if (state.seatConfigured) {
        Text(
            text = stringResource(
                R.string.hub_s0_current_seat,
                state.catalogName.ifBlank { state.seatLabel }.ifBlank { "—" },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
        )
    }
    if (state.canResumeDraft) {
        Text(stringResource(R.string.hub_s0_resume_hint, state.resumeStepLabel))
        OutlinedButton(onClick = onResumeDraft, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.hub_s0_resume, state.resumeStepLabel))
        }
        TextButton(onClick = onDiscardDraft) {
            Text(stringResource(R.string.hub_s0_discard_draft))
        }
        Spacer(modifier = Modifier.height(4.dp))
    }

    // Bug 5 IME: porta il campo a vista quando la tastiera lo copre.
    val nameBring = remember { BringIntoViewRequester() }
    val modelBring = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    QuestionText(stringResource(R.string.hub_avvio_name_q))
    OutlinedTextField(
        value = state.catalogName,
        onValueChange = onCatalogNameChange,
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(nameBring)
            .onFocusEvent { if (it.isFocused) scope.launch { nameBring.bringIntoView() } },
        singleLine = true,
        placeholder = { Text(stringResource(R.string.hub_avvio_name_default)) },
    )
    if (state.selectedKind == CatalogSeatKind.PC_NOTEBOOK) {
        Text(
            stringResource(R.string.hub_avvio_name_pc_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
        )
    }

    QuestionText(stringResource(R.string.hub_avvio_device_q))
    DeviceKindDropdown(
        selected = state.selectedKind,
        onSelectKind = onSelectKind,
        enabled = !state.busy,
    )

    if (state.selectedKind == CatalogSeatKind.PC_NOTEBOOK) {
        QuestionText(stringResource(R.string.hub_avvio_pc_disk_q))
        PcDiskDropdown(
            internal = state.pcDiskInternal,
            onSelectInternal = onPcDiskInternal,
            enabled = !state.busy,
        )
        if (!state.pcDiskInternal) {
            PcDriveLetterDropdown(
                letter = state.pcExternalDriveLetter,
                onSelect = onPcExternalDriveLetter,
                enabled = !state.busy,
            )
        }
        val previewName = state.catalogName.trim().ifBlank {
            stringResource(R.string.hub_avvio_name_default)
        }
        val previewLetter = if (state.pcDiskInternal) "C" else state.pcExternalDriveLetter
        Text(
            stringResource(R.string.hub_avvio_pc_path_preview, "$previewLetter:\\$previewName"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(R.string.hub_avvio_pc_cifs_nb, previewName),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
        )
    }

    QuestionText(stringResource(R.string.hub_avvio_model_q))
    OutlinedTextField(
        value = state.deviceModel,
        onValueChange = onDeviceModelChange,
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(modelBring)
            .onFocusEvent { if (it.isFocused) scope.launch { modelBring.bringIntoView() } },
        singleLine = true,
        placeholder = { Text(stringResource(R.string.hub_avvio_model_hint)) },
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onCancel,
            enabled = !state.busy,
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_annulla))
        }
        Button(
            onClick = onContinua,
            enabled = !state.busy,
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_avvio_continua))
        }
    }
}

/**
 * Passo 0: menu a tendina chiuso + blocco variabile per dispositivo + OK.
 * Le voci NON sono pulsanti uno sotto l'altro.
 */
@Composable
private fun IntroStep(
    selected: CatalogSeatKind,
    folderPath: String,
    onSelectKind: (CatalogSeatKind) -> Unit,
    onFolderPathChange: (String) -> Unit,
    onOk: () -> Unit,
    onCancel: () -> Unit,
    busy: Boolean,
) {
    var localVolume by remember { mutableStateOf(LocalVolume.PRIMARY) }
    Text(stringResource(R.string.hub_s1_body))
    DeviceKindDropdown(
        selected = selected,
        onSelectKind = onSelectKind,
        enabled = !busy,
    )
    when (selected) {
        CatalogSeatKind.PC_NOTEBOOK -> {
            Text(
                stringResource(R.string.hub_s0_pc_guided_intro),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(R.string.hub_s0_pc_procedure_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.hub_s0_pc_procedure_steps),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = folderPath,
                onValueChange = onFolderPathChange,
                label = { Text(stringResource(R.string.hub_w2_folder_path_label)) },
                supportingText = {
                    Text(
                        "${stringResource(R.string.hub_s0_valori_modificabili)}. " +
                            stringResource(R.string.hub_s2_pc_path_hint),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !busy,
            )
        }
        CatalogSeatKind.LOCAL_DEVICE -> {
            Text(
                stringResource(R.string.hub_s0_local_volume_intro),
                style = MaterialTheme.typography.bodyMedium,
            )
            LocalVolumeDropdown(
                selected = localVolume,
                onSelect = { localVolume = it },
                enabled = !busy,
            )
            Text(
                stringResource(R.string.hub_s0_stub_procedure_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            )
        }
        CatalogSeatKind.CLOUD_DRIVE,
        CatalogSeatKind.NETWORK_NAS,
        -> {
            Text(
                stringResource(R.string.hub_s0_stub_procedure_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            )
        }
        CatalogSeatKind.NONE -> Unit
    }
    Text(
        stringResource(R.string.hub_s0_when_ready),
        style = MaterialTheme.typography.bodyMedium,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onCancel, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_indietro))
        }
        Button(onClick = onOk, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_checklist_ok))
        }
    }
}

private enum class LocalVolume { PRIMARY, SECONDARY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PcDiskDropdown(
    internal: Boolean,
    onSelectInternal: (Boolean) -> Unit,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val label = if (internal) {
        stringResource(R.string.hub_avvio_pc_disk_internal)
    } else {
        stringResource(R.string.hub_avvio_pc_disk_external)
    }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        OutlinedTextField(
            value = label,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.hub_avvio_pc_disk_q)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.hub_avvio_pc_disk_internal)) },
                onClick = {
                    onSelectInternal(true)
                    expanded = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.hub_avvio_pc_disk_external)) },
                onClick = {
                    onSelectInternal(false)
                    expanded = false
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PcDriveLetterDropdown(
    letter: String,
    onSelect: (String) -> Unit,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val letters = remember { ('D'..'Z').map { it.toString() } }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        OutlinedTextField(
            value = letter.ifBlank { "D" },
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.hub_avvio_pc_disk_letter)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            letters.forEach { L ->
                DropdownMenuItem(
                    text = { Text("$L:") },
                    onClick = {
                        onSelect(L)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DeviceKindDropdown(
    selected: CatalogSeatKind,
    onSelectKind: (CatalogSeatKind) -> Unit,
    enabled: Boolean,
) {
    check(WizardUiContract.DEVICE_SELECTION_USES_DROPDOWN)
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        CatalogSeatKind.LOCAL_DEVICE to R.string.hub_kind_local,
        CatalogSeatKind.PC_NOTEBOOK to R.string.hub_kind_pc,
        CatalogSeatKind.CLOUD_DRIVE to R.string.hub_kind_drive,
        CatalogSeatKind.NETWORK_NAS to R.string.hub_kind_nas,
    )
    val selectedLabel = stringResource(
        options.firstOrNull { it.first == selected }?.second ?: R.string.hub_kind_pc,
    )
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.hub_combo_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (kind, labelRes) ->
                DropdownMenuItem(
                    text = { Text(stringResource(labelRes)) },
                    onClick = {
                        onSelectKind(kind)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocalVolumeDropdown(
    selected: LocalVolume,
    onSelect: (LocalVolume) -> Unit,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val label = when (selected) {
        LocalVolume.PRIMARY -> stringResource(R.string.hub_s0_volume_primary)
        LocalVolume.SECONDARY -> stringResource(R.string.hub_s0_volume_secondary)
    }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
    ) {
        OutlinedTextField(
            value = label,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.hub_s0_volume_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.hub_s0_volume_primary)) },
                onClick = {
                    onSelect(LocalVolume.PRIMARY)
                    expanded = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.hub_s0_volume_secondary)) },
                onClick = {
                    onSelect(LocalVolume.SECONDARY)
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun AvailabilityChecklistStep(
    onOk: () -> Unit,
    onAnnulla: () -> Unit,
    busy: Boolean,
) {
    Text(stringResource(R.string.hub_pc1_intro))
    // REV4: tre requisiti del template — bullet ✔ uniformi.
    UsbSetupBulletList(
        lines = listOf(
            stringResource(R.string.hub_pc1_item_phone),
            stringResource(R.string.hub_pc1_item_pc),
            stringResource(R.string.hub_pc1_item_cable),
        ),
    )
    Text(
        stringResource(R.string.hub_s0_when_ready),
        style = MaterialTheme.typography.bodyMedium,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onAnnulla, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_pc_guide_cancel))
        }
        Button(onClick = onOk, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_checklist_ok))
        }
    }
}

/** LOCK casi A/B · A3: Questo dispositivo — nome + Attiva apre SAF (niente All-files). */
@Composable
private fun LocalActivateStep(
    catalogName: String,
    busy: Boolean,
    errorMessage: String?,
    statusMessage: String? = null,
    onCatalogNameChange: (String) -> Unit,
    onActivate: () -> Unit,
    onBack: () -> Unit,
) {
    Text(
        stringResource(R.string.hub_w1_question),
        fontWeight = FontWeight.SemiBold,
    )
    Text(
        stringResource(R.string.hub_w1_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
    )
    OutlinedTextField(
        value = catalogName,
        onValueChange = onCatalogNameChange,
        enabled = !busy,
        singleLine = true,
        label = { Text(stringResource(R.string.hub_w1_name_label)) },
        supportingText = { Text(stringResource(R.string.hub_w1_name_hint)) },
        modifier = Modifier.fillMaxWidth(),
    )
    if (!statusMessage.isNullOrBlank()) {
        Text(
            statusMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
        )
    }
    if (!errorMessage.isNullOrBlank()) {
        Text(
            errorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
    Button(
        onClick = onActivate,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text(stringResource(R.string.hub_w1_confirm))
        }
    }
    OutlinedButton(onClick = onBack, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.hub_indietro))
    }
}

@Composable
private fun AnalogGuideStep(
    phases: List<AnalogSetupGuideContent.Phase>,
    pendingLabel: String,
    busy: Boolean,
    showCifsButton: Boolean,
    cifsInstalled: Boolean,
    onOpenCifs: () -> Unit,
    onChooseFolder: () -> Unit,
    onSalva: () -> Unit,
    onBack: () -> Unit,
) {
    var expandedIndex by remember { mutableStateOf(0) }
    var phaseDone by remember(phases.size) {
        mutableStateOf(BooleanArray(phases.size) { false })
    }
    phases.forEachIndexed { index, phase ->
        val open = expandedIndex == index
        val unlocked = index == 0 || (0 until index).all { phaseDone[it] }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = unlocked) {
                        expandedIndex = if (open) -1 else index
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    phase.title,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(if (open) "▾" else "▸", color = MaterialTheme.colorScheme.primary)
            }
            if (open) {
                Text(
                    phase.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                )
                if (showCifsButton && index == 0) {
                    Button(onClick = onOpenCifs, modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                        Text(
                            if (cifsInstalled) {
                                stringResource(R.string.hub_cifs_open)
                            } else {
                                stringResource(R.string.hub_cifs_install)
                            },
                        )
                    }
                }
                if (!phaseDone[index] && unlocked) {
                    Text(phase.confirmMessage, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = {
                            phaseDone = phaseDone.copyOf().also { it[index] = true }
                            if (index < phases.lastIndex) expandedIndex = index + 1
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.hub_avanti))
                    }
                } else if (phaseDone[index]) {
                    Text(
                        stringResource(R.string.hub_pc_guide_checkpoint_ok),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
    if (pendingLabel.isNotBlank()) {
        Text(
            text = com.renatizzi.photovideomanager.domain.hub.CatalogSeatRowFormatter
                .displayPath(pendingLabel),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
    val allDone = phaseDone.all { it }
    Button(
        onClick = onChooseFolder,
        enabled = !busy && allDone,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.hub_choose_folder))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_indietro))
        }
        Button(
            onClick = onSalva,
            enabled = !busy && allDone && pendingLabel.isNotBlank(),
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_pc_guide_confirm))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UsbConnectStep(
    onOk: () -> Unit,
    onAnnulla: () -> Unit,
    busy: Boolean,
) {
    // Titolo fase già nel sottotitolo chrome (REV4).
    Text(
        PcSetupGuideContent.associationDescription(),
        style = MaterialTheme.typography.bodyMedium,
    )
    Text(
        PcSetupGuideContent.cosaFareLabel(),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
    )
    UsbSetupBulletList(lines = PcSetupGuideContent.usbConnectBullets())
    Text(
        stringResource(R.string.hub_s0_when_ready),
        style = MaterialTheme.typography.bodyMedium,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onAnnulla, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_pc_guide_cancel))
        }
        Button(onClick = onOk, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_checklist_ok))
        }
    }
}

/**
 * Bullet REV4: simbolo di spunta del template (✔), rientro e spaziatura uniformi.
 * Marker e testo su colonne separate così il wrap del testo resta allineato.
 */
@Composable
private fun UsbSetupBulletList(
    lines: List<String>,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val alpha = if (enabled) 0.9f else 0.45f
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        lines.forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = PcSetupGuideContent.BULLET_MARK,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                )
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun UsbSetupPrintGuideRow(
    onOpenGuide: () -> Unit,
) {
    // Stesso punto in ogni videata della procedura: riga stampa guida (niente strip).
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontSize = 16.sp,
                ),
            ) {
                append(PcSetupGuideContent.guideDescription())
            }
            append(' ')
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
            ) {
                append("🖨")
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenGuide),
    )
}

@Composable
private fun PcGuideStep(
    state: CatalogSeatWizardUiState,
    busy: Boolean,
    onConfirmPhase: (Int) -> Unit,
    onConfirmAll: () -> Unit,
    onImportCifs: () -> Unit,
    onCancel: () -> Unit,
) {
    val phases = remember { PcSetupGuideContent.usbPhases() }
    val phaseDone = state.guidePhaseDone
    val index = PcSetupGuideContent.currentGuidePhaseIndex(phaseDone)
    val phase = phases[index]
    val done = phaseDone.getOrElse(index) { false }
    val unlocked = index == 0 || phaseDone.take(index).all { it }
    val ctaEnabled = !busy && unlocked && (index != 4 || state.setupResultImported)

    // Una sola fase per pagina (REV4): titolo già nel sottotitolo chrome.
    UsbSetupBulletList(lines = phase.bullets, enabled = unlocked)
    if (index == 4 && !done) {
        Text(
            stringResource(R.string.hub_pc_import_download_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
        )
        Button(
            onClick = onImportCifs,
            enabled = !busy && !state.setupResultImported,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.hub_pc_import_cifs))
        }
    }
    // «Quando pronto clicca su OK» solo con CTA OK (Fase 1); le fasi Fatto non lo ripetono.
    if (phase.actionLabel == "OK") {
        Text(
            stringResource(R.string.hub_s0_when_ready),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    // Bottoni sempre visibili; etichetta CTA = specifica (OK / Fatto).
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onCancel,
            enabled = !busy,
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_pc_guide_cancel))
        }
        Button(
            onClick = {
                if (index == 4) onConfirmAll() else onConfirmPhase(index)
            },
            enabled = ctaEnabled && !done,
            modifier = Modifier.weight(1f),
        ) {
            Text(phase.actionLabel)
        }
    }
    if (done) {
        Text(
            PcSetupGuideContent.phaseCompletedLabel(index),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF2E7D32),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                .padding(8.dp),
        )
    }
}

@Composable
private fun CifsInstallStep(
    state: CatalogSeatWizardUiState,
    onOpenCifs: () -> Unit,
    onFatto: () -> Unit,
    onAnnulla: () -> Unit,
) {
    // Titolo fase già nel sottotitolo chrome — solo testi REV4.
    UsbSetupBulletList(lines = PcSetupGuideContent.cifs61Bullets())
    // LOCK #3: pulsante sempre attivo — apre l’app se presente, altrimenti store.
    Button(
        onClick = onOpenCifs,
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            stringResource(
                if (state.cifsInstalled) R.string.hub_cifs_open else R.string.hub_pc_cifs_install_open,
            ),
        )
    }
    Text(
        stringResource(R.string.hub_s0_when_ready),
        style = MaterialTheme.typography.bodyMedium,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onAnnulla, enabled = !state.busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_pc_guide_cancel))
        }
        Button(
            onClick = onFatto,
            enabled = !state.busy,
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_checklist_ok))
        }
    }
    if (state.cifsInstalled) {
        Text(
            "${PcSetupGuideContent.BULLET_MARK} CIFS Documents Provider presente.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF2E7D32),
        )
    }
}

private fun openSetupGuidePdf(context: Context) {
    runCatching {
        val dir = File(context.cacheDir, "setup_guide").apply { mkdirs() }
        val out = File(dir, "Guida_Setup_Catalogo_USB_ONLY.pdf")
        if (!out.isFile || out.length() == 0L) {
            context.assets.open(PcSetupGuideContent.GUIDE_PDF_ASSET).use { input ->
                out.outputStream().use { output -> input.copyTo(output) }
            }
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            out,
        )
        val view = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(view)
    }
}

@Composable
private fun BtPrepareChecklistStep(
    onOk: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean,
    statusMessage: String? = null,
) {
    Text(stringResource(R.string.hub_pc2_intro))
    statusMessage?.let {
        Text(
            it,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    val items = listOf(
        WizardChecklistItem(stringResource(R.string.hub_pc2_item_unlocked)),
        WizardChecklistItem(stringResource(R.string.hub_pc2_item_connect)),
        WizardChecklistItem(stringResource(R.string.hub_pc2_item_pair_how)),
        WizardChecklistItem(
            label = stringResource(R.string.hub_pc2_item_transfer),
            nestedBullets = listOf(
                WizardNestedBullet(stringResource(R.string.hub_pc2_bullet_notif)),
                WizardNestedBullet(stringResource(R.string.hub_pc2_bullet_tap)),
                WizardNestedBullet(stringResource(R.string.hub_pc2_bullet_choose)),
                WizardNestedBullet(stringResource(R.string.hub_pc2_bullet_allow)),
            ),
        ),
    )
    ChecklistOkBlock(items = items, onOk = onOk, onBack = onBack, busy = busy)
    Text(
        stringResource(R.string.hub_pc2_tip_phonelink),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
    )
}

@Composable
private fun DownloadBundleStep(
    state: CatalogSeatWizardUiState,
    onPickBundle: () -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    Text(stringResource(R.string.hub_pc4b_intro_v3))
    Text(
        stringResource(R.string.hub_pc4b_file_expected_v3),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
    )
    if (!state.setupResultImported) {
        Text(
            stringResource(R.string.hub_pc4b_waiting),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    } else {
        Text(
            stringResource(R.string.hub_import_ok),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        state.statusMessage?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
    Button(
        onClick = onPickBundle,
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.hub_pc4b_pick))
    }
    Text(
        text = "Quando pronto clicca su [OK] per copiare i dati su CIFS",
        style = MaterialTheme.typography.bodyMedium,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack, enabled = !state.busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_indietro))
        }
        Button(
            onClick = onContinue,
            enabled = !state.busy &&
                state.setupResultImported &&
                SetupLanAnnounce.isIpv4(state.pcHostIp) &&
                state.cifsUserQualified.contains('\\') &&
                state.temporaryPassword.isNotBlank(),
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_avanti))
        }
    }
}

@Composable
private fun CopyFilesChecklistStep(
    onOk: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean,
    scriptPrepared: Boolean,
    statusMessage: String? = null,
) {
    Text(stringResource(R.string.hub_pc3_intro))
    statusMessage?.let {
        Text(
            it,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    val items = listOf(
        WizardChecklistItem(
            label = stringResource(R.string.hub_pc3_item_download),
            nestedBullets = listOf(
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_explorer)),
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_thispc)),
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_phone)),
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_dbl)),
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_mem)),
            ),
        ),
        WizardChecklistItem(
            label = stringResource(R.string.hub_pc3_item_copy),
            nestedBullets = listOf(
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_search)),
                WizardNestedBullet(
                    text = stringResource(R.string.hub_pc3_b_file1),
                    marker = "✓",
                    extraStart = 16.dp,
                ),
                WizardNestedBullet(
                    text = stringResource(R.string.hub_pc3_b_file2),
                    marker = "✓",
                    extraStart = 16.dp,
                ),
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_ctrlc)),
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_ctrlv)),
            ),
        ),
        WizardChecklistItem(
            label = stringResource(R.string.hub_pc3_item_verify),
            nestedBullets = listOf(
                WizardNestedBullet(stringResource(R.string.hub_pc3_b_verify)),
            ),
        ),
    )
    ChecklistOkBlock(
        items = items,
        onOk = onOk,
        onBack = onBack,
        busy = busy,
        okEnabledExtra = scriptPrepared,
        showWhenReadyHint = true,
    )
}

@Composable
private fun ScriptChecklistStep(
    onOk: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean,
) {
    Text(stringResource(R.string.hub_pc4_intro))
    val items = listOf(
        WizardChecklistItem(stringResource(R.string.hub_pc4_item_1)),
        WizardChecklistItem(stringResource(R.string.hub_pc4_item_2)),
        WizardChecklistItem(stringResource(R.string.hub_pc4_item_3)),
    )
    ChecklistOkBlock(items = items, onOk = onOk, onBack = onBack, busy = busy)
}

@Composable
private fun ChecklistOkBlock(
    items: List<WizardChecklistItem>,
    onOk: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean,
    okEnabledExtra: Boolean = true,
    showWhenReadyHint: Boolean = true,
    showOk: Boolean = true,
) {
    var flags by remember(items.size) { mutableStateOf(BooleanArray(items.size) { false }) }
    WizardChecklistBlock(
        items = items,
        checked = flags,
        onToggle = { index ->
            flags = flags.copyOf().also { it[index] = !it[index] }
        },
        enabled = !busy,
    )
    if (showWhenReadyHint) {
        Text(
            stringResource(R.string.hub_s0_when_ready),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_indietro))
        }
        if (showOk) {
            Button(
                onClick = onOk,
                enabled = !busy && okEnabledExtra && allChecklistChecked(flags),
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.hub_checklist_ok))
            }
        }
    }
}

@Composable
private fun DeviceKnownStep(
    kind: CatalogSeatKind,
    knownLabel: String,
    pendingLabel: String,
    busy: Boolean,
    onChooseFolder: () -> Unit,
    onNewProcedure: () -> Unit,
    onSalva: () -> Unit,
    onBack: () -> Unit,
) {
    val isNas = kind == CatalogSeatKind.NETWORK_NAS
    Text(
        if (isNas) {
            stringResource(R.string.hub_device_known_nas_body, knownLabel)
        } else {
            stringResource(R.string.hub_device_known_pc_body, knownLabel)
        },
    )
    if (pendingLabel.isNotBlank()) {
        Text(
            text = stringResource(R.string.hub_device_known_pending, pendingLabel),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
        )
    }
    Button(
        onClick = onChooseFolder,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.acquisisci_add_choose_known_folder))
    }
    OutlinedButton(
        onClick = onNewProcedure,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            if (isNas) {
                stringResource(R.string.hub_device_known_new_nas)
            } else {
                stringResource(R.string.hub_device_known_new_pc)
            },
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onBack,
            enabled = !busy,
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_indietro))
        }
        Button(
            onClick = onSalva,
            enabled = !busy && pendingLabel.isNotBlank(),
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_salva))
        }
    }
}

@Composable
private fun PcShareReadyStep(
    kind: CatalogSeatKind,
    procedureMode: ProcedureMode,
    onProcedureMode: (ProcedureMode) -> Unit,
    onAvvia: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean,
) {
    val intro = if (kind == CatalogSeatKind.NETWORK_NAS) {
        stringResource(R.string.hub_pc_share_ready_intro_nas)
    } else {
        stringResource(R.string.hub_pc_share_ready_intro)
    }
    Text(intro)
    Text(
        stringResource(R.string.hub_pc_share_ready_question),
        fontWeight = FontWeight.SemiBold,
    )
    ProcedureModeDropdown(
        selected = procedureMode,
        onSelect = onProcedureMode,
        enabled = !busy,
    )
    Button(
        onClick = onAvvia,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.hub_procedure_avvia))
    }
    TextButton(onClick = onBack, enabled = !busy) {
        Text(stringResource(R.string.hub_indietro))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProcedureModeDropdown(
    selected: ProcedureMode,
    onSelect: (ProcedureMode) -> Unit,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val label = when (selected) {
        ProcedureMode.RAPIDA -> stringResource(R.string.hub_procedure_rapida)
        ProcedureMode.GUIDATA -> stringResource(R.string.hub_procedure_guidata)
    }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        OutlinedTextField(
            value = label,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            label = { Text(stringResource(R.string.hub_pc_share_ready_question)) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.hub_procedure_rapida)) },
                onClick = {
                    onSelect(ProcedureMode.RAPIDA)
                    expanded = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.hub_procedure_guidata)) },
                onClick = {
                    onSelect(ProcedureMode.GUIDATA)
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun FolderChoiceStep(
    body: String,
    pendingLabel: String,
    catalogName: String,
    deviceModel: String,
    memoryLabel: String,
    busy: Boolean,
    onChooseFolder: () -> Unit,
    onSalva: () -> Unit,
    onBack: () -> Unit,
    onEsc: () -> Unit,
) {
    @Suppress("UNUSED_PARAMETER")
    val unusedBack = onBack
    Text(body)
    if (pendingLabel.isNotBlank()) {
        val path = com.renatizzi.photovideomanager.domain.hub.CatalogSeatRowFormatter
            .displayPath(pendingLabel)
        val detail = buildString {
            append(catalogName.ifBlank { com.renatizzi.photovideomanager.domain.hub.CatalogSeat.DEFAULT_CATALOG_NAME })
            append(" · ")
            append(
                deviceModel.ifBlank {
                    com.renatizzi.photovideomanager.domain.hub.CatalogSeat.DEFAULT_DEVICE_MODEL
                },
            )
            if (memoryLabel == com.renatizzi.photovideomanager.domain.hub.CatalogSeat.MEMORY_SECONDARY) {
                append(" SD")
            }
            append(' ')
            append(path)
        }
        Text(
            text = stringResource(R.string.catalog_seat_row_name, detail),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
        )
    }
    Button(
        onClick = onChooseFolder,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.hub_choose_folder))
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onEsc,
            enabled = !busy,
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_annulla))
        }
        Button(
            onClick = onSalva,
            enabled = !busy && pendingLabel.isNotBlank(),
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.hub_salva))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CifsCardStep(
    state: CatalogSeatWizardUiState,
    onCopyField: (CifsCopyField) -> Unit,
    onCopyPassword: () -> Unit,
    onRetryRecoverPcData: () -> Unit,
    onImportCifsBundle: () -> Unit,
    onOpenCifs: () -> Unit,
    onChooseFolder: () -> Unit,
    onRetry: () -> Unit,
    onAccessYes: () -> Unit,
    onAccessNo: () -> Unit,
    onSalva: () -> Unit,
    onBack: () -> Unit,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    // Ordine = maschera CIFS Connection: Name, Storage, Domain, Host, Port, DFS, User, Password, Folder.
    var rowFlags by remember { mutableStateOf(BooleanArray(7) { false }) }
    var cifsSavedConfirmed by remember { mutableStateOf(false) }
    val salvaBring = remember { BringIntoViewRequester() }
    @Suppress("UNUSED_VARIABLE", "UNUSED_PARAMETER")
    val unusedParams = listOf(onAccessYes, onAccessNo, onRetryRecoverPcData, onImportCifsBundle, onOpenCifs)
    val share = state.shareName.ifBlank { WindowsCatalogSetupScript.DEFAULT_SHARE }
    val user = state.cifsUserQualified.trim().ifBlank {
        WindowsCatalogSetupScript.cifsUserCopyText(state.userName)
    }
    val hostValue = state.pcHostIp.trim().ifBlank {
        stringResource(R.string.hub_b5b_host_placeholder)
    }
    val storageValue = stringResource(R.string.hub_b5b_storage_value)
    val password = state.temporaryPassword
    val hasPassword = password.isNotBlank()
    val hostReady = state.pcHostIp.trim().isNotBlank()
    val readyForPick =
        state.cifsInstalled &&
            state.setupResultImported &&
            hasPassword &&
            hostReady &&
            cifsSavedConfirmed
    val catalogPickDone = state.pendingTreeUri != null
    val pickFailed =
        state.verification == SeatVerificationUi.FAILED ||
            state.verification == SeatVerificationUi.UNREACHABLE
    // Dopo Salva fallito pending viene azzerato: Attiva torna usabile per un nuovo tentativo.
    val attivaEnabled = !state.busy && readyForPick && (!catalogPickDone || pickFailed)
    LaunchedEffect(state.pendingTreeUri, state.verification) {
        if (catalogPickDone && !pickFailed) {
            kotlinx.coroutines.delay(80)
            salvaBring.bringIntoView()
        }
    }

    // Titolo fase già nel sottotitolo chrome (REV4 Fase 7).
    UsbSetupBulletList(lines = PcSetupGuideContent.cifs62Bullets())
    if (!state.setupResultImported || !hostReady || !hasPassword) {
        Text(
            stringResource(R.string.hub_pc_cifs_missing_reimport),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
        OutlinedButton(
            onClick = onBack,
            enabled = !state.busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.hub_pc_guide_cancel))
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_name),
            value = share,
            actionLabel = stringResource(R.string.hub_copy),
            onAction = { onCopyField(CifsCopyField.NAME) },
            checked = rowFlags[0],
            onCheckedChange = { rowFlags = rowFlags.copyOf().also { it[0] = !it[0] } },
            enabled = !state.busy,
        )
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_storage),
            value = storageValue,
            actionLabel = stringResource(R.string.hub_copy),
            onAction = { onCopyField(CifsCopyField.STORAGE) },
            checked = rowFlags[1],
            onCheckedChange = { rowFlags = rowFlags.copyOf().also { it[1] = !it[1] } },
            enabled = !state.busy,
        )
        // LOCK #3: Domain/DFS — solo titolo + valore, niente quadrati selezione né istruzioni.
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_domain),
            value = "",
            actionLabel = null,
            onAction = null,
            checked = null,
            onCheckedChange = null,
            enabled = !state.busy,
            reserveCheckboxSlot = false,
        )
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_host),
            value = hostValue,
            actionLabel = stringResource(R.string.hub_copy),
            onAction = if (hostReady) {
                { onCopyField(CifsCopyField.HOST) }
            } else {
                null
            },
            checked = rowFlags[2],
            onCheckedChange = { rowFlags = rowFlags.copyOf().also { it[2] = !it[2] } },
            enabled = !state.busy,
        )
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_port),
            value = "445",
            actionLabel = stringResource(R.string.hub_copy),
            onAction = { onCopyField(CifsCopyField.PORT) },
            checked = rowFlags[3],
            onCheckedChange = { rowFlags = rowFlags.copyOf().also { it[3] = !it[3] } },
            enabled = !state.busy,
        )
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_dfs),
            value = stringResource(R.string.hub_b5b_dfs_value),
            actionLabel = null,
            onAction = null,
            checked = null,
            onCheckedChange = null,
            enabled = !state.busy,
            reserveCheckboxSlot = false,
        )
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_user),
            value = user,
            actionLabel = stringResource(R.string.hub_copy),
            onAction = { onCopyField(CifsCopyField.USERNAME) },
            checked = rowFlags[4],
            onCheckedChange = { rowFlags = rowFlags.copyOf().also { it[4] = !it[4] } },
            enabled = !state.busy,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Checkbox(
                    checked = rowFlags[5],
                    onCheckedChange = {
                        if (!state.busy) {
                            rowFlags = rowFlags.copyOf().also { it[5] = !it[5] }
                        }
                    },
                    enabled = !state.busy,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.hub_b5b_label_password),
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = when {
                        !hasPassword -> "—"
                        passwordVisible -> password
                        else -> "•".repeat(password.length.coerceAtMost(16))
                    },
                    fontFamily = FontFamily.Monospace,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
            if (hasPassword) {
                TextButton(
                    onClick = { passwordVisible = !passwordVisible },
                    enabled = !state.busy,
                ) {
                    Text(
                        stringResource(
                            if (passwordVisible) R.string.hub_hide else R.string.hub_show,
                        ),
                    )
                }
                TextButton(onClick = onCopyPassword, enabled = !state.busy) {
                    Text(stringResource(R.string.hub_copy))
                }
            }
        }
        if (!hasPassword) {
            Text(
                stringResource(R.string.hub_password_missing_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        CifsFieldRow(
            label = stringResource(R.string.hub_b5b_label_folder),
            value = share,
            actionLabel = stringResource(R.string.hub_copy),
            onAction = { onCopyField(CifsCopyField.FOLDER) },
            checked = rowFlags[6],
            onCheckedChange = { rowFlags = rowFlags.copyOf().also { it[6] = !it[6] } },
            enabled = !state.busy,
        )
        Text(
            stringResource(R.string.hub_b5b_optional_fields_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
        )
    }

    Text(
        stringResource(R.string.hub_pc_outcome_cifs_ok),
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF2E7D32),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
            .padding(8.dp),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !state.busy) { cifsSavedConfirmed = !cifsSavedConfirmed },
        verticalAlignment = Alignment.Top,
    ) {
        Checkbox(
            checked = cifsSavedConfirmed,
            onCheckedChange = { if (!state.busy) cifsSavedConfirmed = it },
            enabled = !state.busy,
        )
        Text(
            text = stringResource(R.string.hub_pc5_item_saved),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 4.dp, top = 12.dp),
        )
    }

    Text(
        stringResource(R.string.hub_pc5_ultima_azione),
        style = MaterialTheme.typography.bodyMedium,
    )
    if (!readyForPick) {
        Text(
            text = buildString {
                append(stringResource(R.string.hub_pc5_activate_blocked))
                if (!state.cifsInstalled) {
                    append("\n• CIFS non installata — torna alla Fase 6")
                }
                if (!state.setupResultImported) append("\n• ").append(stringResource(R.string.hub_pc_cifs_missing_reimport))
                if (!hasPassword) append("\n• ").append(stringResource(R.string.hub_password_missing_hint))
                if (!hostReady) append("\n• Host assente nel JSON — reimporta DATI_CIFS.json")
                if (!cifsSavedConfirmed) append("\n• ").append(stringResource(R.string.hub_pc5_item_saved))
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
    Button(
        onClick = onChooseFolder,
        enabled = attivaEnabled,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.hub_pc5_activate_link))
    }
    if (pickFailed) {
        Text(
            stringResource(R.string.hub_pc5_activate_retry_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    } else if (catalogPickDone) {
        Text(
            stringResource(R.string.hub_pc5_activate_done_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
        )
    }

    val statusText = when (state.verification) {
        SeatVerificationUi.NONE -> stringResource(R.string.hub_s6_status_idle)
        SeatVerificationUi.IN_PROGRESS -> stringResource(R.string.hub_s6_status_progress)
        SeatVerificationUi.VERIFIED -> stringResource(R.string.hub_s6_status_ok)
        SeatVerificationUi.UNREACHABLE -> stringResource(R.string.hub_s6_status_unreachable)
        SeatVerificationUi.FAILED -> stringResource(R.string.hub_s6_status_failed)
    }
    val statusColor = when (state.verification) {
        SeatVerificationUi.VERIFIED -> MaterialTheme.colorScheme.primary
        SeatVerificationUi.UNREACHABLE,
        SeatVerificationUi.FAILED,
        -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
    }
    if (state.verification != SeatVerificationUi.NONE) {
        Text(statusText, color = statusColor, fontWeight = FontWeight.Medium)
    }
    if (state.pendingLabel.isNotBlank() && state.verification != SeatVerificationUi.NONE) {
        Text(
            text = state.pendingLabel,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
    if (state.pendingTreeUri != null && state.pendingLabel.isNotBlank()) {
        Text(
            text = stringResource(R.string.hub_folder_summary_title),
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = state.pendingLabel,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
        Button(
            onClick = onSalva,
            enabled = !state.busy,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(salvaBring),
        ) {
            Text(stringResource(R.string.hub_salva))
        }
    }
    if (state.pendingTreeUri != null &&
        (state.verification == SeatVerificationUi.FAILED ||
            state.verification == SeatVerificationUi.UNREACHABLE)
    ) {
        OutlinedButton(
            onClick = onRetry,
            enabled = !state.busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.hub_s6_retry))
        }
    }

    OutlinedButton(onClick = onBack, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.hub_pc_guide_cancel))
    }
}

@Composable
private fun CifsFieldRow(
    label: String,
    value: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    checked: Boolean?,
    onCheckedChange: (() -> Unit)?,
    hint: String? = null,
    enabled: Boolean = true,
    /** Riserva sempre lo slot checkbox (allineamento Domain/DFS con le altre righe). */
    reserveCheckboxSlot: Boolean = true,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (reserveCheckboxSlot) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (checked != null && onCheckedChange != null) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { if (enabled) onCheckedChange() },
                        enabled = enabled,
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            // Valore sempre presente (anche vuoto) cosi' Domain ha un "riquadro" come gli altri.
            Text(
                text = value.ifEmpty { " " },
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
            if (hint != null) {
                Text(
                    hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
        }
        if (actionLabel != null) {
            TextButton(
                onClick = { onAction?.invoke() },
                enabled = enabled && onAction != null,
            ) {
                Text(actionLabel)
            }
        } else {
            // Stesso spazio del bottone Copia: allinea i riquadri a sinistra.
            Spacer(modifier = Modifier.size(width = 64.dp, height = 1.dp))
        }
    }
}

@Composable
private fun W2DoneStep(
    state: CatalogSeatWizardUiState,
    onDone: () -> Unit,
) {
    Text(
        stringResource(R.string.hub_done_riepilogo_dati),
        fontWeight = FontWeight.Medium,
    )
    val seat = state.completedSeat
    if (seat != null) {
        com.renatizzi.photovideomanager.ui.common.CatalogSeatStatusRow(
            status = com.renatizzi.photovideomanager.domain.hub.CatalogSeatStatus(
                seat = seat,
                reachability = com.renatizzi.photovideomanager.domain.hub.CatalogSeatReachability.REACHABLE,
            ),
            onOpenSeat = {},
            showWhenMissing = false,
        )
        Text(
            stringResource(R.string.hub_done_censito_ok),
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            color = MaterialTheme.colorScheme.primary,
        )
    } else {
        val name = state.catalogName.ifBlank {
            com.renatizzi.photovideomanager.domain.hub.CatalogSeat.DEFAULT_CATALOG_NAME
        }
        Text(
            stringResource(R.string.hub_done_body, name),
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
        )
        Text(
            stringResource(R.string.hub_done_censito_ko),
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            color = MaterialTheme.colorScheme.error,
        )
    }
    Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.hub_avvio_continua))
    }
}

@Composable
private fun QuestionGuide(
    intro: String,
    question: String?,
    primary: String,
    onPrimary: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean = false,
) {
    Text(intro)
    if (question != null) QuestionText(question)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_indietro))
        }
        Button(onClick = onPrimary, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(primary)
        }
    }
}

@Composable
private fun SimpleGuide(
    body: String,
    primary: String,
    onPrimary: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean = false,
) {
    Text(body)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.hub_indietro))
        }
        Button(onClick = onPrimary, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text(primary)
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("MediaManager CIFS", text))
}
