package com.example.model

import androidx.compose.ui.graphics.Color

enum class PlayCategory(val id: String, val displayName: String) {
    FREE_PLAY("free_play", "FREE PLAY"),
    STORY("story", "STORY"),
    BOSS_RUSH("boss_rush", "BOSS RUSH");

    companion object {
        fun fromId(id: String): PlayCategory =
            entries.firstOrNull { it.id == id } ?: FREE_PLAY
    }
}

enum class BossMechanicType {
    GARBAGE_SURGE,
    CELL_LOCK,
    GRAVITY_FLIP,
    PREVIEW_SCRAMBLE,
    TIME_PRESSURE
}

enum class BossId(
    val id: String,
    val title: String,
    val subtitle: String,
    val maxHp: Int,
    val attackIntervalMs: Long,
    val attackDamage: Int,
    val mechanic: BossMechanicType,
    val accentColor: Color,
    val stardustReward: Int,
    val quantumReward: Int
) {
    DEVOURER(
        id = "devourer",
        title = "THE DEVOURER",
        subtitle = "World-Eater of the Outer Rim",
        maxHp = 320,
        attackIntervalMs = 11_000L,
        attackDamage = 10,
        mechanic = BossMechanicType.GARBAGE_SURGE,
        accentColor = Color(0xFFFF4D6D),
        stardustReward = 450,
        quantumReward = 25
    ),
    ARCHITECT(
        id = "architect",
        title = "THE ARCHITECT",
        subtitle = "Warden of Locked Geometry",
        maxHp = 400,
        attackIntervalMs = 10_000L,
        attackDamage = 12,
        mechanic = BossMechanicType.CELL_LOCK,
        accentColor = Color(0xFFFFA94D),
        stardustReward = 600,
        quantumReward = 35
    ),
    WARDEN(
        id = "warden",
        title = "GRAVITY WARDEN",
        subtitle = "Sovereign of Crushing Wells",
        maxHp = 480,
        attackIntervalMs = 9_500L,
        attackDamage = 12,
        mechanic = BossMechanicType.GRAVITY_FLIP,
        accentColor = Color(0xFFB197FC),
        stardustReward = 750,
        quantumReward = 45
    ),
    CORRUPTOR(
        id = "corruptor",
        title = "THE CORRUPTOR",
        subtitle = "Static Mirage of the Rift",
        maxHp = 560,
        attackIntervalMs = 9_000L,
        attackDamage = 14,
        mechanic = BossMechanicType.PREVIEW_SCRAMBLE,
        accentColor = Color(0xFF00E5FF),
        stardustReward = 900,
        quantumReward = 55
    ),
    TIMEKEEPER(
        id = "timekeeper",
        title = "THE TIMEKEEPER",
        subtitle = "Clocksmith of Shattered Seconds",
        maxHp = 640,
        attackIntervalMs = 8_500L,
        attackDamage = 14,
        mechanic = BossMechanicType.TIME_PRESSURE,
        accentColor = Color(0xFFFFE15B),
        stardustReward = 1100,
        quantumReward = 70
    ),
    CONVERGENCE(
        id = "convergence",
        title = "THE CONVERGENCE",
        subtitle = "Apex Echo of Twin Realms",
        maxHp = 1000,
        attackIntervalMs = 8_000L,
        attackDamage = 16,
        mechanic = BossMechanicType.GARBAGE_SURGE,
        accentColor = Color(0xFFFF66CC),
        stardustReward = 2000,
        quantumReward = 120
    );

    companion object {
        val bossRushOrder: List<BossId> = listOf(
            DEVOURER,
            ARCHITECT,
            WARDEN,
            CORRUPTOR,
            TIMEKEEPER,
            CONVERGENCE
        )

        fun fromId(id: String): BossId? = entries.firstOrNull { it.id == id }
    }
}

data class BossSessionState(
    val active: Boolean = false,
    val bossId: BossId? = null,
    val bossHp: Int = 0,
    val bossMaxHp: Int = 1,
    val playerHp: Int = 100,
    val playerMaxHp: Int = 100,
    val phase: Int = 1,
    val maxPhases: Int = 1,
    val activePhaseMechanic: BossMechanicType = BossMechanicType.GARBAGE_SURGE,
    val attackCountdownMs: Long = 0L,
    val warningBanner: String? = null,
    val bossDefeatedBanner: String? = null,
    val hazardCells: List<Pair<Int, Int>> = emptyList(),
    val holdLockedByBoss: Boolean = false,
    val gravityOverdriveActive: Boolean = false,
    val scramblePreviewActive: Boolean = false,
    val lockDelayHalved: Boolean = false,
    val bossRushIndex: Int = 0,
    val bossRushTotal: Int = 0,
    val bossRushElapsedMs: Long = 0L
)

data class StoryLevelDef(
    val level: Int,
    val chapterTitle: String,
    val linesToClear: Int,
    val bossAfterLevel: BossId? = null
)

val STARFALL_STORY_LEVELS: List<StoryLevelDef> = listOf(
    StoryLevelDef(1, "First Orbit", 6),
    StoryLevelDef(2, "Starlight Drift", 8),
    StoryLevelDef(3, "Rift Whisper", 10, BossId.DEVOURER),
    StoryLevelDef(4, "Nebula Crossing", 10),
    StoryLevelDef(5, "Broken Beacon", 12),
    StoryLevelDef(6, "Sealed Vault", 12, BossId.ARCHITECT),
    StoryLevelDef(7, "Dustfall Canyon", 14),
    StoryLevelDef(8, "Singularity Wake", 14),
    StoryLevelDef(9, "Heavy Horizon", 15, BossId.WARDEN),
    StoryLevelDef(10, "Abyssal Mirror", 16),
    StoryLevelDef(11, "Corrupted Signal", 16, BossId.CORRUPTOR),
    StoryLevelDef(12, "Chronos Fracture", 18),
    StoryLevelDef(13, "Stolen Seconds", 18, BossId.TIMEKEEPER),
    StoryLevelDef(14, "Twin Threshold", 20),
    StoryLevelDef(15, "The Convergence", 20, BossId.CONVERGENCE)
)
