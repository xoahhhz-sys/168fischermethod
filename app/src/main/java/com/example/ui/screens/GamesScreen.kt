package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessEngine
import com.example.chess.StockfishEvalResult
import com.example.data.local.RapidGame
import com.example.data.local.UserProfile
import com.example.ui.AiStreamState
import com.example.ui.components.InteractiveChessBoard
import com.example.ui.components.TechnicalCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GamesScreen(
    profile: UserProfile,
    selectedDay: Int,
    rapidGames: List<RapidGame>,
    lichessImportLoading: Boolean,
    stockfishState: StockfishEvalResult,
    pgnAiState: AiStreamState,
    onSaveRapidGame: (RapidGame) -> Unit,
    onImportLichess: (String, Int) -> Unit,
    onQueryStockfish: (String) -> Unit,
    onAnalyzeWithAi: (RapidGame) -> Unit,
    onResetAnalysisStates: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var inspectingGameId by remember { mutableStateOf<String?>(null) }
    var lichessUserInput by remember(profile.lichessUsername) { mutableStateOf(profile.lichessUsername) }

    val inspectingGame = remember(inspectingGameId, rapidGames) {
        rapidGames.firstOrNull { it.id == inspectingGameId }
    }

    if (inspectingGame != null) {
        GameAnalysisDetailView(
            game = inspectingGame,
            stockfishState = stockfishState,
            pgnAiState = pgnAiState,
            onBack = {
                inspectingGameId = null
                onResetAnalysisStates()
            },
            onSaveGame = onSaveRapidGame,
            onQueryStockfish = onQueryStockfish,
            onAnalyzeWithAi = onAnalyzeWithAi
        )
        return
    }

    if (showAddDialog) {
        AddRapidGameDialog(
            userId = profile.userId,
            sessionDay = selectedDay,
            defaultElo = profile.currentRapidElo,
            onDismiss = { showAddDialog = false },
            onSave = { game ->
                showAddDialog = false
                onSaveRapidGame(game)
            }
        )
    }

    val todayCount = rapidGames.count { it.sessionDay == selectedDay }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("games_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Mis partidas Rapid", style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
                Text(
                    text = "Meta posterior al estudio: 8 partidas rapid tras cada sesión (separadas del bloque de 90/180 min). Obligatorio analizar sin motor antes de consultar Stockfish o IA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }
        }

        item {
            TechnicalCard(containerColor = ChessSurfaceElevated, borderColor = ElectricBlue.copy(alpha = 0.6f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("SESIÓN DÍA $selectedDay · PARTIDAS POSTERIORES", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                        Text("$todayCount / 8", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                    }
                    LinearProgressIndicator(
                        progress = { (todayCount / 8f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = ElectricBlue,
                        trackColor = ElectricBlueContainer
                    )
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_rapid_game_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Registrar partida Rapid / Pegar PGN")
                    }
                }
            }
        }

        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("IMPORTAR DESDE LICHESS (RAPID)", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    OutlinedTextField(
                        value = lichessUserInput,
                        onValueChange = { lichessUserInput = it },
                        label = { Text("Usuario público de Lichess") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("lichess_username_input")
                    )
                    OutlinedButton(
                        onClick = { onImportLichess(lichessUserInput, selectedDay) },
                        enabled = lichessUserInput.isNotBlank() && !lichessImportLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("import_lichess_btn")
                    ) {
                        if (lichessImportLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Importando de Lichess...")
                        } else {
                            Icon(Icons.Default.CloudDownload, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Importar últimas 8 partidas Rapid")
                        }
                    }
                }
            }
        }

        item {
            Text("PARTIDAS REGISTRADAS (${rapidGames.size})", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
        }

        if (rapidGames.isEmpty()) {
            item {
                TechnicalCard {
                    Text(
                        text = "Aún no has registrado partidas rapid. Añade una manualmente con su PGN o importa desde Lichess para iniciar tu análisis sin motor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
            }
        } else {
            items(rapidGames, key = { it.id.ifBlank { "${it.dateStr}_${it.whitePlayer}_${it.blackPlayer}" } }) { g ->
                TechnicalCard(
                    onClick = {
                        onResetAnalysisStates()
                        inspectingGameId = g.id
                    },
                    borderColor = if (g.analyzedWithoutEngine) EmeraldSuccess.copy(alpha = 0.5f) else AmberWarning.copy(alpha = 0.5f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${g.whitePlayer} vs ${g.blackPlayer}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${g.result} · ${g.userElo} (${if (g.eloChange >= 0) "+${g.eloChange}" else "${g.eloChange}"})",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricBlueLight
                            )
                        }
                        Text(
                            text = "Sesión día ${g.sessionDay} · ${g.dateStr} · Errores T/E/C: ${g.tacticalErrors}/${g.strategicErrors}/${g.calculationErrors}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (g.analyzedWithoutEngine && g.userPlanAnalysis.isNotBlank()) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Análisis sin motor completado", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                            } else {
                                Text("Pendiente análisis manual sin motor", style = MaterialTheme.typography.labelSmall, color = AmberWarning)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameAnalysisDetailView(
    game: RapidGame,
    stockfishState: StockfishEvalResult,
    pgnAiState: AiStreamState,
    onBack: () -> Unit,
    onSaveGame: (RapidGame) -> Unit,
    onQueryStockfish: (String) -> Unit,
    onAnalyzeWithAi: (RapidGame) -> Unit
) {
    val parsed = remember(game.pgn) { ChessEngine.parsePgn(game.pgn) }
    var ply by remember(game.id) { mutableIntStateOf(0) }
    val boardPos = remember(parsed, ply) {
        if (ply == 0) ChessEngine.fromFen(parsed.initialFen)
        else parsed.moves.getOrNull(ply - 1)?.let { ChessEngine.fromFen(it.fenAfter) }
            ?: ChessEngine.fromFen(parsed.initialFen)
    } ?: ChessEngine.fromFen(ChessEngine.STARTING_FEN)!!
    val currentFen = remember(boardPos) { ChessEngine.toFen(boardPos) }

    var criticalMoments by remember(game.id) { mutableStateOf(game.criticalMoments) }
    var userPlan by remember(game.id) { mutableStateOf(game.userPlanAnalysis) }
    var recommendedPlan by remember(game.id) { mutableStateOf(game.recommendedPlan) }
    var tacErrors by remember(game.id) { mutableStateOf(game.tacticalErrors.toString()) }
    var stratErrors by remember(game.id) { mutableStateOf(game.strategicErrors.toString()) }
    var calcErrors by remember(game.id) { mutableStateOf(game.calculationErrors.toString()) }

    val engineFreeDone = game.analyzedWithoutEngine && game.userPlanAnalysis.isNotBlank()

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("game_detail_analysis"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onBack) { Text("Volver") }
                Text("${game.whitePlayer} vs ${game.blackPlayer}", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
            }
        }

        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InteractiveChessBoard(
                    position = boardPos,
                    flipped = game.userColor == "BLACK",
                    interactive = false,
                    lastMove = parsed.moves.getOrNull(ply - 1)?.move,
                    modifier = Modifier.widthIn(max = 420.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { ply = 0 }, enabled = ply > 0) { Text("|<") }
                    OutlinedButton(onClick = { if (ply > 0) ply-- }, enabled = ply > 0) { Text("<") }
                    Text(
                        text = if (ply == 0) "Inicio" else {
                            val m = parsed.moves[ply - 1]
                            "${m.moveNumber}.${if (m.color.name == "BLACK") ".." else ""} ${m.san}"
                        },
                        color = CrispWhite
                    )
                    OutlinedButton(onClick = { if (ply < parsed.moves.size) ply++ }, enabled = ply < parsed.moves.size) { Text(">") }
                    OutlinedButton(onClick = { ply = parsed.moves.size }, enabled = ply < parsed.moves.size) { Text(">|") }
                }
            }
        }

        // Step 1: Mandatory Engine-Free Analysis
        item {
            TechnicalCard(borderColor = if (engineFreeDone) EmeraldSuccess else AmberWarning) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PASO 1 OBLIGATORIO: ANÁLISIS PROPIO SIN MOTOR",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (engineFreeDone) EmeraldSuccess else AmberWarning
                    )
                    OutlinedTextField(
                        value = criticalMoments,
                        onValueChange = { criticalMoments = it },
                        label = { Text("Momentos críticos de la partida") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = userPlan,
                        onValueChange = { userPlan = it },
                        label = { Text("Plan que seguiste en la partida") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("game_user_plan_input")
                    )
                    OutlinedTextField(
                        value = recommendedPlan,
                        onValueChange = { recommendedPlan = it },
                        label = { Text("Plan alternativo que consideras mejor") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tacErrors,
                            onValueChange = { tacErrors = it.filter(Char::isDigit) },
                            label = { Text("Err. Táct.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stratErrors,
                            onValueChange = { stratErrors = it.filter(Char::isDigit) },
                            label = { Text("Err. Estr.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = calcErrors,
                            onValueChange = { calcErrors = it.filter(Char::isDigit) },
                            label = { Text("Err. Cálc.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            onSaveGame(
                                game.copy(
                                    criticalMoments = criticalMoments,
                                    userPlanAnalysis = userPlan,
                                    recommendedPlan = recommendedPlan,
                                    tacticalErrors = tacErrors.toIntOrNull() ?: 0,
                                    strategicErrors = stratErrors.toIntOrNull() ?: 0,
                                    calculationErrors = calcErrors.toIntOrNull() ?: 0,
                                    analyzedWithoutEngine = true
                                )
                            )
                        },
                        enabled = userPlan.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_manual_analysis_btn")
                    ) {
                        Text("Guardar análisis sin motor")
                    }
                }
            }
        }

        // Step 2: Stockfish Cloud Eval & Gemini AI (unlocked after engine-free analysis)
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PASO 2: COMPROBACIÓN POSTERIOR (STOCKFISH Y ENTRENADOR IA)",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueLight
                    )
                    if (!engineFreeDone) {
                        Surface(shape = RoundedCornerShape(8.dp), color = AmberContainer, border = BorderStroke(1.dp, AmberWarning)) {
                            Text(
                                text = "Completa y guarda primero tu análisis manual sin motor arriba para desbloquear Stockfish e IA.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onQueryStockfish(currentFen) },
                            enabled = engineFreeDone,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.CloudQueue, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Stockfish jugada")
                        }
                        Button(
                            onClick = { onAnalyzeWithAi(game) },
                            enabled = engineFreeDone && pgnAiState !is AiStreamState.Loading && pgnAiState !is AiStreamState.Streaming,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("analyze_game_ai_btn")
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Analizar con IA")
                        }
                    }

                    when (stockfishState) {
                        is StockfishEvalResult.Loading -> Text("Consultando Lichess Cloud Eval...", color = MutedSlate)
                        is StockfishEvalResult.Available -> {
                            Text("Stockfish (prof. ${stockfishState.depth}):", color = ElectricBlueLight, style = MaterialTheme.typography.labelMedium)
                            stockfishState.lines.forEach { l ->
                                Text("• [${l.evaluationText}] ${l.pvMoves}", color = CrispWhite, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is StockfishEvalResult.NotInCloudCache -> Text(stockfishState.message, color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                        is StockfishEvalResult.Error -> Text(stockfishState.message, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
                        else -> Unit
                    }

                    HorizontalDivider(color = ChessBorder)

                    when (pgnAiState) {
                        is AiStreamState.Loading -> Text("Entrenador IA analizando tu PGN y plan...", color = MutedSlate)
                        is AiStreamState.Streaming -> Text(pgnAiState.text, color = CrispWhite, style = MaterialTheme.typography.bodySmall)
                        is AiStreamState.Success -> Text(pgnAiState.text, color = CrispWhite, style = MaterialTheme.typography.bodySmall)
                        is AiStreamState.Error -> Text(pgnAiState.message, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
                        else -> if (game.aiSummary.isNotBlank()) {
                            Text("Resumen guardado del Entrenador IA:", color = ElectricBlueLight, style = MaterialTheme.typography.labelMedium)
                            Text(game.aiSummary, color = CrispWhite, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddRapidGameDialog(
    userId: String,
    sessionDay: Int,
    defaultElo: Int,
    onDismiss: () -> Unit,
    onSave: (RapidGame) -> Unit
) {
    var white by remember { mutableStateOf("Usuario") }
    var black by remember { mutableStateOf("Rival") }
    var userColor by remember { mutableStateOf("WHITE") }
    var result by remember { mutableStateOf("1-0") }
    var userElo by remember { mutableStateOf(defaultElo.toString()) }
    var oppElo by remember { mutableStateOf(defaultElo.toString()) }
    var eloDelta by remember { mutableStateOf("0") }
    var pgn by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar partida Rapid") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = pgn,
                        onValueChange = { text ->
                            pgn = text
                            val parsed = ChessEngine.parsePgn(text)
                            if (parsed.headers.isNotEmpty()) {
                                parsed.headers["White"]?.let { white = it }
                                parsed.headers["Black"]?.let { black = it }
                                if (parsed.result in listOf("1-0", "0-1", "1/2-1/2")) result = parsed.result
                            }
                        },
                        label = { Text("PGN completo") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(value = white, onValueChange = { white = it }, label = { Text("Blancas") }, singleLine = true)
                }
                item {
                    OutlinedTextField(value = black, onValueChange = { black = it }, label = { Text("Negras") }, singleLine = true)
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Tu color:", color = CrispWhite)
                        RadioButton(selected = userColor == "WHITE", onClick = { userColor = "WHITE" })
                        Text("B", color = CrispWhite)
                        RadioButton(selected = userColor == "BLACK", onClick = { userColor = "BLACK" })
                        Text("N", color = CrispWhite)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = userElo,
                            onValueChange = { userElo = it.filter(Char::isDigit) },
                            label = { Text("Tu Elo") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = eloDelta,
                            onValueChange = { eloDelta = it },
                            label = { Text("+/- Elo") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (errorMsg != null) {
                    item { Text(errorMsg!!, color = CrimsonError, style = MaterialTheme.typography.bodySmall) }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (pgn.isNotBlank()) {
                    val parsed = ChessEngine.parsePgn(pgn)
                    if (parsed.parseError != null && parsed.moves.isEmpty()) {
                        errorMsg = parsed.parseError
                        return@Button
                    }
                }
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                onSave(
                    RapidGame(
                        userId = userId,
                        sessionDay = sessionDay,
                        dateStr = today,
                        whitePlayer = white.ifBlank { "Blancas" },
                        blackPlayer = black.ifBlank { "Negras" },
                        userColor = userColor,
                        result = result,
                        userElo = userElo.toIntOrNull() ?: defaultElo,
                        opponentElo = oppElo.toIntOrNull() ?: defaultElo,
                        eloChange = eloDelta.toIntOrNull() ?: 0,
                        pgn = pgn,
                        analyzedWithoutEngine = false
                    )
                )
            }) {
                Text("Guardar partida")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
