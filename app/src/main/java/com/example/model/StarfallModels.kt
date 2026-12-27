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

    /**
     * Exact trimmed matrix used strictly for clean centered rendering in HOLD/NEXT preview boxes.
     */
    val previewMatrix: List<List<Int>> = run {
        val nonEmptyRows = baseMatrix.filter { row -> row.any { it != 0 } }
        if (nonEmptyRows.isEmpty()) baseMatrix else nonEmptyRows
    }

    companion object {
        fun random(): PieceType = entries.random()

        /**
         * Official Tetris Guideline SRS wall kick offsets (dx, dy) in screen coordinates (+y is DOWN).
         */
        fun srsKicks(type: PieceType, fromState: Int, toState: Int): List<Pair<Int, Int>> {
            if (type == O) return listOf(0 to 0)
            val key = fromState * 4 + toState
            return if (type == I) {
                when (key) {
                    0 * 4 + 1 -> listOf(0 to 0, -2 to 0, 1 to 0, -2 to 1, 1 to -2)   // 0 -> R
                    1 * 4 + 0 -> listOf(0 to 0, 2 to 0, -1 to 0, 2 to -1, -1 to 2)   // R -> 0
                    1 * 4 + 2 -> listOf(0 to 0, -1 to 0, 2 to 0, -1 to -2, 2 to 1)   // R -> 2
                    2 * 4 + 1 -> listOf(0 to 0, 1 to 0, -2 to 0, 1 to 2, -2 to -1)   // 2 -> R
                    2 * 4 + 3 -> listOf(0 to 0, 2 to 0, -1 to 0, 2 to -1, -1 to 2)   // 2 -> L
                    3 * 4 + 2 -> listOf(0 to 0, -2 to 0, 1 to 0, -2 to 1, 1 to -2)   // L -> 2
                    3 * 4 + 0 -> listOf(0 to 0, 1 to 0, -2 to 0, 1 to 2, -2 to -1)   // L -> 0
                    0 * 4 + 3 -> listOf(0 to 0, -1 to 0, 2 to 0, -1 to -2, 2 to 1)   // 0 -> L
                    else -> listOf(0 to 0)
                }
            } else {
                when (key) {
                    0 * 4 + 1 -> listOf(0 to 0, -1 to 0, -1 to -1, 0 to 2, -1 to 2)  // 0 -> R
                    1 * 4 + 0 -> listOf(0 to 0, 1 to 0, 1 to 1, 0 to -2, 1 to -2)    // R -> 0
                    1 * 4 + 2 -> listOf(0 to 0, 1 to 0, 1 to 1, 0 to -2, 1 to -2)    // R -> 2
                    2 * 4 + 1 -> listOf(0 to 0, -1 to 0, -1 to -1, 0 to 2, -1 to 2)  // 2 -> R
                    2 * 4 + 3 -> listOf(0 to 0, 1 to 0, 1 to -1, 0 to 2, 1 to 2)     // 2 -> L
                    3 * 4 + 2 -> listOf(0 to 0, -1 to 0, -1 to 1, 0 to -2, -1 to -2) // L -> 2
                    3 * 4 + 0 -> listOf(0 to 0, -1 to 0, -1 to 1, 0 to -2, -1 to -2) // L -> 0
                    0 * 4 + 3 -> listOf(0 to 0, 1 to 0, 1 to -1, 0 to 2, 1 to 2)     // 0 -> L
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

enum class StarfallThemeOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val starColor: Color,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isSecret: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Clean cosmic void.", Color.White),
    Nebula("Nebula", "NEBULA", 250, "Starry blurple sky.", Color(0xFFFFEC8B)),
    Supernova("Supernova", "SUPERNOVA", 600, "Reds, greens & blues.", Color(0xFF9BFFCE)),
    Void("Void", "VOID", 1000, "Deep purple abyss.", Color(0xFFD9A6FF)),
    Starlight("Starlight", "STARLIGHT", 1600, "Soft dawn horizon.", Color(0xFFCDEEFF)),
    AuroraBorealis("AuroraBorealis", "AURORA", 1250, "Emerald northern lights.", Color(0xFF9BFFDD)),
    SolarFlare("SolarFlare", "SOLAR FLARE", 2100, "Molten amber corona.", Color(0xFFFFD56B)),
    Handheld89("Handheld89", "DOT MATRIX '89", 1800, "Olive handheld LCD grid.", Color(0xFF9BBC0F)),
    EventHorizon(
        id = "EventHorizon",
        displayName = "EVENT HORIZON",
        cost = 0,
        description = "Black-hole crimson rift.",
        starColor = Color(0xFFFF4D6D),
        isEvilShop = true,
        quantumCost = 80
    ),
    CrimsonAbyss(
        id = "CrimsonAbyss",
        displayName = "CRIMSON ABYSS",
        cost = 0,
        description = "Blood-violet scanline void.",
        starColor = Color(0xFFFF5E84),
        isEvilShop = true,
        quantumCost = 100
    ),
    EclipseRift(
        id = "EclipseRift",
        displayName = "ECLIPSE RIFT",
        cost = 0,
        description = "Total crimson-cyan eclipse.",
        starColor = Color(0xFF00E5FF),
        isEvilShop = true,
        quantumCost = 120
    ),
    Glitched(
        id = "Glitched",
        displayName = "Gl1tch3d",
        cost = 0,
        description = "Corrupted RGB scanline void.",
        starColor = Color(0xFF00F0FF),
        isSecret = true
    );

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<StarfallThemeOption> = entries.filter { !it.isEvilShop && !it.isSecret }
        val evilItems: List<StarfallThemeOption> = entries.filter { it.isEvilShop && !it.isSecret }
        fun fromId(id: String): StarfallThemeOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class ShopTab(val id: String, val label: String) {
    SKINS("skins", "SKINS"),
    MUSIC("music", "MUSIC"),
    THEMES("themes", "THEMES"),
    SFX("sfx", "SFX"),
    MORE("more", "MORE")
}

enum class BlockSkinOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isSecret: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Beveled cosmic gems."),
    NeonWire("NeonWire", "NEON WIRE", 250, "Hollow glowing outlines."),
    CrystalGem("CrystalGem", "CRYSTAL", 450, "Faceted prism diamonds."),
    RetroPixel("RetroPixel", "8-BIT", 650, "Crisp arcade squares."),
    PastelCandy("PastelCandy", "PASTEL", 850, "Soft glossy macarons."),
    PlasmaCore("PlasmaCore", "PLASMA CORE", 950, "Radiant energy orb cores."),
    SolarGold("SolarGold", "SOLAR GOLD", 1200, "Gilded amber trim."),
    Jelly("Jelly", "JELLY", 1100, "Squishy translucent jiggle physics."),
    HoloMatrix("HoloMatrix", "HOLOGRAM", 1350, "Translucent scanline glass."),
    TetroClassic("TetroClassic", "TETRO '89", 1500, "Classic 1989 LCD blocks."),
    AbyssalShard(
        id = "AbyssalShard",
        displayName = "ABYSSAL",
        cost = 0,
        description = "Cracked crimson obsidian.",
        isEvilShop = true,
        quantumCost = 35
    ),
    QuantumRift(
        id = "QuantumRift",
        displayName = "QUANTUM RIFT",
        cost = 0,
        description = "Phase-shifted neon cores.",
        isEvilShop = true,
        quantumCost = 65
    ),
    BloodMoon(
        id = "BloodMoon",
        displayName = "BLOOD MOON",
        cost = 0,
        description = "Crimson lunar crescent tiles.",
        isEvilShop = true,
        quantumCost = 80
    ),
    VoidCircuit(
        id = "VoidCircuit",
        displayName = "VOID CIRCUIT",
        cost = 0,
        description = "Circuit-etched void metal.",
        isEvilShop = true,
        quantumCost = 90
    ),
    Singularity(
        id = "Singularity",
        displayName = "SINGULARITY",
        cost = 0,
        description = "Black-hole accretion cores.",
        isEvilShop = true,
        quantumCost = 115
    ),
    BlockOfCreation(
        id = "BlockOfCreation",
        displayName = "BLOCK OF CREATION",
        cost = 0,
        description = "Prism of origin. Projects your custom image onto blocks.",
        isEvilShop = true,
        quantumCost = 45
    ),
    Glitched(
        id = "Glitched",
        displayName = "Gl1tch3d",
        cost = 0,
        description = "Corrupted RGB-split data tiles.",
        isSecret = true
    );

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<BlockSkinOption> = entries.filter { !it.isEvilShop && !it.isSecret }
        val evilItems: List<BlockSkinOption> = entries.filter { it.isEvilShop && !it.isSecret }
        fun fromId(id: String): BlockSkinOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class GameplayMusicTrack(
    val id: String,
    val label: String,
    val cost: Int = 0,
    val description: String = "",
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isSecret: Boolean = false
) {
    Auto("Auto", "AUTO", 0, "Rotates owned tracks."),
    Classic("Classic", "STARFALL", 0, "Original cosmic theme."),
    NeonOrbit("NeonOrbit", "NEON ORBIT", 300, "Drifting starlit pulse."),
    GlassHorizon("GlassHorizon", "GLASS HORIZON", 450, "Airy crystalline zenith."),
    SolarisWaltz("SolarisWaltz", "SOLARIS WALTZ", 550, "Celestial strings & gliding synth."),
    MidnightArcade("MidnightArcade", "MIDNIGHT ARCADE", 650, "Warm synthwave arps."),
    AstralLoFi("AstralLoFi", "ASTRAL LO-FI", 800, "Dreamy chill keys."),
    Hyperdrive808("Hyperdrive808", "HYPERDRIVE", 900, "Fast cyber-electro arcade rush."),
    FolkTypeA("FolkTypeA", "FOLK TYPE-A", 1000, "1861 folk chiptune classic."),
    TetrisAlphaRemix("TetrisAlphaRemix", "Tetris Theme (Alpha Remix)", 1200, "High-energy EDM Korobeiniki remix."),
    VoidProtocol("VoidProtocol", "VOID PROTOCOL", 0, "Dark Phrygian synthwave.", isEvilShop = true, quantumCost = 55),
    CrimsonPulse("CrimsonPulse", "CRIMSON PULSE", 0, "Driving industrial pulse.", isEvilShop = true, quantumCost = 85),
    ObsidianFugue("ObsidianFugue", "OBSIDIAN FUGUE", 0, "Dark baroque harpsichord trap.", isEvilShop = true, quantumCost = 105),
    Tetris99("Tetris99", "Tetris 99", 0, "Frantic battle techno Korobeiniki.", isEvilShop = true, quantumCost = 120),
    Glitched("Glitched", "Gl1tch3d", 0, "Stuttered glitch-hop Korobeiniki remix.", isSecret = true);

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val shopTracks: List<GameplayMusicTrack> = entries.filter { it != Auto && !it.isSecret }
        val cosmicShopTracks: List<GameplayMusicTrack> = entries.filter { it != Auto && !it.isEvilShop && !it.isSecret }
        val evilItems: List<GameplayMusicTrack> = entries.filter { it.isEvilShop && !it.isSecret }
        fun fromId(id: String): GameplayMusicTrack =
            entries.firstOrNull { it.id == id } ?: Auto
    }
}

enum class BlockSfxPackOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isSecret: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Crisp default taps."),
    Crystal("Crystal", "CRYSTAL", 250, "Glassy bell chimes."),
    Retro8Bit("Retro8Bit", "8-BIT", 400, "Arcade square bleeps."),
    SoftPluck("SoftPluck", "SOFT PLUCK", 550, "Warm wooden marimba."),
    ArcadeLaser("ArcadeLaser", "LASER ARCADE", 700, "Crisp photon phaser sweeps."),
    CosmicSynth("CosmicSynth", "SYNTH", 800, "Lush FM sci-fi bursts."),
    Pocket89("Pocket89", "TYPE-A CHIP", 950, "1989 handheld PSG sounds."),
    CelestialHarp("CelestialHarp", "STAR HARP", 1050, "Plucked crystal harp chords."),
    VoidCrack("VoidCrack", "VOID CRACK", 0, "Sub-bass rift crackle.", isEvilShop = true, quantumCost = 45),
    QuantumPulse("QuantumPulse", "QUANTUM PULSE", 0, "Phase-shifted resonance.", isEvilShop = true, quantumCost = 70),
    AbyssalChoir("AbyssalChoir", "ABYSS CHOIR", 0, "Dark bell & sub-bass resonance.", isEvilShop = true, quantumCost = 95),
    Glitched("Glitched", "Gl1tch3d", 0, "Bitcrushed stutter bleeps & burst.", isSecret = true);

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<BlockSfxPackOption> = entries.filter { !it.isEvilShop && !it.isSecret }
        val evilItems: List<BlockSfxPackOption> = entries.filter { it.isEvilShop && !it.isSecret }
        fun fromId(id: String): BlockSfxPackOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class ClearFxOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isSecret: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Clean row flash."),
    Starburst("Starburst", "STARBURST", 350, "Golden stardust sparks."),
    PrismWave("PrismWave", "PRISM WAVE", 600, "Sweeping light ribbon."),
    MeteorShower("MeteorShower", "METEORS", 750, "Streaking comet trails."),
    SupernovaRing("SupernovaRing", "SUPERNOVA", 900, "Expanding energy rings."),
    RetroBlink("RetroBlink", "4-LINE BLINK", 1100, "Classic 1989 line flash."),
    VoidShatter(
        id = "VoidShatter",
        displayName = "VOID SHATTER",
        cost = 0,
        description = "Crimson-cyan rift collapse.",
        isEvilShop = true,
        quantumCost = 45
    ),
    GlitchCollapse(
        id = "GlitchCollapse",
        displayName = "GLITCH COLLAPSE",
        cost = 0,
        description = "RGB scanline tear.",
        isEvilShop = true,
        quantumCost = 75
    ),
    SingularityImplosion(
        id = "SingularityImplosion",
        displayName = "IMPLOSION",
        cost = 0,
        description = "Dark vortex rings collapse inward.",
        isEvilShop = true,
        quantumCost = 95
    ),
    Glitched(
        id = "Glitched",
        displayName = "Gl1tch3d",
        cost = 0,
        description = "Pixel buffer corruption & slice tear.",
        isSecret = true
    );

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<ClearFxOption> = entries.filter { !it.isEvilShop && !it.isSecret }
        val evilItems: List<ClearFxOption> = entries.filter { it.isEvilShop && !it.isSecret }
        fun fromId(id: String): ClearFxOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class GhostStyleOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0
) {
    Classic("Classic", "CLASSIC", 0, "Outline & crosshair."),
    DottedHalo("DottedHalo", "DOTTED", 200, "Dashed landing halo."),
    NeonFrame("NeonFrame", "NEON FRAME", 350, "Glowing corner brackets."),
    PulseBeam("PulseBeam", "PULSE BEAM", 450, "Laser target brackets."),
    SolidTint("SolidTint", "TINTED", 500, "Soft solid silhouette."),
    Matrix89("Matrix89", "LCD GRID", 600, "Dot-matrix pixel outline."),
    PhantomRift(
        id = "PhantomRift",
        displayName = "PHANTOM RIFT",
        cost = 0,
        description = "Glitched crimson hologram.",
        isEvilShop = true,
        quantumCost = 30
    ),
    NullEcho(
        id = "NullEcho",
        displayName = "NULL ECHO",
        cost = 0,
        description = "Flickering wireframe void.",
        isEvilShop = true,
        quantumCost = 55
    ),
    RuneLock(
        id = "RuneLock",
        displayName = "RUNE LOCK",
        cost = 0,
        description = "Crimson diamond rune target.",
        isEvilShop = true,
        quantumCost = 70
    );

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<GhostStyleOption> = entries.filter { !it.isEvilShop }
        val evilItems: List<GhostStyleOption> = entries.filter { it.isEvilShop }
        fun fromId(id: String): GhostStyleOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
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
    AchievementDef("darkVaultUnlock", "Shatter the Veil", "Reveal the Evil Twin Shopkeeper.", isSecret = true),
    AchievementDef("evilCustomer", "Deal With the Rift", "Buy an item using Quantum Dust.", isSecret = true),
    AchievementDef("shopPester", "Are You Buying?", "Tap the shopkeeper 25 times."),
    AchievementDef("tetriminoSeven", "Seven Pieces, One Secret", "Tap the STARFALL logo 7 times to unlock Gl1tch3d.", isSecret = true)
)

data class SaveData(
    val highScore: Int = 0,
    val totalLines: Int = 0,
    val bestCombo: Int = 0,
    val stardust: Int = 0,
    val quantumDust: Int = 0,
    val gameMode: String = GameMode.CASUAL.id,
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
    val ownedMusicTracks: List<String> = listOf(GameplayMusicTrack.Classic.id),
    val blockSfxPack: String = BlockSfxPackOption.Classic.id,
    val ownedBlockSfxPacks: List<String> = listOf(BlockSfxPackOption.Classic.id),
    val clearFx: String = ClearFxOption.Classic.id,
    val ownedClearFx: List<String> = listOf(ClearFxOption.Classic.id),
    val ghostStyle: String = GhostStyleOption.Classic.id,
    val ownedGhostStyles: List<String> = listOf(GhostStyleOption.Classic.id),
    val hasCustomBlockImage: Boolean = false,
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
    val score: Int = 0,
    val level: Int = 1,
    val lines: Int = 0,
    val combo: Int = 0,
    val backToBack: Boolean = false,
    val lastActionBadge: String? = null,
    val quantumDustEarnedThisRun: Int = 0,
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
    data object EvilShop : StarfallRoute("evil_shop")
    data object Inventory : StarfallRoute("inventory")
    data object Settings : StarfallRoute("settings")
    data object HighScores : StarfallRoute("highscores")
    data object Achievements : StarfallRoute("achievements")
}
