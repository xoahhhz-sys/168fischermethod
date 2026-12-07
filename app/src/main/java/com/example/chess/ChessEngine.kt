package com.example.chess

import kotlin.math.abs

object ChessEngine {
    const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun fromFen(fen: String): BoardPosition? {
        val parts = fen.trim().split(Regex("\\s+"))
        if (parts.size < 4) return null

        val rows = parts[0].split('/')
        if (rows.size != 8) return null

        val squares = MutableList<ChessPiece?>(64) { null }
        for (fenRowIdx in 0..7) {
            val rank = 7 - fenRowIdx
            var file = 0
            for (ch in rows[fenRowIdx]) {
                if (ch.isDigit()) {
                    file += ch.digitToInt()
                } else {
                    if (file >= 8) return null
                    val piece = ChessPiece.fromFenChar(ch) ?: return null
                    squares[rank * 8 + file] = piece
                    file++
                }
            }
            if (file != 8) return null
        }

        val sideToMove = when (parts[1]) {
            "w" -> PieceColor.WHITE
            "b" -> PieceColor.BLACK
            else -> return null
        }

        val castlingStr = parts[2]
        val castling = CastlingRights(
            whiteKingSide = 'K' in castlingStr,
            whiteQueenSide = 'Q' in castlingStr,
            blackKingSide = 'k' in castlingStr,
            blackQueenSide = 'q' in castlingStr
        )

        val enPassant = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
        val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

        return BoardPosition(
            board = squares,
            sideToMove = sideToMove,
            castling = castling,
            enPassantSquare = enPassant,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
    }

    fun toFen(pos: BoardPosition): String {
        val sb = StringBuilder()
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val piece = pos.pieceAt(file, rank)
                if (piece == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(piece.toFenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (rank > 0) sb.append('/')
        }
        sb.append(' ')
        sb.append(if (pos.sideToMove == PieceColor.WHITE) 'w' else 'b')
        sb.append(' ')
        sb.append(pos.castling.toFenString())
        sb.append(' ')
        sb.append(pos.enPassantSquare?.toAlgebraic() ?: "-")
        sb.append(' ')
        sb.append(pos.halfMoveClock)
        sb.append(' ')
        sb.append(pos.fullMoveNumber)
        return sb.toString()
    }

    fun generateLegalMoves(pos: BoardPosition): List<ChessMove> {
        val pseudoMoves = generatePseudoLegalMoves(pos)
        return pseudoMoves.filter { move ->
            val next = applyMoveUnchecked(pos, move)
            !isKingInCheck(next, pos.sideToMove)
        }
    }

    fun legalMovesFrom(pos: BoardPosition, square: Square): List<ChessMove> {
        val piece = pos.pieceAt(square) ?: return emptyList()
        if (piece.color != pos.sideToMove) return emptyList()
        return generateLegalMoves(pos).filter { it.from == square }
    }

    fun isKingInCheck(pos: BoardPosition, kingColor: PieceColor): Boolean {
        val kingSq = findKingSquare(pos, kingColor) ?: return false
        return isSquareAttacked(pos, kingSq, kingColor.opposite())
    }

    fun isCheckmate(pos: BoardPosition): Boolean =
        isKingInCheck(pos, pos.sideToMove) && generateLegalMoves(pos).isEmpty()

    fun isStalemate(pos: BoardPosition): Boolean =
        !isKingInCheck(pos, pos.sideToMove) && generateLegalMoves(pos).isEmpty()

    fun applyMove(pos: BoardPosition, move: ChessMove): BoardPosition? {
        val legal = generateLegalMoves(pos).firstOrNull {
            it.from == move.from && it.to == move.to && it.promotion == move.promotion
        } ?: return null
        return applyMoveUnchecked(pos, legal)
    }

    fun moveToSan(pos: BoardPosition, move: ChessMove): String {
        val legal = generateLegalMoves(pos)
        val matched = legal.firstOrNull {
            it.from == move.from && it.to == move.to && it.promotion == move.promotion
        } ?: return move.toUci()

        val piece = pos.pieceAt(matched.from) ?: return move.toUci()
        val sb = StringBuilder()

        if (matched.isCastleKingSide) {
            sb.append("O-O")
        } else if (matched.isCastleQueenSide) {
            sb.append("O-O-O")
        } else {
            val isCapture = pos.pieceAt(matched.to) != null || matched.isEnPassant
            if (piece.type == PieceType.PAWN) {
                if (isCapture) {
                    sb.append('a' + matched.from.file)
                    sb.append('x')
                }
                sb.append(matched.to.toAlgebraic())
                if (matched.promotion != null) {
                    sb.append('=')
                    sb.append(matched.promotion.sanLetter)
                }
            } else {
                sb.append(piece.type.sanLetter)
                val sameTarget = legal.filter {
                    it.to == matched.to &&
                        it.from != matched.from &&
                        pos.pieceAt(it.from)?.type == piece.type
                }
                if (sameTarget.isNotEmpty()) {
                    val sameFile = sameTarget.any { it.from.file == matched.from.file }
                    val sameRank = sameTarget.any { it.from.rank == matched.from.rank }
                    if (!sameFile) {
                        sb.append('a' + matched.from.file)
                    } else if (!sameRank) {
                        sb.append('1' + matched.from.rank)
                    } else {
                        sb.append(matched.from.toAlgebraic())
                    }
                }
                if (isCapture) sb.append('x')
                sb.append(matched.to.toAlgebraic())
            }
        }

        val after = applyMoveUnchecked(pos, matched)
        val oppInCheck = isKingInCheck(after, after.sideToMove)
        if (oppInCheck) {
            if (generateLegalMoves(after).isEmpty()) sb.append('#') else sb.append('+')
        }
        return sb.toString()
    }

    fun sanToMove(pos: BoardPosition, rawSan: String): ChessMove? {
        val cleaned = normalizeSanToken(rawSan)
        if (cleaned.isEmpty()) return null
        val legal = generateLegalMoves(pos)

        // Check UCI direct match first (e.g. e2e4)
        if (cleaned.length in 4..5 && cleaned[0] in 'a'..'h' && cleaned[1] in '1'..'8') {
            val from = Square.fromAlgebraic(cleaned.substring(0, 2))
            val to = Square.fromAlgebraic(cleaned.substring(2, 4))
            val promo = if (cleaned.length == 5) pieceTypeFromLetter(cleaned[4]) else null
            if (from != null && to != null) {
                val uciMatch = legal.firstOrNull { it.from == from && it.to == to && it.promotion == promo }
                if (uciMatch != null) return uciMatch
            }
        }

        if (cleaned == "O-O" || cleaned == "0-0") {
            return legal.firstOrNull { it.isCastleKingSide }
        }
        if (cleaned == "O-O-O" || cleaned == "0-0-0") {
            return legal.firstOrNull { it.isCastleQueenSide }
        }

        var token = cleaned
        var promo: PieceType? = null
        val eqIndex = token.indexOf('=')
        if (eqIndex != -1 && eqIndex + 1 < token.length) {
            promo = pieceTypeFromLetter(token[eqIndex + 1])
            token = token.substring(0, eqIndex)
        } else if (token.length >= 3 && token.last().uppercaseChar() in listOf('Q', 'R', 'B', 'N', 'D', 'T', 'A', 'C') && token[token.length - 2] in '1'..'8') {
            // Handle promotion without '=' e.g. e8Q
            promo = pieceTypeFromLetter(token.last())
            token = token.dropLast(1)
        }

        val targetStr = if (token.length >= 2) token.takeLast(2) else return null
        val targetSq = Square.fromAlgebraic(targetStr) ?: return null
        val prefix = token.dropLast(2).replace("x", "")

        val pieceType: PieceType
        val disambig: String
        if (prefix.isEmpty()) {
            pieceType = PieceType.PAWN
            disambig = ""
        } else if (prefix[0] in 'a'..'h') {
            pieceType = PieceType.PAWN
            disambig = prefix
        } else {
            pieceType = pieceTypeFromLetter(prefix[0]) ?: return null
            disambig = prefix.drop(1)
        }

        val candidates = legal.filter { move ->
            val p = pos.pieceAt(move.from) ?: return@filter false
            if (p.type != pieceType || move.to != targetSq) return@filter false
            if (promo != null && move.promotion != promo) return@filter false
            if (promo == null && move.promotion != null) return@filter false

            when (disambig.length) {
                0 -> true
                1 -> {
                    val ch = disambig[0]
                    if (ch in 'a'..'h') move.from.file == (ch - 'a')
                    else if (ch in '1'..'8') move.from.rank == (ch - '1')
                    else false
                }
                2 -> Square.fromAlgebraic(disambig) == move.from
                else -> false
            }
        }
        return candidates.firstOrNull()
    }

    fun parsePgn(rawPgn: String): ParsedPgnGame {
        val headers = linkedMapOf<String, String>()
        val headerRegex = Regex("""\[([A-Za-z0-9_]+)\s+"([^"]*)"\]""")
        for (match in headerRegex.findAll(rawPgn)) {
            headers[match.groupValues[1]] = match.groupValues[2]
        }

        val initialFen = headers["FEN"]?.takeIf { it.isNotBlank() } ?: STARTING_FEN
        var currentPos = fromFen(initialFen)
            ?: return ParsedPgnGame(
                headers = headers,
                initialFen = STARTING_FEN,
                moves = emptyList(),
                result = headers["Result"] ?: "*",
                parseError = "FEN inicial inválido en PGN"
            )

        val moveTextRaw = rawPgn.replace(headerRegex, " ")
        val stripped = stripCommentsAndVariations(moveTextRaw)
        val tokens = stripped.split(Regex("\\s+")).filter { it.isNotBlank() }

        val moveNodes = mutableListOf<PgnMoveNode>()
        var result = headers["Result"] ?: "*"
        var ply = 0

        for (rawTok in tokens) {
            val tok = rawTok.trim()
            if (tok in listOf("1-0", "0-1", "1/2-1/2", "*")) {
                result = tok
                break
            }
            if (tok.startsWith("$")) continue
            // Remove leading move numbers like "1.", "12...", "1.e4"
            val afterNum = tok.replace(Regex("^\\d+\\.+"), "")
            if (afterNum.isBlank()) continue

            val move = sanToMove(currentPos, afterNum)
            if (move == null) {
                return ParsedPgnGame(
                    headers = headers,
                    initialFen = initialFen,
                    moves = moveNodes,
                    result = result,
                    parseError = "Jugada no reconocida o ilegal cerca de '$afterNum' (jugada ${currentPos.fullMoveNumber})"
                )
            }
            val san = moveToSan(currentPos, move)
            val colorMoved = currentPos.sideToMove
            val moveNo = currentPos.fullMoveNumber
            currentPos = applyMoveUnchecked(currentPos, move)
            ply++
            moveNodes.add(
                PgnMoveNode(
                    plyIndex = ply,
                    moveNumber = moveNo,
                    color = colorMoved,
                    san = san,
                    move = move,
                    fenAfter = toFen(currentPos)
                )
            )
        }

        return ParsedPgnGame(
            headers = headers,
            initialFen = initialFen,
            moves = moveNodes,
            result = result,
            parseError = null
        )
    }

    fun evaluateStaticHeuristic(pos: BoardPosition): LocalEvalSnapshot {
        var whiteMat = 0
        var blackMat = 0
        var positionalCentiPawns = 0
        var centerDiff = 0
        val centerSquares = setOf(
            Square(3, 3), Square(4, 3), Square(3, 4), Square(4, 4),
            Square(2, 2), Square(5, 2), Square(2, 5), Square(5, 5)
        )

        for (rank in 0..7) {
            for (file in 0..7) {
                val p = pos.pieceAt(file, rank) ?: continue
                val sq = Square(file, rank)
                val valCp = p.type.materialValue * 100
                val centerBonus = if (sq in centerSquares) 18 else 0
                val advanceBonus = if (p.type == PieceType.PAWN) {
                    if (p.color == PieceColor.WHITE) rank * 6 else (7 - rank) * 6
                } else 0

                if (p.color == PieceColor.WHITE) {
                    whiteMat += p.type.materialValue
                    positionalCentiPawns += valCp + centerBonus + advanceBonus
                    if (sq in centerSquares) centerDiff++
                } else {
                    blackMat += p.type.materialValue
                    positionalCentiPawns -= (valCp + centerBonus + advanceBonus)
                    if (sq in centerSquares) centerDiff--
                }
            }
        }

        val pawns = positionalCentiPawns / 100.0
        val summary = buildString {
            append("Material: B $whiteMat vs N $blackMat | ")
            append("Control central: ${if (centerDiff >= 0) "+$centerDiff" else "$centerDiff"} | ")
            append("Estimación estática local: ${if (pawns >= 0) "+%.2f".format(pawns) else "%.2f".format(pawns)}")
        }
        return LocalEvalSnapshot(
            materialWhite = whiteMat,
            materialBlack = blackMat,
            scorePawns = pawns,
            centerControlDiff = centerDiff,
            summary = summary
        )
    }

    private fun stripCommentsAndVariations(input: String): String {
        val sb = StringBuilder()
        var braceDepth = 0
        var parenDepth = 0
        var inLineComment = false
        for (ch in input) {
            when {
                inLineComment -> if (ch == '\n') inLineComment = false
                ch == '{' -> braceDepth++
                ch == '}' -> if (braceDepth > 0) braceDepth--
                braceDepth > 0 -> Unit
                ch == '(' -> parenDepth++
                ch == ')' -> if (parenDepth > 0) parenDepth--
                parenDepth > 0 -> Unit
                ch == ';' -> inLineComment = true
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun normalizeSanToken(raw: String): String {
        return raw.trim()
            .replace("+", "")
            .replace("#", "")
            .replace("!", "")
            .replace("?", "")
    }

    private fun pieceTypeFromLetter(ch: Char): PieceType? = when (ch.uppercaseChar()) {
        'K', 'R' -> if (ch == 'K') PieceType.KING else if (ch == 'R') PieceType.ROOK else null
        'Q', 'D' -> PieceType.QUEEN
        'T' -> PieceType.ROOK
        'B', 'A' -> PieceType.BISHOP
        'N', 'C' -> PieceType.KNIGHT
        else -> null
    }

    private fun findKingSquare(pos: BoardPosition, color: PieceColor): Square? {
        for (rank in 0..7) {
            for (file in 0..7) {
                val p = pos.pieceAt(file, rank)
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(file, rank)
                }
            }
        }
        return null
    }

    private fun isSquareAttacked(pos: BoardPosition, target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnDir = if (byColor == PieceColor.WHITE) -1 else 1
        val pawnRank = target.rank + pawnDir
        for (df in listOf(-1, 1)) {
            val p = pos.pieceAt(target.file + df, pawnRank)
            if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
        }

        // Knight attacks
        val knightOffsets = listOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )
        for ((df, dr) in knightOffsets) {
            val p = pos.pieceAt(target.file + df, target.rank + dr)
            if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
        }

        // King attacks
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val p = pos.pieceAt(target.file + df, target.rank + dr)
                if (p != null && p.color == byColor && p.type == PieceType.KING) return true
            }
        }

        // Orthogonal rays (Rook / Queen)
        val orthoDirs = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
        for ((df, dr) in orthoDirs) {
            var f = target.file + df
            var r = target.rank + dr
            while (f in 0..7 && r in 0..7) {
                val p = pos.pieceAt(f, r)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    break
                }
                f += df
                r += dr
            }
        }

        // Diagonal rays (Bishop / Queen)
        val diagDirs = listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1)
        for ((df, dr) in diagDirs) {
            var f = target.file + df
            var r = target.rank + dr
            while (f in 0..7 && r in 0..7) {
                val p = pos.pieceAt(f, r)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                    break
                }
                f += df
                r += dr
            }
        }

        return false
    }

    private fun generatePseudoLegalMoves(pos: BoardPosition): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        val color = pos.sideToMove

        for (rank in 0..7) {
            for (file in 0..7) {
                val piece = pos.pieceAt(file, rank) ?: continue
                if (piece.color != color) continue
                val from = Square(file, rank)

                when (piece.type) {
                    PieceType.PAWN -> addPawnMoves(pos, from, color, moves)
                    PieceType.KNIGHT -> addJumpMoves(
                        pos, from, color, moves,
                        listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
                    )
                    PieceType.BISHOP -> addRayMoves(pos, from, color, moves, listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1))
                    PieceType.ROOK -> addRayMoves(pos, from, color, moves, listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1))
                    PieceType.QUEEN -> addRayMoves(
                        pos, from, color, moves,
                        listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1, 1 to 1, 1 to -1, -1 to 1, -1 to -1)
                    )
                    PieceType.KING -> addKingMoves(pos, from, color, moves)
                }
            }
        }
        return moves
    }

    private fun addPawnMoves(
        pos: BoardPosition,
        from: Square,
        color: PieceColor,
        moves: MutableList<ChessMove>
    ) {
        val dir = if (color == PieceColor.WHITE) 1 else -1
        val startRank = if (color == PieceColor.WHITE) 1 else 6
        val promoRank = if (color == PieceColor.WHITE) 7 else 0
        val oneForward = Square(from.file, from.rank + dir)

        if (oneForward.isValid && pos.pieceAt(oneForward) == null) {
            if (oneForward.rank == promoRank) {
                for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                    moves.add(ChessMove(from, oneForward, promotion = promo))
                }
            } else {
                moves.add(ChessMove(from, oneForward))
                if (from.rank == startRank) {
                    val twoForward = Square(from.file, from.rank + 2 * dir)
                    if (twoForward.isValid && pos.pieceAt(twoForward) == null) {
                        moves.add(ChessMove(from, twoForward))
                    }
                }
            }
        }

        for (df in listOf(-1, 1)) {
            val target = Square(from.file + df, from.rank + dir)
            if (!target.isValid) continue
            val occupant = pos.pieceAt(target)
            if (occupant != null && occupant.color != color) {
                if (target.rank == promoRank) {
                    for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                        moves.add(ChessMove(from, target, promotion = promo))
                    }
                } else {
                    moves.add(ChessMove(from, target))
                }
            } else if (pos.enPassantSquare == target) {
                moves.add(ChessMove(from, target, isEnPassant = true))
            }
        }
    }

    private fun addJumpMoves(
        pos: BoardPosition,
        from: Square,
        color: PieceColor,
        moves: MutableList<ChessMove>,
        offsets: List<Pair<Int, Int>>
    ) {
        for ((df, dr) in offsets) {
            val to = Square(from.file + df, from.rank + dr)
            if (!to.isValid) continue
            val occ = pos.pieceAt(to)
            if (occ == null || occ.color != color) {
                moves.add(ChessMove(from, to))
            }
        }
    }

    private fun addRayMoves(
        pos: BoardPosition,
        from: Square,
        color: PieceColor,
        moves: MutableList<ChessMove>,
        dirs: List<Pair<Int, Int>>
    ) {
        for ((df, dr) in dirs) {
            var f = from.file + df
            var r = from.rank + dr
            while (f in 0..7 && r in 0..7) {
                val to = Square(f, r)
                val occ = pos.pieceAt(to)
                if (occ == null) {
                    moves.add(ChessMove(from, to))
                } else {
                    if (occ.color != color) moves.add(ChessMove(from, to))
                    break
                }
                f += df
                r += dr
            }
        }
    }

    private fun addKingMoves(
        pos: BoardPosition,
        from: Square,
        color: PieceColor,
        moves: MutableList<ChessMove>
    ) {
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val to = Square(from.file + df, from.rank + dr)
                if (!to.isValid) continue
                val occ = pos.pieceAt(to)
                if (occ == null || occ.color != color) {
                    moves.add(ChessMove(from, to))
                }
            }
        }

        val opp = color.opposite()
        val homeRank = if (color == PieceColor.WHITE) 0 else 7
        if (from.file == 4 && from.rank == homeRank && !isSquareAttacked(pos, from, opp)) {
            val canKingSide = if (color == PieceColor.WHITE) pos.castling.whiteKingSide else pos.castling.blackKingSide
            val canQueenSide = if (color == PieceColor.WHITE) pos.castling.whiteQueenSide else pos.castling.blackQueenSide

            if (canKingSide &&
                pos.pieceAt(5, homeRank) == null &&
                pos.pieceAt(6, homeRank) == null &&
                pos.pieceAt(7, homeRank) == ChessPiece(PieceType.ROOK, color) &&
                !isSquareAttacked(pos, Square(5, homeRank), opp) &&
                !isSquareAttacked(pos, Square(6, homeRank), opp)
            ) {
                moves.add(ChessMove(from, Square(6, homeRank), isCastleKingSide = true))
            }

            if (canQueenSide &&
                pos.pieceAt(3, homeRank) == null &&
                pos.pieceAt(2, homeRank) == null &&
                pos.pieceAt(1, homeRank) == null &&
                pos.pieceAt(0, homeRank) == ChessPiece(PieceType.ROOK, color) &&
                !isSquareAttacked(pos, Square(3, homeRank), opp) &&
                !isSquareAttacked(pos, Square(2, homeRank), opp)
            ) {
                moves.add(ChessMove(from, Square(2, homeRank), isCastleQueenSide = true))
            }
        }
    }

    private fun applyMoveUnchecked(pos: BoardPosition, move: ChessMove): BoardPosition {
        val nextBoard = pos.board.toMutableList()
        val movingPiece = pos.pieceAt(move.from)!!
        val capturedPiece = pos.pieceAt(move.to)

        nextBoard[move.from.rank * 8 + move.from.file] = null
        val placedPiece = if (move.promotion != null) ChessPiece(move.promotion, movingPiece.color) else movingPiece
        nextBoard[move.to.rank * 8 + move.to.file] = placedPiece

        if (move.isEnPassant) {
            val capturedPawnRank = if (movingPiece.color == PieceColor.WHITE) move.to.rank - 1 else move.to.rank + 1
            nextBoard[capturedPawnRank * 8 + move.to.file] = null
        }

        if (move.isCastleKingSide) {
            val r = move.from.rank
            nextBoard[r * 8 + 5] = nextBoard[r * 8 + 7]
            nextBoard[r * 8 + 7] = null
        } else if (move.isCastleQueenSide) {
            val r = move.from.rank
            nextBoard[r * 8 + 3] = nextBoard[r * 8 + 0]
            nextBoard[r * 8 + 0] = null
        }

        var nextCastling = pos.castling
        if (movingPiece.type == PieceType.KING) {
            nextCastling = if (movingPiece.color == PieceColor.WHITE) {
                nextCastling.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                nextCastling.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        fun revokeRook(sq: Square) {
            when (sq) {
                Square(0, 0) -> nextCastling = nextCastling.copy(whiteQueenSide = false)
                Square(7, 0) -> nextCastling = nextCastling.copy(whiteKingSide = false)
                Square(0, 7) -> nextCastling = nextCastling.copy(blackQueenSide = false)
                Square(7, 7) -> nextCastling = nextCastling.copy(blackKingSide = false)
            }
        }
        revokeRook(move.from)
        revokeRook(move.to)

        val nextEnPassant = if (movingPiece.type == PieceType.PAWN && abs(move.to.rank - move.from.rank) == 2) {
            Square(move.from.file, (move.from.rank + move.to.rank) / 2)
        } else null

        val nextHalfMove = if (movingPiece.type == PieceType.PAWN || capturedPiece != null || move.isEnPassant) {
            0
        } else {
            pos.halfMoveClock + 1
        }

        val nextFullMove = if (pos.sideToMove == PieceColor.BLACK) pos.fullMoveNumber + 1 else pos.fullMoveNumber

        return BoardPosition(
            board = nextBoard,
            sideToMove = pos.sideToMove.opposite(),
            castling = nextCastling,
            enPassantSquare = nextEnPassant,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove
        )
    }
}
