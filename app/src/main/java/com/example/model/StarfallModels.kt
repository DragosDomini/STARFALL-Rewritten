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

enum class PieceType(
    val color: Color,
    val baseMatrix: List<List<Int>>
) {
    I(PieceCyan, listOf(listOf(1, 1, 1, 1))),
    O(PieceYellow, listOf(listOf(1, 1), listOf(1, 1))),
    T(PiecePurple, listOf(listOf(0, 1, 0), listOf(1, 1, 1))),
    S(PieceGreen, listOf(listOf(0, 1, 1), listOf(1, 1, 0))),
    Z(PieceRed, listOf(listOf(1, 1, 0), listOf(0, 1, 1))),
    J(PieceBlue, listOf(listOf(1, 0, 0), listOf(1, 1, 1))),
    L(PieceOrange, listOf(listOf(0, 0, 1), listOf(1, 1, 1)));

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

    companion object {
        fun random(): PieceType = entries.random()
    }
}

data class ActivePiece(
    val type: PieceType,
    val matrix: List<List<Int>> = type.baseMatrix,
    val x: Int = 3,
    val y: Int = 0,
    val rotationIndex: Int = 0
) {
    fun rotatedClockwise(): ActivePiece {
        val nextIndex = (rotationIndex + 1) % 4
        return copy(
            matrix = type.precomputedRotations[nextIndex],
            rotationIndex = nextIndex
        )
    }
}

enum class StarfallThemeOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val starColor: Color
) {
    Classic("Classic", "CLASSIC", 0, "Clean cosmic void.", Color.White),
    Nebula("Nebula", "NEBULA", 100, "Starry blurple sky.", Color(0xFFFFEC8B)),
    Supernova("Supernova", "SUPERNOVA", 250, "Reds, greens & blues.", Color(0xFF9BFFCE)),
    Void("Void", "VOID", 400, "Deep purple abyss.", Color(0xFFD9A6FF)),
    Starlight("Starlight", "STARLIGHT", 650, "Soft dawn horizon.", Color(0xFFCDEEFF));

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        fun fromId(id: String): StarfallThemeOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class GameplayMusicTrack(
    val id: String,
    val label: String
) {
    Auto("Auto", "AUTO"),
    Classic("Classic", "STARFALL"),
    NeonOrbit("NeonOrbit", "NEON ORBIT"),
    GlassHorizon("GlassHorizon", "GLASS HORIZON");

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        fun fromId(id: String): GameplayMusicTrack =
            entries.firstOrNull { it.id == id } ?: Auto
    }
}

data class HighScoreEntry(
    val name: String,
    val score: Int
)

data class AchievementDef(
    val key: String,
    val title: String,
    val description: String
)

val STARFALL_ACHIEVEMENTS = listOf(
    AchievementDef("firstLine", "First Line Clear", "Clear your first line."),
    AchievementDef("tetris", "Tetris", "Clear four lines at once."),
    AchievementDef("combo5", "Combo", "Reach a five-piece combo."),
    AchievementDef("level10", "Level 10", "Reach level 10."),
    AchievementDef("score10k", "Score 10,000", "Reach a score of 10,000.")
)

data class SaveData(
    val highScore: Int = 0,
    val totalLines: Int = 0,
    val bestCombo: Int = 0,
    val stardust: Int = 0,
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
    val highscores: List<HighScoreEntry> = emptyList(),
    val achievements: Map<String, Boolean> = emptyMap()
)

data class GameSessionState(
    val board: List<List<PieceType?>> = emptyBoard(),
    val current: ActivePiece? = null,
    val next: ActivePiece? = null,
    val score: Int = 0,
    val level: Int = 1,
    val lines: Int = 0,
    val combo: Int = 0,
    val running: Boolean = false,
    val paused: Boolean = false,
    val gameOver: Boolean = false,
    val qualifiesForHighScore: Boolean = false,
    val scoreSubmitted: Boolean = false,
    val lastClearedRows: List<Int> = emptyList()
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
    val actionToken: Int = 0
)

sealed class StarfallRoute(val route: String) {
    data object Menu : StarfallRoute("menu")
    data object Game : StarfallRoute("game")
    data object Shop : StarfallRoute("shop")
    data object Settings : StarfallRoute("settings")
    data object HighScores : StarfallRoute("highscores")
    data object Achievements : StarfallRoute("achievements")
}
