package com.example.model

import androidx.compose.ui.graphics.Color

data class LoreChapterDef(
    val id: String,
    val romanNumeral: String,
    val title: String,
    val subtitle: String,
    val unlockHint: String,
    val paragraphs: List<String>,
    val accentColor: Color,
    val quote: String? = null,
    val quoteAuthor: String? = null,
    val isCriticalSpoiler: Boolean = false,
    val isUnlocked: (SaveData) -> Boolean
)

/**
 * Single source of truth for gating secret lore chains behind sustained play and discovery.
 * Until these gates are satisfied, secret lore triggers stay hidden and guarded in the ViewModel.
 */
object SecretLoreGates {
    const val COSMIC_MIN_CLICKS = 25
    const val COSMIC_MIN_OWNED = 8
    const val COSMIC_MIN_LINES = 50
    const val COSMIC_MIN_STORY_LEVEL = 5

    const val VAULT_MIN_CLICKS = 15
    const val VAULT_MIN_OWNED = 5
    const val VAULT_MIN_STORY_LEVEL = 10

    fun canAccessCosmicSecretLore(save: SaveData): Boolean =
        save.shopkeeperClicks >= COSMIC_MIN_CLICKS &&
            CatalogCompletion.cosmicOwnedCount(save) >= COSMIC_MIN_OWNED &&
            (save.storyCurrentLevel >= COSMIC_MIN_STORY_LEVEL || save.totalLines >= COSMIC_MIN_LINES)

    fun canAccessVaultSecretLore(save: SaveData): Boolean =
        save.evilShopUnlocked &&
            save.evilShopClicks >= VAULT_MIN_CLICKS &&
            CatalogCompletion.darkVaultOwnedCount(save) >= VAULT_MIN_OWNED &&
            (save.defeatedBossIds.isNotEmpty() || save.storyCurrentLevel >= VAULT_MIN_STORY_LEVEL)

    fun canAccessTwinSecretLore(save: SaveData): Boolean =
        save.brothersReconciled &&
            save.convergenceDefeated &&
            save.achievements["secretCosmicLore"] == true &&
            save.achievements["secretVaultConfession"] == true
}

val STARFALL_LORE_CHAPTERS: List<LoreChapterDef> = listOf(
    LoreChapterDef(
        id = "lore_duality_origin",
        romanNumeral = "I",
        title = "The Twin Stars of Genesis",
        subtitle = "The birth of radiant light and cosmic shadow.",
        unlockHint = "Unlocked from the beginning.",
        accentColor = Color(0xFFFFD777),
        quote = "\"Light builds the stars; shadow consumes what fractures.\"",
        quoteAuthor = "Chronicles of STARFALL, Stanza I",
        paragraphs = listOf(
            "Before the cosmic board fractured into drifting orbits and competing sectors, there existed only the Genesis Core—an infinite reservoir of raw celestial energy.",
            "From this core sprang two ancient brothers: Cyndyr, granted the pure power of radiant light, and Dragos, endowed with the destructive, all-consuming power of world-swallowing shadows.",
            "Far from being enemies, their powers were the twin engines of cosmic balance. Cyndyr's radiant light forged constellations, gave life to falling stardust, and illuminated the pathways of wandering pilots.",
            "Dragos's world-swallowing shadows served as the universe's vital crucible—swallowing entropic decay, devouring dying stars, and transmuting dead matter so new galaxies could ignite."
        ),
        isUnlocked = { true }
    ),
    LoreChapterDef(
        id = "lore_the_great_fracture",
        romanNumeral = "II",
        title = "The Great Fracture",
        subtitle = "When the veil split and the brothers parted.",
        unlockHint = "Clear 100 total lines and reach Story Chapter 5.",
        accentColor = Color(0xFF72F1FF),
        quote = "\"He stepped into the rift so the sky would not collapse.\"",
        quoteAuthor = "Cyndyr's Astral Journal",
        paragraphs = listOf(
            "During the Age of Alignment, a violent tear appeared at the perimeter of known space: the Abyssal Rift. Quantum anomalies leaked through the fractures, threatening to unravel the celestial lattice.",
            "To contain the catastrophe, a terrible choice was made. Cyndyr remained in the upper firmament, using his radiant light to anchor the stars and keep the pilot routes visible.",
            "Dragos stepped directly into the maw of the breach. Wielding his world-swallowing shadows, he unleashed his destructive mantle to consume and trap the infinite surge of unstable Quantum Dust beneath an impenetrable obsidian barrier. Though the universe survived, the brothers were separated by an impenetrable veil."
        ),
        isUnlocked = { it.totalLines >= 100 && it.storyCurrentLevel >= 5 }
    ),
    LoreChapterDef(
        id = "lore_the_five_harbingers",
        romanNumeral = "III",
        title = "The Five Harbingers & The Convergence",
        subtitle = "Anomalies forged within the deep gravitational well.",
        unlockHint = "Defeat 3 bosses or reach Story Chapter 10.",
        accentColor = Color(0xFFFF5D7A),
        quote = "\"Each boss is a fragment of the rift given form.\"",
        quoteAuthor = "Deep-Space Radar Log",
        paragraphs = listOf(
            "Deep within the isolated sectors beyond the veil, untamed energy coalesced into five monstrous harbingers: The Devourer, The Architect, Gravity Warden, The Corruptor, and The Timekeeper.",
            "Each harbinger bends a fundamental law of geometry—from sudden garbage surges and lattice locks to inverted gravity and temporal compression.",
            "At the apex of the rift sits The Convergence: a multi-phase titan embodying the absolute schism of the cosmos. Only a pilot possessing mastery of the matrix can withstand all four phases of its wrath."
        ),
        isUnlocked = { it.defeatedBossIds.size >= 3 || it.storyCurrentLevel >= 10 }
    ),
    LoreChapterDef(
        id = "lore_the_dark_vault",
        romanNumeral = "IV",
        title = "The Secret of the Dark Vault",
        subtitle = "Dragos's silent vigil beneath the obsidian counter.",
        unlockHint = "Seek the shadow keeper beyond the veil and earn his silent confession.",
        accentColor = Color(0xFFFF3366),
        quote = "\"I didn't hide out of spite. Someone had to tame the quantum fire.\"",
        quoteAuthor = "DragosDomini",
        isCriticalSpoiler = true,
        paragraphs = listOf(
            "Pilots whispered tales of a dangerous shadow twin lurking in the dark, but the reality was far more solemn. Dragos made his home in the Dark Vault beneath the cosmic firmament.",
            "There, surrounded by crimson nebulae and humming quantum terminals, Dragos used his world-swallowing shadows to hammer volatile Quantum Dust into exquisite, dark-forged relics: Void Ash particles, Crimson Runes borders, and Abyssal soundscapes.",
            "Every item in the Dark Vault was engineered as a stabilizing counterweight to Cyndyr's solar wares above, waiting for a pilot strong enough to cross the threshold."
        ),
        isUnlocked = { it.evilShopUnlocked && it.achievements["secretVaultConfession"] == true }
    ),
    LoreChapterDef(
        id = "lore_the_block_of_creation",
        romanNumeral = "V",
        title = "The Block of Creation",
        subtitle = "The ancestral keystone of infinite craft.",
        unlockHint = "Claim the hidden keystone relic and forge a custom creation of your own.",
        accentColor = Color(0xFFBD67FF),
        quote = "\"In this stone rests half the blueprint of our reconciliation.\"",
        quoteAuthor = "Engraving on the Keystone Relic",
        isCriticalSpoiler = true,
        paragraphs = listOf(
            "Before departing into the rift, Dragos embedded a portion of his soul into a singular relic: the Block of Creation.",
            "Unlike standard blocks governed by fixed cosmic matrices, the Block of Creation possesses fluid metaphysical resonance. It grants the wielder the divine authority to manifest custom imagery, textures, and bespoke hues onto the cosmic board itself.",
            "By mastering this relic, the player bridges the gap between creator and pilot, unlocking the sacred studio where imagination commands geometry."
        ),
        isUnlocked = {
            BlockSkinOption.BlockOfCreation.id in it.ownedBlockSkins &&
                it.achievements["blockOfCreationArtist"] == true
        }
    ),
    LoreChapterDef(
        id = "lore_reconciliation_and_duality",
        romanNumeral = "VI",
        title = "The Sacred Embrace: Duality Restored",
        subtitle = "When radiant light and world-swallowing shadows hug in harmony.",
        unlockHint = "Uncover both keepers' confessions, defeat the final harbinger, and reunite the twins.",
        accentColor = Color(0xFF00E5FF),
        quote = "\"Two counters under one constellation once more.\"",
        quoteAuthor = "CyndyrAeternum & DragosDomini",
        isCriticalSpoiler = true,
        paragraphs = listOf(
            "When the pilot acquires every cosmic ware crafted by Cyndyr and every dark relic forged by Dragos, the barrier between daylight and the abyss shatters.",
            "Across the astral bridge, the brothers meet after millennia of estrangement. Cyndyr's radiant light wraps around Dragos, while Dragos's world-swallowing shadows shield Cyndyr's brilliance from burn-out.",
            "In an emotional reunion, the brothers embrace tightly, their powers interweaving in a radiant spiral. From this hug of perfect harmony arises the Twin Star Emporium and the sacred theme of Duality—proving that light and shadow were never meant to war, but to co-exist as one."
        ),
        isUnlocked = {
            it.brothersReconciled &&
                it.convergenceDefeated &&
                it.achievements["secretTwinMemory"] == true
        }
    )
)
