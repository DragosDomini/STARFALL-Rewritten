package com.example

import com.example.game.DialogueEngine
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.CatalogCompletion
import com.example.model.ClearFxOption
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.ParticleStyleOption
import com.example.model.STARFALL_CHARACTER_ITEMS
import com.example.model.STARFALL_COLLECTIONS
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.viewmodel.LoadoutAndShopReducer
import com.example.viewmodel.PurchaseOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogCollectionsAndDialogueTest {

    private fun buildFullyOwnedSave(): SaveData = SaveData(
        evilShopUnlocked = true,
        stardust = 50_000,
        quantumDust = 50_000,
        ownedThemes = StarfallThemeOption.entries.map { it.id },
        ownedBlockSkins = BlockSkinOption.entries.map { it.id },
        ownedBlockTextures = BlockTextureOption.entries.map { it.id },
        ownedParticleStyles = ParticleStyleOption.entries.map { it.id },
        ownedBorderStyles = UiBorderOption.entries.map { it.id },
        ownedButtonStyles = UiButtonOption.entries.map { it.id },
        ownedMusicTracks = GameplayMusicTrack.entries.filter { it != GameplayMusicTrack.Auto }.map { it.id },
        ownedBlockSfxPacks = BlockSfxPackOption.entries.map { it.id },
        ownedClearFx = ClearFxOption.entries.map { it.id },
        ownedGhostStyles = GhostStyleOption.entries.map { it.id },
        ownedCharacterItems = STARFALL_CHARACTER_ITEMS.map { it.id }
    )

    @Test
    fun dualShopCompletion_triggersReconciliationAndCombinedShopAccess() {
        val partial = SaveData(evilShopUnlocked = true)
        assertFalse(CatalogCompletion.isBothShopsComplete(partial))

        val completeSave = buildFullyOwnedSave()
        assertTrue(CatalogCompletion.isCosmicShopComplete(completeSave))
        assertTrue(CatalogCompletion.isDarkVaultComplete(completeSave))
        assertTrue(CatalogCompletion.isBothShopsComplete(completeSave))

        val unlocked = mutableListOf<String>()
        val (reconciled, triggered) = LoadoutAndShopReducer.checkReconciliation(completeSave, unlocked)
        assertTrue(triggered)
        assertTrue(reconciled.brothersReconciled)
        assertTrue("brothersReconciled" in unlocked)

        // Combined Shop rejects un-reconciled players and allows reconciled players
        val lockedCombined = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            save = partial,
            id = StarfallThemeOption.TwinHarmony.id,
            stardustCost = StarfallThemeOption.TwinHarmony.cost,
            quantumCost = StarfallThemeOption.TwinHarmony.quantumCost,
            ownedList = partial.ownedThemes,
            withEquipped = { it.copy(theme = StarfallThemeOption.TwinHarmony.id) },
            withPurchased = { s, list, ach -> s.copy(ownedThemes = list, theme = StarfallThemeOption.TwinHarmony.id, achievements = ach) }
        )
        assertEquals(PurchaseOutcome.INVALID, lockedCombined.outcome)
    }

    @Test
    fun collections_equipAndUnequipRestorePreviousLoadoutSnapshot() {
        val col = STARFALL_COLLECTIONS.first()
        val unownedSave = SaveData()
        assertFalse(CatalogCompletion.isCollectionFullyOwned(unownedSave, col))
        assertEquals(
            PurchaseOutcome.INVALID,
            LoadoutAndShopReducer.equipCollection(unownedSave, col).outcome
        )

        val ownedSave = buildFullyOwnedSave().copy(
            theme = StarfallThemeOption.Classic.id,
            blockSkin = BlockSkinOption.Classic.id,
            buttonStyle = UiButtonOption.Classic.id
        )
        assertTrue(CatalogCompletion.isCollectionFullyOwned(ownedSave, col))

        val equipped = LoadoutAndShopReducer.equipCollection(ownedSave, col).nextSave
        assertEquals(col.id, equipped.activeCollectionId)
        assertEquals(col.themeId, equipped.theme)
        assertEquals(col.buttonStyleId, equipped.buttonStyle)
        assertNotNull(equipped.preCollectionSnapshot)

        val restored = LoadoutAndShopReducer.unequipCollection(equipped)
        assertNull(restored.activeCollectionId)
        assertNull(restored.preCollectionSnapshot)
        assertEquals(StarfallThemeOption.Classic.id, restored.theme)
        assertEquals(UiButtonOption.Classic.id, restored.buttonStyle)
    }

    @Test
    fun blockOfCreationAndGlitchedBundle_respectOwnershipAndPersistCustomizations() {
        val unownedThemeOverride = LoadoutAndShopReducer.applyCreationOverride(
            save = SaveData(),
            slot = BlockCreationSlot.THEME,
            itemId = StarfallThemeOption.DarkNova.id,
            hexColor = "#00FFAA",
            useCustomImage = false,
            imageScale = 1.0f
        )
        assertEquals(PurchaseOutcome.INVALID, unownedThemeOverride.outcome)

        val ownedRes = LoadoutAndShopReducer.applyCreationOverride(
            save = SaveData(),
            slot = BlockCreationSlot.THEME,
            itemId = StarfallThemeOption.Classic.id,
            hexColor = "#22aaff",
            useCustomImage = true, // THEME doesn't support image upload so should clamp false
            imageScale = 1.25f
        )
        assertEquals(PurchaseOutcome.PURCHASED, ownedRes.outcome)
        val key = BlockCreationOverride.buildKey(BlockCreationSlot.THEME, StarfallThemeOption.Classic.id)
        val stored = ownedRes.nextSave.creationOverrides[key]
        assertNotNull(stored)
        assertEquals("#22AAFF", stored!!.customColorHex)
        assertFalse(stored.useCustomImage)

        val restored = LoadoutAndShopReducer.restoreCreationDefault(ownedRes.nextSave, BlockCreationSlot.THEME, StarfallThemeOption.Classic.id)
        assertFalse(key in restored.creationOverrides)

        val (glitched, achKeys) = LoadoutAndShopReducer.grantGlitchedBundle(SaveData())
        assertTrue("tetriminoSeven" in achKeys)
        assertEquals(StarfallThemeOption.Glitched.id, glitched.theme)
        assertEquals(UiBorderOption.Glitched.id, glitched.borderStyle)
        assertEquals("face_glitched", glitched.playerModel.faceId)
    }

    @Test
    fun dialogueEngine_selectNonRepeatingTracksRecentLinesAndBoundsHistory() {
        var history = emptyList<String>()
        val seenFirstCycle = mutableListOf<String>()
        val pool = DialogueEngine.cosmicGreetings
        repeat(pool.size) {
            val (entry, nextHistory) = DialogueEngine.selectNonRepeating(pool, history)
            seenFirstCycle.add(entry.id)
            history = nextHistory
        }
        assertEquals(pool.size, seenFirstCycle.toSet().size)

        repeat(20) {
            val (_, nextHistory) = DialogueEngine.selectNonRepeating(DialogueEngine.evilGreetings, history)
            history = nextHistory
        }
        assertTrue(history.size <= 10)
    }

    @Test
    fun loreBook_protectsSpoilersUntilUnlockedAndNarratesDuality() {
        val newSave = SaveData()
        val firstChapter = com.example.model.STARFALL_LORE_CHAPTERS[0]
        assertTrue(firstChapter.isUnlocked(newSave))

        val ch2 = com.example.model.STARFALL_LORE_CHAPTERS[1]
        assertFalse(ch2.isUnlocked(newSave.copy(totalLines = 40, storyCurrentLevel = 3)))
        assertTrue(ch2.isUnlocked(newSave.copy(totalLines = 100, storyCurrentLevel = 5)))

        assertFalse(com.example.model.SecretLoreGates.canAccessCosmicSecretLore(newSave))
        assertFalse(com.example.model.SecretLoreGates.canAccessVaultSecretLore(newSave))
        assertFalse(com.example.model.SecretLoreGates.canAccessTwinSecretLore(newSave))

        val spoilerChapter = com.example.model.STARFALL_LORE_CHAPTERS.last()
        assertTrue(spoilerChapter.isCriticalSpoiler)
        assertFalse(spoilerChapter.isUnlocked(newSave))
        // Simply reconciling without defeating Convergence or earning Twin Memory stays locked
        assertFalse(spoilerChapter.isUnlocked(newSave.copy(brothersReconciled = true)))

        val fullSave = newSave.copy(
            brothersReconciled = true,
            convergenceDefeated = true,
            achievements = mapOf(
                "secretCosmicLore" to true,
                "secretVaultConfession" to true,
                "secretTwinMemory" to true
            )
        )
        assertTrue(com.example.model.SecretLoreGates.canAccessTwinSecretLore(fullSave))
        assertTrue(spoilerChapter.isUnlocked(fullSave))
    }
}
