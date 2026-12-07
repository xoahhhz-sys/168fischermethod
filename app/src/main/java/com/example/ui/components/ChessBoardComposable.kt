package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BoardPosition
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.curriculum.CompetencePhase
import com.example.ui.theme.BoardCheckSquare
import com.example.ui.theme.BoardDarkSquare
import com.example.ui.theme.BoardLastMoveDark
import com.example.ui.theme.BoardLastMoveLight
import com.example.ui.theme.BoardLightSquare
import com.example.ui.theme.BoardSelectedSquare
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurface
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.MutedSlate

@Composable
fun InteractiveChessBoard(
    position: BoardPosition,
    flipped: Boolean = false,
    interactive: Boolean = true,
    lastMove: ChessMove? = null,
    onMovePlayed: (ChessMove) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedSquare by remember(position) { mutableStateOf<Square?>(null) }
    var pendingPromotionMoves by remember { mutableStateOf<List<ChessMove>>(emptyList()) }

    val legalMoves = remember(position) { ChessEngine.generateLegalMoves(position) }
    val legalTargetsForSelected = remember(selectedSquare, legalMoves) {
        if (selectedSquare == null) emptyList()
        else legalMoves.filter { it.from == selectedSquare }
    }
    val inCheckColor = remember(position) {
        if (ChessEngine.isKingInCheck(position, position.sideToMove)) position.sideToMove else null
    }

    if (pendingPromotionMoves.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { pendingPromotionMoves = emptyList() },
            title = { Text("Elige pieza de coronación") },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(
                        PieceType.QUEEN to "Dama",
                        PieceType.ROOK to "Torre",
                        PieceType.BISHOP to "Alfil",
                        PieceType.KNIGHT to "Caballo"
                    ).forEach { (type, label) ->
                        val move = pendingPromotionMoves.firstOrNull { it.promotion == type }
                        if (move != null) {
                            Button(
                                onClick = {
                                    pendingPromotionMoves = emptyList()
                                    selectedSquare = null
                                    onMovePlayed(move)
                                }
                            ) {
                                Text(label)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingPromotionMoves = emptyList() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("interactive_chess_board"),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, ChessBorder),
        color = ChessSurface
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val boardPx = constraints.maxWidth.toFloat()
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(position, flipped, interactive, selectedSquare) {
                        if (!interactive) return@pointerInput
                        detectTapGestures { offset ->
                            val cellW = size.width / 8f
                            val cellH = size.height / 8f
                            val col = (offset.x / cellW).toInt().coerceIn(0, 7)
                            val row = (offset.y / cellH).toInt().coerceIn(0, 7)
                            val file = if (flipped) 7 - col else col
                            val rank = if (flipped) row else 7 - row
                            val tapped = Square(file, rank)

                            val currentSel = selectedSquare
                            if (currentSel != null) {
                                val matchingMoves = legalMoves.filter {
                                    it.from == currentSel && it.to == tapped
                                }
                                if (matchingMoves.isNotEmpty()) {
                                    if (matchingMoves.size > 1 && matchingMoves.any { it.promotion != null }) {
                                        pendingPromotionMoves = matchingMoves
                                    } else {
                                        selectedSquare = null
                                        onMovePlayed(matchingMoves.first())
                                    }
                                    return@detectTapGestures
                                }
                            }

                            val tappedPiece = position.pieceAt(tapped)
                            selectedSquare = if (tappedPiece != null && tappedPiece.color == position.sideToMove) {
                                if (currentSel == tapped) null else tapped
                            } else {
                                null
                            }
                        }
                    }
            ) {
                val cellSize = size.width / 8f
                for (row in 0..7) {
                    for (col in 0..7) {
                        val file = if (flipped) 7 - col else col
                        val rank = if (flipped) row else 7 - row
                        val sq = Square(file, rank)
                        val isLight = (file + rank) % 2 != 0
                        val piece = position.pieceAt(sq)

                        val isLastMoveSq = lastMove != null && (lastMove.from == sq || lastMove.to == sq)
                        val isSelected = selectedSquare == sq
                        val isCheckKing = piece != null &&
                            piece.type == PieceType.KING &&
                            piece.color == inCheckColor

                        val squareColor = when {
                            isCheckKing -> BoardCheckSquare
                            isSelected -> BoardSelectedSquare
                            isLastMoveSq -> if (isLight) BoardLastMoveLight else BoardLastMoveDark
                            isLight -> BoardLightSquare
                            else -> BoardDarkSquare
                        }

                        val topLeft = Offset(col * cellSize, row * cellSize)
                        drawRect(
                            color = squareColor,
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )

                        // Legal move target indicators
                        val isLegalTarget = legalTargetsForSelected.any { it.to == sq }
                        if (isLegalTarget) {
                            val center = Offset(topLeft.x + cellSize / 2f, topLeft.y + cellSize / 2f)
                            if (piece == null) {
                                drawCircle(
                                    color = ElectricBlue.copy(alpha = 0.65f),
                                    radius = cellSize * 0.16f,
                                    center = center
                                )
                            } else {
                                drawCircle(
                                    color = ElectricBlue.copy(alpha = 0.85f),
                                    radius = cellSize * 0.44f,
                                    center = center,
                                    style = Stroke(width = cellSize * 0.08f)
                                )
                            }
                        }

                        if (piece != null) {
                            drawChessPiece(
                                piece = piece,
                                topLeft = topLeft,
                                cellSize = cellSize
                            )
                        }
                    }
                }
            }

            // Crisp coordinate overlays in bottom/left edges
            val files = if (flipped) listOf("h", "g", "f", "e", "d", "c", "b", "a")
            else listOf("a", "b", "c", "d", "e", "f", "g", "h")
            val ranks = if (flipped) listOf("1", "2", "3", "4", "5", "6", "7", "8")
            else listOf("8", "7", "6", "5", "4", "3", "2", "1")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 3.dp, vertical = 1.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                files.forEach { f ->
                    Text(
                        text = f,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = CrispWhite.copy(alpha = 0.72f)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 2.dp, top = 2.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ranks.forEachIndexed { idx, r ->
                    Text(
                        text = r,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = CrispWhite.copy(alpha = 0.72f)
                    )
                    if (idx < 7) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun DrawScope.drawChessPiece(
    piece: ChessPiece,
    topLeft: Offset,
    cellSize: Float
) {
    val fillColor = if (piece.color == PieceColor.WHITE) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val strokeColor = if (piece.color == PieceColor.WHITE) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val strokeWidth = (cellSize * 0.045f).coerceAtLeast(1.5f)
    val cx = topLeft.x + cellSize * 0.5f
    val cy = topLeft.y + cellSize * 0.5f
    val s = cellSize

    fun drawPathStyled(path: Path) {
        drawPath(path = path, color = fillColor, style = Fill)
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    when (piece.type) {
        PieceType.PAWN -> {
            val base = Path().apply {
                moveTo(cx - s * 0.24f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.24f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.16f, topLeft.y + s * 0.66f)
                lineTo(cx + s * 0.10f, topLeft.y + s * 0.46f)
                lineTo(cx - s * 0.10f, topLeft.y + s * 0.46f)
                lineTo(cx - s * 0.16f, topLeft.y + s * 0.66f)
                close()
            }
            drawPathStyled(base)
            drawCircle(color = fillColor, radius = s * 0.15f, center = Offset(cx, topLeft.y + s * 0.34f))
            drawCircle(
                color = strokeColor,
                radius = s * 0.15f,
                center = Offset(cx, topLeft.y + s * 0.34f),
                style = Stroke(width = strokeWidth)
            )
        }
        PieceType.ROOK -> {
            val path = Path().apply {
                moveTo(cx - s * 0.28f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.28f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.22f, topLeft.y + s * 0.68f)
                lineTo(cx + s * 0.20f, topLeft.y + s * 0.36f)
                lineTo(cx + s * 0.26f, topLeft.y + s * 0.28f)
                lineTo(cx + s * 0.26f, topLeft.y + s * 0.17f)
                lineTo(cx + s * 0.15f, topLeft.y + s * 0.17f)
                lineTo(cx + s * 0.15f, topLeft.y + s * 0.25f)
                lineTo(cx + s * 0.06f, topLeft.y + s * 0.25f)
                lineTo(cx + s * 0.06f, topLeft.y + s * 0.17f)
                lineTo(cx - s * 0.06f, topLeft.y + s * 0.17f)
                lineTo(cx - s * 0.06f, topLeft.y + s * 0.25f)
                lineTo(cx - s * 0.15f, topLeft.y + s * 0.25f)
                lineTo(cx - s * 0.15f, topLeft.y + s * 0.17f)
                lineTo(cx - s * 0.26f, topLeft.y + s * 0.17f)
                lineTo(cx - s * 0.26f, topLeft.y + s * 0.28f)
                lineTo(cx - s * 0.20f, topLeft.y + s * 0.36f)
                lineTo(cx - s * 0.22f, topLeft.y + s * 0.68f)
                close()
            }
            drawPathStyled(path)
        }
        PieceType.KNIGHT -> {
            val path = Path().apply {
                moveTo(cx - s * 0.26f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.28f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.24f, topLeft.y + s * 0.56f)
                lineTo(cx + s * 0.20f, topLeft.y + s * 0.26f)
                lineTo(cx + s * 0.06f, topLeft.y + s * 0.16f)
                lineTo(cx - s * 0.06f, topLeft.y + s * 0.22f)
                lineTo(cx - s * 0.28f, topLeft.y + s * 0.40f)
                lineTo(cx - s * 0.22f, topLeft.y + s * 0.50f)
                lineTo(cx - s * 0.06f, topLeft.y + s * 0.45f)
                lineTo(cx - s * 0.14f, topLeft.y + s * 0.68f)
                close()
            }
            drawPathStyled(path)
            drawCircle(color = strokeColor, radius = s * 0.035f, center = Offset(cx - s * 0.08f, topLeft.y + s * 0.33f))
        }
        PieceType.BISHOP -> {
            val path = Path().apply {
                moveTo(cx - s * 0.26f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.26f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.18f, topLeft.y + s * 0.66f)
                lineTo(cx + s * 0.16f, topLeft.y + s * 0.38f)
                lineTo(cx, topLeft.y + s * 0.20f)
                lineTo(cx - s * 0.16f, topLeft.y + s * 0.38f)
                lineTo(cx - s * 0.18f, topLeft.y + s * 0.66f)
                close()
            }
            drawPathStyled(path)
            drawCircle(color = fillColor, radius = s * 0.06f, center = Offset(cx, topLeft.y + s * 0.16f))
            drawCircle(
                color = strokeColor,
                radius = s * 0.06f,
                center = Offset(cx, topLeft.y + s * 0.16f),
                style = Stroke(width = strokeWidth * 0.8f)
            )
            drawLine(
                color = strokeColor,
                start = Offset(cx - s * 0.06f, topLeft.y + s * 0.46f),
                end = Offset(cx + s * 0.06f, topLeft.y + s * 0.36f),
                strokeWidth = strokeWidth
            )
        }
        PieceType.QUEEN -> {
            val path = Path().apply {
                moveTo(cx - s * 0.28f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.28f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.23f, topLeft.y + s * 0.66f)
                lineTo(cx + s * 0.32f, topLeft.y + s * 0.28f)
                lineTo(cx + s * 0.15f, topLeft.y + s * 0.44f)
                lineTo(cx + s * 0.09f, topLeft.y + s * 0.20f)
                lineTo(cx, topLeft.y + s * 0.40f)
                lineTo(cx - s * 0.09f, topLeft.y + s * 0.20f)
                lineTo(cx - s * 0.15f, topLeft.y + s * 0.44f)
                lineTo(cx - s * 0.32f, topLeft.y + s * 0.28f)
                lineTo(cx - s * 0.23f, topLeft.y + s * 0.66f)
                close()
            }
            drawPathStyled(path)
            for (px in listOf(-0.32f, -0.09f, 0.09f, 0.32f)) {
                val py = if (kotlin.math.abs(px) > 0.2f) 0.26f else 0.18f
                drawCircle(color = strokeColor, radius = s * 0.035f, center = Offset(cx + s * px, topLeft.y + s * py))
            }
        }
        PieceType.KING -> {
            val path = Path().apply {
                moveTo(cx - s * 0.28f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.28f, topLeft.y + s * 0.84f)
                lineTo(cx + s * 0.24f, topLeft.y + s * 0.66f)
                lineTo(cx + s * 0.28f, topLeft.y + s * 0.42f)
                lineTo(cx + s * 0.12f, topLeft.y + s * 0.34f)
                lineTo(cx, topLeft.y + s * 0.44f)
                lineTo(cx - s * 0.12f, topLeft.y + s * 0.34f)
                lineTo(cx - s * 0.28f, topLeft.y + s * 0.42f)
                lineTo(cx - s * 0.24f, topLeft.y + s * 0.66f)
                close()
            }
            drawPathStyled(path)
            // Cross on crown
            drawLine(
                color = strokeColor,
                start = Offset(cx, topLeft.y + s * 0.13f),
                end = Offset(cx, topLeft.y + s * 0.32f),
                strokeWidth = strokeWidth * 1.4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = strokeColor,
                start = Offset(cx - s * 0.09f, topLeft.y + s * 0.21f),
                end = Offset(cx + s * 0.09f, topLeft.y + s * 0.21f),
                strokeWidth = strokeWidth * 1.4f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun TechnicalCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ChessBorder,
    containerColor: Color = ChessSurface,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = if (onClick != null) {
            modifier.fillMaxWidth().clickable(onClick = onClick)
        } else {
            modifier.fillMaxWidth()
        },
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun PhaseBadge(phase: CompetencePhase, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = ElectricBlueContainer,
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(ElectricBlueLight, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${phase.code} · ${phase.title}",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricBlueLight,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StatMetricTile(
    label: String,
    value: String,
    subtext: String? = null,
    accentColor: Color = ElectricBlueLight,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ChessSurfaceElevated,
        border = BorderStroke(1.dp, ChessBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            if (!subtext.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtext,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }
        }
    }
}

fun formatDurationTimer(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
