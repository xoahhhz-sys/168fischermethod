package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessEngine
import com.example.chess.StockfishClient
import com.example.chess.StockfishEvalResult
import com.example.data.curriculum.ActivitySlotKey
import com.example.data.curriculum.CompetencePhase
import com.example.data.curriculum.CurriculumCatalogPart2
import com.example.data.curriculum.ExamQuestion
import com.example.data.curriculum.MasterGamesAndExamsBank
import com.example.data.firebase.AiCoachRepository
import com.example.data.local.CoachMessage
import com.example.data.local.EloEntry
import com.example.data.local.ExamResult
import com.example.data.local.LocalAccountSummary
import com.example.data.local.LocalTrainingRepository
import com.example.data.local.PhaseRecord
import com.example.data.local.RapidGame
import com.example.data.local.SessionProgress
import com.example.data.local.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class TimerUiState(
    val dayNumber: Int = 0,
    val activeSlot: ActivitySlotKey? = null,
    val isRunning: Boolean = false,
    val sessionSecondsOffset: Map<ActivitySlotKey, Int> = emptyMap()
)

data class ExamSessionUiState(
    val targetType: String = "PHASE",
    val targetCode: String = "II",
    val questions: List<ExamQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptions: Map<Int, Int> = emptyMap(),
    val completed: Boolean = false,
    val score: Int = 0,
    val passed: Boolean = false,
    val savedExamId: String? = null,
    val skipConfirmed: Boolean = false
)

class MainViewModel(
    private val repository: LocalTrainingRepository,
    private val aiCoachRepository: AiCoachRepository,
    private val stockfishClient: StockfishClient,
    val currentUserId: String
) : ViewModel() {

    private val _selectedDay = MutableStateFlow(
        CurriculumCatalogPart2.findTodayOrNearestDay(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        )
    )
    val selectedDay: StateFlow<Int> = _selectedDay.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _aiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiState: StateFlow<AiStreamState> = _aiState.asStateFlow()

    private val _pgnAiAnalysis = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val pgnAiAnalysis: StateFlow<AiStreamState> = _pgnAiAnalysis.asStateFlow()

    private val _stockfishState = MutableStateFlow<StockfishEvalResult>(StockfishEvalResult.Idle)
    val stockfishState: StateFlow<StockfishEvalResult> = _stockfishState.asStateFlow()

    private val _examState = MutableStateFlow<ExamSessionUiState?>(null)
    val examState: StateFlow<ExamSessionUiState?> = _examState.asStateFlow()

    private val _lichessImportLoading = MutableStateFlow(false)
    val lichessImportLoading: StateFlow<Boolean> = _lichessImportLoading.asStateFlow()

    private var timerJob: Job? = null

    val accountsState: StateFlow<List<LocalAccountSummary>> = repository.observeAllAccounts()
        .catch { if (it is CancellationException) throw it else emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch {
            if (it is CancellationException) throw it
            emit(UiState.Error(it.localizedMessage ?: "Error cargando perfil"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val sessionsState: StateFlow<UiState<Map<Int, SessionProgress>>> =
        repository.observeSessionProgress(currentUserId)
            .map<Map<Int, SessionProgress>, UiState<Map<Int, SessionProgress>>> { UiState.Success(it) }
            .catch {
                if (it is CancellationException) throw it
                emit(UiState.Error(it.localizedMessage ?: "Error cargando sesiones"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val phaseRecordsState: StateFlow<UiState<List<PhaseRecord>>> =
        repository.observePhaseRecords(currentUserId)
            .map<List<PhaseRecord>, UiState<List<PhaseRecord>>> { UiState.Success(it) }
            .catch {
                if (it is CancellationException) throw it
                emit(UiState.Error(it.localizedMessage ?: "Error cargando historial de fases"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val examResultsState: StateFlow<UiState<List<ExamResult>>> =
        repository.observeExamResults(currentUserId)
            .map<List<ExamResult>, UiState<List<ExamResult>>> { UiState.Success(it) }
            .catch {
                if (it is CancellationException) throw it
                emit(UiState.Error(it.localizedMessage ?: "Error cargando exámenes"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val rapidGamesState: StateFlow<UiState<List<RapidGame>>> =
        repository.observeRapidGames(currentUserId)
            .map<List<RapidGame>, UiState<List<RapidGame>>> { UiState.Success(it) }
            .catch {
                if (it is CancellationException) throw it
                emit(UiState.Error(it.localizedMessage ?: "Error cargando partidas rapid"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val eloHistoryState: StateFlow<UiState<List<EloEntry>>> =
        repository.observeEloHistory(currentUserId)
            .map<List<EloEntry>, UiState<List<EloEntry>>> { UiState.Success(it) }
            .catch {
                if (it is CancellationException) throw it
                emit(UiState.Error(it.localizedMessage ?: "Error cargando evolución de Elo"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val coachMessagesState: StateFlow<UiState<List<CoachMessage>>> =
        repository.observeCoachMessages(currentUserId)
            .map<List<CoachMessage>, UiState<List<CoachMessage>>> { UiState.Success(it) }
            .catch {
                if (it is CancellationException) throw it
                emit(UiState.Error(it.localizedMessage ?: "Error cargando mensajes del entrenador"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun selectDay(day: Int) {
        _selectedDay.value = day.coerceIn(1, 168)
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun currentProfileOrDefault(): UserProfile =
        (profileState.value as? UiState.Success)?.data ?: UserProfile(userId = currentUserId)

    fun currentSessionProgress(day: Int): SessionProgress {
        val map = (sessionsState.value as? UiState.Success)?.data ?: emptyMap()
        return map[day] ?: SessionProgress(userId = currentUserId, dayNumber = day)
    }

    // --- LOCAL ACCOUNTS (USERNAME + PASSWORD ONLY, NO EXTERNAL LOGIN REQUIRED) ---

    fun configureCurrentAccountCredentials(username: String, password: String) {
        viewModelScope.launch {
            val res = repository.configureCurrentAccountCredentials(currentUserId, username, password)
            _statusBanner.value = if (res.isSuccess) {
                "Cuenta '${username.trim()}' guardada con nombre y contraseña."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar la cuenta."
            }
        }
    }

    fun createNewLocalAccount(username: String, password: String, onAccountSwitched: (String) -> Unit) {
        viewModelScope.launch {
            val res = repository.createLocalAccount(username, password)
            if (res.isSuccess) {
                val newUid = res.getOrThrow()
                _statusBanner.value = "Cuenta '${username.trim()}' creada y activada."
                onAccountSwitched(newUid)
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "No se pudo crear la cuenta."
            }
        }
    }

    fun switchLocalAccount(username: String, password: String, onAccountSwitched: (String) -> Unit) {
        viewModelScope.launch {
            val res = repository.switchToAccount(username, password)
            if (res.isSuccess) {
                onAccountSwitched(res.getOrThrow())
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Credenciales incorrectas."
            }
        }
    }

    fun switchDirectlyWithoutPassword(uid: String, onAccountSwitched: (String) -> Unit) {
        viewModelScope.launch {
            val res = repository.switchDirectlyWithoutPassword(uid)
            if (res.isSuccess) {
                onAccountSwitched(res.getOrThrow())
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "No se pudo cambiar de perfil."
            }
        }
    }

    // --- INDIVIDUAL ACTIVITY TIMER ---

    fun toggleActivityTimer(day: Int, slot: ActivitySlotKey) {
        val current = _timerState.value
        if (current.isRunning && current.dayNumber == day && current.activeSlot == slot) {
            pauseAndPersistTimer(day)
        } else {
            if (current.isRunning) {
                pauseAndPersistTimer(current.dayNumber)
            }
            _timerState.value = TimerUiState(
                dayNumber = day,
                activeSlot = slot,
                isRunning = true,
                sessionSecondsOffset = emptyMap()
            )
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                var ticks = 0
                while (true) {
                    delay(1000L)
                    ticks++
                    val st = _timerState.value
                    if (!st.isRunning || st.activeSlot != slot) break
                    val prev = st.sessionSecondsOffset[slot] ?: 0
                    _timerState.value = st.copy(
                        sessionSecondsOffset = st.sessionSecondsOffset + (slot to (prev + 1))
                    )
                    if (ticks % 15 == 0) {
                        flushTimerDeltaToLocalDb(day, slot, 15)
                    }
                }
            }
        }
    }

    fun pauseAndPersistTimer(day: Int) {
        timerJob?.cancel()
        val st = _timerState.value
        val activeSlot = st.activeSlot
        val pending = if (activeSlot != null) (st.sessionSecondsOffset[activeSlot] ?: 0) % 15 else 0
        _timerState.value = st.copy(isRunning = false, sessionSecondsOffset = emptyMap())
        if (activeSlot != null && pending > 0) {
            viewModelScope.launch {
                flushTimerDeltaToLocalDb(day, activeSlot, pending)
            }
        }
    }

    private suspend fun flushTimerDeltaToLocalDb(day: Int, slot: ActivitySlotKey, deltaSeconds: Int) {
        val base = currentSessionProgress(day)
        val updated = when (slot) {
            ActivitySlotKey.TACTICS -> base.copy(tacticsSeconds = base.tacticsSeconds + deltaSeconds)
            ActivitySlotKey.STRATEGIC -> base.copy(strategicSeconds = base.strategicSeconds + deltaSeconds)
            ActivitySlotKey.POSITIONAL -> base.copy(positionalSeconds = base.positionalSeconds + deltaSeconds)
            ActivitySlotKey.MASTER_GAME -> base.copy(masterGameSeconds = base.masterGameSeconds + deltaSeconds)
            ActivitySlotKey.VIDEO -> base.copy(videoSeconds = base.videoSeconds + deltaSeconds)
            ActivitySlotKey.CONCLUSIONS -> base.copy(conclusionsSeconds = base.conclusionsSeconds + deltaSeconds)
        }
        val addedMins = if (updated.totalElapsedSeconds / 60 > base.totalElapsedSeconds / 60) 1 else 0
        repository.saveSessionProgress(
            uid = currentUserId,
            progress = updated,
            addedTrainingMinutes = addedMins
        )
    }

    fun updateSessionProgress(progress: SessionProgress, message: String? = null) {
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            val res = repository.saveSessionProgress(
                uid = currentUserId,
                progress = progress,
                addedTrainingMinutes = 0
            )
            if (res.isSuccess) {
                if (message != null) _statusBanner.value = message
                if (progress.completed) {
                    val session = CurriculumCatalogPart2.getSession(progress.dayNumber)
                    repository.addWeaknessOrMastery(
                        uid = currentUserId,
                        currentProfile = profile,
                        newMasteredTopic = session.title
                    )
                }
            } else {
                _statusBanner.value = "Error al guardar sesión: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    // --- MANUAL COMPETENCE PHASE & RATINGS ---

    fun switchPhaseManually(newPhase: CompetencePhase, incrementCycle: Boolean, notes: String) {
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            val res = repository.switchPhaseManually(
                uid = currentUserId,
                currentProfile = profile,
                newPhase = newPhase,
                incrementCycle = incrementCycle,
                notes = notes
            )
            _statusBanner.value = if (res.isSuccess) {
                "Fase cambiada manualmente a ${newPhase.code} (${newPhase.title})."
            } else {
                "No se pudo cambiar de fase: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun updateRatings(rapidElo: Int, blitzElo: Int, lichessUsername: String) {
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            val res = repository.updateRatingsAndSettings(
                uid = currentUserId,
                currentProfile = profile,
                rapidElo = rapidElo,
                blitzElo = blitzElo,
                lichessUsername = lichessUsername,
                sessionDay = _selectedDay.value
            )
            _statusBanner.value = if (res.isSuccess) {
                "Datos y Elo actualizados correctamente."
            } else {
                "Error al guardar Elo: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun registerWeakness(weakness: String) {
        if (weakness.isBlank()) return
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            repository.addWeaknessOrMastery(currentUserId, profile, newWeakness = weakness)
            _statusBanner.value = "Debilidad registrada para seguimiento."
        }
    }

    // --- EXAMS (10 QUESTIONS, >= 9/10 TO PASS, NO HINTS) ---

    fun startExam(targetType: String, targetCode: String) {
        val prevCount = (examResultsState.value as? UiState.Success)?.data?.size ?: 0
        val questions = MasterGamesAndExamsBank.generateExam(targetCode, seedOffset = prevCount + 1)
        _examState.value = ExamSessionUiState(
            targetType = targetType,
            targetCode = targetCode,
            questions = questions
        )
    }

    fun selectExamAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _examState.value ?: return
        if (current.completed) return
        _examState.value = current.copy(
            selectedOptions = current.selectedOptions + (questionIndex to optionIndex)
        )
    }

    fun nextExamQuestion() {
        val current = _examState.value ?: return
        if (current.currentIndex + 1 < current.questions.size) {
            _examState.value = current.copy(currentIndex = current.currentIndex + 1)
        }
    }

    fun prevExamQuestion() {
        val current = _examState.value ?: return
        if (current.currentIndex > 0) {
            _examState.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    fun submitExam() {
        val current = _examState.value ?: return
        if (current.completed) return
        var score = 0
        val wrongTopics = mutableListOf<String>()
        val explanations = mutableListOf<String>()
        current.questions.forEachIndexed { idx, q ->
            val picked = current.selectedOptions[idx]
            if (picked == q.correctIndex) {
                score++
            } else {
                wrongTopics.add(q.topic)
                explanations.add("${q.topic}: ${q.explanation}")
            }
        }
        val passed = score >= 9
        _examState.value = current.copy(
            completed = true,
            score = score,
            passed = passed
        )
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val res = repository.saveExamResult(
                uid = currentUserId,
                result = ExamResult(
                    userId = currentUserId,
                    targetType = current.targetType,
                    targetCode = current.targetCode,
                    score = score,
                    totalQuestions = 10,
                    passed = passed,
                    skippedConfirmed = false,
                    incorrectTopics = wrongTopics,
                    errorExplanations = explanations,
                    dateStr = today
                )
            )
            if (res.isSuccess) {
                _examState.value = _examState.value?.copy(savedExamId = res.getOrNull())
                val profile = currentProfileOrDefault()
                wrongTopics.firstOrNull()?.let { w ->
                    repository.addWeaknessOrMastery(currentUserId, profile, newWeakness = "Examen ${current.targetCode}: $w")
                }
            }
        }
    }

    fun confirmSkipTargetAfterPass() {
        val current = _examState.value ?: return
        val examId = current.savedExamId ?: return
        if (!current.passed || current.skipConfirmed) return
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            val res = repository.confirmExamSkip(
                uid = currentUserId,
                examId = examId,
                currentProfile = profile,
                targetType = current.targetType,
                targetCode = current.targetCode
            )
            if (res.isSuccess) {
                _examState.value = current.copy(skipConfirmed = true)
                _statusBanner.value = "${current.targetCode} marcado como dominado y omitido en planificación futura."
            }
        }
    }

    fun dismissExam() {
        _examState.value = null
    }

    // --- RAPID GAMES, STOCKFISH CLOUD EVAL & PGN IMPORT ---

    fun saveRapidGame(game: RapidGame) {
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            val res = repository.saveRapidGame(currentUserId, game, if (game.id.isBlank()) profile else null)
            if (res.isSuccess) {
                if (game.sessionDay in 1..168 && game.id.isBlank()) {
                    val prog = currentSessionProgress(game.sessionDay)
                    repository.saveSessionProgress(
                        uid = currentUserId,
                        progress = prog.copy(rapidGamesCount = prog.rapidGamesCount + 1),
                        addedTrainingMinutes = 0
                    )
                }
                _statusBanner.value = "Partida Rapid guardada en tu historial local."
            } else {
                _statusBanner.value = "Error al guardar partida: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun importFromLichess(username: String, sessionDay: Int) {
        viewModelScope.launch {
            _lichessImportLoading.value = true
            val res = stockfishClient.fetchRecentRapidGames(username)
            _lichessImportLoading.value = false
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Error al importar desde Lichess."
                return@launch
            }
            val imported = res.getOrDefault(emptyList())
            if (imported.isEmpty()) {
                _statusBanner.value = "No se encontraron partidas Rapid públicas para '$username'."
                return@launch
            }
            val profile = currentProfileOrDefault()
            var savedCount = 0
            for (g in imported) {
                val userElo = if (g.userColor == "WHITE") g.whiteElo else g.blackElo
                val oppElo = if (g.userColor == "WHITE") g.blackElo else g.whiteElo
                val saveRes = repository.saveRapidGame(
                    uid = currentUserId,
                    game = RapidGame(
                        userId = currentUserId,
                        sessionDay = sessionDay,
                        dateStr = g.dateStr,
                        whitePlayer = g.white,
                        blackPlayer = g.black,
                        userColor = g.userColor,
                        result = g.result,
                        userElo = userElo,
                        opponentElo = oppElo,
                        eloChange = 0,
                        pgn = g.pgn,
                        analyzedWithoutEngine = false
                    ),
                    currentProfile = if (savedCount == 0) profile else null
                )
                if (saveRes.isSuccess) savedCount++
            }
            _statusBanner.value = "Importadas $savedCount partidas Rapid desde Lichess (analízalas primero sin motor)."
        }
    }

    fun queryStockfishCloudEval(fen: String) {
        viewModelScope.launch {
            _stockfishState.value = StockfishEvalResult.Loading
            _stockfishState.value = stockfishClient.queryCloudEval(fen)
        }
    }

    fun resetStockfishState() {
        _stockfishState.value = StockfishEvalResult.Idle
    }

    // --- AI COACH ---

    fun sendCoachMessage(userMessage: String, contextTopic: String = "") {
        if (userMessage.isBlank()) return
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            val phase = CompetencePhase.fromCode(profile.currentPhase)
            val sessionsMap = (sessionsState.value as? UiState.Success)?.data ?: emptyMap()
            val completedDays = sessionsMap.values.count { it.completed }
            val currentSession = CurriculumCatalogPart2.getSession(_selectedDay.value)
            val phaseRecs = (phaseRecordsState.value as? UiState.Success)?.data.orEmpty()
            val historyMessages = (coachMessagesState.value as? UiState.Success)?.data.orEmpty()

            val contextSummary = buildString {
                appendLine("Alumno: ${profile.username}")
                appendLine("Día del calendario seleccionado: ${currentSession.dayNumber}/168 (${currentSession.dateDisplay}) - ${currentSession.title}")
                appendLine("Elo Rapid actual: ${profile.currentRapidElo} | Mejor Elo: ${profile.bestRapidElo} | Objetivo: ${profile.targetRapidElo}")
                appendLine("Fase actual: ${phase.code} (${phase.title}) | Ciclo #${profile.currentCycleNumber}")
                appendLine("Sesiones completadas: $completedDays / 168 | Ciclos omitidos: ${profile.skippedCyclesCount}")
                appendLine("Debilidades recurrentes: ${profile.recurringWeaknesses.joinToString(", ").ifBlank { "Ninguna aún" }}")
                if (phaseRecs.isNotEmpty()) {
                    val lastRec = phaseRecs.first()
                    appendLine("Última fase cerrada: Ciclo ${lastRec.cycleNumber} ${lastRec.phaseCode} (Delta ${lastRec.eloDelta})")
                }
                if (contextTopic.isNotBlank()) {
                    appendLine("Tema específico consultado: $contextTopic")
                }
            }

            repository.saveCoachMessage(
                uid = currentUserId,
                message = CoachMessage(
                    userId = currentUserId,
                    sender = "USER",
                    content = userMessage.trim(),
                    contextTopic = contextTopic.ifBlank { currentSession.title }
                )
            )

            _aiState.value = AiStreamState.Loading
            try {
                val reply = aiCoachRepository.streamCoachReply(
                    historyMessages = historyMessages,
                    userPrompt = userMessage.trim(),
                    trainingContextSummary = contextSummary
                ) { partial ->
                    _aiState.value = AiStreamState.Streaming(partial)
                }
                if (reply.isNotBlank()) {
                    repository.saveCoachMessage(
                        uid = currentUserId,
                        message = CoachMessage(
                            userId = currentUserId,
                            sender = "COACH",
                            content = reply,
                            contextTopic = contextTopic.ifBlank { currentSession.title }
                        )
                    )
                    _aiState.value = AiStreamState.Success(reply)
                } else {
                    _aiState.value = AiStreamState.Error("El entrenador IA devolvió una respuesta vacía.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("MainVM", "Coach AI timed out", e)
                _aiState.value = AiStreamState.Error("Tiempo de espera agotado al consultar al Entrenador IA. Intenta de nuevo.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainVM", "Coach AI failed", e)
                _aiState.value = AiStreamState.Error(e.localizedMessage ?: "Error al conectar con Firebase AI Logic.")
            }
        }
    }

    fun analyzeGameWithAi(game: RapidGame) {
        if (!game.analyzedWithoutEngine && game.userPlanAnalysis.isBlank()) {
            _statusBanner.value = "Completa primero tu análisis manual sin motor antes de usar IA o Stockfish."
            return
        }
        val parsed = ChessEngine.parsePgn(game.pgn)
        if (parsed.parseError != null && parsed.moves.isEmpty()) {
            _pgnAiAnalysis.value = AiStreamState.Error("PGN inválido: ${parsed.parseError}")
            return
        }
        viewModelScope.launch {
            _pgnAiAnalysis.value = AiStreamState.Loading
            val profile = currentProfileOrDefault()
            val daySession = CurriculumCatalogPart2.getSession(if (game.sessionDay in 1..168) game.sessionDay else _selectedDay.value)
            try {
                val reply = aiCoachRepository.streamPgnAnalysis(
                    pgn = game.pgn,
                    userPlan = game.userPlanAnalysis,
                    userColor = game.userColor,
                    dayTopic = daySession.title,
                    profile = profile
                ) { partial ->
                    _pgnAiAnalysis.value = AiStreamState.Streaming(partial)
                }
                if (reply.isNotBlank()) {
                    _pgnAiAnalysis.value = AiStreamState.Success(reply)
                    repository.saveRapidGame(
                        uid = currentUserId,
                        game = game.copy(aiSummary = reply),
                        currentProfile = null
                    )
                } else {
                    _pgnAiAnalysis.value = AiStreamState.Error("El Entrenador IA devolvió un análisis vacío.")
                }
            } catch (e: TimeoutCancellationException) {
                _pgnAiAnalysis.value = AiStreamState.Error("Tiempo de espera agotado analizando la partida.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainVM", "PGN AI analysis failed", e)
                _pgnAiAnalysis.value = AiStreamState.Error(e.localizedMessage ?: "Error analizando partida con IA.")
            }
        }
    }

    fun resetPgnAiState() {
        _pgnAiAnalysis.value = AiStreamState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
