package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.CatalogCompletion
import com.example.model.CharacterItemDef
import com.example.model.ClearFxOption
import com.example.model.DialogueState
import com.example.model.GhostStyleOption
import com.example.model.ParticleStyleOption
import com.example.model.STARFALL_CHARACTER_ITEMS
import com.example.model.STARFALL_COLLECTIONS
import com.example.model.SaveData
import com.example.model.SecretLoreGates
import com.example.model.StarfallCollectionDef
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicOwned
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

/**
 * Inventory-only Collections showcase: equipping saves the player's pre-collection
 * loadout snapshot cleanly and restores it on unequip.
 */
@Composable
fun CollectionsPanel(
    saveData: SaveData,
    onEquipCollection: (StarfallCollectionDef) -> Unit,
    onUnequipCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("inventory_collections_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Style, null, tint = StardustGold, modifier = Modifier.size(18.dp))
                Text(
                    text = "COLLECTIONS",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = StardustGold
                )
            }
            if (saveData.activeCollectionId != null) {
                CosmicButton(
                    text = "RESTORE PREVIOUS",
                    onClick = onUnequipCollection,
                    testTag = "unequip_collection_button",
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        val visibleCollections = remember(saveData) {
            STARFALL_COLLECTIONS.filter { col ->
                when {
                    col.isSecret -> CatalogCompletion.isCollectionFullyOwned(saveData, col)
                    col.id == "abyssal_herald" -> saveData.evilShopUnlocked
                    col.id == "twin_convergence" -> saveData.brothersReconciled
                    else -> true
                }
            }
        }

        visibleCollections.forEach { col ->
            val owned = CatalogCompletion.isCollectionFullyOwned(saveData, col)
            val missing = remember(saveData, col) {
                if (owned) emptyList() else CatalogCompletion.missingItemsForCollection(saveData, col)
            }
            val active = saveData.activeCollectionId == col.id

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("collection_card_${col.id}")
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (active) listOf(Color(0xFF331B6B), Color(0xFF1A0D38))
                            else listOf(Color(0xCC170E2E), Color(0xCC0D081D))
                        )
                    )
                    .border(
                        width = if (active) 1.6.dp else 1.dp,
                        color = if (active) col.accentColor else col.accentColor.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = col.title.uppercase(),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = col.accentColor
                        )
                        Text(
                            text = col.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    when {
                        active -> {
                            CosmicButton(
                                text = "EQUIPPED",
                                icon = Icons.Rounded.CheckCircle,
                                style = CosmicButtonStyle.Primary,
                                onClick = onUnequipCollection,
                                testTag = "collection_action_${col.id}",
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        owned -> {
                            CosmicButton(
                                text = "EQUIP SET",
                                style = CosmicButtonStyle.Primary,
                                onClick = { onEquipCollection(col) },
                                testTag = "collection_action_${col.id}",
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        else -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Lock, null, tint = CosmicMuted, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${missing.size} MISSING",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = CosmicMuted
                                )
                            }
                        }
                    }
                }
                if (missing.isNotEmpty()) {
                    Text(
                        text = "Missing: ${missing.take(4).joinToString(", ")}${if (missing.size > 4) " +${missing.size - 4}" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = Color(0xFFB39DDD),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private enum class CombinedShopFilter(val label: String) {
    ALL("ALL WARES"),
    BOARD("BOARD & VISUALS"),
    FX("FX & GHOST"),
    CHARACTER("CHARACTER")
}

/**
 * Twin Star Emporium: The Third Combined Shop opened exclusively inside Inventory
 * after completing both Cosmic Shop and Dark Vault and reconciling the twin brothers.
 */
@Composable
fun TwinStarEmporiumDialog(
    saveData: SaveData,
    dialogueState: DialogueState,
    photoSensitivity: Boolean,
    onClose: () -> Unit,
    onContinueDialogue: () -> Unit,
    onTapAvatars: () -> Unit,
    onAskAboutPast: () -> Unit,
    onBuyOrEquipTheme: (StarfallThemeOption) -> Unit,
    onBuyOrEquipSkin: (BlockSkinOption) -> Unit,
    onBuyOrEquipTexture: (BlockTextureOption) -> Unit,
    onBuyOrEquipParticle: (ParticleStyleOption) -> Unit,
    onBuyOrEquipBorder: (UiBorderOption) -> Unit,
    onBuyOrEquipButton: (UiButtonOption) -> Unit,
    onBuyOrEquipClearFx: (ClearFxOption) -> Unit,
    onBuyOrEquipGhostStyle: (GhostStyleOption) -> Unit,
    onBuyOrEquipCharacterItem: (CharacterItemDef) -> Unit
) {
    var filter by remember { mutableStateOf(CombinedShopFilter.ALL) }
    val unownedThemes = remember(saveData.ownedThemes) {
        StarfallThemeOption.combinedItems.filter { it.id !in saveData.ownedThemes }
    }
    val unownedSkins = remember(saveData.ownedBlockSkins) {
        BlockSkinOption.combinedItems.filter { it.id !in saveData.ownedBlockSkins }
    }
    val unownedTextures = remember(saveData.ownedBlockTextures) {
        BlockTextureOption.combinedItems.filter { it.id !in saveData.ownedBlockTextures }
    }
    val unownedBorders = remember(saveData.ownedBorderStyles) {
        UiBorderOption.combinedItems.filter { it.id !in saveData.ownedBorderStyles }
    }
    val unownedButtons = remember(saveData.ownedButtonStyles) {
        UiButtonOption.combinedItems.filter { it.id !in saveData.ownedButtonStyles }
    }
    val unownedParticles = remember(saveData.ownedParticleStyles) {
        ParticleStyleOption.combinedItems.filter { it.id !in saveData.ownedParticleStyles }
    }
    val unownedGhosts = remember(saveData.ownedGhostStyles) {
        GhostStyleOption.combinedItems.filter { it.id !in saveData.ownedGhostStyles }
    }
    val unownedClearFx = remember(saveData.ownedClearFx) {
        ClearFxOption.combinedItems.filter { it.id !in saveData.ownedClearFx }
    }
    val combinedCharItems = remember(saveData.ownedCharacterItems) {
        STARFALL_CHARACTER_ITEMS.filter { it.isCombinedShop && it.id !in saveData.ownedCharacterItems }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = 640.dp)
                .heightIn(max = 780.dp)
                .testTag("twin_star_emporium_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0E081C)
        ) {
            Column(
                modifier = Modifier
                    .border(
                        1.6.dp,
                        Brush.horizontalGradient(listOf(StardustGold, Color(0xFF00E5FF))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header + Currency Balances
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TWIN STAR EMPORIUM",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = StardustGold
                        )
                        Text(
                            text = "Cyndyr's Radiant Light & Dragos's Shadows • United Workshop",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF8BE8FF)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("combined_shop_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Emporium", tint = CosmicText)
                    }
                }

                // Dual Currency Row + Secret Dialogue Chain button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A1032))
                            .border(1.dp, StardustGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = StardustGold, modifier = Modifier.size(15.dp))
                            Text("${saveData.stardust}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = StardustGold, fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Bolt, null, tint = Color(0xFF00E5FF), modifier = Modifier.size(15.dp))
                            Text("${saveData.quantumDust}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF), fontSize = 13.sp)
                        }
                    }
                    val secretTwinLoreUnlocked = remember(saveData) {
                        SecretLoreGates.canAccessTwinSecretLore(saveData)
                    }
                    if (secretTwinLoreUnlocked) {
                        CosmicButton(
                            text = "SHARED PAST",
                            icon = Icons.Rounded.Forum,
                            style = CosmicButtonStyle.Primary,
                            onClick = onAskAboutPast,
                            testTag = "combined_secret_lore_button",
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Side-by-side reconciled Twin Shopkeeper portraits
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShopkeeperAvatar(
                        isSpeaking = dialogueState.isSpeaking,
                        voiceAmplitude = dialogueState.voiceAmplitude,
                        photoSensitivity = photoSensitivity,
                        onTap = onTapAvatars,
                        reactionToken = dialogueState.reactionToken,
                        reactionType = dialogueState.reactionType,
                        dialogueText = dialogueState.displayedText,
                        activeAction = dialogueState.activeAction,
                        actionToken = dialogueState.actionToken,
                        modifier = Modifier
                            .weight(1f)
                            .height(145.dp)
                    )
                    EvilShopkeeperAvatar(
                        revealed = true,
                        isSpeaking = dialogueState.isSpeaking,
                        voiceAmplitude = dialogueState.voiceAmplitude,
                        photoSensitivity = photoSensitivity,
                        isPeeved = false,
                        reactionToken = dialogueState.reactionToken,
                        reactionType = dialogueState.reactionType,
                        revealFlash = 0f,
                        onTap = onTapAvatars,
                        modifier = Modifier
                            .weight(1f)
                            .height(145.dp)
                    )
                }

                // Dialogue Box inside Emporium
                if (dialogueState.visible) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF170F2C))
                            .border(1.dp, Color(0xFF72F1FF), RoundedCornerShape(14.dp))
                            .clickable(onClick = onContinueDialogue)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        dialogueState.speakerLabel?.let {
                            Text(it, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = StardustGold)
                        }
                        Text(
                            text = dialogueState.displayedText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (dialogueState.chainTotalSteps > 0) {
                                "Tap to continue (${dialogueState.chainStepIndex + 1}/${dialogueState.chainTotalSteps})"
                            } else {
                                "Tap to continue"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = CosmicMuted
                        )
                    }
                }

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CombinedShopFilter.entries.forEach { f ->
                        val selected = f == filter
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("combined_filter_${f.name.lowercase()}")
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color(0xFF53289A) else Color(0xFF170F2C))
                                .border(1.dp, if (selected) StardustGold else Color(0x55755AA0), RoundedCornerShape(12.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = StardustGold)
                                ) { filter = f }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = f.label,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selected) Color.White else CosmicMuted
                            )
                        }
                    }
                }

                // Combined Wares (unowned only — owned items live in Inventory)
                val boardEmpty = unownedThemes.isEmpty() && unownedSkins.isEmpty() &&
                    unownedTextures.isEmpty() && unownedBorders.isEmpty() && unownedButtons.isEmpty()
                val fxEmpty = unownedParticles.isEmpty() && unownedGhosts.isEmpty() && unownedClearFx.isEmpty()
                val charEmpty = combinedCharItems.isEmpty()
                val filterEmpty = when (filter) {
                    CombinedShopFilter.ALL -> boardEmpty && fxEmpty && charEmpty
                    CombinedShopFilter.BOARD -> boardEmpty
                    CombinedShopFilter.FX -> fxEmpty
                    CombinedShopFilter.CHARACTER -> charEmpty
                }

                if (filterEmpty) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("combined_empty_state")
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF150E2A))
                            .border(1.dp, CosmicOwned.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = CosmicOwned,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "All wares here are owned — view & equip them in Inventory.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (filter == CombinedShopFilter.ALL || filter == CombinedShopFilter.BOARD) {
                    unownedThemes.forEach { item ->
                        CombinedWareRow(
                            title = "THEME: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_theme_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipTheme(item) }
                        )
                    }
                    unownedSkins.forEach { item ->
                        CombinedWareRow(
                            title = "SKIN: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_skin_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipSkin(item) }
                        )
                    }
                    unownedTextures.forEach { item ->
                        CombinedWareRow(
                            title = "TEXTURE: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_texture_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipTexture(item) }
                        )
                    }
                    unownedBorders.forEach { item ->
                        CombinedWareRow(
                            title = "BORDER: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_border_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipBorder(item) }
                        )
                    }
                    unownedButtons.forEach { item ->
                        CombinedWareRow(
                            title = "BUTTONS: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_button_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipButton(item) }
                        )
                    }
                }

                if (filter == CombinedShopFilter.ALL || filter == CombinedShopFilter.FX) {
                    unownedParticles.forEach { item ->
                        CombinedWareRow(
                            title = "PARTICLES: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_particle_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipParticle(item) }
                        )
                    }
                    unownedGhosts.forEach { item ->
                        CombinedWareRow(
                            title = "GHOST: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_ghost_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipGhostStyle(item) }
                        )
                    }
                    unownedClearFx.forEach { item ->
                        CombinedWareRow(
                            title = "CLEAR FX: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_clearfx_${item.id.lowercase()}",
                            onClick = { onBuyOrEquipClearFx(item) }
                        )
                    }
                }

                if (filter == CombinedShopFilter.ALL || filter == CombinedShopFilter.CHARACTER) {
                    combinedCharItems.forEach { item ->
                        CombinedWareRow(
                            title = "${item.slot.label}: ${item.displayName}",
                            description = item.description,
                            stardustCost = item.cost,
                            quantumCost = item.quantumCost,
                            owned = false,
                            equipped = false,
                            testTag = "combined_char_${item.id}",
                            onClick = { onBuyOrEquipCharacterItem(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CombinedWareRow(
    title: String,
    description: String,
    stardustCost: Int,
    quantumCost: Int,
    owned: Boolean,
    equipped: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (equipped) Color(0xFF331D66)
                else if (owned) Color(0xFF1E133D)
                else Color(0xFF150E2A)
            )
            .border(
                width = if (equipped) 1.5.dp else 1.dp,
                color = if (equipped) StardustGold else if (owned) Color(0xFF00E5FF) else Color(0x667C5EB8),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = StardustGold),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = CosmicMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        when {
            equipped -> Text("EQUIPPED", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = StardustGold)
            owned -> Text("OWNED", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = CosmicOwned)
            else -> Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = StardustGold, modifier = Modifier.size(12.dp))
                    Text("$stardustCost", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StardustGold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.Bolt, null, tint = Color(0xFF00E5FF), modifier = Modifier.size(12.dp))
                    Text("$quantumCost", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF00E5FF))
                }
            }
        }
    }
}
