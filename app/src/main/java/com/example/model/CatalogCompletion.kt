package com.example.model

object CatalogCompletion {
    private fun cosmicThemes() = StarfallThemeOption.cosmicItems
    private fun cosmicSkins() = BlockSkinOption.cosmicItems
    private fun cosmicTextures() = BlockTextureOption.cosmicItems
    private fun cosmicParticles() = ParticleStyleOption.cosmicItems
    private fun cosmicBorders() = UiBorderOption.cosmicItems
    private fun cosmicButtons() = UiButtonOption.cosmicItems
    private fun cosmicMusic() = GameplayMusicTrack.cosmicShopTracks
    private fun cosmicSfx() = BlockSfxPackOption.cosmicItems
    private fun cosmicClearFx() = ClearFxOption.cosmicItems
    private fun cosmicGhosts() = GhostStyleOption.cosmicItems
    private fun cosmicCharacters() = STARFALL_CHARACTER_ITEMS.filter {
        !it.isEvilShop && !it.isSecret && !it.isCombinedShop
    }

    private fun vaultThemes() = StarfallThemeOption.evilItems
    private fun vaultSkins() = BlockSkinOption.evilItems
    private fun vaultTextures() = BlockTextureOption.evilItems
    private fun vaultParticles() = ParticleStyleOption.evilItems
    private fun vaultBorders() = UiBorderOption.evilItems
    private fun vaultButtons() = UiButtonOption.evilItems
    private fun vaultMusic() = GameplayMusicTrack.evilItems
    private fun vaultSfx() = BlockSfxPackOption.evilItems
    private fun vaultClearFx() = ClearFxOption.evilItems
    private fun vaultGhosts() = GhostStyleOption.evilItems
    private fun vaultCharacters() = STARFALL_CHARACTER_ITEMS.filter {
        it.isEvilShop && !it.isSecret && !it.isCombinedShop
    }

    fun cosmicPurchasableCount(): Int =
        cosmicThemes().count { it.cost > 0 } +
            cosmicSkins().count { it.cost > 0 } +
            cosmicTextures().count { it.cost > 0 } +
            cosmicParticles().count { it.cost > 0 } +
            cosmicBorders().count { it.cost > 0 } +
            cosmicButtons().count { it.cost > 0 } +
            cosmicMusic().count { it.cost > 0 } +
            cosmicSfx().count { it.cost > 0 } +
            cosmicClearFx().count { it.cost > 0 } +
            cosmicGhosts().count { it.cost > 0 } +
            cosmicCharacters().count { !it.isStarter }

    fun cosmicOwnedCount(save: SaveData): Int =
        cosmicThemes().count { it.cost > 0 && it.id in save.ownedThemes } +
            cosmicSkins().count { it.cost > 0 && it.id in save.ownedBlockSkins } +
            cosmicTextures().count { it.cost > 0 && it.id in save.ownedBlockTextures } +
            cosmicParticles().count { it.cost > 0 && it.id in save.ownedParticleStyles } +
            cosmicBorders().count { it.cost > 0 && it.id in save.ownedBorderStyles } +
            cosmicButtons().count { it.cost > 0 && it.id in save.ownedButtonStyles } +
            cosmicMusic().count { it.cost > 0 && it.id in save.ownedMusicTracks } +
            cosmicSfx().count { it.cost > 0 && it.id in save.ownedBlockSfxPacks } +
            cosmicClearFx().count { it.cost > 0 && it.id in save.ownedClearFx } +
            cosmicGhosts().count { it.cost > 0 && it.id in save.ownedGhostStyles } +
            cosmicCharacters().count { !it.isStarter && it.id in save.ownedCharacterItems }

    fun darkVaultPurchasableCount(): Int =
        vaultThemes().size +
            vaultSkins().size +
            vaultTextures().size +
            vaultParticles().size +
            vaultBorders().size +
            vaultButtons().size +
            vaultMusic().size +
            vaultSfx().size +
            vaultClearFx().size +
            vaultGhosts().size +
            vaultCharacters().size

    fun darkVaultOwnedCount(save: SaveData): Int =
        vaultThemes().count { it.id in save.ownedThemes } +
            vaultSkins().count { it.id in save.ownedBlockSkins } +
            vaultTextures().count { it.id in save.ownedBlockTextures } +
            vaultParticles().count { it.id in save.ownedParticleStyles } +
            vaultBorders().count { it.id in save.ownedBorderStyles } +
            vaultButtons().count { it.id in save.ownedButtonStyles } +
            vaultMusic().count { it.id in save.ownedMusicTracks } +
            vaultSfx().count { it.id in save.ownedBlockSfxPacks } +
            vaultClearFx().count { it.id in save.ownedClearFx } +
            vaultGhosts().count { it.id in save.ownedGhostStyles } +
            vaultCharacters().count { it.id in save.ownedCharacterItems }

    fun isCosmicShopComplete(save: SaveData): Boolean =
        cosmicOwnedCount(save) >= cosmicPurchasableCount()

    fun isDarkVaultComplete(save: SaveData): Boolean =
        save.evilShopUnlocked && darkVaultOwnedCount(save) >= darkVaultPurchasableCount()

    fun isBothShopsComplete(save: SaveData): Boolean =
        isCosmicShopComplete(save) && isDarkVaultComplete(save)

    fun missingItemsForCollection(save: SaveData, col: StarfallCollectionDef): List<String> = buildList {
        if (col.themeId !in save.ownedThemes) {
            add(StarfallThemeOption.fromId(col.themeId).displayName)
        }
        if (col.blockSkinId !in save.ownedBlockSkins) {
            add(BlockSkinOption.fromId(col.blockSkinId).displayName)
        }
        if (col.blockTextureId !in save.ownedBlockTextures) {
            add(BlockTextureOption.fromId(col.blockTextureId).displayName)
        }
        if (col.particleStyleId !in save.ownedParticleStyles) {
            add(ParticleStyleOption.fromId(col.particleStyleId).displayName)
        }
        if (col.borderStyleId !in save.ownedBorderStyles) {
            add(UiBorderOption.fromId(col.borderStyleId).displayName)
        }
        if (col.buttonStyleId !in save.ownedButtonStyles) {
            add(UiButtonOption.fromId(col.buttonStyleId).displayName)
        }
        if (col.clearFxId !in save.ownedClearFx) {
            add(ClearFxOption.fromId(col.clearFxId).displayName)
        }
        if (col.ghostStyleId !in save.ownedGhostStyles) {
            add(GhostStyleOption.fromId(col.ghostStyleId).displayName)
        }
        if (col.musicTrackId != GameplayMusicTrack.Auto.id && col.musicTrackId !in save.ownedMusicTracks) {
            add(GameplayMusicTrack.fromId(col.musicTrackId).label)
        }
        if (col.sfxPackId !in save.ownedBlockSfxPacks) {
            add(BlockSfxPackOption.fromId(col.sfxPackId).displayName)
        }
        col.outfitId?.let { oid ->
            if (oid !in save.ownedCharacterItems) {
                add(STARFALL_CHARACTER_ITEMS.firstOrNull { it.id == oid }?.displayName ?: oid)
            }
        }
        col.faceId?.let { fid ->
            if (fid !in save.ownedCharacterItems) {
                add(STARFALL_CHARACTER_ITEMS.firstOrNull { it.id == fid }?.displayName ?: fid)
            }
        }
    }

    fun isCollectionFullyOwned(save: SaveData, col: StarfallCollectionDef): Boolean =
        missingItemsForCollection(save, col).isEmpty()
}
