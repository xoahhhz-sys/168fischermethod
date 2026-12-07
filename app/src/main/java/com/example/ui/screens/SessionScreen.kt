package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessEngine
import com.example.data.curriculum.ActivitySlotKey
import com.example.data.curriculum.CurriculumCatalogPart2
import com.example.data.curriculum.SessionDurationType
import com.example.data.curriculum.TacticalAndPositionalBank
import com.example.data.curriculum.MasterGamesAndExamsBank
import com.example.data.local.SessionProgress
import com.example.ui.TimerUiState
import com.example.ui.components.InteractiveChessBoard
import com.example.ui.components.TechnicalCard
import com.example.ui.components.formatDurationTimer
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate

@Composable
fun SessionScreen(
    dayNumber: Int,
    progress: SessionProgress,
    timerState: TimerUiState,
    rapidGamesTodayCount: Int,
    onSelectDay: (Int) -> Unit,
    onToggleTimer: (Int, ActivitySlotKey) -> Unit,
    onSaveProgress: (SessionProgress, String?) -> Unit,
    onOpenGames: () -> Unit,
    onOpenCoachWithTopic: (String) -> Unit
) {
    val context = LocalContext.current
    val session = remember(dayNumber) { CurriculumCatalogPart2.getSession(dayNumber) }
    val block = remember(session) { CurriculumCatalogPart2.getBlock(session.blockNumber) }
    val activities = remember(session) { session.activities() }
    val tactic = remember(session) { TacticalAndPositionalBank.getTacticalForBlock(session.blockNumber) }
    val guide = remember(session) { TacticalAndPositionalBank.getStrategicGuideForBlock(session.blockNumber) }
    val positional = remember(session) { TacticalAndPositionalBank.getPositionalForBlock(session.blockNumber) }
    val masterGame = remember(session) { MasterGamesAndExamsBank.getMasterGameForBlock(session.blockNumber) }

    // Tactical exercise interactive board & 6-step calculation protocol (no pre-revealed answer)
    val initialTacPos = remember(tactic.fen) { ChessEngine.fromFen(tactic.fen) }
    var tacPos by remember(tactic.fen) { mutableStateOf(initialTacPos) }
    var tacPlayedUci by remember(tactic.id) { mutableStateOf<String?>(null) }
    var tacFeedback by remember(tactic.id) { mutableStateOf<String?>(null) }
    var tacSolvedCorrectly by remember(tactic.id) { mutableStateOf(progress.tacticsSolved) }
    var tacSubmitted by remember(tactic.id) { mutableStateOf(progress.tacticsSolved) }

    var tacThreats by remember(tactic.id) { mutableStateOf("") }
    var tacCandidates by remember(tactic.id) { mutableStateOf("") }
    var tacLines by remember(tactic.id) { mutableStateOf("") }
    var tacForced by remember(tactic.id) { mutableStateOf("") }
    var tacEval by remember(tactic.id) { mutableStateOf("") }
    var tacDiscarded by remember(tactic.id) { mutableStateOf("") }

    // Strategic study state
    val guidePos = remember(guide.illustrativeFen) { ChessEngine.fromFen(guide.illustrativeFen) }
    var strategicPlanInput by remember(dayNumber, progress.strategicPlan) {
        mutableStateOf(progress.strategicPlan)
    }

    // Positional exercise interactive board (requires user plan before revealing solution)
    val initialPosEx = remember(positional.fen) { ChessEngine.fromFen(positional.fen) }
    var posExBoard by remember(positional.fen) { mutableStateOf(initialPosEx) }
    var userPosPlanInput by remember(dayNumber) { mutableStateOf("") }
    var posSolutionRevealed by remember(dayNumber, progress.positionalSolved) {
        mutableStateOf(progress.positionalSolved)
    }

    // Master game player
    val parsedMaster = remember(masterGame.pgn) { ChessEngine.parsePgn(masterGame.pgn) }
    var masterPly by remember(masterGame.id) { mutableIntStateOf(0) }
    val masterBoardPos = remember(parsedMaster, masterPly) {
        if (masterPly == 0) ChessEngine.fromFen(parsedMaster.initialFen)
        else parsedMaster.moves.getOrNull(masterPly - 1)?.let { ChessEngine.fromFen(it.fenAfter) }
            ?: ChessEngine.fromFen(parsedMaster.initialFen)
    }
    var masterDecisionsInput by remember(dayNumber, progress.masterGameDecisions) {
        mutableStateOf(progress.masterGameDecisions)
    }

    // Notes & conclusions
    var notesInput by remember(dayNumber, progress.notes) { mutableStateOf(progress.notes) }
    var conclusionsInput by remember(dayNumber, progress.conclusions) { mutableStateOf(progress.conclusions) }

    fun elapsedFor(slot: ActivitySlotKey): Int {
        val base = when (slot) {
            ActivitySlotKey.TACTICS -> progress.tacticsSeconds
            ActivitySlotKey.STRATEGIC -> progress.strategicSeconds
            ActivitySlotKey.POSITIONAL -> progress.positionalSeconds
            ActivitySlotKey.MASTER_GAME -> progress.masterGameSeconds
            ActivitySlotKey.VIDEO -> progress.videoSeconds
            ActivitySlotKey.CONCLUSIONS -> progress.conclusionsSeconds
        }
        val offset = if (timerState.dayNumber == dayNumber && timerState.activeSlot == slot) {
            timerState.sessionSecondsOffset[slot] ?: 0
        } else 0
        return base + offset
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("session_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & day switcher
        item {
            TechnicalCard(containerColor = ChessSurfaceElevated, borderColor = ElectricBlue) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (dayNumber > 1) onSelectDay(dayNumber - 1) },
                            enabled = dayNumber > 1,
                            modifier = Modifier.testTag("session_prev_day_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Día anterior")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "SESIÓN ${session.dayNumber} / 168 · ${session.dateDisplay}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricBlueLight
                            )
                            Text(
                                text = "Duración fija: ${session.durationType.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrispWhite
                            )
                        }
                        OutlinedButton(
                            onClick = { if (dayNumber < 168) onSelectDay(dayNumber + 1) },
                            enabled = dayNumber < 168,
                            modifier = Modifier.testTag("session_next_day_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Día siguiente")
                        }
                    }

                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CrispWhite
                    )
                    Text(
                        text = "Bloque ${block.number}: ${block.title} — ${block.objective}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                    Text(
                        text = if (session.durationType == SessionDurationType.NINETY)
                            "Formato 90 min (L–V): incluye vídeo dentro del bloque de Repaso estratégico (25 min)."
                        else
                            "Formato 180 min (S–D): estudio profundo + 25 min dedicados al vídeo del día.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlueLight
                    )
                }
            }
        }

        // Individual timers block
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ESTRUCTURA Y TEMPORIZADORES (${session.durationType.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueLight
                    )
                    activities.forEach { act ->
                        val isActive = timerState.isRunning &&
                            timerState.dayNumber == dayNumber &&
                            timerState.activeSlot == act.key
                        val secs = elapsedFor(act.key)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isActive) ElectricBlueContainer else ChessSurfaceElevated,
                            border = BorderStroke(1.dp, if (isActive) ElectricBlue else ChessBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${act.title} · ${act.minutes} min",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrispWhite
                                    )
                                    Text(
                                        text = "Transcurrido: ${formatDurationTimer(secs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) ElectricBlueLight else MutedSlate
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleTimer(dayNumber, act.key) },
                                    modifier = Modifier.size(48.dp).testTag("timer_toggle_${act.key.name}")
                                ) {
                                    Icon(
                                        imageVector = if (isActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isActive) "Pausar ${act.title}" else "Iniciar ${act.title}",
                                        tint = CrispWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Táctica y cálculo
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1. TÁCTICA Y CÁLCULO",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlueLight
                        )
                        if (tacSolvedCorrectly) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Resuelto", tint = EmeraldSuccess)
                        }
                    }
                    Text(tactic.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                    Text("${tactic.source} · ${tactic.sideToMoveSpanish}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    Text(tactic.promptQuestion, style = MaterialTheme.typography.bodyMedium, color = CrispWhite)

                    if (tacPos != null) {
                        InteractiveChessBoard(
                            position = tacPos!!,
                            flipped = tactic.sideToMoveSpanish.contains("negras", ignoreCase = true),
                            interactive = !tacSubmitted,
                            onMovePlayed = { move ->
                                tacPlayedUci = move.toUci()
                                val next = ChessEngine.applyMove(tacPos!!, move)
                                if (next != null) tacPos = next
                                val isExact = move.toUci().equals(tactic.solutionUci, ignoreCase = true)
                                tacFeedback = if (isExact) {
                                    "Jugada en tablero: ${ChessEngine.moveToSan(initialTacPos!!, move)} (coincide con la línea principal; completa el protocolo escrito y confirma)."
                                } else {
                                    "Jugada registrada en tablero: ${ChessEngine.moveToSan(initialTacPos!!, move)}. Completa tu cálculo abajo y verifica."
                                }
                            },
                            modifier = Modifier.widthIn(max = 420.dp).align(Alignment.CenterHorizontally)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                tacPos = initialTacPos
                                tacPlayedUci = null
                                tacFeedback = null
                            }) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reiniciar tablero")
                            }
                        }
                    }

                    if (tacFeedback != null) {
                        Text(tacFeedback!!, style = MaterialTheme.typography.bodySmall, color = ElectricBlueLight)
                    }

                    Text(
                        text = "Protocolo obligatorio antes de ver la solución:",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrispWhite
                    )
                    OutlinedTextField(
                        value = tacThreats,
                        onValueChange = { tacThreats = it },
                        label = { Text("Amenazas propias y del rival") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tacCandidates,
                        onValueChange = { tacCandidates = it },
                        label = { Text("Jugadas candidatas") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tacLines,
                        onValueChange = { tacLines = it },
                        label = { Text("Variantes completas y respuestas forzadas") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tacForced,
                        onValueChange = { tacForced = it },
                        label = { Text("Evaluación de la posición final") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tacDiscarded,
                        onValueChange = { tacDiscarded = it },
                        label = { Text("Por qué descartas las alternativas") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    val canVerify = tacThreats.isNotBlank() && tacCandidates.isNotBlank() && tacPlayedUci != null
                    Button(
                        onClick = {
                            tacSubmitted = true
                            val ok = tacPlayedUci?.equals(tactic.solutionUci, ignoreCase = true) == true
                            tacSolvedCorrectly = ok
                            val updated = progress.copy(
                                tacticsSolved = ok || progress.tacticsSolved,
                                exercisesSolvedCount = progress.exercisesSolvedCount + if (ok) 1 else 0,
                                errorCount = progress.errorCount + if (ok) 0 else 1
                            )
                            onSaveProgress(
                                updated,
                                if (ok) "Táctica resuelta correctamente." else "Respuesta registrada; revisa la variante exacta."
                            )
                        },
                        enabled = canVerify && !tacSubmitted,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("verify_tactic_btn")
                    ) {
                        Text(if (tacSubmitted) "Verificado" else "Verificar respuesta y revelar solución")
                    }
                    if (!canVerify && !tacSubmitted) {
                        Text(
                            text = "Realiza tu jugada en el tablero y completa amenazas y candidatas para desbloquear la solución.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }

                    if (tacSubmitted) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (tacSolvedCorrectly) EmeraldContainer else CrimsonContainer,
                            border = BorderStroke(1.dp, if (tacSolvedCorrectly) EmeraldSuccess else CrimsonError)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Solución: ${tactic.solutionSan}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrispWhite
                                )
                                Text("Línea forzada: ${tactic.forcedLine}", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                                Text("Alternativas descartadas: ${tactic.discardedAlternatives}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                                Text("Evaluación final: ${tactic.finalEvaluation}", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                            }
                        }
                    }
                }
            }
        }

        // 2. Estudio estratégico / Repaso estratégico
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (session.durationType == SessionDurationType.NINETY)
                            "2. REPASO ESTRATÉGICO (INCLUYE VÍDEO)"
                        else
                            "2. ESTUDIO ESTRATÉGICO",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueLight
                    )
                    Text(guide.themeTitle, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                    Text(guide.explanation, style = MaterialTheme.typography.bodyMedium, color = CrispWhite)
                    Text("Ejemplos concretos: ${guide.concreteExamples}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)

                    if (guidePos != null) {
                        InteractiveChessBoard(
                            position = guidePos,
                            interactive = false,
                            modifier = Modifier.widthIn(max = 360.dp).align(Alignment.CenterHorizontally)
                        )
                        Text(guide.illustrativeCaption, style = MaterialTheme.typography.labelSmall, color = ElectricBlueLight)
                    }

                    Text("Preguntas de comprensión:", style = MaterialTheme.typography.labelMedium, color = CrispWhite)
                    guide.comprehensionQuestions.forEachIndexed { i, q ->
                        Text("${i + 1}. $q", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                    }
                    Text("Aplicación práctica: ${guide.practicalApplication}", style = MaterialTheme.typography.bodySmall, color = ElectricBlueLight)
                    Text("Errores típicos:", style = MaterialTheme.typography.labelMedium, color = AmberWarning)
                    guide.typicalErrors.forEach { err ->
                        Text("• $err", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }

                    OutlinedTextField(
                        value = strategicPlanInput,
                        onValueChange = { strategicPlanInput = it },
                        label = { Text("Formula tu plan estratégico y justifica tus decisiones") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("strategic_plan_input")
                    )
                    OutlinedButton(
                        onClick = {
                            onSaveProgress(progress.copy(strategicPlan = strategicPlanInput), "Plan estratégico guardado.")
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar plan estratégico")
                    }
                }
            }
        }

        // 3. Ejercicio posicional verificado
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "3. EJERCICIO POSICIONAL VERIFICADO",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueLight
                    )
                    Text(positional.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                    Text(
                        text = "${positional.players} · ${positional.tournamentAndYear} · Jugada ${positional.moveNumber} · ${positional.sideToMoveSpanish}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                    Text("Tema: ${positional.strategicTheme}", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    Text("Objetivo: ${positional.objective}", style = MaterialTheme.typography.bodyMedium, color = CrispWhite)
                    Text("Origen: ${positional.sourcePgnOrGame}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                    Text("FEN: ${positional.fen}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)

                    if (posExBoard != null) {
                        InteractiveChessBoard(
                            position = posExBoard!!,
                            flipped = positional.sideToMoveSpanish.equals("Negras", ignoreCase = true),
                            onMovePlayed = { mv ->
                                ChessEngine.applyMove(posExBoard!!, mv)?.let { posExBoard = it }
                            },
                            modifier = Modifier.widthIn(max = 420.dp).align(Alignment.CenterHorizontally)
                        )
                        OutlinedButton(onClick = { posExBoard = initialPosEx }) {
                            Text("Restablecer posición")
                        }
                    }

                    OutlinedTextField(
                        value = userPosPlanInput,
                        onValueChange = { userPosPlanInput = it },
                        label = { Text("Escribe tu plan antes de revelar la solución") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("positional_plan_input")
                    )

                    Button(
                        onClick = {
                            posSolutionRevealed = true
                            onSaveProgress(
                                progress.copy(positionalSolved = true, exercisesSolvedCount = progress.exercisesSolvedCount + 1),
                                "Ejercicio posicional registrado."
                            )
                        },
                        enabled = userPosPlanInput.isNotBlank() && !posSolutionRevealed,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reveal_positional_btn")
                    ) {
                        Text(if (posSolutionRevealed) "Solución posicional revelada" else "Guardar plan y ver solución")
                    }

                    if (posSolutionRevealed) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ChessSurfaceElevated,
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Jugada clave: ${positional.solutionSan}", style = MaterialTheme.typography.titleSmall, color = ElectricBlueLight)
                                Text(positional.explainedSolution, style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                                Text("Variantes relevantes: ${positional.relevantVariations}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            }
                        }
                    }
                }
            }
        }

        // 4. Partida magistral
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "4. PARTIDA MAGISTRAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueLight
                    )
                    Text(masterGame.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                    Text("${masterGame.players} · ${masterGame.tournamentAndYear}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    Text("Enfoque: ${masterGame.strategicFocus}", style = MaterialTheme.typography.bodySmall, color = CrispWhite)

                    if (masterBoardPos != null) {
                        InteractiveChessBoard(
                            position = masterBoardPos,
                            interactive = false,
                            lastMove = parsedMaster.moves.getOrNull(masterPly - 1)?.move,
                            modifier = Modifier.widthIn(max = 420.dp).align(Alignment.CenterHorizontally)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { masterPly = 0 }, enabled = masterPly > 0) { Text("|<") }
                        OutlinedButton(onClick = { if (masterPly > 0) masterPly-- }, enabled = masterPly > 0) { Text("<") }
                        Text(
                            text = if (masterPly == 0) "Inicio" else {
                                val m = parsedMaster.moves[masterPly - 1]
                                "${m.moveNumber}.${if (m.color.name == "BLACK") ".." else ""} ${m.san}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = CrispWhite
                        )
                        OutlinedButton(onClick = { if (masterPly < parsedMaster.moves.size) masterPly++ }, enabled = masterPly < parsedMaster.moves.size) { Text(">") }
                        OutlinedButton(onClick = { masterPly = parsedMaster.moves.size }, enabled = masterPly < parsedMaster.moves.size) { Text(">|") }
                    }

                    if (masterPly in masterGame.criticalMovePlies) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AmberContainer,
                            border = BorderStroke(1.dp, AmberWarning)
                        ) {
                            Text(
                                text = "MOMENTO CRÍTICO: Detente aquí, evalúa la estructura de peones y elige la continuación antes de avanzar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Text("3 decisiones estratégicas clave:", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    masterGame.threeStrategicDecisions.forEach { d ->
                        Text("• $d", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                    }
                    Text("Estructura y casillas clave: ${masterGame.pawnStructureAndKeySquares}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    Text("Análisis de ambos bandos: ${masterGame.bothSidesAnalysis}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)

                    OutlinedTextField(
                        value = masterDecisionsInput,
                        onValueChange = { masterDecisionsInput = it },
                        label = { Text("Tus 3 decisiones y notas de la partida magistral") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveProgress(
                                progress.copy(
                                    masterGameDecisions = masterDecisionsInput,
                                    masterGameReviewed = true
                                ),
                                "Partida magistral marcada como estudiada."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (progress.masterGameReviewed) "Partida magistral revisada (actualizar)" else "Marcar partida magistral revisada")
                    }
                }
            }
        }

        // 5. Vídeo del día (exact URL preserved)
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (session.durationType == SessionDurationType.NINETY)
                            "VÍDEO DEL DÍA (INTEGRADO EN REPASO ESTRATÉGICO · 25 MIN)"
                        else
                            "5. VÍDEO DEL DÍA (25 MIN)",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueLight
                    )
                    Text(
                        text = session.youtubeUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispWhite
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(session.youtubeUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("open_video_button")
                        ) {
                            Icon(Icons.Default.OndemandVideo, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Ver en YouTube")
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveProgress(
                                    progress.copy(videoWatched = !progress.videoWatched),
                                    if (!progress.videoWatched) "Vídeo marcado como visto." else "Vídeo marcado como pendiente."
                                )
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("toggle_video_watched_btn")
                        ) {
                            Text(if (progress.videoWatched) "Visto ✓" else "Marcar visto")
                        }
                    }
                }
            }
        }

        // 6. Conclusiones y cierre de sesión
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (session.durationType == SessionDurationType.NINETY)
                            "5. CONCLUSIONES Y CIERRE (10 MIN)"
                        else
                            "6. CONCLUSIONES Y CIERRE (15 MIN)",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueLight
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notas de entrenamiento y errores detectados") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("session_notes_input")
                    )
                    OutlinedTextField(
                        value = conclusionsInput,
                        onValueChange = { conclusionsInput = it },
                        label = { Text("Conclusiones del día") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("session_conclusions_input")
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = progress.completed,
                            onCheckedChange = { checked ->
                                onSaveProgress(
                                    progress.copy(
                                        notes = notesInput,
                                        conclusions = conclusionsInput,
                                        strategicPlan = strategicPlanInput,
                                        masterGameDecisions = masterDecisionsInput,
                                        completed = checked
                                    ),
                                    if (checked) "Sesión ${session.dayNumber} completada." else "Sesión marcada como pendiente."
                                )
                            }
                        )
                        Text("Marcar sesión ${session.dayNumber} como completada", color = CrispWhite)
                    }
                    Button(
                        onClick = {
                            onSaveProgress(
                                progress.copy(
                                    notes = notesInput,
                                    conclusions = conclusionsInput,
                                    strategicPlan = strategicPlanInput,
                                    masterGameDecisions = masterDecisionsInput
                                ),
                                "Notas y progreso guardados localmente."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_session_btn")
                    ) {
                        Text("Guardar notas y progreso")
                    }
                    OutlinedButton(
                        onClick = { onOpenCoachWithTopic("Sesión ${session.dayNumber}: ${session.title}") },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Consultar al Entrenador IA sobre esta sesión")
                    }
                    HorizontalDivider(color = ChessBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tarea separada posterior: $rapidGamesTodayCount / 8 partidas rapid",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispWhite
                            )
                            Text(
                                text = "Fuera del bloque de ${session.durationType.label}. Analízalas sin motor antes de usar Stockfish.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate
                            )
                        }
                        IconButton(onClick = onOpenGames, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.SportsEsports, contentDescription = "Ir a partidas rapid", tint = ElectricBlueLight)
                        }
                    }
                }
            }
        }
    }
}
