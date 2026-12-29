package com.example

import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.BossId
import com.example.model.BossSessionState
import com.example.model.CURRENT_SAVE_VERSION
import com.example.model.CatalogCompletion
import com.example.model.ClearFxOption
import com.example.model.GameMode
import com.example.model.GameSessionState
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.HexColorUtils
import com.example.model.LoadoutSnapshot
import com.example.model.ParticleStyleOption
import com.example.model.PieceType
import com.example.model.PlayCategory
import com.example.model.PlayerModelConfig
import com.example.model.STARFALL_ACHIEVEMENTS
import com.example.model.STARFALL_CHARACTER_ITEMS
import com.example.model.STARFALL_COLLECTIONS
import com.example.model.STARFALL_STORY_LEVELS
import com.example.model.SaveData
import com.example.model.StarfallRoute
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.model.isItemOwnedForCreation
import com.example.viewmodel.LoadoutAndShopReducer
import com.example.viewmodel.PurchaseOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreModelsAndContractsTest {

    @Test
    fun playCategoryAndGameMode_lookupAndDefaultsMatchContracts() {
        assertEquals(PlayCategory.FREE_PLAY, PlayCategory.fromId("free_play"))
        assertEquals(PlayCategory.STORY, PlayCategory.fromId("story"))
        assertEquals(PlayCategory.BOSS_RUSH, PlayCategory.fromId("boss_rush"))
        assertEquals(PlayCategory.FREE_PLAY, PlayCategory.fromId("unknown_mode"))

        assertEquals(GameMode.CASUAL, GameMode.fromId("casual"))
        assertEquals(GameMode.VETERAN, GameMode.fromId("veteran"))
        assertEquals(GameMode.CASUAL, GameMode.fromId("invalid"))
        assertTrue(GameMode.CASUAL.allowSoftDrop)
        assertFalse(GameMode.CASUAL.earnsQuantumDust)
        assertFalse(GameMode.VETERAN.allowSoftDrop)
        assertTrue(GameMode.VETERAN.earnsQuantumDust)
    }

    @Test
    fun bossIdAndStoryLevels_coverAllSixBossesAndFifteenChapters() {
        assertEquals(15, STARFALL_STORY_LEVELS.size)
        assertEquals((1..15).toList(), STARFALL_STORY_LEVELS.map { it.level })
        assertTrue(STARFALL_STORY_LEVELS.all { it.linesToClear > 0 && it.chapterTitle.isNotBlank() })

        val storyBosses = STARFALL_STORY_LEVELS.mapNotNull { it.bossAfterLevel }
        assertEquals(BossId.bossRushOrder, storyBosses)
        assertEquals(BossId.entries.toSet(), BossId.bossRushOrder.toSet())
        assertEquals(BossId.CONVERGENCE, STARFALL_STORY_LEVELS.last().bossAfterLevel)

        for (boss in BossId.entries) {
            assertEquals(boss, BossId.fromId(boss.id))
            assertTrue(boss.maxHp > 0)
            assertTrue(boss.attackIntervalMs > 0L)
            assertTrue(boss.stardustReward > 0)
            assertTrue(boss.quantumReward > 0)
        }
        assertNull(BossId.fromId("missing_boss"))

        val defaultBossState = BossSessionState()
        assertFalse(defaultBossState.active)
        assertNull(defaultBossState.bossId)
        assertEquals(100, defaultBossState.playerHp)
        assertEquals(1, defaultBossState.phase)
    }

    @Test
    fun blockCreationContractsAndHexUtils_enforceSlotSupportAndOwnership() {
        assertTrue(BlockCreationSlot.BLOCK_SKIN.supportsCustomImage)
        assertTrue(BlockCreationSlot.BLOCK_TEXTURE.supportsCustomImage)
        val nonImageSlots = BlockCreationSlot.entries.filter {
            it != BlockCreationSlot.BLOCK_SKIN && it != BlockCreationSlot.BLOCK_TEXTURE
        }
        assertEquals(6, nonImageSlots.size)
        assertTrue(nonImageSlots.none { it.supportsCustomImage })

        for (slot in BlockCreationSlot.entries) {
            assertEquals(slot, BlockCreationSlot.fromId(slot.id))
        }
        assertNull(BlockCreationSlot.fromId("nonexistent_slot"))

        val overrideKey = BlockCreationOverride.buildKey(BlockCreationSlot.THEME, StarfallThemeOption.Classic.id)
        assertEquals("theme:Classic", overrideKey)

        val starterSave = SaveData()
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.BLOCK_SKIN, BlockSkinOption.Classic.id))
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.BLOCK_TEXTURE, BlockTextureOption.None.id))
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.THEME, StarfallThemeOption.Classic.id))
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.BORDER, UiBorderOption.Classic.id))
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.BUTTON, UiButtonOption.Classic.id))
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.GHOST_STYLE, GhostStyleOption.Classic.id))
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.CLEAR_FX, ClearFxOption.Classic.id))
        assertTrue(starterSave.isItemOwnedForCreation(BlockCreationSlot.PARTICLE, ParticleStyleOption.Classic.id))
        assertFalse(starterSave.isItemOwnedForCreation(BlockCreationSlot.THEME, StarfallThemeOption.DarkNova.id))

        assertTrue(HexColorUtils.isValidHex("#00ffaa"))
        assertFalse(HexColorUtils.isValidHex("00ffaa"))
        assertEquals("#00FFAA", HexColorUtils.normalizeHex("00ffaa", "#FFFFFF"))
        assertEquals("#FFFFFF", HexColorUtils.normalizeHex("bad", "#ffffff"))
        assertEquals(0xFF123456.toInt(), HexColorUtils.parseColorIntOrNull("#123456"))
        assertNull(HexColorUtils.parseColorIntOrNull("#12345"))
    }

    @Test
    fun playerModelConfigAndCharacterCatalog_defaultsAreValidOwnedStarters() {
        val allIds = STARFALL_CHARACTER_ITEMS.map { it.id }
        assertEquals(allIds.size, allIds.toSet().size)

        val defaults = PlayerModelConfig()
        val defaultSave = SaveData()
        val defaultIds = listOf(
            defaults.headId,
            defaults.faceId,
            defaults.hairId,
            defaults.outfitId,
            defaults.accessoryId,
            defaults.materialId
        )
        for (id in defaultIds) {
            val item = STARFALL_CHARACTER_ITEMS.firstOrNull { it.id == id }
            assertNotNull("Default character item $id must exist", item)
            assertTrue("Default character item $id must be starter", item!!.isStarter)
            assertTrue("Default save must own starter item $id", id in defaultSave.ownedCharacterItems)
        }
        assertTrue(HexColorUtils.isValidHex(defaults.primaryColorHex))
        assertTrue(HexColorUtils.isValidHex(defaults.accentColorHex))
    }

    @Test
    fun loadoutSnapshot_preservesAllTwelveFieldsAcrossCollectionToggle() {
        val col = STARFALL_COLLECTIONS.first { it.id == "starlight_sovereign" }
        val customOutfit = "outfit_warden"
        val customFace = "face_starry"
        val ownedAllSave = SaveData(
            evilShopUnlocked = true,
            theme = StarfallThemeOption.Nebula.id,
            blockSkin = BlockSkinOption.NeonWire.id,
            blockTexture = BlockTextureOption.NebulaDust.id,
            particleStyle = ParticleStyleOption.CometTrail.id,
            borderStyle = UiBorderOption.NeonCircuit.id,
            buttonStyle = UiButtonOption.SolarPlate.id,
            clearFx = ClearFxOption.PrismWave.id,
            ghostStyle = GhostStyleOption.NeonFrame.id,
            musicTrack = GameplayMusicTrack.NeonOrbit.id,
            blockSfxPack = BlockSfxPackOption.Crystal.id,
            ownedThemes = StarfallThemeOption.entries.map { it.id },
            ownedBlockSkins = BlockSkinOption.entries.map { it.id },
            ownedBlockTextures = BlockTextureOption.entries.map { it.id },
            ownedParticleStyles = ParticleStyleOption.entries.map { it.id },
            ownedBorderStyles = UiBorderOption.entries.map { it.id },
            ownedButtonStyles = UiButtonOption.entries.map { it.id },
            ownedMusicTracks = GameplayMusicTrack.shopTracks.map { it.id },
            ownedBlockSfxPacks = BlockSfxPackOption.entries.map { it.id },
            ownedClearFx = ClearFxOption.entries.map { it.id },
            ownedGhostStyles = GhostStyleOption.entries.map { it.id },
            ownedCharacterItems = STARFALL_CHARACTER_ITEMS.map { it.id },
            playerModel = PlayerModelConfig(outfitId = customOutfit, faceId = customFace)
        )

        val equipped = LoadoutAndShopReducer.equipCollection(ownedAllSave, col)
        assertEquals(PurchaseOutcome.EQUIPPED_ALREADY_OWNED, equipped.outcome)
        val snap: LoadoutSnapshot? = equipped.nextSave.preCollectionSnapshot
        assertNotNull(snap)
        assertEquals(customOutfit, snap!!.playerOutfitId)
        assertEquals(customFace, snap.playerFaceId)
        assertEquals(GameplayMusicTrack.NeonOrbit.id, snap.musicTrack)
        assertEquals(col.outfitId, equipped.nextSave.playerModel.outfitId)

        val restored = LoadoutAndShopReducer.unequipCollection(equipped.nextSave)
        assertEquals(StarfallThemeOption.Nebula.id, restored.theme)
        assertEquals(BlockSkinOption.NeonWire.id, restored.blockSkin)
        assertEquals(BlockTextureOption.NebulaDust.id, restored.blockTexture)
        assertEquals(ParticleStyleOption.CometTrail.id, restored.particleStyle)
        assertEquals(UiBorderOption.NeonCircuit.id, restored.borderStyle)
        assertEquals(UiButtonOption.SolarPlate.id, restored.buttonStyle)
        assertEquals(ClearFxOption.PrismWave.id, restored.clearFx)
        assertEquals(GhostStyleOption.NeonFrame.id, restored.ghostStyle)
        assertEquals(GameplayMusicTrack.NeonOrbit.id, restored.musicTrack)
        assertEquals(BlockSfxPackOption.Crystal.id, restored.blockSfxPack)
        assertEquals(customOutfit, restored.playerModel.outfitId)
        assertEquals(customFace, restored.playerModel.faceId)
    }

    @Test
    fun catalogCompletionAndSaveDefaults_trackCountsAndMissingCollectionItems() {
        val defaultSave = SaveData()
        assertEquals(CURRENT_SAVE_VERSION, defaultSave.saveVersion)
        assertTrue(CatalogCompletion.cosmicPurchasableCount() > 0)
        assertTrue(CatalogCompletion.darkVaultPurchasableCount() > 0)
        assertEquals(0, CatalogCompletion.cosmicOwnedCount(defaultSave))
        assertFalse(CatalogCompletion.isDarkVaultComplete(defaultSave))

        val col = STARFALL_COLLECTIONS.first { it.id == "starlight_sovereign" }
        val missing = CatalogCompletion.missingItemsForCollection(defaultSave, col)
        assertEquals(11, missing.size)
        assertFalse(CatalogCompletion.isCollectionFullyOwned(defaultSave, col))
    }

    @Test
    fun starfallModels_pieceRotationsBoardDimensionsAndAchievementUniquenessHold() {
        val board = GameSessionState.emptyBoard()
        assertEquals(BOARD_HEIGHT, board.size)
        assertTrue(board.all { it.size == BOARD_WIDTH && it.all { cell -> cell == null } })

        val piece = ActivePiece(PieceType.T)
        val cw1 = piece.rotatedClockwise()
        assertEquals(1, cw1.rotationIndex)
        assertEquals(0, cw1.rotatedCounterClockwise().rotationIndex)
        assertEquals(piece.matrix, piece.rotatedClockwise().rotatedClockwise().rotatedClockwise().rotatedClockwise().matrix)

        val achKeys = STARFALL_ACHIEVEMENTS.map { it.key }
        assertEquals(achKeys.size, achKeys.toSet().size)
        assertEquals(PurchaseOutcome.entries.size, 4)

        val routeStrings = listOf(
            StarfallRoute.Menu.route,
            StarfallRoute.Game.route,
            StarfallRoute.Shop.route,
            StarfallRoute.EvilShop.route,
            StarfallRoute.Inventory.route,
            StarfallRoute.Settings.route,
            StarfallRoute.HighScores.route,
            StarfallRoute.Achievements.route,
            StarfallRoute.LoreBook.route,
            StarfallRoute.CharacterCreator.route,
            StarfallRoute.StoryTutorial.route
        )
        assertEquals(routeStrings.size, routeStrings.toSet().size)
    }
}
