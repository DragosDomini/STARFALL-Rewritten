package com.example.game

import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.GameMode
import com.example.model.PieceType
import kotlin.math.pow
import kotlin.random.Random

data class LineClearOutcome(
    val nextBoard: List<List<PieceType?>>,
    val clearedRowIndices: List<Int>,
    val remainingHazards: List<Pair<Int, Int>>,
    val isTSpin: Boolean,
    val linesCleared: Int,
    val pointsAwarded: Int,
    val nextCombo: Int,
    val nextBackToBack: Boolean,
    val badgeText: String?,
    val stardustEarned: Int,
    val quantumDustEarned: Int
)

object TetrisEngine {

    fun nextBag(random: Random = Random.Default): List<PieceType> =
        PieceType.entries.toMutableList().apply { shuffle(random) }

    fun dropIntervalMs(
        level: Int,
        mode: GameMode,
        gravityOverdrive: Boolean = false
    ): Long {
        val safeLvl = level.coerceIn(1, 25)
        val baseSeconds = (0.8 - (safeLvl - 1) * 0.007).coerceAtLeast(0.05).pow((safeLvl - 1).toDouble())
        val baseMs = (baseSeconds * 1000.0).coerceIn(65.0, 900.0)
        val modeAdjusted = baseMs * mode.gravityMultiplier
        val overdriveAdjusted = if (gravityOverdrive) modeAdjusted * 0.45 else modeAdjusted
        return overdriveAdjusted.toLong().coerceIn(38L, 1000L)
    }

    fun collides(
        board: List<List<PieceType?>>,
        piece: ActivePiece,
        dx: Int = 0,
        dy: Int = 0,
        hazardCells: List<Pair<Int, Int>> = emptyList()
    ): Boolean {
        val hazardSet = if (hazardCells.isEmpty()) emptySet() else hazardCells.toHashSet()
        for (r in piece.matrix.indices) {
            val row = piece.matrix[r]
            for (c in row.indices) {
                if (row[c] == 0) continue
                val bx = piece.x + c + dx
                val by = piece.y + r + dy
                if (bx < 0 || bx >= BOARD_WIDTH || by >= BOARD_HEIGHT) return true
                if (by >= 0) {
                    if (board[by][bx] != null) return true
                    if ((bx to by) in hazardSet) return true
                }
            }
        }
        return false
    }

    fun tryRotate(
        board: List<List<PieceType?>>,
        piece: ActivePiece,
        clockwise: Boolean = true,
        hazardCells: List<Pair<Int, Int>> = emptyList()
    ): Pair<ActivePiece, Boolean>? {
        val rotated = piece.rotated(clockwise)
        val kicks = PieceType.srsKicks(piece.type, piece.rotationIndex, rotated.rotationIndex)
        for ((kx, ky) in kicks) {
            val candidate = rotated.copy(x = rotated.x + kx, y = rotated.y + ky)
            if (!collides(board, candidate, 0, 0, hazardCells)) {
                return candidate to true
            }
        }
        return null
    }

    fun computeGhostY(
        board: List<List<PieceType?>>,
        piece: ActivePiece,
        hazardCells: List<Pair<Int, Int>> = emptyList()
    ): Int {
        var gy = piece.y
        while (!collides(board, piece.copy(y = gy + 1), 0, 0, hazardCells)) {
            gy += 1
        }
        return gy
    }

    fun isTSpin(
        board: List<List<PieceType?>>,
        piece: ActivePiece,
        lastActionWasRotation: Boolean,
        hazardCells: List<Pair<Int, Int>> = emptyList()
    ): Boolean {
        if (!lastActionWasRotation || piece.type != PieceType.T) return false
        val hazardSet = if (hazardCells.isEmpty()) emptySet() else hazardCells.toHashSet()
        val corners = listOf(
            piece.x to piece.y,
            (piece.x + 2) to piece.y,
            piece.x to (piece.y + 2),
            (piece.x + 2) to (piece.y + 2)
        )
        val occupied = corners.count { (cx, cy) ->
            cx < 0 || cx >= BOARD_WIDTH || cy >= BOARD_HEIGHT ||
                (cy >= 0 && (board[cy][cx] != null || (cx to cy) in hazardSet))
        }
        return occupied >= 3
    }

    fun lockAndEvaluate(
        board: List<List<PieceType?>>,
        piece: ActivePiece,
        level: Int,
        combo: Int,
        backToBack: Boolean,
        lastActionWasRotation: Boolean,
        mode: GameMode,
        hazardCells: List<Pair<Int, Int>> = emptyList()
    ): LineClearOutcome {
        val tSpin = isTSpin(board, piece, lastActionWasRotation, hazardCells)
        val mutableBoard = board.map { it.toMutableList() }.toMutableList()

        for (r in piece.matrix.indices) {
            for (c in piece.matrix[r].indices) {
                if (piece.matrix[r][c] == 0) continue
                val bx = piece.x + c
                val by = piece.y + r
                if (by in 0 until BOARD_HEIGHT && bx in 0 until BOARD_WIDTH) {
                    mutableBoard[by][bx] = piece.type
                }
            }
        }

        val hazardSet = hazardCells.toHashSet()
        val clearedIndices = mutableListOf<Int>()
        for (r in 0 until BOARD_HEIGHT) {
            val rowFull = (0 until BOARD_WIDTH).all { c ->
                mutableBoard[r][c] != null || (c to r) in hazardSet
            }
            if (rowFull) clearedIndices.add(r)
        }

        val linesCleared = clearedIndices.size
        val clearedSet = clearedIndices.toHashSet()

        val nextBoard: List<List<PieceType?>> = if (linesCleared == 0) {
            mutableBoard.map { it.toList() }
        } else {
            val surviving = mutableBoard.filterIndexed { idx, _ -> idx !in clearedSet }.map { it.toList() }
            val emptyRows = List(linesCleared) { List<PieceType?>(BOARD_WIDTH) { null } }
            emptyRows + surviving
        }

        val remainingHazards: List<Pair<Int, Int>> = if (linesCleared == 0) {
            hazardCells
        } else {
            hazardCells.mapNotNull { (hx, hy) ->
                if (hy in clearedSet) {
                    null
                } else {
                    val drop = clearedIndices.count { it > hy }
                    hx to (hy + drop)
                }
            }
        }

        val isDifficult = linesCleared == 4 || (tSpin && linesCleared > 0)
        val nextCombo = if (linesCleared > 0) combo + 1 else 0
        val nextBackToBack = when {
            isDifficult -> true
            linesCleared > 0 -> false
            else -> backToBack
        }

        val basePoints = when {
            tSpin && linesCleared == 0 -> 400
            tSpin && linesCleared == 1 -> 800
            tSpin && linesCleared == 2 -> 1200
            tSpin && linesCleared == 3 -> 1600
            linesCleared == 1 -> 100
            linesCleared == 2 -> 300
            linesCleared == 3 -> 500
            linesCleared == 4 -> 800
            else -> 0
        }

        val b2bMult = if (isDifficult && backToBack) 1.5 else 1.0
        val comboBonus = if (linesCleared > 0 && nextCombo > 1) (nextCombo - 1) * 50 * level else 0
        val points = ((basePoints * level) * b2bMult).toInt() + comboBonus

        val badgeText = when {
            tSpin && linesCleared == 3 -> if (backToBack) "B2B T-SPIN TRIPLE!" else "T-SPIN TRIPLE!"
            tSpin && linesCleared == 2 -> if (backToBack) "B2B T-SPIN DOUBLE!" else "T-SPIN DOUBLE!"
            tSpin && linesCleared == 1 -> if (backToBack) "B2B T-SPIN SINGLE!" else "T-SPIN SINGLE!"
            tSpin -> "T-SPIN!"
            linesCleared == 4 -> if (backToBack) "B2B STARFALL x4!" else "STARFALL x4!"
            linesCleared == 3 -> "TRIPLE!"
            linesCleared == 2 -> "DOUBLE!"
            nextCombo >= 3 -> "COMBO x$nextCombo!"
            else -> null
        }

        val baseStardust = when (linesCleared) {
            1 -> 12
            2 -> 30
            3 -> 55
            4 -> 95
            else -> if (tSpin) 25 else 2
        } + (if (nextCombo > 1) nextCombo * 4 else 0)
        val stardustEarned = (baseStardust * mode.stardustMultiplier).toInt()

        val quantumDustEarned = if (mode.earnsQuantumDust) {
            when {
                tSpin && linesCleared >= 2 -> 5
                linesCleared == 4 -> 6
                linesCleared == 3 -> 3
                linesCleared == 2 -> 2
                linesCleared == 1 -> 1
                else -> 0
            }
        } else {
            0
        }

        return LineClearOutcome(
            nextBoard = nextBoard,
            clearedRowIndices = clearedIndices,
            remainingHazards = remainingHazards,
            isTSpin = tSpin,
            linesCleared = linesCleared,
            pointsAwarded = points,
            nextCombo = nextCombo,
            nextBackToBack = nextBackToBack,
            badgeText = badgeText,
            stardustEarned = stardustEarned,
            quantumDustEarned = quantumDustEarned
        )
    }
}
