package com.example.model

enum class BlockCreationSlot(
    val id: String,
    val displayName: String,
    val supportsCustomImage: Boolean = false
) {
    BLOCK_SKIN("block_skin", "Block Skin", supportsCustomImage = true),
    BLOCK_TEXTURE("block_texture", "Block Texture", supportsCustomImage = true),
    THEME("theme", "Theme", supportsCustomImage = false),
    BORDER("border", "Border", supportsCustomImage = false),
    BUTTON("button", "Buttons", supportsCustomImage = false),
    GHOST_STYLE("ghost_style", "Ghost Piece", supportsCustomImage = false),
    CLEAR_FX("clear_fx", "Clear FX", supportsCustomImage = false),
    PARTICLE("particle", "Particles", supportsCustomImage = false);

    companion object {
        fun fromId(id: String): BlockCreationSlot? = entries.firstOrNull { it.id == id }
    }
}

data class BlockCreationOverride(
    val key: String,
    val slot: BlockCreationSlot,
    val itemId: String,
    val customColorHex: String? = null,
    val useCustomImage: Boolean = false,
    val imageScale: Float = 1.0f
) {
    companion object {
        fun buildKey(slot: BlockCreationSlot, itemId: String): String = "${slot.id}:$itemId"
    }
}

object HexColorUtils {
    private val HEX_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

    fun isValidHex(raw: String): Boolean = HEX_REGEX.matches(raw.trim())

    fun normalizeHex(raw: String, fallback: String): String {
        val trimmed = raw.trim().uppercase()
        val withHash = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
        return if (isValidHex(withHash)) withHash else fallback.uppercase()
    }

    fun parseColorIntOrNull(raw: String): Int? {
        val trimmed = raw.trim()
        val withHash = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
        if (!isValidHex(withHash)) return null
        return runCatching {
            val rgb = withHash.substring(1).toInt(16)
            (0xFF shl 24) or rgb
        }.getOrNull()
    }
}

data class PlayerModelConfig(
    val headId: String = "head_pilot",
    val faceId: String = "face_determined",
    val hairId: String = "hair_classic",
    val outfitId: String = "outfit_cadet",
    val accessoryId: String = "acc_none",
    val materialId: String = "mat_matte",
    val primaryColorHex: String = "#8F68FF",
    val accentColorHex: String = "#FFE15B"
)

data class LoadoutSnapshot(
    val theme: String = StarfallThemeOption.Classic.id,
    val blockSkin: String = BlockSkinOption.Classic.id,
    val blockTexture: String = BlockTextureOption.None.id,
    val particleStyle: String = ParticleStyleOption.Classic.id,
    val borderStyle: String = UiBorderOption.Classic.id,
    val buttonStyle: String = UiButtonOption.Classic.id,
    val clearFx: String = ClearFxOption.Classic.id,
    val ghostStyle: String = GhostStyleOption.Classic.id,
    val musicTrack: String = GameplayMusicTrack.Auto.id,
    val blockSfxPack: String = BlockSfxPackOption.Classic.id,
    val playerOutfitId: String = "outfit_cadet",
    val playerFaceId: String = "face_determined"
)

fun SaveData.isItemOwnedForCreation(slot: BlockCreationSlot, itemId: String): Boolean = when (slot) {
    BlockCreationSlot.BLOCK_SKIN -> itemId in ownedBlockSkins
    BlockCreationSlot.BLOCK_TEXTURE -> itemId in ownedBlockTextures
    BlockCreationSlot.THEME -> itemId in ownedThemes
    BlockCreationSlot.BORDER -> itemId in ownedBorderStyles
    BlockCreationSlot.BUTTON -> itemId in ownedButtonStyles
    BlockCreationSlot.GHOST_STYLE -> itemId in ownedGhostStyles
    BlockCreationSlot.CLEAR_FX -> itemId in ownedClearFx
    BlockCreationSlot.PARTICLE -> itemId in ownedParticleStyles
}
