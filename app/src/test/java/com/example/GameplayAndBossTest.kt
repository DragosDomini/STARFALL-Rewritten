package com.example

import com.example.game.BossEngine
import com.example.game.LineClearOutcome
import com.example.game.TetrisEngine
import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.BossId
import com.example.model.BossMechanicType
import com.example.model.GameMode
import com.example.model.GameSessionState
import com.example.model.PieceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameplayAndBossTest {

    @Test
    fun srsWallKick_rotatesPieceOffRightWallAndDetectsLineClearAndHazards() {
        val board = GameSessionState.emptyBoard()
        val nearRight = ActivePiece(PieceType.T, x = BOARD_WIDTH - 2, y = 5, rotationIndex = 0)
        val rotated = TetrisEngine.tryRotate(board, nearRight, clockwise = true)
        assertNotNull(rotated)
        assertFalse(TetrisEngine.collides(board, rotated!!.first))

        // Fill bottom row except col 4 and place a hazard at col 4, row BOARD_HEIGHT - 1
        val bottomRowIdx = BOARD_HEIGHT - 1
        val boardWithFullBottom = board.mapIndexed { r, row ->
            if (r == bottomRowIdx) {
                List(BOARD_WIDTH) { c -> if (c in 0..3) PieceType.I else if (c in 5 until BOARD_WIDTH) PieceType.L else null }
            } else {
                row
            }
        }
        val hazards = listOf(4 to bottomRowIdx)
        val dropPiece = ActivePiece(PieceType.O, x = 0, y = bottomRowIdx - 2, rotationIndex = 0)
        val outcome = TetrisEngine.lockAndEvaluate(
            board = boardWithFullBottom,
            piece = dropPiece,
            level = 2,
            combo = 0,
            backToBack = false,
            lastActionWasRotation = false,
            mode = GameMode.VETERAN,
            hazardCells = hazards
        )
        assertTrue(bottomRowIdx in outcome.clearedRowIndices)
        assertTrue(outcome.remainingHazards.isEmpty())
        assertTrue(outcome.pointsAwarded > 0)
        assertTrue(outcome.quantumDustEarned > 0)
    }

    @Test
    fun allSixBosses_createProperStatesAndConvergenceSupportsFourPhases() {
        assertEquals(6, BossId.bossRushOrder.size)
        for (boss in BossId.entries) {
            val state = BossEngine.createInitialState(boss)
            assertTrue(state.active)
            assertEquals(boss.maxHp, state.bossHp)
            assertEquals(100, state.playerHp)
            if (boss == BossId.CONVERGENCE) {
                assertEquals(4, state.maxPhases)
            } else {
                assertEquals(1, state.maxPhases)
            }
        }

        // Verify Convergence phase transitions at 75%, 50%, 25% thresholds
        assertEquals(1, BossEngine.phaseForHp(BossId.CONVERGENCE, 800, 1000))
        assertEquals(2, BossEngine.phaseForHp(BossId.CONVERGENCE, 700, 1000))
        assertEquals(3, BossEngine.phaseForHp(BossId.CONVERGENCE, 450, 1000))
        assertEquals(4, BossEngine.phaseForHp(BossId.CONVERGENCE, 200, 1000))
    }

    @Test
    fun bossEngine_damageAndStrikesExecuteAllMechanics() {
        val outcome4 = LineClearOutcome(
            nextBoard = GameSessionState.emptyBoard(),
            clearedRowIndices = listOf(16, 17, 18, 19),
            remainingHazards = emptyList(),
            isTSpin = false,
            linesCleared = 4,
            pointsAwarded = 800,
            nextCombo = 1,
            nextBackToBack = true,
            badgeText = "STARFALL x4!",
            stardustEarned = 95,
            quantumDustEarned = 6
        )

        var conv = BossEngine.createInitialState(BossId.CONVERGENCE).copy(playerHp = 80)
        conv = BossEngine.applyDamageToBoss(conv, outcome4)
        assertTrue(conv.bossHp < BossId.CONVERGENCE.maxHp)
        assertEquals(88, conv.playerHp) // 4-line heals +8 HP

        // Force ticks across each boss mechanic
        val board = GameSessionState.emptyBoard()
        val architect = BossEngine.createInitialState(BossId.ARCHITECT)
            .copy(attackCountdownMs = 50L, activePhaseMechanic = BossMechanicType.CELL_LOCK)
        val archStrike = BossEngine.tickTimer(architect, 100L, board, strikeCount = 0, random = Random(7))
        assertTrue(archStrike.nextBossState.hazardCells.isNotEmpty())
        assertTrue(archStrike.nextBossState.holdLockedByBoss)

        val devourer = BossEngine.createInitialState(BossId.DEVOURER)
            .copy(attackCountdownMs = 50L, activePhaseMechanic = BossMechanicType.GARBAGE_SURGE)
        val devStrike = BossEngine.tickTimer(devourer, 100L, board, strikeCount = 0, random = Random(7))
        assertTrue(devStrike.nextBoard.last().any { it != null })

        val anomaly = BossEngine.createInitialState(BossId.WARDEN)
            .copy(attackCountdownMs = 50L, activePhaseMechanic = BossMechanicType.GRAVITY_FLIP)
        assertTrue(BossEngine.tickTimer(anomaly, 100L, board, 0).nextBossState.gravityOverdriveActive)

        val voidEcho = BossEngine.createInitialState(BossId.CORRUPTOR)
            .copy(attackCountdownMs = 50L, activePhaseMechanic = BossMechanicType.PREVIEW_SCRAMBLE)
        assertTrue(BossEngine.tickTimer(voidEcho, 100L, board, 0).nextBossState.scramblePreviewActive)

        val temporal = BossEngine.createInitialState(BossId.TIMEKEEPER)
            .copy(attackCountdownMs = 50L, activePhaseMechanic = BossMechanicType.TIME_PRESSURE)
        assertTrue(BossEngine.tickTimer(temporal, 100L, board, 0).nextBossState.lockDelayHalved)
    }
}
