package com.example.model

import androidx.compose.ui.graphics.Color

enum class ShopTab(val id: String, val label: String) {
    SKINS("skins", "SKINS"),
    GHOST("ghost", "GHOST PIECE"),
    CLEAR_FX("clear_fx", "LINE CLEAR FX"),
    MUSIC("music", "MUSIC"),
    THEMES("themes", "INTERFACES"),
    SFX("sfx", "SFX"),
    CHARACTER("character", "CHARACTER ITEMS");

    companion object {
        fun fromId(id: String): ShopTab = when (id) {
            "more", "character" -> CHARACTER
            else -> entries.firstOrNull { it.id == id } ?: SKINS
        }
    }
}

enum class StarfallThemeOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val starColor: Color,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isSecret: Boolean = false,
    val isCombinedShop: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Clean cosmic void.", Color.White),
    Nebula("Nebula", "NEBULA", 250, "Starry blurple sky.", Color(0xFFFFEC8B)),
    Supernova("Supernova", "SUPERNOVA", 600, "Reds, greens & blues.", Color(0xFF9BFFCE)),
    Void("Void", "VOID", 1000, "Deep purple abyss.", Color(0xFFD9A6FF)),
    AuroraBorealis("AuroraBorealis", "AURORA", 1250, "Emerald northern lights.", Color(0xFF9BFFDD)),
    Starlight("Starlight", "STARLIGHT", 1600, "Soft dawn horizon.", Color(0xFFCDEEFF)),
    Handheld89("Handheld89", "DOT MATRIX '89", 1800, "Olive handheld LCD grid.", Color(0xFF9BBC0F)),
    SolarFlare("SolarFlare", "SOLAR FLARE", 2100, "Molten amber corona.", Color(0xFFFFD56B)),
    CelestialSanctum("CelestialSanctum", "SANCTUM", 2400, "Astral temple star-vault.", Color(0xFFB5E3FF)),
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
    DarkNova(
        id = "DarkNova",
        displayName = "DARK NOVA",
        cost = 0,
        description = "Imploding ember horizon.",
        starColor = Color(0xFFFF9040),
        isEvilShop = true,
        quantumCost = 140
    ),
    TwinHarmony(
        id = "TwinHarmony",
        displayName = "DUALITY",
        cost = 1800,
        description = "Starlight & rift united.",
        starColor = Color(0xFFFFD777),
        quantumCost = 65,
        isCombinedShop = true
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
        val cosmicItems: List<StarfallThemeOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<StarfallThemeOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<StarfallThemeOption> = entries.filter { it.isCombinedShop }
        fun fromId(id: String): StarfallThemeOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class BlockSkinOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isSecret: Boolean = false,
    val isCombinedShop: Boolean = false,
    val supportsCustomImage: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Beveled cosmic gems."),
    NeonWire("NeonWire", "NEON WIRE", 250, "Hollow glowing outlines."),
    CrystalGem("CrystalGem", "CRYSTAL", 450, "Faceted prism diamonds."),
    RetroPixel("RetroPixel", "8-BIT", 650, "Crisp arcade squares."),
    PastelCandy("PastelCandy", "PASTEL", 850, "Soft glossy macarons."),
    PlasmaCore("PlasmaCore", "PLASMA CORE", 950, "Radiant energy orb cores."),
    Jelly("Jelly", "JELLY", 1100, "Squishy translucent jiggle physics."),
    SolarGold("SolarGold", "SOLAR GOLD", 1200, "Gilded amber trim."),
    HoloMatrix("HoloMatrix", "HOLOGRAM", 1350, "Translucent scanline glass."),
    TetroClassic("TetroClassic", "TETRO '89", 1500, "Classic 1989 LCD blocks."),
    StardustWeave("StardustWeave", "STAR WEAVE", 1650, "Custom-image ready astral mosaic.", supportsCustomImage = true),
    AbyssalShard(
        id = "AbyssalShard",
        displayName = "ABYSSAL",
        cost = 0,
        description = "Cracked crimson obsidian.",
        isEvilShop = true,
        quantumCost = 35
    ),
    BlockOfCreation(
        id = "BlockOfCreation",
        displayName = "BLOCK OF CREATION",
        cost = 0,
        description = "Prism of origin. Projects your custom art onto blocks.",
        isEvilShop = true,
        quantumCost = 45,
        supportsCustomImage = true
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
    TwinFlame(
        id = "TwinFlame",
        displayName = "TWIN FLAME",
        cost = 1400,
        description = "Gold & crimson dual-core prisms.",
        quantumCost = 55,
        isCombinedShop = true,
        supportsCustomImage = true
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
        val cosmicItems: List<BlockSkinOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<BlockSkinOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<BlockSkinOption> = entries.filter { it.isCombinedShop }
        fun fromId(id: String): BlockSkinOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class BlockTextureOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isCombinedShop: Boolean = false,
    val isSecret: Boolean = false,
    val supportsCustomImage: Boolean = true
) {
    None("None", "SMOOTH CORE", 0, "Clean un-textured finish.", supportsCustomImage = false),
    BrushedMetal("BrushedMetal", "STAR STEEL", 300, "Fine diagonal metallic grain."),
    NebulaDust("NebulaDust", "NEBULA FLECK", 550, "Twinkling stardust speckle glaze."),
    CrystalFacet("CrystalFacet", "PRISM ETCH", 800, "Geometric light refraction lines."),
    CircuitEtch("CircuitEtch", "ASTRAL CIRCUIT", 1050, "Glowing cosmic trace filigree."),
    ObsidianGrain("ObsidianGrain", "OBSIDIAN VEIN", 0, "Dark fractured magma veining.", isEvilShop = true, quantumCost = 35),
    VoidRune("VoidRune", "VOID GLYPHS", 0, "Etched sigils across each tile.", isEvilShop = true, quantumCost = 60),
    TwinGlyph("TwinGlyph", "CONVERGENCE WEAVE", 1200, "United star-rift crest texture.", quantumCost = 45, isCombinedShop = true),
    Glitched("Glitched", "Gl1tch3d", 0, "Corrupted scanline noise grain.", isSecret = true);

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<BlockTextureOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<BlockTextureOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<BlockTextureOption> = entries.filter { it.isCombinedShop }
        fun fromId(id: String): BlockTextureOption =
            entries.firstOrNull { it.id == id } ?: None
    }
}

enum class ParticleStyleOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isCombinedShop: Boolean = false,
    val isSecret: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Clean impact sparks."),
    StarDust("StarDust", "STAR DUST", 350, "Floating golden star motes."),
    CometTrail("CometTrail", "COMET PLUME", 650, "Streaking luminous tail embers."),
    PrismSpark("PrismSpark", "PRISM SHARDS", 900, "Faceted rainbow flecks."),
    VoidAsh("VoidAsh", "VOID ASH", 0, "Rising crimson-black embers.", isEvilShop = true, quantumCost = 40),
    QuantumBits("QuantumBits", "QUANTUM BITS", 0, "Digital cyan diamond sparks.", isEvilShop = true, quantumCost = 65),
    TwinSupernova("TwinSupernova", "TWIN FLARE", 1100, "Gold & cyan orbital motes.", quantumCost = 45, isCombinedShop = true),
    Glitched("Glitched", "Gl1tch3d", 0, "RGB glitch pixel scatter.", isSecret = true);

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<ParticleStyleOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<ParticleStyleOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<ParticleStyleOption> = entries.filter { it.isCombinedShop }
        fun fromId(id: String): ParticleStyleOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class UiBorderOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val accentColor: Color,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isCombinedShop: Boolean = false,
    val isSecret: Boolean = false
) {
    Classic("Classic", "COSMIC FRAME", 0, "Clean violet star-frame.", Color(0xFF8F68FF)),
    StarlightFiligree("StarlightFiligree", "STAR FILIGREE", 450, "Gilded corner star trim.", Color(0xFFFFE15B)),
    NeonCircuit("NeonCircuit", "NEON MATRIX", 750, "Sharp electric cyan bezel.", Color(0xFF51D9FF)),
    CrimsonRunes("CrimsonRunes", "CRIMSON RUNES", 0, "Jagged blood-rift casing.", Color(0xFFFF3366), isEvilShop = true, quantumCost = 40),
    ObsidianEdge("ObsidianEdge", "OBSIDIAN EDGE", 0, "Heavy abyssal monolith frame.", Color(0xFF00E5FF), isEvilShop = true, quantumCost = 65),
    TwinConvergence("TwinConvergence", "TWIN SEAL", 1000, "Dual celestial-void border.", Color(0xFFFFC95C), quantumCost = 40, isCombinedShop = true),
    Glitched("Glitched", "Gl1tch3d", 0, "Phase-tearing RGB border.", Color(0xFF00F0FF), isSecret = true);

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<UiBorderOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<UiBorderOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<UiBorderOption> = entries.filter { it.isCombinedShop }
        fun fromId(id: String): UiBorderOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class UiButtonOption(
    val id: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val isEvilShop: Boolean = false,
    val quantumCost: Int = 0,
    val isCombinedShop: Boolean = false,
    val isSecret: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Standard cosmic bevel."),
    SolarPlate("SolarPlate", "SOLAR PLATE", 400, "Gilded warm brass deck keys."),
    PrismGlass("PrismGlass", "PRISM GLASS", 700, "Translucent frosted crystal keys."),
    VoidEdge("VoidEdge", "VOID EDGE", 0, "Dark crimson-core arcade keys.", isEvilShop = true, quantumCost = 40),
    QuantumTouch("QuantumTouch", "QUANTUM PAD", 0, "Cyan-trimmed cyber keycaps.", isEvilShop = true, quantumCost = 65),
    TwinFacet("TwinFacet", "TWIN FACET", 950, "United star-rift dual deck.", quantumCost = 40, isCombinedShop = true),
    Glitched("Glitched", "Gl1tch3d", 0, "RGB chromatic shift buttons.", isSecret = true);

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<UiButtonOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<UiButtonOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<UiButtonOption> = entries.filter { it.isCombinedShop }
        fun fromId(id: String): UiButtonOption =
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
    val isSecret: Boolean = false,
    val isCombinedShop: Boolean = false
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
        val shopTracks: List<GameplayMusicTrack> = entries.filter { it != Auto && !it.isSecret && !it.isCombinedShop }
        val cosmicShopTracks: List<GameplayMusicTrack> = entries.filter { it != Auto && !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<GameplayMusicTrack> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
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
    val isSecret: Boolean = false,
    val isCombinedShop: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Clean row flash."),
    Starburst("Starburst", "STARBURST", 350, "Golden stardust sparks."),
    PrismWave("PrismWave", "PRISM WAVE", 600, "Sweeping light ribbon."),
    MeteorShower("MeteorShower", "METEORS", 750, "Streaking comet trails."),
    SupernovaRing("SupernovaRing", "SUPERNOVA", 900, "Expanding energy rings."),
    RetroBlink("RetroBlink", "4-LINE BLINK", 1100, "Classic 1989 line flash."),
    StardustCascade("StardustCascade", "STAR CASCADE", 1300, "Orbiting starlight sweeping wave."),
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
    CrimsonEclipse(
        id = "CrimsonEclipse",
        displayName = "CRIMSON ECLIPSE",
        cost = 0,
        description = "Corona flare slices across cleared rows.",
        isEvilShop = true,
        quantumCost = 110
    ),
    ConvergenceBurst(
        id = "ConvergenceBurst",
        displayName = "CONVERGENCE",
        cost = 1350,
        description = "Dual celestial-void shockwave.",
        quantumCost = 55,
        isCombinedShop = true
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
        val cosmicItems: List<ClearFxOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<ClearFxOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<ClearFxOption> = entries.filter { it.isCombinedShop }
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
    val quantumCost: Int = 0,
    val isSecret: Boolean = false,
    val isCombinedShop: Boolean = false
) {
    Classic("Classic", "CLASSIC", 0, "Outline & crosshair."),
    DottedHalo("DottedHalo", "DOTTED", 200, "Dashed landing halo."),
    NeonFrame("NeonFrame", "NEON FRAME", 350, "Glowing corner brackets."),
    PulseBeam("PulseBeam", "PULSE BEAM", 450, "Laser target brackets."),
    SolidTint("SolidTint", "TINTED", 500, "Soft solid silhouette."),
    Matrix89("Matrix89", "LCD GRID", 600, "Dot-matrix pixel outline."),
    StarlightOutline("StarlightOutline", "STAR OUTLINE", 750, "Twinkling gold star-corner sight."),
    PrismShimmer("PrismShimmer", "PRISM TRACE", 900, "Chromatic refractive silhouette."),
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
    ),
    VoidPulse(
        id = "VoidPulse",
        displayName = "VOID PULSE",
        cost = 0,
        description = "Breathing obsidian-cyan target.",
        isEvilShop = true,
        quantumCost = 85
    ),
    TwinPhase(
        id = "TwinPhase",
        displayName = "TWIN PHASE",
        cost = 850,
        description = "Synchronized gold & cyan sight.",
        quantumCost = 35,
        isCombinedShop = true
    ),
    Glitched(
        id = "Glitched",
        displayName = "Gl1tch3d",
        cost = 0,
        description = "Jittering RGB buffer silhouette.",
        isSecret = true
    );

    companion object {
        val validIds: Set<String> = entries.map { it.id }.toSet()
        val cosmicItems: List<GhostStyleOption> = entries.filter { !it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val evilItems: List<GhostStyleOption> = entries.filter { it.isEvilShop && !it.isSecret && !it.isCombinedShop }
        val combinedItems: List<GhostStyleOption> = entries.filter { it.isCombinedShop }
        fun fromId(id: String): GhostStyleOption =
            entries.firstOrNull { it.id == id } ?: Classic
    }
}

enum class CharacterItemSlot(val id: String, val label: String) {
    HEAD("head", "HEAD"),
    FACE("face", "EYES / FACE"),
    HAIR("hair", "HAIR / HORNS"),
    OUTFIT("outfit", "OUTFIT"),
    ACCESSORY("accessory", "ACCESSORY"),
    MATERIAL("material", "FINISH")
}

data class CharacterItemDef(
    val id: String,
    val slot: CharacterItemSlot,
    val displayName: String,
    val description: String,
    val cost: Int = 0,
    val quantumCost: Int = 0,
    val isEvilShop: Boolean = false,
    val isCombinedShop: Boolean = false,
    val isSecret: Boolean = false,
    val isStarter: Boolean = false
) {
    val previewColor: Color
        get() = when {
            isSecret -> Color(0xFF00F0FF)
            isCombinedShop -> Color(0xFF00E5FF)
            isEvilShop -> when (slot) {
                CharacterItemSlot.HEAD -> Color(0xFFFF3366)
                CharacterItemSlot.FACE -> Color(0xFFFF1744)
                CharacterItemSlot.HAIR -> Color(0xFFBD67FF)
                CharacterItemSlot.OUTFIT -> Color(0xFF7B0E3F)
                CharacterItemSlot.ACCESSORY -> Color(0xFFD61349)
                CharacterItemSlot.MATERIAL -> Color(0xFF2D0A1B)
            }
            isStarter -> when (slot) {
                CharacterItemSlot.HEAD -> Color(0xFF7C8CFF)
                CharacterItemSlot.FACE -> Color(0xFF60D6FF)
                CharacterItemSlot.HAIR -> Color(0xFFA078FF)
                CharacterItemSlot.OUTFIT -> Color(0xFF5A4BA8)
                CharacterItemSlot.ACCESSORY -> Color(0xFF49426A)
                CharacterItemSlot.MATERIAL -> Color(0xFF6D678A)
            }
            else -> when (slot) {
                CharacterItemSlot.HEAD -> Color(0xFFFFD54F)
                CharacterItemSlot.FACE -> Color(0xFF64E6FF)
                CharacterItemSlot.HAIR -> Color(0xFFC074FF)
                CharacterItemSlot.OUTFIT -> Color(0xFF8F68FF)
                CharacterItemSlot.ACCESSORY -> Color(0xFFFFE15B)
                CharacterItemSlot.MATERIAL -> Color(0xFFFFB74D)
            }
        }
}

val STARFALL_CHARACTER_ITEMS: List<CharacterItemDef> = listOf(
    // Starters (free)
    CharacterItemDef("head_pilot", CharacterItemSlot.HEAD, "ASTRAL VISOR", "Standard star-pilot helm.", isStarter = true),
    CharacterItemDef("face_determined", CharacterItemSlot.FACE, "STARGAZER", "Focused cosmic eyes.", isStarter = true),
    CharacterItemDef("hair_classic", CharacterItemSlot.HAIR, "COMET SWEEP", "Zero-G swept crest.", isStarter = true),
    CharacterItemDef("outfit_cadet", CharacterItemSlot.OUTFIT, "CADET FLIGHT", "Standard violet flight tunic.", isStarter = true),
    CharacterItemDef("acc_none", CharacterItemSlot.ACCESSORY, "NONE", "Clean shoulder silhouette.", isStarter = true),
    CharacterItemDef("mat_matte", CharacterItemSlot.MATERIAL, "MATTE WEAVE", "Clean soft fabric shader.", isStarter = true),

    // Cosmic Shop items
    CharacterItemDef("head_crown", CharacterItemSlot.HEAD, "SOLAR CIRCLET", "Golden orbit crown.", cost = 500),
    CharacterItemDef("head_halo_band", CharacterItemSlot.HEAD, "STARLIGHT DIADEM", "Floating starlight band with luminous gem.", cost = 650),
    CharacterItemDef("face_starry", CharacterItemSlot.FACE, "SUPERNOVA EYES", "Starburst irises.", cost = 450),
    CharacterItemDef("face_glasses", CharacterItemSlot.FACE, "CYNDYR'S SPECS", "Golden half-rim astral spectacles.", cost = 520),
    CharacterItemDef("hair_nebula", CharacterItemSlot.HAIR, "NEBULA MANE", "Glowing layered astral locks.", cost = 600),
    CharacterItemDef("hair_braids", CharacterItemSlot.HAIR, "ORBITAL BRAIDS", "Zero-G braided star-ribbons.", cost = 680),
    CharacterItemDef("outfit_sovereign", CharacterItemSlot.OUTFIT, "STAR SOVEREIGN", "High-collar cosmic cloak.", cost = 950),
    CharacterItemDef("acc_halo", CharacterItemSlot.ACCESSORY, "ORBITAL RING", "Spinning astrolabe back-ring.", cost = 1100),
    CharacterItemDef("acc_cape", CharacterItemSlot.ACCESSORY, "ASTRAL MANTLE", "Flowing constellation shoulder cape.", cost = 900),
    CharacterItemDef("mat_gilded", CharacterItemSlot.MATERIAL, "SOLAR FOIL", "Metallic gold edge highlights.", cost = 750),
    CharacterItemDef("mat_prism", CharacterItemSlot.MATERIAL, "PRISM SHEEN", "Iridescent cyan-gold shimmer rim.", cost = 820),

    // Dark Vault items
    CharacterItemDef("head_horns", CharacterItemSlot.HEAD, "RIFT HORNS", "Swept obsidian dragon horns.", isEvilShop = true, quantumCost = 40),
    CharacterItemDef("head_mask", CharacterItemSlot.HEAD, "RIFT HALF-MASK", "Obsidian visor etched with crimson runes.", isEvilShop = true, quantumCost = 50),
    CharacterItemDef("face_slit", CharacterItemSlot.FACE, "ABYSS SLIT", "Piercing crimson dragon gaze.", isEvilShop = true, quantumCost = 45),
    CharacterItemDef("face_eclipse", CharacterItemSlot.FACE, "ECLIPSE GAZE", "Ringed black-hole irises with cyan corona.", isEvilShop = true, quantumCost = 55),
    CharacterItemDef("hair_spikes", CharacterItemSlot.HAIR, "SHADOW SPIKES", "Jagged quantum-tipped crest.", isEvilShop = true, quantumCost = 55),
    CharacterItemDef("outfit_warden", CharacterItemSlot.OUTFIT, "VOID WARDEN", "Armored crimson-cyan trench coat.", isEvilShop = true, quantumCost = 85),
    CharacterItemDef("outfit_eclipse_coat", CharacterItemSlot.OUTFIT, "ECLIPSE COAT", "Obsidian mantle laced with ember light.", isEvilShop = true, quantumCost = 90),
    CharacterItemDef("acc_wings", CharacterItemSlot.ACCESSORY, "NEKO WINGS", "Spectral crimson shadow wings.", isEvilShop = true, quantumCost = 105),
    CharacterItemDef("acc_shadow_cloak", CharacterItemSlot.ACCESSORY, "SHADOW TENDRILS", "World-swallowing plumes of dark mist.", isEvilShop = true, quantumCost = 95),
    CharacterItemDef("mat_voidglass", CharacterItemSlot.MATERIAL, "VOID PRISM", "Refractive obsidian core finish.", isEvilShop = true, quantumCost = 65),

    // Twin Star Emporium (Combined Shop)
    CharacterItemDef("head_convergence", CharacterItemSlot.HEAD, "TWIN HORNS & CROWN", "Golden halo meets rift horns.", cost = 1400, quantumCost = 55, isCombinedShop = true),
    CharacterItemDef("hair_duality", CharacterItemSlot.HAIR, "TWILIGHT CREST", "Half-gold, half-obsidian twin-star hair.", cost = 1100, quantumCost = 45, isCombinedShop = true),
    CharacterItemDef("outfit_emissary", CharacterItemSlot.OUTFIT, "TWILIGHT EMISSARY", "Ceremonial robe of both brothers.", cost = 1800, quantumCost = 75, isCombinedShop = true),
    CharacterItemDef("acc_twinsat", CharacterItemSlot.ACCESSORY, "TWIN SATELLITES", "Gold & cyan flanking familiars.", cost = 1600, quantumCost = 65, isCombinedShop = true),
    CharacterItemDef("acc_duality_wings", CharacterItemSlot.ACCESSORY, "DUALITY WINGS", "Radiant golden wing & shadow-crimson wing.", cost = 1500, quantumCost = 60, isCombinedShop = true),
    CharacterItemDef("mat_duality", CharacterItemSlot.MATERIAL, "DUALITY AURA", "Split light & shadow energy outline.", cost = 1300, quantumCost = 50, isCombinedShop = true),

    // Secret Gl1tch3d
    CharacterItemDef("face_glitched", CharacterItemSlot.FACE, "GL1TCH3D VISOR", "RGB corrupted data visor.", isSecret = true)
)

data class StarfallCollectionDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val isSecret: Boolean = false,
    val themeId: String,
    val blockSkinId: String,
    val blockTextureId: String,
    val particleStyleId: String,
    val borderStyleId: String,
    val buttonStyleId: String,
    val clearFxId: String,
    val ghostStyleId: String,
    val musicTrackId: String,
    val sfxPackId: String,
    val outfitId: String? = null,
    val faceId: String? = null
)

val STARFALL_COLLECTIONS: List<StarfallCollectionDef> = listOf(
    StarfallCollectionDef(
        id = "gl1tch3d",
        title = "Gl1tch3d Collection",
        subtitle = "Full RGB corruption across board, audio, and visor.",
        accentColor = Color(0xFF00F0FF),
        isSecret = true,
        themeId = StarfallThemeOption.Glitched.id,
        blockSkinId = BlockSkinOption.Glitched.id,
        blockTextureId = BlockTextureOption.Glitched.id,
        particleStyleId = ParticleStyleOption.Glitched.id,
        borderStyleId = UiBorderOption.Glitched.id,
        buttonStyleId = UiButtonOption.Glitched.id,
        clearFxId = ClearFxOption.Glitched.id,
        ghostStyleId = GhostStyleOption.Glitched.id,
        musicTrackId = GameplayMusicTrack.Glitched.id,
        sfxPackId = BlockSfxPackOption.Glitched.id,
        faceId = "face_glitched"
    ),
    StarfallCollectionDef(
        id = "starlight_sovereign",
        title = "Starlight Sovereign",
        subtitle = "Cyndyr's radiant light forged in golden solar majesty.",
        accentColor = Color(0xFFFFE15B),
        themeId = StarfallThemeOption.SolarFlare.id,
        blockSkinId = BlockSkinOption.SolarGold.id,
        blockTextureId = BlockTextureOption.CrystalFacet.id,
        particleStyleId = ParticleStyleOption.PrismSpark.id,
        borderStyleId = UiBorderOption.StarlightFiligree.id,
        buttonStyleId = UiButtonOption.SolarPlate.id,
        clearFxId = ClearFxOption.SupernovaRing.id,
        ghostStyleId = GhostStyleOption.PulseBeam.id,
        musicTrackId = GameplayMusicTrack.SolarisWaltz.id,
        sfxPackId = BlockSfxPackOption.CelestialHarp.id,
        outfitId = "outfit_sovereign"
    ),
    StarfallCollectionDef(
        id = "abyssal_herald",
        title = "Abyssal Herald",
        subtitle = "Dragos's world-swallowing shadows forged in crimson Quantum Dust.",
        accentColor = Color(0xFFFF3366),
        themeId = StarfallThemeOption.CrimsonAbyss.id,
        blockSkinId = BlockSkinOption.AbyssalShard.id,
        blockTextureId = BlockTextureOption.VoidRune.id,
        particleStyleId = ParticleStyleOption.VoidAsh.id,
        borderStyleId = UiBorderOption.CrimsonRunes.id,
        buttonStyleId = UiButtonOption.VoidEdge.id,
        clearFxId = ClearFxOption.VoidShatter.id,
        ghostStyleId = GhostStyleOption.RuneLock.id,
        musicTrackId = GameplayMusicTrack.CrimsonPulse.id,
        sfxPackId = BlockSfxPackOption.AbyssalChoir.id,
        outfitId = "outfit_warden"
    ),
    StarfallCollectionDef(
        id = "twin_convergence",
        title = "Twin Convergence",
        subtitle = "Cyndyr and Dragos's reconciled dual-star loadout in sacred harmony.",
        accentColor = Color(0xFF00E5FF),
        themeId = StarfallThemeOption.TwinHarmony.id,
        blockSkinId = BlockSkinOption.TwinFlame.id,
        blockTextureId = BlockTextureOption.TwinGlyph.id,
        particleStyleId = ParticleStyleOption.TwinSupernova.id,
        borderStyleId = UiBorderOption.TwinConvergence.id,
        buttonStyleId = UiButtonOption.TwinFacet.id,
        clearFxId = ClearFxOption.ConvergenceBurst.id,
        ghostStyleId = GhostStyleOption.TwinPhase.id,
        musicTrackId = GameplayMusicTrack.TetrisAlphaRemix.id,
        sfxPackId = BlockSfxPackOption.QuantumPulse.id,
        outfitId = "outfit_emissary"
    )
)
