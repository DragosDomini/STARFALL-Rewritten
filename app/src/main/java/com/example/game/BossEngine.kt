package com.example.game

import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.BossId
import com.example.model.BossMechanicType
import com.example.model.BossSessionState
import com.example.model.PieceType
import kotlin.random.Random

data class BossTickResult(
    val nextBossState: BossSessionState,
    val nextBoard: List<List<PieceType?>>,
    val playerDefeated: Boolean
)

object BossEngine {

    fun createInitialState(
        bossId: BossId,
        playerHp: Int = 100,
        bossRushIndex: Int = 0,
        bossRushTotal: Int = 0,
        bossRushElapsedMs: Long = 0L
    ): BossSessionState = BossSessionState(
        active = true,
        bossId = bossId,
        bossHp = bossId.maxHp,
        bossMaxHp = bossId.maxHp,
        playerHp = playerHp.coerceIn(1, 100),
        playerMaxHp = 100,
        phase = 1,
        maxPhases = if (bossId == BossId.CONVERGENCE) 4 else 1,
        activePhaseMechanic = bossId.mechanic,
        attackCountdownMs = bossId.attackIntervalMs,
        warningBanner = null,
        bossDefeatedBanner = null,
        hazardCells = emptyList(),
        holdLockedByBoss = false,
        gravityOverdriveActive = false,
        scramblePreviewActive = false,
        lockDelayHalved = false,
        bossRushIndex = bossRushIndex,
        bossRushTotal = bossRushTotal,
        bossRushElapsedMs = bossRushElapsedMs
    )

    fun phaseForHp(bossId: BossId, hp: Int, maxHp: Int): Int {
        if (bossId != BossId.CONVERGENCE || maxHp <= 0) return 1
        val frac = hp.toFloat() / maxHp.toFloat()
        return when {
            frac > 0.75f -> 1
            frac > 0.50f -> 2
            frac > 0.25f -> 3
            else -> 4
        }
    }

    private fun mechanicForPhase(bossId: BossId, phase: Int): BossMechanicType {
        if (bossId != BossId.CONVERGENCE) return bossId.mechanic
        return when (phase) {
            1 -> BossMechanicType.GARBAGE_SURGE
            2 -> BossMechanicType.CELL_LOCK
            3 -> BossMechanicType.GRAVITY_FLIP
            else -> BossMechanicType.TIME_PRESSURE
        }
    }

    fun applyDamageToBoss(
        state: BossSessionState,
        outcome: LineClearOutcome
    ): BossSessionState {
        val boss = state.bossId ?: return state
        if (!state.active) return state

        val lineDmg = when (outcome.linesCleared) {
            1 -> 28
            2 -> 64
            3 -> 108
            4 -> 165
            else -> 0
        }
        val tSpinBonus = if (outcome.isTSpin) 48 else 0
        val comboBonus = if (outcome.nextCombo > 1) (outcome.nextCombo - 1) * 14 else 0
        val totalDmg = lineDmg + tSpinBonus + comboBonus
        val nextHp = (state.bossHp - totalDmg).coerceAtLeast(0)
        val nextPhase = phaseForHp(boss, nextHp, state.bossMaxHp)
        val heal = when {
            outcome.linesCleared >= 4 -> 8
            outcome.isTSpin && outcome.linesCleared >= 2 -> 6
            else -> 0
        }
        val nextPlayerHp = (state.playerHp + heal).coerceAtMost(state.playerMaxHp)
        val phaseChanged = nextPhase != state.phase

        return state.copy(
            bossHp = nextHp,
            playerHp = nextPlayerHp,
            phase = nextPhase,
            activePhaseMechanic = mechanicForPhase(boss, nextPhase),
            warningBanner = if (phaseChanged) "${boss.title} PHASE $nextPhase!" else state.warningBanner,
            // Landing a big combo or 4-line pushes back the boss attack telegraph slightly
            attackCountdownMs = (state.attackCountdownMs + outcome.linesCleared * 300L).coerceAtMost(boss.attackIntervalMs)
        )
    }

    fun tickTimer(
        state: BossSessionState,
        deltaMs: Long,
        board: List<List<PieceType?>>,
        strikeCount: Int,
        random: Random = Random.Default
    ): BossTickResult {
        val boss = state.bossId ?: return BossTickResult(state, board, false)
        if (!state.active) return BossTickResult(state, board, false)

        val nextRushElapsed = if (state.bossRushTotal > 0) state.bossRushElapsedMs + deltaMs else state.bossRushElapsedMs
        val remaining = state.attackCountdownMs - deltaMs
        if (remaining > 0L) {
            val warn = if (remaining <= 2000L && state.warningBanner.isNullOrBlank()) {
                "${boss.title} CHARGING..."
            } else if (remaining > 2000L) {
                null
            } else {
                state.warningBanner
            }
            return BossTickResult(
                nextBossState = state.copy(
                    attackCountdownMs = remaining,
                    warningBanner = warn,
                    bossRushElapsedMs = nextRushElapsed
                ),
                nextBoard = board,
                playerDefeated = false
            )
        }

        // Execute boss strike
        val damage = boss.attackDamage + (strikeCount / 3) * 2
        val nextPlayerHp = (state.playerHp - damage).coerceAtLeast(0)
        var nextBoard = board
        var nextHazards = state.hazardCells
        var holdLocked = state.holdLockedByBoss
        var gravOverdrive = state.gravityOverdriveActive
        var scramblePreview = state.scramblePreviewActive
        var lockHalved = state.lockDelayHalved
        val banner: String

        when (state.activePhaseMechanic) {
            BossMechanicType.GARBAGE_SURGE -> {
                val holeCol = random.nextInt(BOARD_WIDTH)
                val garbageRow: List<PieceType?> = List(BOARD_WIDTH) { c ->
                    if (c == holeCol) null else PieceType.entries[random.nextInt(PieceType.entries.size)]
                }
                nextBoard = (board.drop(1) + listOf(garbageRow))
                nextHazards = nextHazards.mapNotNull { (hx, hy) ->
                    if (hy - 1 >= 0) hx to (hy - 1) else null
                }
                banner = "GARBAGE SURGE!"
            }
            BossMechanicType.CELL_LOCK -> {
                val added = mutableListOf<Pair<Int, Int>>()
                val targetRow = (BOARD_HEIGHT - 1 - (strikeCount % 4)).coerceIn(8, BOARD_HEIGHT - 1)
                repeat(2) {
                    val col = random.nextInt(BOARD_WIDTH)
                    val pair = col to targetRow
                    if (pair !in nextHazards && pair !in added) added.add(pair)
                }
                nextHazards = (nextHazards + added).takeLast(8)
                holdLocked = true
                banner = "CELL LOCK & HOLD SEALED!"
            }
            BossMechanicType.GRAVITY_FLIP -> {
                gravOverdrive = true
                banner = "GRAVITY OVERDRIVE!"
            }
            BossMechanicType.PREVIEW_SCRAMBLE -> {
                scramblePreview = true
                banner = "PREVIEW SCRAMBLED!"
            }
            BossMechanicType.TIME_PRESSURE -> {
                lockHalved = true
                banner = "LOCK DELAY HALVED!"
            }
        }

        val nextState = state.copy(
            playerHp = nextPlayerHp,
            attackCountdownMs = boss.attackIntervalMs,
            warningBanner = banner,
            hazardCells = nextHazards,
            holdLockedByBoss = holdLocked,
            gravityOverdriveActive = gravOverdrive,
            scramblePreviewActive = scramblePreview,
            lockDelayHalved = lockHalved,
            bossRushElapsedMs = nextRushElapsed
        )

        return BossTickResult(
            nextBossState = nextState,
            nextBoard = nextBoard,
            playerDefeated = nextPlayerHp <= 0
        )
    }
}
