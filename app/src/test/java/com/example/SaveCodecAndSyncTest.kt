package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.PlayGamesCloudManager
import com.example.data.SaveCodec
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.BossId
import com.example.model.CURRENT_SAVE_VERSION
import com.example.model.LoadoutSnapshot
import com.example.model.PlayerModelConfig
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
import com.example.viewmodel.CustomImageStore
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SaveCodecAndSyncTest {

    @Test
    fun migrateV2Save_preservesStatsAndCreatesLegacyBlockOverride() {
        val v2Json = JSONObject().apply {
            put("highScore", 42500)
            put("totalLines", 310)
            put("bestCombo", 7)
            put("stardust", 1850)
            put("quantumDust", 45)
            put("gameMode", "veteran")
            put("theme", StarfallThemeOption.Nebula.id)
            put("ownedThemes", JSONArray(listOf(StarfallThemeOption.Classic.id, StarfallThemeOption.Nebula.id)))
            put("ownedBlockSkins", JSONArray(listOf(BlockSkinOption.Classic.id, BlockSkinOption.BlockOfCreation.id)))
            put("hasCustomBlockImage", true)
            put("evilShopUnlocked", true)
            put("achievements", JSONObject().apply {
                put("firstPurchase", true)
                put("demon", true) // legacy secret key should be stripped cleanly
            })
        }

        val migrated = SaveCodec.migrateJsonToSaveData(v2Json, SaveData())
        assertEquals(CURRENT_SAVE_VERSION, migrated.saveVersion)
        assertEquals(42500, migrated.highScore)
        assertEquals(310, migrated.totalLines)
        assertEquals(7, migrated.bestCombo)
        assertEquals(1850, migrated.stardust)
        assertEquals(45, migrated.quantumDust)
        assertEquals(StarfallThemeOption.Nebula.id, migrated.theme)
        assertTrue(migrated.evilShopUnlocked)
        assertTrue(migrated.hasCustomBlockImage)
        assertEquals(true, migrated.achievements["firstPurchase"])
        assertFalse(migrated.achievements.containsKey("demon"))

        val legacyKey = BlockCreationOverride.buildKey(
            BlockCreationSlot.BLOCK_SKIN,
            BlockSkinOption.BlockOfCreation.id
        )
        val bocOverride = migrated.creationOverrides[legacyKey]
        assertNotNull(bocOverride)
        assertTrue(bocOverride!!.useCustomImage)
        assertEquals(BlockSkinOption.BlockOfCreation.id, bocOverride.itemId)
    }

    @Test
    fun encodeDecodeV3AndCloudSnapshotBytes_roundTripAllNewFields() {
        val texKey = BlockCreationOverride.buildKey(
            BlockCreationSlot.BLOCK_TEXTURE,
            BlockTextureOption.NebulaDust.id
        )
        val original = SaveData(
            highScore = 99000,
            stardust = 3200,
            quantumDust = 190,
            storyCurrentLevel = 12,
            storyHighestLevelCleared = 11,
            pilotCallsign = "NOVA",
            storyCharacterCreated = true,
            storyTutorialCompleted = true,
            defeatedBossIds = listOf(BossId.DEVOURER.id, BossId.WARDEN.id, BossId.TIMEKEEPER.id),
            convergenceDefeated = false,
            bossRushBestTimeMs = 185_000L,
            bossRushBestRank = "S",
            brothersReconciled = true,
            reconciliationCutsceneSeen = true,
            combinedShopIntroSeen = true,
            ownedThemes = listOf(StarfallThemeOption.Classic.id, StarfallThemeOption.DarkNova.id),
            theme = StarfallThemeOption.DarkNova.id,
            ownedBlockTextures = listOf(BlockTextureOption.None.id, BlockTextureOption.NebulaDust.id),
            blockTexture = BlockTextureOption.NebulaDust.id,
            ownedCharacterItems = SaveData().ownedCharacterItems + "head_crown",
            playerModel = PlayerModelConfig(
                headId = "head_crown",
                primaryColorHex = "#33CCFF",
                accentColorHex = "#FF4488"
            ),
            creationOverrides = mapOf(
                texKey to BlockCreationOverride(
                    key = texKey,
                    slot = BlockCreationSlot.BLOCK_TEXTURE,
                    itemId = BlockTextureOption.NebulaDust.id,
                    customColorHex = "#FF9933",
                    useCustomImage = true,
                    imageScale = 1.4f
                )
            ),
            activeCollectionId = "starlight_sovereign",
            preCollectionSnapshot = LoadoutSnapshot(
                theme = StarfallThemeOption.Classic.id,
                blockSkin = BlockSkinOption.Classic.id
            ),
            cosmicDialogueHistory = listOf("cg_1", "cg_2"),
            cloudAutoSync = false,
            lastModifiedMs = 1700000000000L
        )

        val encodedFile = SaveCodec.encodeSave(original)
        assertTrue(encodedFile.startsWith("STARFALL_SAVE_V3:"))
        val decodedFile = SaveCodec.decodeSave(encodedFile, SaveData()).getOrThrow()

        assertEquals(original.highScore, decodedFile.highScore)
        assertEquals(12, decodedFile.storyCurrentLevel)
        assertEquals("NOVA", decodedFile.pilotCallsign)
        assertTrue(decodedFile.storyCharacterCreated)
        assertTrue(decodedFile.storyTutorialCompleted)
        assertEquals(listOf(BossId.DEVOURER.id, BossId.WARDEN.id, BossId.TIMEKEEPER.id), decodedFile.defeatedBossIds)
        assertEquals("S", decodedFile.bossRushBestRank)
        assertTrue(decodedFile.brothersReconciled)
        assertEquals("head_crown", decodedFile.playerModel.headId)
        assertEquals("#33CCFF", decodedFile.playerModel.primaryColorHex)
        assertEquals("#FF9933", decodedFile.creationOverrides[texKey]?.customColorHex)
        assertEquals(1.4f, decodedFile.creationOverrides[texKey]?.imageScale ?: 0f, 0.01f)
        assertNotNull(decodedFile.preCollectionSnapshot)
        assertFalse(decodedFile.cloudAutoSync)

        val cloudBytes = SaveCodec.encodeCloudSnapshotBytes(original)
        val decodedCloud = SaveCodec.decodeCloudSnapshotBytes(cloudBytes, SaveData()).getOrThrow()
        assertEquals(decodedFile.highScore, decodedCloud.highScore)
        assertEquals(decodedFile.creationOverrides, decodedCloud.creationOverrides)
        assertEquals(decodedFile.preCollectionSnapshot, decodedCloud.preCollectionSnapshot)
        assertEquals(decodedFile.cosmicDialogueHistory, decodedCloud.cosmicDialogueHistory)
    }

    @Test
    fun playGamesCloudManager_defaultsGracefullyWhenProjectIdPlaceholderAndCustomImageStorePathsSafe() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val manager = PlayGamesCloudManager(app)
        assertFalse(manager.isConfigured())
        assertFalse(manager.uiState.value.playGamesConfigured)
        assertFalse(manager.uiState.value.isSignedIn)

        assertEquals(
            "custom_block.png",
            CustomImageStore.fileNameFor(BlockCreationSlot.BLOCK_SKIN, BlockSkinOption.BlockOfCreation.id)
        )
        assertEquals(
            "creation_block_texture_NebulaDust.png",
            CustomImageStore.fileNameFor(BlockCreationSlot.BLOCK_TEXTURE, BlockTextureOption.NebulaDust.id)
        )
        assertNull(CustomImageStore.loadAll(app, emptyMap())["missing"])
    }

    @Test
    fun migrateJsonToSaveData_fallsBackInvalidOrUnownedSnapshotMusicTrackToAuto() {
        val invalidSnapshotJson = JSONObject().apply {
            put("preCollectionSnapshot", JSONObject().apply {
                put("musicTrack", "unowned_or_invalid_track")
            })
        }
        val migratedInvalid = SaveCodec.migrateJsonToSaveData(invalidSnapshotJson, SaveData())
        assertEquals(
            com.example.model.GameplayMusicTrack.Auto.id,
            migratedInvalid.preCollectionSnapshot?.musicTrack
        )

        val unownedValidSnapshotJson = JSONObject().apply {
            put("preCollectionSnapshot", JSONObject().apply {
                put("musicTrack", com.example.model.GameplayMusicTrack.NeonOrbit.id)
            })
        }
        val migratedUnowned = SaveCodec.migrateJsonToSaveData(unownedValidSnapshotJson, SaveData())
        assertEquals(
            com.example.model.GameplayMusicTrack.Auto.id,
            migratedUnowned.preCollectionSnapshot?.musicTrack
        )
    }
}
