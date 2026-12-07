package com.example.chess

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fenChar: Char, val sanLetter: String, val materialValue: Int) {
    KING('K', "K", 0),
    QUEEN('Q', "Q", 9),
    ROOK('R', "R", 5),
    BISHOP('B', "B", 3),
    KNIGHT('N', "N", 3),
    PAWN('P', "", 1)
}

data class ChessPiece(
    val type: PieceType,
    val color: PieceColor
) {
    fun toFenChar(): Char = if (color == PieceColor.WHITE) type.fenChar else type.fenChar.lowercaseChar()

    companion object {
        fun fromFenChar(c: Char): ChessPiece? {
            val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            val type = when (c.uppercaseChar()) {
                'K' -> PieceType.KING
                'Q' -> PieceType.QUEEN
                'R' -> PieceType.ROOK
                'B' -> PieceType.BISHOP
                'N' -> PieceType.KNIGHT
                'P' -> PieceType.PAWN
                else -> return null
            }
            return ChessPiece(type, color)
        }
    }
}

data class Square(val file: Int, val rank: Int) {
    val isValid: Boolean get() = file in 0..7 && rank in 0..7

    fun toAlgebraic(): String = "${'a' + file}${'1' + rank}"

    companion object {
        fun fromAlgebraic(coord: String): Square? {
            if (coord.length != 2) return null
            val f = coord[0] - 'a'
            val r = coord[1] - '1'
            return Square(f, r).takeIf { it.isValid }
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFenString(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
    val isEnPassant: Boolean = false
) {
    fun toUci(): String = "${from.toAlgebraic()}${to.toAlgebraic()}${promotion?.fenChar?.lowercaseChar() ?: ""}"
}

data class BoardPosition(
    val board: List<ChessPiece?>, // 64 squares: index = rank * 8 + file (rank 0 = rank 1, rank 7 = rank 8)
    val sideToMove: PieceColor = PieceColor.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassantSquare: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1
) {
    fun pieceAt(square: Square): ChessPiece? =
        if (square.isValid) board[square.rank * 8 + square.file] else null

    fun pieceAt(file: Int, rank: Int): ChessPiece? =
        if (file in 0..7 && rank in 0..7) board[rank * 8 + file] else null
}

data class PgnMoveNode(
    val plyIndex: Int,
    val moveNumber: Int,
    val color: PieceColor,
    val san: String,
    val move: ChessMove,
    val fenAfter: String
)

data class ParsedPgnGame(
    val headers: Map<String, String>,
    val initialFen: String,
    val moves: List<PgnMoveNode>,
    val result: String,
    val parseError: String? = null
) {
    val white: String get() = headers["White"] ?: "Blancas"
    val black: String get() = headers["Black"] ?: "Negras"
    val event: String get() = headers["Event"] ?: "Partida"
    val date: String get() = headers["Date"] ?: ""
    val whiteElo: Int get() = headers["WhiteElo"]?.toIntOrNull() ?: 1500
    val blackElo: Int get() = headers["BlackElo"]?.toIntOrNull() ?: 1500
}

data class LocalEvalSnapshot(
    val materialWhite: Int,
    val materialBlack: Int,
    val scorePawns: Double,
    val centerControlDiff: Int,
    val summary: String
)

data class CloudEvalLine(
    val evaluationText: String,
    val scoreCp: Int?,
    val mateIn: Int?,
    val pvMoves: String
)

sealed interface StockfishEvalResult {
    data object Idle : StockfishEvalResult
    data object Loading : StockfishEvalResult
    data class Available(
        val depth: Int,
        val knodes: Int,
        val lines: List<CloudEvalLine>
    ) : StockfishEvalResult
    data class NotInCloudCache(val message: String) : StockfishEvalResult
    data class Error(val message: String) : StockfishEvalResult
}
