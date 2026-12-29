package com.example.viewmodel

import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.CatalogCompletion
import com.example.model.CharacterItemSlot
import com.example.model.ClearFxOption
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.HexColorUtils
import com.example.model.LoadoutSnapshot
import com.example.model.ParticleStyleOption
import com.example.model.PlayerModelConfig
import com.example.model.SaveData
import com.example.model.StarfallCollectionDef
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.model.isItemOwnedForCreation

enum class PurchaseOutcome {
    PURCHASED,
    EQUIPPED_ALREADY_OWNED,
    INSUFFICIENT_FUNDS,
    INVALID
}

data class SaveMutationResult(
    val nextSave: SaveData,
    val outcome: PurchaseOutcome,
    val newlyUnlockedAchievements: List<String> = emptyList(),
    val triggeredReconciliation: Boolean = false
)

object LoadoutAndShopReducer {

    fun checkReconciliation(
        save: SaveData,
        unlockedOut: MutableList<String>
    ): Pair<SaveData, Boolean> {
        if (save.brothersReconciled) return save to false
        if (!CatalogCompletion.isBothShopsComplete(save)) return save to false

        val ach = save.achievements.toMutableMap()
        if (ach["brothersReconciled"] != true) {
            ach["brothersReconciled"] = true
            unlockedOut.add("brothersReconciled")
        }
        return save.copy(
            brothersReconciled = true,
            achievements = ach
        ) to true
    }

    private fun checkCollectorAchievement(save: SaveData, ach: MutableMap<String, Boolean>, unlocked: MutableList<String>) {
        val totalSkinsAndThemes = (save.ownedThemes + save.ownedBlockSkins).size
        if (totalSkinsAndThemes >= 5 && ach["collector5"] != true) {
            ach["collector5"] = true
            unlocked.add("collector5")
        }
    }

    fun purchaseCosmicOrEquip(
        save: SaveData,
        id: String,
        cost: Int,
        ownedList: List<String>,
        withEquipped: (SaveData) -> SaveData,
        withPurchased: (SaveData, List<String>, Map<String, Boolean>) -> SaveData
    ): SaveMutationResult {
        if (id in ownedList) {
            return SaveMutationResult(
                nextSave = withEquipped(save).copy(activeCollectionId = null),
                outcome = PurchaseOutcome.EQUIPPED_ALREADY_OWNED
            )
        }
        if (cost < 0) return SaveMutationResult(save, PurchaseOutcome.INVALID)
        if (save.stardust < cost) return SaveMutationResult(save, PurchaseOutcome.INSUFFICIENT_FUNDS)

        val unlocked = mutableListOf<String>()
        val ach = save.achievements.toMutableMap()
        if (ach["firstPurchase"] != true) {
            ach["firstPurchase"] = true
            unlocked.add("firstPurchase")
        }
        val nextOwned = (ownedList + id).distinct()
        var next = withPurchased(
            save.copy(stardust = save.stardust - cost, activeCollectionId = null),
            nextOwned,
            ach
        )
        val achAfter = next.achievements.toMutableMap()
        checkCollectorAchievement(next, achAfter, unlocked)
        next = next.copy(achievements = achAfter)
        val (reconciled, triggered) = checkReconciliation(next, unlocked)
        return SaveMutationResult(
            nextSave = reconciled,
            outcome = PurchaseOutcome.PURCHASED,
            newlyUnlockedAchievements = unlocked,
            triggeredReconciliation = triggered
        )
    }

    fun purchaseEvilOrEquip(
        save: SaveData,
        id: String,
        quantumCost: Int,
        ownedList: List<String>,
        withEquipped: (SaveData) -> SaveData,
        withPurchased: (SaveData, List<String>, Map<String, Boolean>) -> SaveData
    ): SaveMutationResult {
        if (!save.evilShopUnlocked) return SaveMutationResult(save, PurchaseOutcome.INVALID)
        if (id in ownedList) {
            return SaveMutationResult(
                nextSave = withEquipped(save).copy(activeCollectionId = null),
                outcome = PurchaseOutcome.EQUIPPED_ALREADY_OWNED
            )
        }
        if (quantumCost < 0) return SaveMutationResult(save, PurchaseOutcome.INVALID)
        if (save.quantumDust < quantumCost) return SaveMutationResult(save, PurchaseOutcome.INSUFFICIENT_FUNDS)

        val unlocked = mutableListOf<String>()
        val ach = save.achievements.toMutableMap()
        if (ach["firstPurchase"] != true) {
            ach["firstPurchase"] = true
            unlocked.add("firstPurchase")
        }
        if (ach["evilCustomer"] != true) {
            ach["evilCustomer"] = true
            unlocked.add("evilCustomer")
        }
        val nextOwned = (ownedList + id).distinct()
        var next = withPurchased(
            save.copy(quantumDust = save.quantumDust - quantumCost, activeCollectionId = null),
            nextOwned,
            ach
        )
        val achAfter = next.achievements.toMutableMap()
        checkCollectorAchievement(next, achAfter, unlocked)
        next = next.copy(achievements = achAfter)
        val (reconciled, triggered) = checkReconciliation(next, unlocked)
        return SaveMutationResult(
            nextSave = reconciled,
            outcome = PurchaseOutcome.PURCHASED,
            newlyUnlockedAchievements = unlocked,
            triggeredReconciliation = triggered
        )
    }

    fun purchaseCombinedOrEquip(
        save: SaveData,
        id: String,
        stardustCost: Int,
        quantumCost: Int,
        ownedList: List<String>,
        withEquipped: (SaveData) -> SaveData,
        withPurchased: (SaveData, List<String>, Map<String, Boolean>) -> SaveData
    ): SaveMutationResult {
        if (!save.brothersReconciled) return SaveMutationResult(save, PurchaseOutcome.INVALID)
        if (id in ownedList) {
            return SaveMutationResult(
                nextSave = withEquipped(save).copy(activeCollectionId = null),
                outcome = PurchaseOutcome.EQUIPPED_ALREADY_OWNED
            )
        }
        if (save.stardust < stardustCost || save.quantumDust < quantumCost) {
            return SaveMutationResult(save, PurchaseOutcome.INSUFFICIENT_FUNDS)
        }

        val unlocked = mutableListOf<String>()
        val ach = save.achievements.toMutableMap()
        if (ach["twinEmporiumBuyer"] != true) {
            ach["twinEmporiumBuyer"] = true
            unlocked.add("twinEmporiumBuyer")
        }
        if (ach["firstPurchase"] != true) {
            ach["firstPurchase"] = true
            unlocked.add("firstPurchase")
        }
        val nextOwned = (ownedList + id).distinct()
        val next = withPurchased(
            save.copy(
                stardust = save.stardust - stardustCost,
                quantumDust = save.quantumDust - quantumCost,
                activeCollectionId = null
            ),
            nextOwned,
            ach
        )
        return SaveMutationResult(
            nextSave = next,
            outcome = PurchaseOutcome.PURCHASED,
            newlyUnlockedAchievements = unlocked
        )
    }

    fun equipCollection(save: SaveData, col: StarfallCollectionDef): SaveMutationResult {
        if (!CatalogCompletion.isCollectionFullyOwned(save, col)) {
            return SaveMutationResult(save, PurchaseOutcome.INVALID)
        }
        val snapshot = save.preCollectionSnapshot ?: LoadoutSnapshot(
            theme = save.theme,
            blockSkin = save.blockSkin,
            blockTexture = save.blockTexture,
            particleStyle = save.particleStyle,
            borderStyle = save.borderStyle,
            buttonStyle = save.buttonStyle,
            clearFx = save.clearFx,
            ghostStyle = save.ghostStyle,
            musicTrack = save.musicTrack,
            blockSfxPack = save.blockSfxPack,
            playerOutfitId = save.playerModel.outfitId,
            playerFaceId = save.playerModel.faceId
        )
        val nextPlayer = save.playerModel.copy(
            outfitId = col.outfitId?.takeIf { it in save.ownedCharacterItems } ?: save.playerModel.outfitId,
            faceId = col.faceId?.takeIf { it in save.ownedCharacterItems } ?: save.playerModel.faceId
        )
        val next = save.copy(
            theme = col.themeId,
            blockSkin = col.blockSkinId,
            blockTexture = col.blockTextureId,
            particleStyle = col.particleStyleId,
            borderStyle = col.borderStyleId,
            buttonStyle = col.buttonStyleId,
            clearFx = col.clearFxId,
            ghostStyle = col.ghostStyleId,
            musicTrack = col.musicTrackId,
            blockSfxPack = col.sfxPackId,
            playerModel = nextPlayer,
            activeCollectionId = col.id,
            preCollectionSnapshot = snapshot
        )
        return SaveMutationResult(next, PurchaseOutcome.EQUIPPED_ALREADY_OWNED)
    }

    fun unequipCollection(save: SaveData): SaveData {
        val snap = save.preCollectionSnapshot
        if (snap == null) return save.copy(activeCollectionId = null)
        return save.copy(
            theme = snap.theme,
            blockSkin = snap.blockSkin,
            blockTexture = snap.blockTexture,
            particleStyle = snap.particleStyle,
            borderStyle = snap.borderStyle,
            buttonStyle = snap.buttonStyle,
            clearFx = snap.clearFx,
            ghostStyle = snap.ghostStyle,
            musicTrack = snap.musicTrack,
            blockSfxPack = snap.blockSfxPack,
            playerModel = save.playerModel.copy(
                outfitId = snap.playerOutfitId,
                faceId = snap.playerFaceId
            ),
            activeCollectionId = null,
            preCollectionSnapshot = null
        )
    }

    fun applyCreationOverride(
        save: SaveData,
        slot: BlockCreationSlot,
        itemId: String,
        hexColor: String?,
        useCustomImage: Boolean,
        imageScale: Float
    ): SaveMutationResult {
        if (!save.isItemOwnedForCreation(slot, itemId)) {
            return SaveMutationResult(save, PurchaseOutcome.INVALID)
        }
        val key = BlockCreationOverride.buildKey(slot, itemId)
        val normalizedHex = hexColor?.takeIf { HexColorUtils.isValidHex(it) }?.uppercase()
        val allowedImage = slot.supportsCustomImage && useCustomImage
        val override = BlockCreationOverride(
            key = key,
            slot = slot,
            itemId = itemId,
            customColorHex = normalizedHex,
            useCustomImage = allowedImage,
            imageScale = imageScale.coerceIn(0.5f, 2.0f)
        )
        val nextOverrides = save.creationOverrides + (key to override)
        val unlocked = mutableListOf<String>()
        val ach = save.achievements.toMutableMap()
        if (ach["blockOfCreationArtist"] != true) {
            ach["blockOfCreationArtist"] = true
            unlocked.add("blockOfCreationArtist")
        }
        val next = save.copy(
            creationOverrides = nextOverrides,
            hasCustomBlockImage = save.hasCustomBlockImage || nextOverrides.values.any { it.useCustomImage },
            achievements = ach
        )
        return SaveMutationResult(next, PurchaseOutcome.PURCHASED, unlocked)
    }

    fun restoreCreationDefault(
        save: SaveData,
        slot: BlockCreationSlot,
        itemId: String
    ): SaveData {
        val key = BlockCreationOverride.buildKey(slot, itemId)
        val nextOverrides = save.creationOverrides - key
        return save.copy(
            creationOverrides = nextOverrides,
            hasCustomBlockImage = nextOverrides.values.any { it.useCustomImage }
        )
    }

    fun grantGlitchedBundle(save: SaveData): Pair<SaveData, List<String>> {
        val unlocked = mutableListOf<String>()
        val ach = save.achievements.toMutableMap()
        if (ach["tetriminoSeven"] != true) {
            ach["tetriminoSeven"] = true
            unlocked.add("tetriminoSeven")
        }
        val next = save.copy(
            ownedThemes = (save.ownedThemes + StarfallThemeOption.Glitched.id).distinct(),
            ownedBlockSkins = (save.ownedBlockSkins + BlockSkinOption.Glitched.id).distinct(),
            ownedBlockTextures = (save.ownedBlockTextures + BlockTextureOption.Glitched.id).distinct(),
            ownedParticleStyles = (save.ownedParticleStyles + ParticleStyleOption.Glitched.id).distinct(),
            ownedBorderStyles = (save.ownedBorderStyles + UiBorderOption.Glitched.id).distinct(),
            ownedButtonStyles = (save.ownedButtonStyles + UiButtonOption.Glitched.id).distinct(),
            ownedClearFx = (save.ownedClearFx + ClearFxOption.Glitched.id).distinct(),
            ownedGhostStyles = (save.ownedGhostStyles + GhostStyleOption.Glitched.id).distinct(),
            ownedMusicTracks = (save.ownedMusicTracks + GameplayMusicTrack.Glitched.id).distinct(),
            ownedBlockSfxPacks = (save.ownedBlockSfxPacks + BlockSfxPackOption.Glitched.id).distinct(),
            ownedCharacterItems = (save.ownedCharacterItems + "face_glitched").distinct(),
            theme = StarfallThemeOption.Glitched.id,
            blockSkin = BlockSkinOption.Glitched.id,
            blockTexture = BlockTextureOption.Glitched.id,
            particleStyle = ParticleStyleOption.Glitched.id,
            borderStyle = UiBorderOption.Glitched.id,
            buttonStyle = UiButtonOption.Glitched.id,
            clearFx = ClearFxOption.Glitched.id,
            ghostStyle = GhostStyleOption.Glitched.id,
            musicTrack = GameplayMusicTrack.Glitched.id,
            blockSfxPack = BlockSfxPackOption.Glitched.id,
            playerModel = save.playerModel.copy(faceId = "face_glitched"),
            achievements = ach
        )
        return next to unlocked
    }

    fun resetPlayerModelSlot(save: SaveData, slot: CharacterItemSlot): SaveData {
        val def = PlayerModelConfig()
        val updated = when (slot) {
            CharacterItemSlot.HEAD -> save.playerModel.copy(headId = def.headId)
            CharacterItemSlot.FACE -> save.playerModel.copy(faceId = def.faceId)
            CharacterItemSlot.HAIR -> save.playerModel.copy(hairId = def.hairId)
            CharacterItemSlot.OUTFIT -> save.playerModel.copy(outfitId = def.outfitId)
            CharacterItemSlot.ACCESSORY -> save.playerModel.copy(accessoryId = def.accessoryId)
            CharacterItemSlot.MATERIAL -> save.playerModel.copy(materialId = def.materialId)
        }
        return save.copy(playerModel = updated)
    }
}
