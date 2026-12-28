package com.example.game

import com.example.audio.SfxType
import com.example.model.ShopkeeperAction
import com.example.model.ShopkeeperReaction

data class DialogueEntry(
    val id: String,
    val text: String,
    val reaction: ShopkeeperReaction,
    val action: ShopkeeperAction,
    val sfxType: SfxType? = null
)

data class DialogueChain(
    val chainId: String,
    val achievementKey: String,
    val speakerLabel: String,
    val lines: List<DialogueEntry>
)

data class CutsceneBeat(
    val speaker: String, // "COSMIC", "EVIL", "BOTH", "NARRATOR"
    val line: String,
    val subtitle: String
)

object DialogueEngine {

    val cosmicGreetings = listOf(
        DialogueEntry("cg_1", "Welcome back, traveler! See anything that catches your eye?", ShopkeeperReaction.GREET, ShopkeeperAction.LOOKS_UP, SfxType.VOICE_WELCOME),
        DialogueEntry("cg_2", "Take your time browsing the constellations on the shelf.", ShopkeeperReaction.GREET, ShopkeeperAction.SMILES, SfxType.VOICE_TAKE_YOUR_TIME),
        DialogueEntry("cg_3", "Every star here was forged for a skilled pilot.", ShopkeeperReaction.GREET, ShopkeeperAction.STRAIGHTENS_STAND, SfxType.VOICE_SEE_ANYTHING),
        DialogueEntry("cg_4", "Ghost frames, line blasts, or cosmic threads—all crafted in orbit.", ShopkeeperReaction.GREET, ShopkeeperAction.GESTURES_THEME, SfxType.VOICE_WELCOME)
    )

    val cosmicPurchases = listOf(
        DialogueEntry("cp_1", "Pleasure doing business with you, traveler!", ShopkeeperReaction.PURCHASE, ShopkeeperAction.HANDS_OVER_THEME, SfxType.VOICE_PLEASURE),
        DialogueEntry("cp_2", "A dazzling choice! May it shine through every cascade.", ShopkeeperReaction.PURCHASE, ShopkeeperAction.SMILES, SfxType.VOICE_PLEASURE),
        DialogueEntry("cp_3", "Wrapped in starlight and bound straight to your Inventory.", ShopkeeperReaction.PURCHASE, ShopkeeperAction.HANDS_OVER_THEME, SfxType.VOICE_TAKE_YOUR_TIME)
    )

    val cosmicEquips = listOf(
        DialogueEntry("ce_1", "That's already yours—let's equip it right away!", ShopkeeperReaction.EQUIP, ShopkeeperAction.GESTURES_THEME, SfxType.VOICE_ALREADY_YOURS),
        DialogueEntry("ce_2", "Excellent taste! Active on your star-deck now.", ShopkeeperReaction.EQUIP, ShopkeeperAction.SMILES, SfxType.VOICE_ALREADY_YOURS)
    )

    val cosmicShort = listOf(
        DialogueEntry("cs_1", "Hmm... a little short on Stardust for that piece.", ShopkeeperReaction.SHORT, ShopkeeperAction.LOOKS_AT_STARDUST, SfxType.VOICE_LITTLE_SHORT),
        DialogueEntry("cs_2", "Not quite enough Stardust yet! Clear a few more lines out there.", ShopkeeperReaction.SHORT, ShopkeeperAction.CHECKS_PRICE, SfxType.VOICE_NOT_ENOUGH)
    )

    val cosmicPeeved = listOf(
        DialogueEntry("cpv_1", "Again? Gently, please—my scales aren't a buzzer!", ShopkeeperReaction.PEEVED, ShopkeeperAction.WATCHES, SfxType.VOICE_AGAIN),
        DialogueEntry("cpv_2", "Still here... are you going to actually buy something?", ShopkeeperReaction.PEEVED, ShopkeeperAction.SIGHS, SfxType.VOICE_STILL_HERE),
        DialogueEntry("cpv_3", "I have star-stocks to polish, pilot!", ShopkeeperReaction.PEEVED, ShopkeeperAction.FOLDS_ARMS, SfxType.VOICE_ACTUALLY_BUY)
    )

    val evilGreetings = listOf(
        DialogueEntry("eg_1", "Quantum Dust gleams brighter than any star... spend wisely.", ShopkeeperReaction.GREET, ShopkeeperAction.LOOKS_UP, SfxType.EVIL_RIDDLE_GREET_1),
        DialogueEntry("eg_2", "Only Veteran survivors walk into the Dark Vault.", ShopkeeperReaction.GREET, ShopkeeperAction.WATCHES, SfxType.EVIL_RIDDLE_GREET_2),
        DialogueEntry("eg_3", "Every prism of mine carries a sharper edge than my brother's.", ShopkeeperReaction.GREET, ShopkeeperAction.STRAIGHTENS_STAND, SfxType.EVIL_RIDDLE_GREET_3),
        DialogueEntry("eg_4", "Hear the rift humming? It knows your score already.", ShopkeeperReaction.GREET, ShopkeeperAction.SLOWLY_LOOKS_UP, SfxType.EVIL_RIDDLE_GREET_4)
    )

    val evilPurchases = listOf(
        DialogueEntry("ep_1", "A dark pact sealed. Wield it cleanly.", ShopkeeperReaction.PURCHASE, ShopkeeperAction.HANDS_OVER_THEME, SfxType.EVIL_RIDDLE_BUY),
        DialogueEntry("ep_2", "Quantum Dust traded, rift relic claimed.", ShopkeeperReaction.PURCHASE, ShopkeeperAction.SMILES, SfxType.EVIL_RIDDLE_BUY)
    )

    val evilEquips = listOf(
        DialogueEntry("ee_1", "Already in your vault—slotted and armed.", ShopkeeperReaction.EQUIP, ShopkeeperAction.GESTURES_THEME, SfxType.EVIL_RIDDLE_EQUIP),
        DialogueEntry("ee_2", "Wielded once more. Don't let the rift slip.", ShopkeeperReaction.EQUIP, ShopkeeperAction.WATCHES, SfxType.EVIL_RIDDLE_EQUIP)
    )

    val evilShort = listOf(
        DialogueEntry("es_1", "The Void deals in Quantum Dust, not wishes. Try Veteran Mode.", ShopkeeperReaction.SHORT, ShopkeeperAction.LOOKS_AT_STARDUST, SfxType.EVIL_RIDDLE_BROKE_1),
        DialogueEntry("es_2", "Insufficient Quantum Dust. Return when the rift pays its toll.", ShopkeeperReaction.SHORT, ShopkeeperAction.CHECKS_PRICE, SfxType.EVIL_RIDDLE_BROKE_2)
    )

    val evilPeeved = listOf(
        DialogueEntry("epv_1", "Test my patience again and I'll lock the shelf.", ShopkeeperReaction.PEEVED, ShopkeeperAction.FOLDS_ARMS, SfxType.EVIL_RIDDLE_PEEVED_1),
        DialogueEntry("epv_2", "Stop poking the shadow glass, pilot.", ShopkeeperReaction.PEEVED, ShopkeeperAction.SIGHS, SfxType.EVIL_RIDDLE_PEEVED_2)
    )

    val combinedGreetings = listOf(
        DialogueEntry("cb_1", "CyndyrAeternum: \"Still feels surreal standing behind the same counter.\"\nDragosDomini: \"Try not to drop stardust on my obsidian coat.\"", ShopkeeperReaction.GREET, ShopkeeperAction.SMILES, SfxType.VOICE_WELCOME),
        DialogueEntry("cb_2", "CyndyrAeternum & DragosDomini: \"Together, our starlight and riftcraft surpass anything we made alone!\"", ShopkeeperReaction.GREET, ShopkeeperAction.STRAIGHTENS_STAND, SfxType.EVIL_RIDDLE_GREET_1),
        DialogueEntry("cb_3", "DragosDomini: \"You cleared out both vaults—now behold our united masterpieces.\"", ShopkeeperReaction.GREET, ShopkeeperAction.GESTURES_THEME, SfxType.VOICE_SEE_ANYTHING)
    )

    val cosmicSecretChain = DialogueChain(
        chainId = "chain_cosmic_lore",
        achievementKey = "secretCosmicLore",
        speakerLabel = "CyndyrAeternum",
        lines = listOf(
            DialogueEntry("cl_1", "You've visited my counter so many times... can I tell you something quiet?", ShopkeeperReaction.GREET, ShopkeeperAction.SLOWLY_LOOKS_UP, SfxType.VOICE_TAKE_YOUR_TIME),
            DialogueEntry("cl_2", "Before STARFALL fractured, my twin and I balanced the cosmos. I was gifted the power of radiant light to forge stars and ignite hope.", ShopkeeperReaction.NONE, ShopkeeperAction.SIGHS, SfxType.DIALOGUE),
            DialogueEntry("cl_3", "My brother Dragos held the destructive power of world-swallowing shadows. It was never malice—his shadows consumed dying worlds so new ones could breathe.", ShopkeeperReaction.NONE, ShopkeeperAction.WATCHES, SfxType.DIALOGUE),
            DialogueEntry("cl_4", "When the rift tore, his shadows swallowed the void to save us all. If you reunite our wares, radiant light and shadow will embrace once more.", ShopkeeperReaction.EQUIP, ShopkeeperAction.SMILES, SfxType.VOICE_PLEASURE)
        )
    )

    val vaultSecretChain = DialogueChain(
        chainId = "chain_vault_confession",
        achievementKey = "secretVaultConfession",
        speakerLabel = "DragosDomini",
        lines = listOf(
            DialogueEntry("vc_1", "You keep digging past the veil. Very well—listen closely.", ShopkeeperReaction.NONE, ShopkeeperAction.SLOWLY_LOOKS_UP, SfxType.EVIL_RIDDLE_GREET_2),
            DialogueEntry("vc_2", "Pilots feared my destructive power—world-swallowing shadows that can devour whole star clusters in a heartbeat.", ShopkeeperReaction.NONE, ShopkeeperAction.FOLDS_ARMS, SfxType.DIALOGUE),
            DialogueEntry("vc_3", "Yet without my darkness swallowing the abyss, Cyndyr's radiant light would have burned to ash. I sealed myself in the Dark Vault to hold the rift alone.", ShopkeeperReaction.PURCHASE, ShopkeeperAction.HANDS_OVER_THEME, SfxType.EVIL_RIDDLE_EQUIP)
        )
    )

    val twinSecretChain = DialogueChain(
        chainId = "chain_twin_memory",
        achievementKey = "secretTwinMemory",
        speakerLabel = "CyndyrAeternum & DragosDomini",
        lines = listOf(
            DialogueEntry("tm_1", "CyndyrAeternum: \"Radiant light illuminates the cosmos, but without world-swallowing shadows to devour decay, creation would collapse.\"", ShopkeeperReaction.GREET, ShopkeeperAction.SMILES, SfxType.VOICE_WELCOME),
            DialogueEntry("tm_2", "DragosDomini: \"And without your radiant light, my shadows would have swallowed reality whole. We were always meant to stand together.\"", ShopkeeperReaction.EQUIP, ShopkeeperAction.SIGHS, SfxType.EVIL_RIDDLE_GREET_4),
            DialogueEntry("tm_3", "Both: \"Thank you, pilot—for bringing radiant light and world-swallowing shadows back into sacred harmony.\"", ShopkeeperReaction.PURCHASE, ShopkeeperAction.HANDS_OVER_THEME, SfxType.VOICE_PLEASURE)
        )
    )

    val reconciliationCutsceneBeats = listOf(
        CutsceneBeat(
            speaker = "NARRATOR",
            line = "Every shelf in the Cosmic Shop and every relic in the Dark Vault now belongs to you.",
            subtitle = "The barrier between radiant light and world-swallowing shadows dissolves..."
        ),
        CutsceneBeat(
            speaker = "COSMIC",
            line = "\"Wait—those footsteps on the astral bridge... DragosDomini?\"",
            subtitle = "CyndyrAeternum, master of radiant light, lowers his spectacles in disbelief."
        ),
        CutsceneBeat(
            speaker = "EVIL",
            line = "\"You never stopped polishing that old brass counter, did you, CyndyrAeternum?\"",
            subtitle = "DragosDomini, master of world-swallowing shadows, steps forward from the mist."
        ),
        CutsceneBeat(
            speaker = "COSMIC",
            line = "\"Your shadows swallowed the abyss so my radiant light could guide lost pilots home.\"",
            subtitle = "CyndyrAeternum and DragosDomini embrace, hugging tightly as radiant gold and deep shadow unite."
        ),
        CutsceneBeat(
            speaker = "EVIL",
            line = "\"World-swallowing shadows and radiant dawn, united once more. No more divided counters.\"",
            subtitle = "Crimson shadows and golden starlight spiral into a single harmonious seal."
        ),
        CutsceneBeat(
            speaker = "BOTH",
            line = "\"Welcome to the Twin Star Emporium—now open in your Inventory!\"",
            subtitle = "CyndyrAeternum and DragosDomini unite their crafts in peace."
        )
    )

    val combinedShopIntroBeats = listOf(
        CutsceneBeat(
            speaker = "BOTH",
            line = "\"First time inside our shared workshop? Take a look around!\"",
            subtitle = "CyndyrAeternum and DragosDomini co-host the Twin Star Emporium inside your Inventory."
        ),
        CutsceneBeat(
            speaker = "COSMIC",
            line = "\"Here, Stardust and Quantum Dust fuse into dual-core relics neither of us could craft alone.\"",
            subtitle = "Twin Star wares accept both Stardust & Quantum Dust."
        )
    )

    val convergenceDefeatBeats = listOf(
        CutsceneBeat(
            speaker = "NARRATOR",
            line = "Phase Four collapses as your final cascade shatters The Convergence's core!",
            subtitle = "THE CONVERGENCE HAS FALLEN"
        ),
        CutsceneBeat(
            speaker = "BOTH",
            line = "\"The five harbingers are silent. The sky above STARFALL is whole once more!\"",
            subtitle = "STORY MODE COMPLETE — BOSS RUSH UNLOCKED"
        )
    )

    fun selectNonRepeating(
        pool: List<DialogueEntry>,
        recentIds: List<String>
    ): Pair<DialogueEntry, List<String>> {
        val candidates = pool.filter { it.id !in recentIds }.ifEmpty { pool }
        val chosen = candidates.random()
        val updatedHistory = (recentIds + chosen.id).takeLast(10)
        return chosen to updatedHistory
    }
}
