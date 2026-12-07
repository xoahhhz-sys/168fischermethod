package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.chess.StockfishClient
import com.example.data.firebase.AiCoachRepository
import com.example.data.local.LocalTrainingRepository
import com.example.data.local.UserProfile
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.theme.ChessBlack
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.MutedSlate

enum class AppSection(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Inicio", Icons.Default.Home),
    CALENDAR("calendar", "Calendario", Icons.Default.CalendarMonth),
    SESSION("session", "Entreno", Icons.Default.PlayCircle),
    COACH("coach", "Coach IA", Icons.Default.Psychology),
    BOARD("board", "Tablero", Icons.Default.Extension),
    LIBRARY("library", "Biblioteca", Icons.AutoMirrored.Filled.LibraryBooks),
    EXAMS("exams", "Exámenes", Icons.Default.Quiz),
    GAMES("games", "Partidas", Icons.Default.SportsEsports),
    PROGRESS("progress", "Progreso", Icons.AutoMirrored.Filled.ShowChart),
    HISTORY("history", "Historial", Icons.Default.History),
    SETTINGS("settings", "Ajustes", Icons.Default.Settings)
}

@Composable
fun ChessAppEntry() {
    val context = LocalContext.current
    val repository = remember(context) { LocalTrainingRepository(context.applicationContext) }
    var currentUid by remember { mutableStateOf(repository.getSavedActiveUserId()) }

    LaunchedEffect(Unit) {
        currentUid = repository.ensureActiveAccount()
    }

    val activeUid = currentUid
    if (activeUid == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ElectricBlue)
        }
    } else {
        key(activeUid) {
            AuthenticatedChessApp(
                uid = activeUid,
                repository = repository,
                onSwitchActiveUid = { newUid -> currentUid = newUid }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedChessApp(
    uid: String,
    repository: LocalTrainingRepository,
    onSwitchActiveUid: (String) -> Unit
) {
    val aiCoachRepo = remember { AiCoachRepository() }
    val stockfishClient = remember { StockfishClient() }

    val vm: MainViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    repository = repository,
                    aiCoachRepository = aiCoachRepo,
                    stockfishClient = stockfishClient,
                    currentUserId = uid
                )
            }
        }
    )

    val selectedDay by vm.selectedDay.collectAsStateWithLifecycle()
    val accounts by vm.accountsState.collectAsStateWithLifecycle()
    val profileUi by vm.profileState.collectAsStateWithLifecycle()
    val sessionsUi by vm.sessionsState.collectAsStateWithLifecycle()
    val phaseRecordsUi by vm.phaseRecordsState.collectAsStateWithLifecycle()
    val examResultsUi by vm.examResultsState.collectAsStateWithLifecycle()
    val rapidGamesUi by vm.rapidGamesState.collectAsStateWithLifecycle()
    val eloHistoryUi by vm.eloHistoryState.collectAsStateWithLifecycle()
    val coachMessagesUi by vm.coachMessagesState.collectAsStateWithLifecycle()

    val timerState by vm.timerState.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val pgnAiState by vm.pgnAiAnalysis.collectAsStateWithLifecycle()
    val stockfishState by vm.stockfishState.collectAsStateWithLifecycle()
    val examState by vm.examState.collectAsStateWithLifecycle()
    val lichessImportLoading by vm.lichessImportLoading.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, selectedDay) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                vm.pauseAndPersistTimer(selectedDay)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusBanner()
        }
    }

    var boardInitialFen by remember { mutableStateOf<String?>(null) }
    var boardInitialPgn by remember { mutableStateOf<String?>(null) }
    var coachPrefillTopic by remember { mutableStateOf("") }
    var showMoreSheet by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppSection.HOME.route

    fun navigateTo(section: AppSection) {
        navController.navigate(section.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (profileUi is UiState.Loading && sessionsUi is UiState.Loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = ElectricBlue)
                Spacer(Modifier.height(12.dp))
                Text("Cargando plan de 168 días...", color = MutedSlate)
            }
        }
        return
    }

    val profileError = (profileUi as? UiState.Error)?.message
    val profile = (profileUi as? UiState.Success)?.data ?: UserProfile(userId = uid)
    val sessionsMap = (sessionsUi as? UiState.Success)?.data ?: emptyMap()
    val phaseRecords = (phaseRecordsUi as? UiState.Success)?.data ?: emptyList()
    val examResults = (examResultsUi as? UiState.Success)?.data ?: emptyList()
    val rapidGames = (rapidGamesUi as? UiState.Success)?.data ?: emptyList()
    val eloHistory = (eloHistoryUi as? UiState.Success)?.data ?: emptyList()
    val coachMessages = (coachMessagesUi as? UiState.Success)?.data ?: emptyList()

    if (showMoreSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            sheetState = sheetState,
            containerColor = ChessSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "SECCIONES DE ENTRENAMIENTO",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricBlueLight,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                AppSection.entries.forEach { section ->
                    NavigationDrawerItem(
                        label = { Text(section.label) },
                        selected = currentRoute == section.route,
                        icon = { Icon(section.icon, contentDescription = null) },
                        onClick = {
                            showMoreSheet = false
                            navigateTo(section)
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = ElectricBlueContainer,
                            selectedIconColor = ElectricBlueLight,
                            selectedTextColor = CrispWhite,
                            unselectedContainerColor = ChessSurface,
                            unselectedIconColor = MutedSlate,
                            unselectedTextColor = CrispWhite
                        ),
                        modifier = Modifier.testTag("more_nav_${section.route}")
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 720.dp

        Scaffold(
            containerColor = ChessBlack,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ChessSurface,
                        contentColor = CrispWhite
                    )
                }
            },
            bottomBar = {
                if (!isWideLayout) {
                    val primaryTabs = listOf(
                        AppSection.HOME,
                        AppSection.CALENDAR,
                        AppSection.SESSION,
                        AppSection.COACH
                    )
                    NavigationBar(
                        containerColor = ChessSurface,
                        contentColor = CrispWhite,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        primaryTabs.forEach { sec ->
                            NavigationBarItem(
                                selected = currentRoute == sec.route,
                                onClick = { navigateTo(sec) },
                                icon = { Icon(sec.icon, contentDescription = sec.label) },
                                label = { Text(sec.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlueLight,
                                    selectedTextColor = ElectricBlueLight,
                                    indicatorColor = ElectricBlueContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag("bottom_nav_${sec.route}")
                            )
                        }
                        val inSecondary = primaryTabs.none { it.route == currentRoute }
                        NavigationBarItem(
                            selected = inSecondary,
                            onClick = { showMoreSheet = true },
                            icon = { Icon(Icons.Default.Menu, contentDescription = "Más secciones") },
                            label = { Text("Más", maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricBlueLight,
                                selectedTextColor = ElectricBlueLight,
                                indicatorColor = ElectricBlueContainer,
                                unselectedIconColor = MutedSlate,
                                unselectedTextColor = MutedSlate
                            ),
                            modifier = Modifier.testTag("bottom_nav_more")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideLayout) {
                    NavigationRail(
                        containerColor = ChessSurface,
                        contentColor = CrispWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp)
                    ) {
                        AppSection.entries.forEach { sec ->
                            NavigationRailItem(
                                selected = currentRoute == sec.route,
                                onClick = { navigateTo(sec) },
                                icon = { Icon(sec.icon, contentDescription = sec.label) },
                                label = { Text(sec.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricBlueLight,
                                    selectedTextColor = ElectricBlueLight,
                                    indicatorColor = ElectricBlueContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag("rail_nav_${sec.route}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (profileError != null) {
                        Surface(
                            color = CrimsonContainer,
                            border = BorderStroke(1.dp, CrimsonError),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Error de base de datos local: $profileError",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppSection.HOME.route,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        composable(AppSection.HOME.route) {
                            HomeScreen(
                                profile = profile,
                                selectedDay = selectedDay,
                                sessionsProgress = sessionsMap,
                                rapidGames = rapidGames,
                                onOpenSession = { day ->
                                    vm.selectDay(day)
                                    navigateTo(AppSection.SESSION)
                                },
                                onOpenCalendar = { navigateTo(AppSection.CALENDAR) },
                                onOpenCoach = { navigateTo(AppSection.COACH) },
                                onOpenBoard = { navigateTo(AppSection.BOARD) },
                                onOpenExams = { navigateTo(AppSection.EXAMS) },
                                onOpenGames = { navigateTo(AppSection.GAMES) },
                                onSwitchPhaseManually = { phase, incCycle, note ->
                                    vm.switchPhaseManually(phase, incCycle, note)
                                },
                                onConfigureLocalAccount = { username, password ->
                                    vm.configureCurrentAccountCredentials(username, password)
                                }
                            )
                        }

                        composable(AppSection.CALENDAR.route) {
                            CalendarScreen(
                                selectedDay = selectedDay,
                                sessionsProgress = sessionsMap,
                                onSelectSession = { day ->
                                    vm.selectDay(day)
                                    navigateTo(AppSection.SESSION)
                                }
                            )
                        }

                        composable(AppSection.SESSION.route) {
                            val prog = sessionsMap[selectedDay]
                                ?: vm.currentSessionProgress(selectedDay)
                            SessionScreen(
                                dayNumber = selectedDay,
                                progress = prog,
                                timerState = timerState,
                                rapidGamesTodayCount = rapidGames.count { it.sessionDay == selectedDay },
                                onSelectDay = { vm.selectDay(it) },
                                onToggleTimer = { d, slot -> vm.toggleActivityTimer(d, slot) },
                                onSaveProgress = { updated, msg -> vm.updateSessionProgress(updated, msg) },
                                onOpenGames = { navigateTo(AppSection.GAMES) },
                                onOpenCoachWithTopic = { topic ->
                                    coachPrefillTopic = "Explícame de forma socrática cómo abordar $topic"
                                    navigateTo(AppSection.COACH)
                                }
                            )
                        }

                        composable(AppSection.COACH.route) {
                            CoachScreen(
                                profile = profile,
                                selectedDay = selectedDay,
                                messages = coachMessages,
                                aiState = aiState,
                                initialTopicPrompt = coachPrefillTopic,
                                onSendMessage = { msg, topic ->
                                    coachPrefillTopic = ""
                                    vm.sendCoachMessage(msg, topic)
                                }
                            )
                        }

                        composable(AppSection.BOARD.route) {
                            InteractiveBoardScreen(
                                initialFen = boardInitialFen,
                                initialPgn = boardInitialPgn,
                                stockfishState = stockfishState,
                                onQueryStockfish = { fen -> vm.queryStockfishCloudEval(fen) },
                                onResetStockfish = { vm.resetStockfishState() }
                            )
                        }

                        composable(AppSection.LIBRARY.route) {
                            PositionLibraryScreen(
                                onOpenInBoard = { fen, pgn ->
                                    boardInitialFen = fen
                                    boardInitialPgn = pgn
                                    vm.resetStockfishState()
                                    navigateTo(AppSection.BOARD)
                                }
                            )
                        }

                        composable(AppSection.EXAMS.route) {
                            ExamsScreen(
                                profile = profile,
                                examState = examState,
                                pastResults = examResults,
                                onStartExam = { t, c -> vm.startExam(t, c) },
                                onSelectAnswer = { qi, oi -> vm.selectExamAnswer(qi, oi) },
                                onPrevQuestion = { vm.prevExamQuestion() },
                                onNextQuestion = { vm.nextExamQuestion() },
                                onSubmitExam = { vm.submitExam() },
                                onConfirmSkip = { vm.confirmSkipTargetAfterPass() },
                                onDismissExam = { vm.dismissExam() }
                            )
                        }

                        composable(AppSection.GAMES.route) {
                            GamesScreen(
                                profile = profile,
                                selectedDay = selectedDay,
                                rapidGames = rapidGames,
                                lichessImportLoading = lichessImportLoading,
                                stockfishState = stockfishState,
                                pgnAiState = pgnAiState,
                                onSaveRapidGame = { g -> vm.saveRapidGame(g) },
                                onImportLichess = { user, day -> vm.importFromLichess(user, day) },
                                onQueryStockfish = { fen -> vm.queryStockfishCloudEval(fen) },
                                onAnalyzeWithAi = { g -> vm.analyzeGameWithAi(g) },
                                onResetAnalysisStates = {
                                    vm.resetStockfishState()
                                    vm.resetPgnAiState()
                                }
                            )
                        }

                        composable(AppSection.PROGRESS.route) {
                            ProgressScreen(
                                profile = profile,
                                sessionsProgress = sessionsMap,
                                phaseRecords = phaseRecords,
                                eloHistory = eloHistory,
                                rapidGames = rapidGames,
                                onRegisterWeakness = { w -> vm.registerWeakness(w) }
                            )
                        }

                        composable(AppSection.HISTORY.route) {
                            HistoryScreen(
                                sessionsProgress = sessionsMap,
                                phaseRecords = phaseRecords,
                                examResults = examResults,
                                rapidGames = rapidGames,
                                onOpenSession = { day ->
                                    vm.selectDay(day)
                                    navigateTo(AppSection.SESSION)
                                }
                            )
                        }

                        composable(AppSection.SETTINGS.route) {
                            SettingsScreen(
                                profile = profile,
                                accounts = accounts,
                                onUpdateRatings = { r, b, u -> vm.updateRatings(r, b, u) },
                                onSwitchPhaseManually = { np, inc, note ->
                                    vm.switchPhaseManually(np, inc, note)
                                },
                                onConfigureCurrentAccount = { name, pass ->
                                    vm.configureCurrentAccountCredentials(name, pass)
                                },
                                onCreateLocalAccount = { name, pass ->
                                    vm.pauseAndPersistTimer(selectedDay)
                                    vm.createNewLocalAccount(name, pass, onSwitchActiveUid)
                                },
                                onSwitchLocalAccount = { name, pass ->
                                    vm.pauseAndPersistTimer(selectedDay)
                                    vm.switchLocalAccount(name, pass, onSwitchActiveUid)
                                },
                                onSwitchDirectlyWithoutPassword = { targetUid ->
                                    vm.pauseAndPersistTimer(selectedDay)
                                    vm.switchDirectlyWithoutPassword(targetUid, onSwitchActiveUid)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
