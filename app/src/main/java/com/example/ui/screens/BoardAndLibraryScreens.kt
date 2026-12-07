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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardPosition
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ParsedPgnGame
import com.example.chess.StockfishEvalResult
import com.example.data.curriculum.MasterGamesAndExamsBank
import com.example.data.curriculum.TacticalAndPositionalBank
import com.example.ui.components.InteractiveChessBoard
import com.example.ui.components.TechnicalCard
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate

@Composable
fun InteractiveBoardScreen(
    initialFen: String?,
    initialPgn: String?,
    stockfishState: StockfishEvalResult,
    onQueryStockfish: (String) -> Unit,
    onResetStockfish: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var flipped by remember { mutableStateOf(false) }

    val startPos = remember(initialFen) {
        ChessEngine.fromFen(initialFen ?: ChessEngine.STARTING_FEN)
            ?: ChessEngine.fromFen(ChessEngine.STARTING_FEN)!!
    }
    var history by remember(initialFen) { mutableStateOf(listOf(startPos to null as ChessMove?)) }
    var sanList by remember(initialFen) { mutableStateOf(emptyList<String>()) }

    var fenInput by remember(initialFen) { mutableStateOf(initialFen ?: ChessEngine.STARTING_FEN) }
    var pgnInput by remember(initialPgn) { mutableStateOf(initialPgn.orEmpty()) }
    var parsedPgn by remember(initialPgn) {
        mutableStateOf(initialPgn?.takeIf { it.isNotBlank() }?.let { ChessEngine.parsePgn(it) })
    }
    var pgnPly by remember(initialPgn) { mutableIntStateOf(0) }
    var boardError by remember { mutableStateOf<String?>(null) }

    val currentPair = history.last()
    val currentPos: BoardPosition = if (parsedPgn != null && pgnPly > 0) {
        parsedPgn!!.moves.getOrNull(pgnPly - 1)?.let { ChessEngine.fromFen(it.fenAfter) } ?: currentPair.first
    } else if (parsedPgn != null && pgnPly == 0 && pgnInput.isNotBlank() && sanList.isEmpty()) {
        ChessEngine.fromFen(parsedPgn!!.initialFen) ?: currentPair.first
    } else {
        currentPair.first
    }
    val currentFen = remember(currentPos) { ChessEngine.toFen(currentPos) }
    val staticSnapshot = remember(currentPos) { ChessEngine.evaluateStaticHeuristic(currentPos) }
    val gameStatusText = remember(currentPos) {
        when {
            ChessEngine.isCheckmate(currentPos) -> "Jaque mate"
            ChessEngine.isStalemate(currentPos) -> "Tablas por ahogado"
            ChessEngine.isKingInCheck(currentPos, currentPos.sideToMove) -> "Jaque al rey"
            else -> if (currentPos.sideToMove.name == "WHITE") "Turno: Blancas" else "Turno: Negras"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("board_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Tablero interactivo y análisis", style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
                Text(
                    text = "Validación de jugadas legales, carga de FEN/PGN, evaluación estática local y consulta real a Lichess Cloud Eval (Stockfish).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InteractiveChessBoard(
                    position = currentPos,
                    flipped = flipped,
                    lastMove = if (parsedPgn != null && pgnPly > 0) parsedPgn!!.moves.getOrNull(pgnPly - 1)?.move else currentPair.second,
                    onMovePlayed = { move ->
                        val san = ChessEngine.moveToSan(currentPos, move)
                        val next = ChessEngine.applyMove(currentPos, move)
                        if (next != null) {
                            parsedPgn = null
                            history = history + (next to move)
                            sanList = sanList + san
                            fenInput = ChessEngine.toFen(next)
                            onResetStockfish()
                        }
                    },
                    modifier = Modifier.widthIn(max = 460.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { flipped = !flipped },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.FlipCameraAndroid, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Girar")
                    }
                    OutlinedButton(
                        onClick = {
                            if (history.size > 1) {
                                history = history.dropLast(1)
                                sanList = sanList.dropLast(1)
                                fenInput = ChessEngine.toFen(history.last().first)
                                onResetStockfish()
                            }
                        },
                        enabled = history.size > 1,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Deshacer")
                    }
                    OutlinedButton(
                        onClick = {
                            val reset = ChessEngine.fromFen(ChessEngine.STARTING_FEN)!!
                            parsedPgn = null
                            pgnPly = 0
                            history = listOf(reset to null)
                            sanList = emptyList()
                            fenInput = ChessEngine.STARTING_FEN
                            boardError = null
                            onResetStockfish()
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Inicio")
                    }
                }
            }
        }

        // Status + Static Evaluation + Stockfish Cloud Eval
        item {
            TechnicalCard(containerColor = ChessSurfaceElevated) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(gameStatusText, style = MaterialTheme.typography.titleSmall, color = ElectricBlueLight)
                        Text(
                            text = if (sanList.isEmpty()) "Sin jugadas manuales" else sanList.joinToString(" "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                    Text(staticSnapshot.summary, style = MaterialTheme.typography.bodySmall, color = CrispWhite)

                    Button(
                        onClick = { onQueryStockfish(currentFen) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("stockfish_cloud_btn")
                    ) {
                        Icon(Icons.Default.CloudQueue, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Consultar Stockfish (Lichess Cloud Eval)")
                    }

                    when (stockfishState) {
                        is StockfishEvalResult.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Consultando Lichess Cloud Eval...", color = MutedSlate)
                            }
                        }
                        is StockfishEvalResult.Available -> {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ElectricBlueContainer,
                                border = BorderStroke(1.dp, ElectricBlue)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Stockfish Cloud Eval · Profundidad ${stockfishState.depth} (${stockfishState.knodes} kn)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricBlueLight
                                    )
                                    stockfishState.lines.forEachIndexed { idx, line ->
                                        Text(
                                            text = "${idx + 1}. [${line.evaluationText}] ${line.pvMoves}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrispWhite
                                        )
                                    }
                                }
                            }
                        }
                        is StockfishEvalResult.NotInCloudCache -> {
                            Text(stockfishState.message, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }
                        is StockfishEvalResult.Error -> {
                            Text(stockfishState.message, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                        }
                        else -> Unit
                    }
                }
            }
        }

        // PGN Replay Controls if a PGN is loaded
        if (parsedPgn != null && parsedPgn!!.moves.isNotEmpty()) {
            item {
                TechnicalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "REPRODUCTOR PGN (${parsedPgn!!.white} vs ${parsedPgn!!.black})",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlueLight
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { pgnPly = 0 }, enabled = pgnPly > 0) { Text("|<") }
                            OutlinedButton(onClick = { if (pgnPly > 0) pgnPly-- }, enabled = pgnPly > 0) { Text("<") }
                            Text("$pgnPly / ${parsedPgn!!.moves.size}", color = CrispWhite)
                            OutlinedButton(onClick = { if (pgnPly < parsedPgn!!.moves.size) pgnPly++ }, enabled = pgnPly < parsedPgn!!.moves.size) { Text(">") }
                            OutlinedButton(onClick = { pgnPly = parsedPgn!!.moves.size }, enabled = pgnPly < parsedPgn!!.moves.size) { Text(">|") }
                        }
                    }
                }
            }
        }

        // Load FEN / PGN
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CARGAR FEN O PGN", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    OutlinedTextField(
                        value = fenInput,
                        onValueChange = { fenInput = it },
                        label = { Text("FEN actual / personalizado") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val loaded = ChessEngine.fromFen(fenInput)
                                if (loaded == null) {
                                    boardError = "FEN inválido. Verifica los 6 campos estándar."
                                } else {
                                    boardError = null
                                    parsedPgn = null
                                    pgnPly = 0
                                    history = listOf(loaded to null)
                                    sanList = emptyList()
                                    onResetStockfish()
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Cargar FEN")
                        }
                        OutlinedButton(
                            onClick = { clipboard.setText(AnnotatedString(currentFen)) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Copiar FEN")
                        }
                    }

                    OutlinedTextField(
                        value = pgnInput,
                        onValueChange = { pgnInput = it },
                        label = { Text("Pegar PGN para reproducir") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val res = ChessEngine.parsePgn(pgnInput)
                            if (res.parseError != null && res.moves.isEmpty()) {
                                boardError = res.parseError
                            } else {
                                boardError = res.parseError
                                parsedPgn = res
                                pgnPly = 0
                                sanList = emptyList()
                                val init = ChessEngine.fromFen(res.initialFen) ?: startPos
                                history = listOf(init to null)
                                onResetStockfish()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Cargar y reproducir PGN")
                    }

                    if (boardError != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CrimsonContainer,
                            border = BorderStroke(1.dp, CrimsonError)
                        ) {
                            Text(boardError!!, color = CrispWhite, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
    }
}

private enum class LibraryFilter(val label: String) {
    ALL("Todo"),
    POSITIONAL("Posicionales (10)"),
    TACTICAL("Tácticas (16)"),
    MASTERS("Partidas magistrales (8)")
}

@Composable
fun PositionLibraryScreen(
    onOpenInBoard: (fen: String?, pgn: String?) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(LibraryFilter.ALL) }
    var search by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("library_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Biblioteca verificada", style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
                Text(
                    text = "Posiciones posicionales reales con metadatos completos, ejercicios tácticos y partidas magistrales de Fischer y grandes clásicos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Filtrar por jugador, tema o torneo...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LibraryFilter.entries) { f ->
                        FilterChip(
                            selected = selectedFilter == f,
                            onClick = { selectedFilter = f },
                            label = { Text(f.label) }
                        )
                    }
                }
            }
        }

        if (selectedFilter == LibraryFilter.ALL || selectedFilter == LibraryFilter.POSITIONAL) {
            val itemsPos = TacticalAndPositionalBank.positionalExercises.filter {
                search.isBlank() ||
                    it.title.contains(search, true) ||
                    it.players.contains(search, true) ||
                    it.strategicTheme.contains(search, true)
            }
            items(itemsPos, key = { it.id }) { p ->
                TechnicalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("POSICIONAL · BLOQUE ${p.blockNumber}", style = MaterialTheme.typography.labelSmall, color = ElectricBlueLight)
                        Text(p.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite, fontWeight = FontWeight.SemiBold)
                        Text("${p.players} · ${p.tournamentAndYear} · Jugada ${p.moveNumber} (${p.sideToMoveSpanish})", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        Text("Objetivo: ${p.objective}", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                        OutlinedButton(
                            onClick = { onOpenInBoard(p.fen, null) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Abrir posición en tablero libre")
                        }
                    }
                }
            }
        }

        if (selectedFilter == LibraryFilter.ALL || selectedFilter == LibraryFilter.TACTICAL) {
            val itemsTac = TacticalAndPositionalBank.tacticalExercises.filter {
                search.isBlank() || it.title.contains(search, true) || it.source.contains(search, true)
            }
            items(itemsTac, key = { it.id }) { t ->
                TechnicalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("TÁCTICA · BLOQUE ${t.blockNumber}", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                        Text(t.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                        Text("${t.source} · ${t.sideToMoveSpanish}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        OutlinedButton(
                            onClick = { onOpenInBoard(t.fen, null) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Abrir ejercicio en tablero libre")
                        }
                    }
                }
            }
        }

        if (selectedFilter == LibraryFilter.ALL || selectedFilter == LibraryFilter.MASTERS) {
            val itemsMg = MasterGamesAndExamsBank.masterGames.filter {
                search.isBlank() || it.title.contains(search, true) || it.players.contains(search, true)
            }
            items(itemsMg, key = { it.id }) { mg ->
                TechnicalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PARTIDA MAGISTRAL · BLOQUE ${mg.blockNumber}", style = MaterialTheme.typography.labelSmall, color = ElectricBlueLight)
                        Text(mg.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                        Text("${mg.players} · ${mg.tournamentAndYear}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        Text(mg.strategicFocus, style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                        OutlinedButton(
                            onClick = { onOpenInBoard(null, mg.pgn) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Reproducir PGN completo en tablero")
                        }
                    }
                }
            }
        }
    }
}
