package com.renatizzi.photovideomanager.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.renatizzi.photovideomanager.R
import com.renatizzi.photovideomanager.application.CatalogFacade
import com.renatizzi.photovideomanager.ui.acquire.AcquireFlowStep
import com.renatizzi.photovideomanager.ui.acquire.AcquireViewModel
import com.renatizzi.photovideomanager.ui.census.CensusViewModel
import com.renatizzi.photovideomanager.ui.census.SourceBrowseScreen
import com.renatizzi.photovideomanager.ui.census.SourceBrowseViewModel
import com.renatizzi.photovideomanager.ui.clean.CleanScreen
import com.renatizzi.photovideomanager.ui.clean.CleanViewModel
import com.renatizzi.photovideomanager.ui.config.ConfigScreen
import com.renatizzi.photovideomanager.ui.home.FeatureStubScreen
import com.renatizzi.photovideomanager.ui.home.HomeScreen
import com.renatizzi.photovideomanager.ui.home.HomeViewModel
import com.renatizzi.photovideomanager.ui.home.MacroHubScreen
import com.renatizzi.photovideomanager.ui.home.MacroNavigation
import com.renatizzi.photovideomanager.ui.hub.CatalogSeatWizardScreen
import com.renatizzi.photovideomanager.ui.hub.CatalogSeatWizardViewModel
import com.renatizzi.photovideomanager.ui.hub.CatalogUpdateScreen
import com.renatizzi.photovideomanager.ui.hub.CatalogUpdateViewModel
import com.renatizzi.photovideomanager.ui.preview.AcquisisciStaticScreen
import com.renatizzi.photovideomanager.ui.preview.AggiornaStaticScreen
import com.renatizzi.photovideomanager.ui.preview.ComponiLandingStaticScreen
import com.renatizzi.photovideomanager.ui.preview.ImportaStaticScreen
import com.renatizzi.photovideomanager.ui.restore.RipristinaLandingScreen
import com.renatizzi.photovideomanager.ui.search.SearchScreen
import com.renatizzi.photovideomanager.ui.search.SearchViewModel
import com.renatizzi.photovideomanager.ui.shell.PvmScaffold
import com.renatizzi.photovideomanager.ui.shell.ShellTab
import com.renatizzi.photovideomanager.ui.theme.PvmTheme
import com.renatizzi.photovideomanager.ui.theme.ThemePreferences
import com.renatizzi.photovideomanager.ui.trash.TrashScreen
import com.renatizzi.photovideomanager.ui.trash.TrashViewModel

@Composable
fun PvmApp(
    catalogFacade: CatalogFacade,
    themePreferences: ThemePreferences,
    darkThemeOverride: Boolean? = null,
) {
    val systemDark = isSystemInDarkTheme()
    var darkTheme by remember {
        mutableStateOf(darkThemeOverride ?: themePreferences.storedDarkMode() ?: systemDark)
    }
    var helpOpen by remember { mutableStateOf(false) }
    var acquireStep by remember { mutableStateOf(AcquireFlowStep.CENSUS) }
    var acquireSourceIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingSearchQuery by remember { mutableStateOf<String?>(null) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val selectedTab = tabForRoute(currentRoute)
    val userLabel = stringResource(R.string.user_placeholder)

    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(catalogFacade))
    val homeState by homeViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(homeState.errorMessage) {
        homeState.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    fun navigateTab(tab: ShellTab) {
        val route = when (tab) {
            ShellTab.HOME -> PvmDestination.Home.route
            ShellTab.ORGANIZZA -> PvmDestination.Organizza.route
            ShellTab.COMPONI -> PvmDestination.Componi.route
            ShellTab.UTILITY -> PvmDestination.Utility.route
            ShellTab.CONFIGURA -> PvmDestination.Config.route
        }
        val current = navController.currentDestination?.route
        if (current == route) return

        navController.navigate(route) {
            popUpTo(PvmDestination.Home.route) {
                inclusive = tab == ShellTab.HOME
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    fun openFeature(featureId: String) {
        when (featureId) {
            "acquisisci" -> {
                acquireStep = AcquireFlowStep.CENSUS
                navController.navigate(PvmDestination.Acquire.route)
            }
            "aggiorna" -> navController.navigate(PvmDestination.Aggiorna.route)
            "ricerca" -> navController.navigate(PvmDestination.Search.route)
            "pulisci" -> navController.navigate(PvmDestination.Clean.create())
            "ripristina" -> navController.navigate(PvmDestination.Ripristina.route)
            // Nota §5.4.3: ingresso Cestino solo via Ripristina.
            "cestino" -> navController.navigate(PvmDestination.Ripristina.route)
            "salva", "condividi", "raggruppa", "edita", "crea", "pubblica", "spazio",
            "backup", "revisione", "ripristina_backup",
            -> navController.navigate(PvmDestination.FeatureStub.create(featureId))
            else -> navController.navigate(PvmDestination.FeatureStub.create(featureId))
        }
    }

    PvmTheme(darkTheme = darkTheme) {
        PvmScaffold(
            selectedTab = selectedTab,
            darkTheme = darkTheme,
            userLabel = userLabel,
            snackbarHostState = snackbarHostState,
            onSelectTab = ::navigateTab,
            onToggleTheme = {
                darkTheme = !darkTheme
                themePreferences.setDarkMode(darkTheme)
            },
            onHelp = { helpOpen = true },
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = PvmDestination.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                composable(PvmDestination.Home.route) {
                    val homeLifecycle = LocalLifecycleOwner.current
                    LaunchedEffect(homeLifecycle) {
                        homeLifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            homeViewModel.refresh()
                        }
                    }
                    HomeScreen(
                        snapshot = homeState.snapshot,
                        seatStatus = homeState.seatStatus,
                        onOpenTab = ::navigateTab,
                        onOpenFeature = ::openFeature,
                        onOpenCatalogSeat = {
                            navController.navigate(PvmDestination.CatalogSeatWizard.route)
                        },
                        onSearchCatalog = { query ->
                            pendingSearchQuery = query
                            navController.navigate(PvmDestination.Search.route)
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                composable(PvmDestination.Organizza.route) {
                    // TO-BE: nessuna riga Catalogo sull'hub Organizza (solo Dashboard/Acquisisci/Aggiorna/Componi).
                    MacroHubScreen(
                        area = MacroNavigation.areaFor(ShellTab.ORGANIZZA)!!,
                        onFeatureClick = { openFeature(it.id) },
                    )
                }
                composable(PvmDestination.Componi.route) {
                    var componiSeat by remember {
                        mutableStateOf<com.renatizzi.photovideomanager.domain.hub.CatalogSeatStatus?>(null)
                    }
                    val componiLifecycle = LocalLifecycleOwner.current
                    LaunchedEffect(componiLifecycle) {
                        componiLifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            componiSeat = runCatching { catalogFacade.catalogSeatStatus() }.getOrNull()
                        }
                    }
                    ComponiLandingStaticScreen(
                        seatStatus = componiSeat,
                        onOpenCatalogSeat = {
                            navController.navigate(PvmDestination.CatalogSeatWizard.route)
                        },
                    )
                }
                composable(PvmDestination.Utility.route) {
                    MacroHubScreen(
                        area = MacroNavigation.areaFor(ShellTab.UTILITY)!!,
                        onFeatureClick = { openFeature(it.id) },
                    )
                }
                composable(PvmDestination.Config.route) {
                    ConfigScreen(
                        onOpenSetupCatalogo = {
                            navController.navigate(PvmDestination.CatalogSeatWizard.route)
                        },
                    )
                }
                // Acquisisci: UN solo processo. Layout congelato + dominio reale (censimento → acquisizione).
                composable(PvmDestination.Acquire.route) {
                    val censusVm: CensusViewModel = viewModel(
                        factory = CensusViewModel.factory(catalogFacade),
                    )
                    val acquireVm: AcquireViewModel = viewModel(
                        factory = AcquireViewModel.factory(catalogFacade),
                    )
                    val censusState by censusVm.state.collectAsStateWithLifecycle()
                    val acquireState by acquireVm.state.collectAsStateWithLifecycle()
                    val acquireLifecycle = LocalLifecycleOwner.current
                    LaunchedEffect(acquireLifecycle) {
                        acquireLifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            censusVm.refresh()
                        }
                    }
                    LaunchedEffect(censusState.message) {
                        censusState.message?.let {
                            snackbarHostState.showSnackbar(it)
                            censusVm.consumeMessage()
                        }
                    }
                    LaunchedEffect(acquireState.message) {
                        acquireState.message?.let {
                            snackbarHostState.showSnackbar(it)
                            acquireVm.consumeMessage()
                        }
                    }
                    LaunchedEffect(acquireStep, acquireSourceIds) {
                        if (acquireStep == AcquireFlowStep.COPY) {
                            acquireVm.refresh(acquireSourceIds.takeIf { it.isNotEmpty() })
                        }
                    }
                    // Navigazione post-Importa via SharedFlow (affidabile rispetto al callback UI).
                    LaunchedEffect(acquireVm) {
                        acquireVm.goToAggiorna.collect {
                            acquireStep = AcquireFlowStep.CENSUS
                            homeViewModel.refresh()
                            navController.navigate(PvmDestination.Aggiorna.route) {
                                popUpTo(PvmDestination.Acquire.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                    when (acquireStep) {
                        AcquireFlowStep.CENSUS -> AcquisisciStaticScreen(
                            state = censusState,
                            onAddSource = { uri, name, kind ->
                                censusVm.addSafSource(uri, name, kind)
                            },
                            onToggleSelection = censusVm::toggleSelection,
                            onSetSelection = censusVm::setSelection,
                            onSetAllSelected = censusVm::setAllSelected,
                            onRefresh = censusVm::refresh,
                            onConferma = {
                                censusVm.confirmSelected { ok, sourceIds ->
                                    if (ok) {
                                        acquireSourceIds = sourceIds
                                        acquireStep = AcquireFlowStep.COPY
                                    }
                                }
                            },
                            onBrowse = { locationId ->
                                navController.navigate(PvmDestination.SourceBrowse.create(locationId))
                            },
                            onRenameSource = censusVm::renameSource,
                            onRenameDevice = censusVm::setDeviceAlias,
                            onRemoveSource = censusVm::removeSource,
                            onOpenCatalogSeatWizard = {
                                navController.navigate(PvmDestination.CatalogSeatWizard.route)
                            },
                            onAnnullaToRiepilogo = {
                                navController.navigate(PvmDestination.CatalogSeatWizard.route) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenCatalogUpdate = {
                                navController.navigate(PvmDestination.CatalogUpdate.route)
                            },
                            onPcAsk = censusVm::resolvePcAsk,
                            seatConfigured = runCatching {
                                catalogFacade.catalogSeat().isConfigured
                            }.getOrDefault(false),
                        )
                        AcquireFlowStep.COPY -> ImportaStaticScreen(
                            state = acquireState,
                            onToggle = acquireVm::toggleSelection,
                            onKindFilter = acquireVm::onKindFilter,
                            onRefresh = {
                                acquireVm.refresh(acquireSourceIds.takeIf { it.isNotEmpty() })
                            },
                            onImporta = { acquireVm.acquireSelected() },
                            onContinue = { acquireVm.continueToAggiorna() },
                            onBackToAcquisisci = { acquireStep = AcquireFlowStep.CENSUS },
                            onToggleExclusion = acquireVm::toggleExclusion,
                            onRestoreSelectedExclusions = acquireVm::restoreSelectedExclusions,
                            onRestoreExclusion = acquireVm::restoreExclusion,
                        )
                    }
                }
                composable(PvmDestination.CatalogSeatWizard.route) {
                    val wizardVm: CatalogSeatWizardViewModel = viewModel(
                        factory = CatalogSeatWizardViewModel.factory(
                            catalogFacade,
                            LocalContext.current.applicationContext,
                        ),
                    )
                    val wizardState by wizardVm.state.collectAsStateWithLifecycle()
                    CatalogSeatWizardScreen(
                        state = wizardState,
                        onStartCreate = wizardVm::startCreate,
                        onStartModify = wizardVm::startModify,
                        onResumeDraft = wizardVm::resumeDraft,
                        onDiscardDraft = wizardVm::discardDraftAndStayOnS0,
                        onSelectKind = wizardVm::selectKind,
                        onCatalogNameChange = wizardVm::updateCatalogName,
                        onDeviceModelChange = wizardVm::updateDeviceModel,
                        onPcDiskInternal = wizardVm::updatePcDiskInternal,
                        onPcExternalDriveLetter = wizardVm::updatePcExternalDriveLetter,
                        onProcedureMode = wizardVm::selectProcedureMode,
                        onAvanti = wizardVm::avantiFromIntro,
                        onContinuaAvvio = wizardVm::continuaFromAvvio,
                        onBackIntro = wizardVm::goIntro,
                        onBackS0 = wizardVm::goS0,
                        onGoStep = wizardVm::goStep,
                        onConfirmLocal = wizardVm::confirmPendingSeat,
                        onFolderPathChange = wizardVm::updateFolderPath,
                        onConfirmAvailability = wizardVm::confirmAvailabilityChecked,
                        onPcShareAlreadyReady = wizardVm::onPcShareAlreadyReady,
                        onPcShareNeedsPrepare = wizardVm::onPcShareNeedsPrepare,
                        onKnownDeviceNewProcedure = wizardVm::onKnownDeviceNewProcedure,
                        onSelectPcLinkMode = wizardVm::selectPcLinkMode,
                        onConfirmPcLinkMode = wizardVm::confirmPcLinkMode,
                        onConfirmGuidePhase = wizardVm::confirmGuidePhase,
                        onConfirmPcGuide = wizardVm::confirmPcGuide,
                        onConfirmCifsInstall = wizardVm::confirmCifsInstallStep,
                        onUseDetectedBundle = wizardVm::useDetectedBundle,
                        onRetryBundleDetection = wizardVm::retryBundleDetection,
                        onConfirmUsbAndPrepare = wizardVm::confirmUsbAndPrepareFiles,
                        onConfirmCopy = wizardVm::confirmCopyChecked,
                        onConfirmScriptRan = wizardVm::confirmScriptRanOnPc,
                        onShareScriptIntent = wizardVm::shareScriptIntent,
                        onShareScriptsHandled = wizardVm::onShareScriptsHandled,
                        onRetryRecoverPcData = wizardVm::retryRecoverPcData,
                        onImportCifsBundle = wizardVm::importCifsBundleFromRemovable,
                        onImportCifsBundleUri = wizardVm::importCifsBundleFromUri,
                        onPcHostIpChange = wizardVm::setPcHostIp,
                        onCifsUserChange = wizardVm::setCifsUserQualified,
                        onCredentialsText = wizardVm::credentialsClipboardText,
                        onPasswordText = wizardVm::passwordClipboardText,
                        onFieldText = wizardVm::fieldClipboardText,
                        onRefreshCifs = wizardVm::refreshCifsInstalled,
                        onRetryVerify = wizardVm::retryPendingFolderVerification,
                        onFolderPicked = wizardVm::onFolderPicked,
                        onRequestOpenSaf = { onAllowed -> wizardVm.requestOpenSaf(onAllowed) },
                        onAccessYes = wizardVm::acceptAccessYes,
                        onAccessNo = wizardVm::acceptAccessNo,
                        onDone = {
                            homeViewModel.refresh()
                            navController.popBackStack()
                        },
                        onGoToAcquire = {
                            wizardVm.prepareCasoASummaryReturn()
                            homeViewModel.refresh()
                            navController.popBackStack()
                            navController.navigate(PvmDestination.Acquire.route) {
                                launchSingleTop = true
                            }
                        },
                        onCancel = {
                            navController.navigate(PvmDestination.Home.route) {
                                popUpTo(PvmDestination.Home.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onAnnullaProcedura = wizardVm::annullaProceduraToAvvio,
                        onV15bInizia = wizardVm::startV15bFromPin,
                        onV15bCompleta = wizardVm::resumeV15bFromPin,
                        onV15bAddInstance = wizardVm::addSetupInstance,
                        onV15bLabel = wizardVm::updateInstanceLabel,
                        onV15bRemove = wizardVm::removeSetupInstance,
                        onV15bContinueF1 = wizardVm::continueFromF1,
                        onV15bPcAsk = wizardVm::resolveF1PcAsk,
                        onV15bSelectSeat = wizardVm::selectSeatInstance,
                        onV15bContinueF2 = wizardVm::continueFromF2,
                        onV15bRetryCk1 = wizardVm::runCheckpoint1,
                        onV15bCatalogName = wizardVm::updateSetupCatalogName,
                        onV15bDeviceLabel = wizardVm::updateSetupDeviceLabel,
                        onV15bContinueF4 = wizardVm::continueFromF4,
                        onV15bNasHost = wizardVm::updateF5NasHost,
                        onV15bNasShare = wizardVm::updateF5NasShare,
                        onV15bNasUser = wizardVm::updateF5NasUser,
                        onV15bPcFolder = wizardVm::updateF5PcFolder,
                        onV15bBranch = wizardVm::selectSeatBranch,
                        onV15bMarkC2 = wizardVm::markNasC2Blocked,
                        onV15bContinueF5 = wizardVm::continueFromF5,
                        onV15bRetryCk2 = wizardVm::runCheckpoint2,
                        onV15bSourcesToSum = wizardVm::goToSummary,
                        onV15bRequestExitA = wizardVm::requestExitA,
                        onV15bRequestExitB = wizardVm::requestExitB,
                        onV15bConfirmExitA = wizardVm::confirmExitA,
                        onV15bConfirmExitB = wizardVm::confirmExitB,
                        onV15bDismissExit = wizardVm::dismissExitDialogs,
                        onV15bBackToPin = wizardVm::backToPin,
                        onV15bConfirmPrima = wizardVm::confirmPrimaAcquisizione,
                        onV15bBackFromLocal = wizardVm::backFromLocalActivate,
                        onV15bBeginF7Source = wizardVm::beginF7SourcePick,
                        onV15bSaveFonte = wizardVm::saveCasoAFonte,
                        onV15bModifySummary = wizardVm::modifyCasoAFromSummary,
                        onV15bRequestCancelSummary = wizardVm::requestCasoACancel,
                        onV15bConfirmCancelSummary = wizardVm::confirmCasoACancel,
                        onV15bDismissCancelSummary = wizardVm::dismissCasoACancel,
                        onCasoARestartConsumed = wizardVm::consumeCasoARestart,
                    )
                    LaunchedEffect(wizardState.casoARestartFirstAcquire) {
                        if (wizardState.casoARestartFirstAcquire) {
                            wizardVm.consumeCasoARestart()
                            homeViewModel.refresh()
                            navController.navigate(PvmDestination.Acquire.route) {
                                popUpTo(PvmDestination.Home.route)
                                launchSingleTop = true
                            }
                        }
                    }
                }
                composable(PvmDestination.CatalogUpdate.route) {
                    val updateVm: CatalogUpdateViewModel = viewModel(
                        factory = CatalogUpdateViewModel.factory(catalogFacade),
                    )
                    val updateState by updateVm.state.collectAsStateWithLifecycle()
                    CatalogUpdateScreen(
                        state = updateState,
                        onRefresh = updateVm::refreshSeat,
                        onLoadPreview = updateVm::loadPreview,
                        onCancelPreview = updateVm::cancelPreview,
                        onApply = updateVm::apply,
                        onResolve = updateVm::setResolution,
                        onOpenWizard = {
                            navController.navigate(PvmDestination.CatalogSeatWizard.route)
                        },
                    )
                }
                composable(
                    route = PvmDestination.SourceBrowse.route,
                    arguments = listOf(navArgument("locationId") { type = NavType.StringType }),
                ) { entry ->
                    val locationId = entry.arguments?.getString("locationId").orEmpty()
                    val browseVm: SourceBrowseViewModel = viewModel(
                        factory = SourceBrowseViewModel.factory(catalogFacade, locationId),
                    )
                    val browseState by browseVm.state.collectAsStateWithLifecycle()
                    LaunchedEffect(browseState.message) {
                        browseState.message?.let {
                            snackbarHostState.showSnackbar(it)
                            browseVm.consumeMessage()
                        }
                    }
                    SourceBrowseScreen(
                        state = browseState,
                        onSortMode = browseVm::setSortMode,
                        onRefresh = browseVm::refresh,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(PvmDestination.Aggiorna.route) {
                    val aggiornaVm: SearchViewModel = viewModel(
                        factory = SearchViewModel.factory(catalogFacade),
                    )
                    val aggiornaState by aggiornaVm.state.collectAsStateWithLifecycle()
                    val aggiornaLifecycle = LocalLifecycleOwner.current
                    // Indietro da Pulisci: rileggi elenco (niente 16 stale).
                    LaunchedEffect(aggiornaLifecycle) {
                        aggiornaLifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            aggiornaVm.refresh()
                        }
                    }
                    var pendingExportId by remember { mutableStateOf<String?>(null) }
                    val createDocument = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("*/*"),
                    ) { uri ->
                        val id = pendingExportId
                        pendingExportId = null
                        if (uri != null && id != null) {
                            aggiornaVm.exportMedia(id, uri)
                        }
                    }
                    LaunchedEffect(aggiornaState.message) {
                        aggiornaState.message?.let {
                            snackbarHostState.showSnackbar(it)
                            aggiornaVm.consumeMessage()
                        }
                    }
                    val editSoon = stringResource(R.string.aggiorna_edit_soon)
                    val scope = rememberCoroutineScope()
                    AggiornaStaticScreen(
                        state = aggiornaState,
                        onQueryChange = aggiornaVm::onQueryChange,
                        onKindFilter = aggiornaVm::onKindFilter,
                        onToggleSelection = aggiornaVm::toggleSelection,
                        onSetSelection = aggiornaVm::setSelection,
                        onRefresh = aggiornaVm::refresh,
                        onPulisci = {
                            navController.navigate(
                                PvmDestination.Clean.create(aggiornaState.selectedMediaIds),
                            )
                        },
                        onOpenCatalogSeat = {
                            navController.navigate(PvmDestination.CatalogSeatWizard.route)
                        },
                        onEdit = { _ ->
                            // Voce menu presente; funzione di editing in preparazione.
                            scope.launch { snackbarHostState.showSnackbar(editSoon) }
                        },
                        onRename = aggiornaVm::renameMedia,
                        onTrash = { id, deleteSource ->
                            aggiornaVm.trashMedia(id, deleteSourceFiles = deleteSource)
                        },
                        onExportRequest = { mediaItemId, suggestedName, _ ->
                            pendingExportId = mediaItemId
                            createDocument.launch(suggestedName)
                        },
                        suggestedFileName = aggiornaVm::suggestedExportFileName,
                        exportMime = aggiornaVm::exportMimeType,
                    )
                }
                composable(PvmDestination.Ripristina.route) {
                    RipristinaLandingScreen(
                        onOpenTrash = { navController.navigate(PvmDestination.Trash.route) },
                        onOpenBackupRestore = {
                            navController.navigate(PvmDestination.FeatureStub.create("ripristina_backup"))
                        },
                    )
                }
                composable(
                    route = PvmDestination.Clean.route,
                    arguments = listOf(
                        navArgument("sel") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                    ),
                ) { entry ->
                    val cleanVm: CleanViewModel = viewModel(
                        factory = CleanViewModel.factory(catalogFacade),
                    )
                    val cleanState by cleanVm.state.collectAsStateWithLifecycle()
                    val selArg = entry.arguments?.getString("sel").orEmpty()
                    val selectedFromNav = remember(selArg, entry.id) {
                        selArg.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                    }
                    // Applica i ✓ ad ogni ingresso in Pulisci (niente buffer esterno che si azzera).
                    LaunchedEffect(entry.id, selectedFromNav) {
                        cleanVm.setSelectedFromAggiorna(selectedFromNav)
                    }
                    LaunchedEffect(cleanState.message) {
                        cleanState.message?.let {
                            snackbarHostState.showSnackbar(it)
                            cleanVm.consumeMessage()
                        }
                    }
                    CleanScreen(
                        state = cleanState,
                        onBack = {
                            navController.popBackStack()
                        },
                        onRequestTrashPending = cleanVm::requestTrashPending,
                        onConfirmTrashPending = cleanVm::confirmTrashPending,
                        onDismissTrashPending = cleanVm::dismissTrashPending,
                        onToggleScrap = cleanVm::toggleScrap,
                        onToggleDuplicate = cleanVm::toggleDuplicate,
                        onDuplicateAgeFilter = cleanVm::setDuplicateAgeFilter,
                    )
                }
                composable(PvmDestination.Trash.route) {
                    val trashVm: TrashViewModel = viewModel(
                        factory = TrashViewModel.factory(catalogFacade),
                    )
                    val trashState by trashVm.state.collectAsStateWithLifecycle()
                    LaunchedEffect(trashState.message) {
                        trashState.message?.let {
                            snackbarHostState.showSnackbar(it)
                            trashVm.consumeMessage()
                        }
                    }
                    LaunchedEffect(Unit) {
                        trashVm.goToAggiorna.collect {
                            navController.navigate(PvmDestination.Aggiorna.route) {
                                popUpTo(PvmDestination.Ripristina.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                    TrashScreen(
                        state = trashState,
                        onRefresh = trashVm::refresh,
                        onToggle = trashVm::toggleSelection,
                        onRestoreSelected = trashVm::restoreSelected,
                        onRequestEmpty = trashVm::requestEmptyTrash,
                        onConfirmEmpty = trashVm::confirmEmptyTrash,
                        onDismissEmpty = trashVm::dismissEmptyTrash,
                    )
                }
                composable(PvmDestination.Search.route) {
                    val searchVm: SearchViewModel = viewModel(
                        factory = SearchViewModel.factory(catalogFacade),
                    )
                    val searchState by searchVm.state.collectAsStateWithLifecycle()
                    LaunchedEffect(pendingSearchQuery) {
                        val q = pendingSearchQuery
                        if (q != null) {
                            searchVm.onQueryChange(q)
                            pendingSearchQuery = null
                        }
                    }
                    LaunchedEffect(searchState.message) {
                        searchState.message?.let {
                            snackbarHostState.showSnackbar(it)
                            searchVm.consumeMessage()
                        }
                    }
                    SearchScreen(
                        state = searchState,
                        onQueryChange = searchVm::onQueryChange,
                        onKindFilter = searchVm::onKindFilter,
                        onRefresh = searchVm::refresh,
                    )
                }
                composable(
                    route = PvmDestination.FeatureStub.route,
                    arguments = listOf(navArgument("featureId") { type = NavType.StringType }),
                ) { entry ->
                    FeatureStubScreen(featureId = entry.arguments?.getString("featureId").orEmpty())
                }
            }
        }

        if (helpOpen) {
            AlertDialog(
                onDismissRequest = { helpOpen = false },
                title = { Text(stringResource(R.string.help)) },
                text = { Text(stringResource(R.string.help_body)) },
                confirmButton = {
                    TextButton(onClick = { helpOpen = false }) {
                        Text(stringResource(R.string.ok))
                    }
                },
            )
        }
    }
}
