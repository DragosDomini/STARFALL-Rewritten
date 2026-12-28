package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PieceBlue
import com.example.ui.theme.PieceCyan
import com.example.ui.theme.PieceGreen
import com.example.ui.theme.PieceOrange
import com.example.ui.theme.PiecePurple
import com.example.ui.theme.PieceRed
import com.example.ui.theme.PieceYellow

const val BOARD_WIDTH = 10
const val BOARD_HEIGHT = 20
const val EVIL_SHOP_REVEAL_COST = 6666
const val CURRENT_SAVE_VERSION = 3

/**
 * Game difficulty modes:
 * - CASUAL: Original relaxed gravity curve, SLOW enabled, earns Stardust.
 * - VETERAN: Fast relentless gravity, SLOW (soft drop) disabled, earns 1.5x Stardust AND is the ONLY mode that earns Quantum Dust.
 */
enum class GameMode(
    val id: String,
    val displayName: String,
    val badge: String,
    val gravityMultiplier: Float,
    val allowSoftDrop: Boolean,
    val earnsQuantumDust: Boolean,
    val stardustMultiplier: Float,
    val lockDelayMs: Long,
    val maxLockResets: Int
) {
    CASUAL(
        id = "casual",
        displayName = "CASUAL",
        badge = "STANDARD",
        gravityMultiplier = 1.0f,
        allowSoftDrop = true,
        earnsQuantumDust = false,
        stardustMultiplier = 1.0f,
        lockDelayMs = 500L,
        maxLockResets = 15
    ),
    VETERAN(
        id = "veteran",
        displayName = "VETERAN",
        badge = "NO SLOW • FAST • QD",
        gravityMultiplier = 0.42f,
        allowSoftDrop = false,
        earnsQuantumDust = true,
        stardustMultiplier = 1.5f,
        lockDelayMs = 380L,
        maxLockResets = 12
    );

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: CASUAL
    }
}

/**
 * Official Tetris Guideline Super Rotation System (SRS) tetriminos
 * with exact 4x4 (I), 2x2 (O), and 3x3 (T,S,Z,J,L) bounding boxes and screen-Y-down kick tables.
 */
enum class PieceType(
    val color: Color,
    val baseMatrix: List<List<Int>>,
    val spawnX: Int,
    val spawnY: Int
) {
    I(
        color = PieceCyan,
        baseMatrix = listOf(
            listOf(0, 0, 0, 0),
            listOf(1, 1, 1, 1),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0)
        ),
        spawnX = 3,
        spawnY = -1
    ),
    O(
        color = PieceYellow,
        baseMatrix = listOf(
            listOf(1, 1),
            listOf(1, 1)
        ),
        spawnX = 4,
        spawnY = 0
    ),
    T(
        color = PiecePurple,
        baseMatrix = listOf(
            listOf(0, 1, 0),
            listOf(1, 1, 1),
            listOf(0, 0, 0)
        ),
        spawnX = 3,
        spawnY = 0
    ),
    S(
        color = PieceGreen,
        baseMatrix = listOf(
            listOf(0, 1, 1),
            listOf(1, 1, 0),
            listOf(0, 0, 0)
        ),
        spawnX = 3,
        spawnY = 0
    ),
    Z(
        color = PieceRed,
        baseMatrix = listOf(
            listOf(1, 1, 0),
            listOf(0, 1, 1),
            listOf(0, 0, 0)
        ),
        spawnX = 3,
        spawnY = 0
    ),
    J(
        color = PieceBlue,
        baseMatrix = listOf(
            listOf(1, 0, 0),
            listOf(1, 1, 1),
            listOf(0, 0, 0)
        ),
        spawnX = 3,
        spawnY = 0
    ),
    L(
        color = PieceOrange,
        baseMatrix = listOf(
            listOf(0, 0, 1),
            listOf(1, 1, 1),
            listOf(0, 0, 0)
        ),
        spawnX = 3,
        spawnY = 0
    );

    val precomputedRotations: List<List<List<Int>>> = run {
        val list = ArrayList<List<List<Int>>>(4)
        var current = baseMatrix
        for (i in 0..3) {
            list.add(current)
            val rows = current.size
            val cols = current[0].size
            current = List(cols) { col ->
                List(rows) { row ->
                    current[rows - 1 - row][col]
                }
            }
        }
        list
    }

    val previewMatrix: List<List<Int>> = run {
        val nonEmptyRows = baseMatrix.filter { row -> row.any { it != 0 } }
        if (nonEmptyRows.isEmpty()) baseMatrix else nonEmptyRows
    }

    companion object {
        fun random(): PieceType = entries.random()

        fun srsKicks(type: PieceType, fromState: Int, toState: Int): List<Pair<Int, Int>> {
            if (type == O) return listOf(0 to 0)
            val key = fromState * 4 + toState
            return if (type == I) {
                when (key) {
                    0 * 4 + 1 -> listOf(0 to 0, -2 to 0, 1 to 0, -2 to 1, 1 to -2)
                    1 * 4 + 0 -> listOf(0 to 0, 2 to 0, -1 to 0, 2 to -1, -1 to 2)
                    1 * 4 + 2 -> listOf(0 to 0, -1 to 0, 2 to 0, -1 to -2, 2 to 1)
                    2 * 4 + 1 -> listOf(0 to 0, 1 to 0, -2 to 0, 1 to 2, -2 to -1)
                    2 * 4 + 3 -> listOf(0 to 0, 2 to 0, -1 to 0, 2 to -1, -1 to 2)
                    3 * 4 + 2 -> listOf(0 to 0, -2 to 0, 1 to 0, -2 to 1, 1 to -2)
                    3 * 4 + 0 -> listOf(0 to 0, 1 to 0, -2 to 0, 1 to 2, -2 to -1)
                    0 * 4 + 3 -> listOf(0 to 0, -1 to 0, 2 to 0, -1 to -2, 2 to 1)
                    else -> listOf(0 to 0)
                }
            } else {
                when (key) {
                    0 * 4 + 1 -> listOf(0 to 0, -1 to 0, -1 to -1, 0 to 2, -1 to 2)
                    1 * 4 + 0 -> listOf(0 to 0, 1 to 0, 1 to 1, 0 to -2, 1 to -2)
                    1 * 4 + 2 -> listOf(0 to 0, 1 to 0, 1 to 1, 0 to -2, 1 to -2)
                    2 * 4 + 1 -> listOf(0 to 0, -1 to 0, -1 to -1, 0 to 2, -1 to 2)
                    2 * 4 + 3 -> listOf(0 to 0, 1 to 0, 1 to -1, 0 to 2, 1 to 2)
                    3 * 4 + 2 -> listOf(0 to 0, -1 to 0, -1 to 1, 0 to -2, -1 to -2)
                    3 * 4 + 0 -> listOf(0 to 0, -1 to 0, -1 to 1, 0 to -2, -1 to -2)
                    0 * 4 + 3 -> listOf(0 to 0, 1 to 0, 1 to -1, 0 to 2, 1 to 2)
                    else -> listOf(0 to 0)
                }
            }
        }
    }
}

data class ActivePiece(
    val type: PieceType,
    val matrix: List<List<Int>> = type.baseMatrix,
    val x: Int = type.spawnX,
    val y: Int = type.spawnY,
    val rotationIndex: Int = 0
) {
    fun rotated(clockwise: Boolean = true): ActivePiece {
        val nextIndex = if (clockwise) (rotationIndex + 1) % 4 else (rotationIndex + 3) % 4
        return copy(
            matrix = type.precomputedRotations[nextIndex],
            rotationIndex = nextIndex
        )
    }

    fun rotatedClockwise(): ActivePiece = rotated(clockwise = true)
    fun rotatedCounterClockwise(): ActivePiece = rotated(clockwise = false)
}

data class HighScoreEntry(
    val name: String,
    val score: Int
)

data class AchievementDef(
    val key: String,
    val title: String,
    val description: String,
    val isSecret: Boolean = false
)

val STARFALL_ACHIEVEMENTS = listOf(
    AchievementDef("firstLine", "First Line Clear", "Clear your first line."),
    AchievementDef("tetris", "Tetris", "Clear four lines at once."),
    AchievementDef("tSpin", "Twisted Move", "Pull off a T-Spin."),
    AchievementDef("backToBack", "Unstoppable", "Score a Back-to-Back Tetris or T-Spin."),
    AchievementDef("combo5", "Combo", "Reach a five-piece combo."),
    AchievementDef("combo10", "Cosmic Chain", "Reach a 10x combo."),
    AchievementDef("level10", "Level 10", "Reach level 10."),
    AchievementDef("lines100", "Star Sweeper", "Clear 100 total lines."),
    AchievementDef("score10k", "Score 10,000", "Reach a score of 10,000."),
    AchievementDef("score50k", "Supernova Scorer", "Reach a score of 50,000."),
    AchievementDef("veteranPlayer", "Into the Rift", "Survive a line or lock pieces in Veteran Mode."),
    AchievementDef("quantumCollector", "Quantum Hoarder", "Hold 50 Quantum Dust at once."),
    AchievementDef("firstPurchase", "First Cosmic Gear", "Buy any item from a shop."),
    AchievementDef("collector5", "Stargazer's Vault", "Own 5 different block skins or themes."),
    AchievementDef("shopPester", "Are You Buying?", "Tap the shopkeeper 25 times."),
    AchievementDef("darkVaultUnlock", "Shatter the Veil", "Reveal the Evil Twin Shopkeeper.", isSecret = true),
    AchievementDef("evilCustomer", "Deal With the Rift", "Buy an item using Quantum Dust.", isSecret = true),
    AchievementDef("blockOfCreationArtist", "Master Artisan", "Customize an owned item using Block of Creation.", isSecret = true),
    AchievementDef("brothersReconciled", "Brothers Reconciled", "Own every item in both shops and unite the twins.", isSecret = true),
    AchievementDef("twinEmporiumBuyer", "Twin Star Patron", "Craft a ware inside the Twin Star Emporium.", isSecret = true),
    AchievementDef("secretCosmicLore", "Keeper's Past", "Complete the Cosmic Shopkeeper's secret lore chain.", isSecret = true),
    AchievementDef("secretVaultConfession", "Shadow's Truth", "Complete the Shadow Twin's secret confession.", isSecret = true),
    AchievementDef("secretTwinMemory", "Seven-Star Crest", "Complete the Twin Keepers' shared memory.", isSecret = true),
    AchievementDef("storyFirstBoss", "Harbinger Down", "Defeat your first Story Mode boss."),
    AchievementDef("storyChapter5", "Story Voyager", "Reach Story Chapter 5 in Campaign."),
    AchievementDef("storyChapter10", "Abyss Conqueror", "Reach Story Chapter 10 and face The Devourer."),
    AchievementDef("storyChapter15", "Starlight Sovereign", "Reach Story Chapter 15 finale."),
    AchievementDef("bossDefeatThree", "Harbinger Bane", "Defeat 3 different Story Mode bosses."),
    AchievementDef("flawlessBoss", "Untouchable Pilot", "Defeat any boss without taking damage.", isSecret = true),
    AchievementDef("convergenceDefeated", "Sovereign Vanquished", "Defeat The Convergence in Story Chapter 15."),
    AchievementDef("bossRushChampion", "Boss Rush Victor", "Complete Boss Rush against all six bosses."),
    AchievementDef("tetriminoSeven", "Seven Pieces, One Secret", "Tap the STARFALL logo 7 times to unlock Gl1tch3d.", isSecret = true)
)

data class SaveData(
    val saveVersion: Int = CURRENT_SAVE_VERSION,
    val highScore: Int = 0,
    val totalLines: Int = 0,
    val bestCombo: Int = 0,
    val stardust: Int = 0,
    val quantumDust: Int = 0,
    val gameMode: String = GameMode.CASUAL.id,
    val playCategory: String = PlayCategory.FREE_PLAY.id,
    val evilShopClicks: Int = 0,
    val evilShopUnlocked: Boolean = false,
    val theme: String = StarfallThemeOption.Classic.id,
    val music: Boolean = true,
    val sfx: Boolean = true,
    val muted: Boolean = false,
    val musicVolume: Int = 45,
    val sfxVolume: Int = 32,
    val musicTrack: String = GameplayMusicTrack.Auto.id,
    val threeD: Boolean = true,
    val photoSensitivity: Boolean = false,
    val shopkeeperClicks: Int = 0,
    val ownedThemes: List<String> = listOf(StarfallThemeOption.Classic.id),
    val blockSkin: String = BlockSkinOption.Classic.id,
    val ownedBlockSkins: List<String> = listOf(BlockSkinOption.Classic.id),
    val blockTexture: String = BlockTextureOption.None.id,
    val ownedBlockTextures: List<String> = listOf(BlockTextureOption.None.id),
    val particleStyle: String = ParticleStyleOption.Classic.id,
    val ownedParticleStyles: List<String> = listOf(ParticleStyleOption.Classic.id),
    val borderStyle: String = UiBorderOption.Classic.id,
    val ownedBorderStyles: List<String> = listOf(UiBorderOption.Classic.id),
    val buttonStyle: String = UiButtonOption.Classic.id,
    val ownedButtonStyles: List<String> = listOf(UiButtonOption.Classic.id),
    val ownedMusicTracks: List<String> = listOf(GameplayMusicTrack.Classic.id),
    val blockSfxPack: String = BlockSfxPackOption.Classic.id,
    val ownedBlockSfxPacks: List<String> = listOf(BlockSfxPackOption.Classic.id),
    val clearFx: String = ClearFxOption.Classic.id,
    val ownedClearFx: List<String> = listOf(ClearFxOption.Classic.id),
    val ghostStyle: String = GhostStyleOption.Classic.id,
    val ownedGhostStyles: List<String> = listOf(GhostStyleOption.Classic.id),
    val ownedCharacterItems: List<String> = STARFALL_CHARACTER_ITEMS.filter { it.isStarter }.map { it.id },
    val playerModel: PlayerModelConfig = PlayerModelConfig(),
    val hasCustomBlockImage: Boolean = false,
    val creationOverrides: Map<String, BlockCreationOverride> = emptyMap(),
    val activeCollectionId: String? = null,
    val preCollectionSnapshot: LoadoutSnapshot? = null,
    val storyCurrentLevel: Int = 1,
    val storyHighestLevelCleared: Int = 0,
    val pilotCallsign: String = "",
    val storyCharacterCreated: Boolean = false,
    val storyTutorialCompleted: Boolean = false,
    val defeatedBossIds: List<String> = emptyList(),
    val convergenceDefeated: Boolean = false,
    val bossRushUnlocked: Boolean = false,
    val bossRushBestTimeMs: Long = 0L,
    val bossRushBestRank: String = "",
    val bossRushClears: Int = 0,
    val brothersReconciled: Boolean = false,
    val reconciliationCutsceneSeen: Boolean = false,
    val combinedShopIntroSeen: Boolean = false,
    val cosmicDialogueHistory: List<String> = emptyList(),
    val evilDialogueHistory: List<String> = emptyList(),
    val combinedDialogueHistory: List<String> = emptyList(),
    val lastCloudSyncMs: Long = 0L,
    val pendingCloudUpload: Boolean = false,
    val cloudAutoSync: Boolean = true,
    val lastModifiedMs: Long = 0L,
    val highscores: List<HighScoreEntry> = emptyList(),
    val achievements: Map<String, Boolean> = emptyMap()
)

data class GameSessionState(
    val board: List<List<PieceType?>> = emptyBoard(),
    val current: ActivePiece? = null,
    val next: ActivePiece? = null,
    val nextQueue: List<PieceType> = emptyList(),
    val holdPiece: PieceType? = null,
    val holdUsedThisTurn: Boolean = false,
    val gameMode: GameMode = GameMode.CASUAL,
    val playCategory: PlayCategory = PlayCategory.FREE_PLAY,
    val score: Int = 0,
    val level: Int = 1,
    val lines: Int = 0,
    val storyLinesInChapter: Int = 0,
    val storyLinesTarget: Int = 0,
    val storyChapterTitle: String = "",
    val combo: Int = 0,
    val backToBack: Boolean = false,
    val lastActionBadge: String? = null,
    val quantumDustEarnedThisRun: Int = 0,
    val running: Boolean = false,
    val paused: Boolean = false,
    val gameOver: Boolean = false,
    val convergenceVictory: Boolean = false,
    val bossRushVictory: Boolean = false,
    val bossRushFinalRank: String = "",
    val qualifiesForHighScore: Boolean = false,
    val scoreSubmitted: Boolean = false,
    val lastClearedRows: List<Int> = emptyList(),
    val bossState: BossSessionState = BossSessionState()
) {
    companion object {
        private val EMPTY_BOARD: List<List<PieceType?>> =
            List(BOARD_HEIGHT) { List(BOARD_WIDTH) { null } }

        fun emptyBoard(): List<List<PieceType?>> = EMPTY_BOARD
    }
}

enum class ShopkeeperReaction {
    NONE,
    GREET,
    PURCHASE,
    EQUIP,
    SHORT,
    PEEVED
}

enum class ShopkeeperAction {
    NONE,
    LOOKS_UP,
    SMILES,
    STRAIGHTENS_STAND,
    WATCHES,
    SLOWLY_LOOKS_UP,
    SIGHS,
    LOOKS_AT_STARDUST,
    CHECKS_PRICE,
    FOLDS_ARMS,
    GESTURES_THEME,
    HANDS_OVER_THEME
}

data class DialogueState(
    val visible: Boolean = false,
    val fullText: String = "",
    val displayedText: String = "",
    val typing: Boolean = false,
    val isSpeaking: Boolean = false,
    val voiceAmplitude: Float = 0f,
    val reactionToken: Int = 0,
    val reactionType: ShopkeeperReaction = ShopkeeperReaction.NONE,
    val activeAction: ShopkeeperAction = ShopkeeperAction.NONE,
    val actionToken: Int = 0,
    val activeChainId: String? = null,
    val chainStepIndex: Int = 0,
    val chainTotalSteps: Int = 0,
    val speakerLabel: String? = null
)

sealed class StarfallRoute(val route: String) {
    data object Menu : StarfallRoute("menu")
    data object Game : StarfallRoute("game")
    data object Shop : StarfallRoute("shop")
    data object EvilShop : StarfallRoute("evil_shop")
    data object Inventory : StarfallRoute("inventory")
    data object Settings : StarfallRoute("settings")
    data object HighScores : StarfallRoute("highscores")
    data object Achievements : StarfallRoute("achievements")
    data object LoreBook : StarfallRoute("lore_book")
    data object CharacterCreator : StarfallRoute("story_character_creator")
    data object StoryTutorial : StarfallRoute("story_tutorial")
}
