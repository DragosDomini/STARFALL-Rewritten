package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BlockCreationSlot
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.CharacterItemDef
import com.example.model.CharacterItemSlot
import com.example.model.ClearFxOption
import com.example.model.DialogueState
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.HexColorUtils
import com.example.model.ParticleStyleOption
import com.example.model.STARFALL_CHARACTER_ITEMS
import com.example.model.SaveData
import com.example.model.ShopTab
import com.example.model.StarfallCollectionDef
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.ui.components.BlockSkinPreviewSwatch
import com.example.ui.components.ClearFxPreviewSwatch
import com.example.ui.components.CollectionsPanel
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.components.CosmicCard
import com.example.ui.components.CreationStudioDialog
import com.example.ui.components.GhostStylePreviewSwatch
import com.example.ui.components.PlayerModelCanvas
import com.example.ui.components.ShopCategoryTabBar
import com.example.ui.components.TwinStarEmporiumDialog
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicOwned
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryScreen(
    saveData: SaveData,
    combinedDialogueState: DialogueState,
    creationImages: Map<String, ImageBitmap>,
    previewingTrackId: String?,
    onBack: () -> Unit,
    onOpenShop: () -> Unit,
    onEquipTheme: (StarfallThemeOption) -> Unit,
    onEquipBlockSkin: (BlockSkinOption) -> Unit,
    onEquipBlockTexture: (BlockTextureOption) -> Unit,
    onEquipParticleStyle: (ParticleStyleOption) -> Unit,
    onEquipBorderStyle: (UiBorderOption) -> Unit,
    onEquipButtonStyle: (UiButtonOption) -> Unit,
    onEquipMusicTrack: (GameplayMusicTrack) -> Unit,
    onEquipBlockSfxPack: (BlockSfxPackOption) -> Unit,
    onEquipClearFx: (ClearFxOption) -> Unit,
    onEquipGhostStyle: (GhostStyleOption) -> Unit,
    onEquipCharacterItem: (CharacterItemDef) -> Unit,
    onEquipCollection: (StarfallCollectionDef) -> Unit,
    onUnequipCollection: () -> Unit,
    onApplyCreationOverride: (BlockCreationSlot, String, String?, Boolean, Float) -> Unit,
    onPickCreationImage: (BlockCreationSlot, String) -> Unit,
    onRestoreCreationDefault: (BlockCreationSlot, String) -> Unit,
    onUpdatePlayerModelColors: (String, String) -> Unit,
    onResetPlayerModelSlot: (CharacterItemSlot) -> Unit,
    onResetPlayerModelAll: () -> Unit,
    onOpenCombinedShop: () -> Unit,
    onCloseCombinedShop: () -> Unit,
    onCombinedDialogueContinue: () -> Unit,
    onTapCombinedAvatars: () -> Unit = {},
    onStartCombinedSecretLore: () -> Unit,
    onBuyOrEquipCombinedTheme: (StarfallThemeOption) -> Unit,
    onBuyOrEquipCombinedSkin: (BlockSkinOption) -> Unit,
    onBuyOrEquipCombinedTexture: (BlockTextureOption) -> Unit,
    onBuyOrEquipCombinedParticle: (ParticleStyleOption) -> Unit,
    onBuyOrEquipCombinedBorder: (UiBorderOption) -> Unit,
    onBuyOrEquipCombinedButton: (UiButtonOption) -> Unit,
    onBuyOrEquipCombinedClearFx: (ClearFxOption) -> Unit,
    onBuyOrEquipCombinedGhost: (GhostStyleOption) -> Unit,
    onBuyOrEquipCombinedCharacter: (CharacterItemDef) -> Unit,
    onReplayReconciliationCutscene: () -> Unit,
    onPreviewMusic: (String) -> Unit,
    onStopMusicPreview: () -> Unit,
    onPreviewSfxPack: (String) -> Unit,
    onOpenLoreBook: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableStateOf(ShopTab.SKINS) }
    var showCreationStudio by remember { mutableStateOf(false) }
    var showCombinedShop by remember { mutableStateOf(false) }

    val ownsCreationRelic = BlockSkinOption.BlockOfCreation.id in saveData.ownedBlockSkins

    val ownedSkins = remember(saveData.ownedBlockSkins) {
        BlockSkinOption.entries.filter { it.id in saveData.ownedBlockSkins }
    }
    val ownedTextures = remember(saveData.ownedBlockTextures) {
        BlockTextureOption.entries.filter { it.id in saveData.ownedBlockTextures }
    }
    val ownedParticles = remember(saveData.ownedParticleStyles) {
        ParticleStyleOption.entries.filter { it.id in saveData.ownedParticleStyles }
    }
    val ownedBorders = remember(saveData.ownedBorderStyles) {
        UiBorderOption.entries.filter { it.id in saveData.ownedBorderStyles }
    }
    val ownedButtons = remember(saveData.ownedButtonStyles) {
        UiButtonOption.entries.filter { it.id in saveData.ownedButtonStyles }
    }
    val ownedTracks = remember(saveData.ownedMusicTracks) {
        listOf(GameplayMusicTrack.Auto) +
            GameplayMusicTrack.shopTracks.filter { it.id in saveData.ownedMusicTracks }
    }
    val ownedThemes = remember(saveData.ownedThemes) {
        StarfallThemeOption.entries.filter { it.id in saveData.ownedThemes }
    }
    val ownedSfx = remember(saveData.ownedBlockSfxPacks) {
        BlockSfxPackOption.entries.filter { it.id in saveData.ownedBlockSfxPacks }
    }
    val ownedClearFx = remember(saveData.ownedClearFx) {
        ClearFxOption.entries.filter { it.id in saveData.ownedClearFx }
    }
    val ownedGhosts = remember(saveData.ownedGhostStyles) {
        GhostStyleOption.entries.filter { it.id in saveData.ownedGhostStyles }
    }
    val ownedCharItems = remember(saveData.ownedCharacterItems) {
        STARFALL_CHARACTER_ITEMS.filter { it.id in saveData.ownedCharacterItems }
    }

    val currentSkin = remember(saveData.blockSkin) { BlockSkinOption.fromId(saveData.blockSkin) }
    val currentTheme = remember(saveData.theme) { StarfallThemeOption.fromId(saveData.theme) }
    val currentTrack = remember(saveData.musicTrack) { GameplayMusicTrack.fromId(saveData.musicTrack) }
    val currentSfx = remember(saveData.blockSfxPack) { BlockSfxPackOption.fromId(saveData.blockSfxPack) }
    val currentFx = remember(saveData.clearFx) { ClearFxOption.fromId(saveData.clearFx) }
    val currentGhost = remember(saveData.ghostStyle) { GhostStyleOption.fromId(saveData.ghostStyle) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CosmicBackRow(
            label = stringResource(R.string.action_back_menu),
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            onClick = onBack,
            testTag = "inventory_back_button"
        )

        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = StardustGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = stringResource(R.string.inventory_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CosmicText,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    text = stringResource(
                        if (saveData.evilShopUnlocked) R.string.inventory_subtitle
                        else R.string.inventory_subtitle_locked
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CosmicMuted
                )

                // Active Loadout Summary Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xD90E081F))
                        .border(1.dp, Color(0xFF5D3EB5), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.inventory_loadout_label),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.6.sp,
                        color = StardustGold
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LoadoutChip(Icons.Rounded.GridView, currentSkin.displayName, currentSkin.isEvilShop, currentSkin.isSecret)
                        LoadoutChip(Icons.Rounded.Palette, currentTheme.displayName, currentTheme.isEvilShop, currentTheme.isSecret)
                        LoadoutChip(Icons.Rounded.MusicNote, currentTrack.label, currentTrack.isEvilShop, currentTrack.isSecret)
                        LoadoutChip(Icons.Rounded.GraphicEq, currentSfx.displayName, currentSfx.isEvilShop, currentSfx.isSecret)
                        LoadoutChip(Icons.Rounded.AutoAwesome, currentFx.displayName, currentFx.isEvilShop, currentFx.isSecret)
                        LoadoutChip(Icons.Rounded.AutoAwesome, currentGhost.displayName, currentGhost.isEvilShop, false)
                    }
                }

                // Special Inventory Portals: Block of Creation Studio & Twin Star Emporium (Reconciled Combined Shop)
                if (ownsCreationRelic || saveData.brothersReconciled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (ownsCreationRelic) {
                            CosmicButton(
                                text = "CREATION STUDIO",
                                icon = Icons.Rounded.ColorLens,
                                style = CosmicButtonStyle.Primary,
                                onClick = { showCreationStudio = true },
                                testTag = "open_creation_studio_button",
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }
                        if (saveData.brothersReconciled) {
                            CosmicButton(
                                text = "TWIN EMPORIUM",
                                icon = Icons.Rounded.Storefront,
                                style = CosmicButtonStyle.Primary,
                                onClick = {
                                    onOpenCombinedShop()
                                    showCombinedShop = true
                                },
                                testTag = "open_combined_shop_button",
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                if (saveData.brothersReconciled) {
                    CosmicButton(
                        text = "REPLAY RECONCILIATION SCENE",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onReplayReconciliationCutscene,
                        testTag = "replay_reconciliation_button",
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                CosmicButton(
                    text = "LORE BOOK: CHRONICLES OF DUALITY",
                    icon = Icons.Rounded.AutoStories,
                    onClick = onOpenLoreBook,
                    testTag = "inventory_lore_book_button",
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                )

                // Category Tabs (reusing ShopCategoryTabBar)
                ShopCategoryTabBar(
                    selectedTab = selectedTab,
                    onSelectTab = { tab ->
                        if (tab != ShopTab.MUSIC && previewingTrackId != null) {
                            onStopMusicPreview()
                        }
                        selectedTab = tab
                    }
                )

                // Owned count pill
                val (ownedCount, totalCount) = when (selectedTab) {
                    ShopTab.SKINS -> (ownedSkins.size + ownedTextures.size) to
                        (BlockSkinOption.entries.size + BlockTextureOption.entries.size)
                    ShopTab.GHOST -> ownedGhosts.size to GhostStyleOption.entries.size
                    ShopTab.CLEAR_FX -> (ownedClearFx.size + ownedParticles.size) to
                        (ClearFxOption.entries.size + ParticleStyleOption.entries.size)
                    ShopTab.MUSIC -> (ownedTracks.size - 1) to GameplayMusicTrack.shopTracks.size
                    ShopTab.THEMES -> (ownedThemes.size + ownedBorders.size + ownedButtons.size) to
                        (StarfallThemeOption.entries.size + UiBorderOption.entries.size + UiButtonOption.entries.size)
                    ShopTab.SFX -> ownedSfx.size to BlockSfxPackOption.entries.size
                    ShopTab.CHARACTER -> ownedCharItems.size to STARFALL_CHARACTER_ITEMS.size
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.inventory_owned_count, ownedCount, totalCount),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = CosmicOwned
                    )
                    Text(
                        text = stringResource(
                            if (saveData.evilShopUnlocked) R.string.inventory_more_hint
                            else R.string.inventory_more_hint_locked
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = CosmicMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Tab Content — Strictly OWNED items only
                when (selectedTab) {
                    ShopTab.SKINS -> {
                        InventorySectionLabel(stringResource(R.string.shop_section_skins))
                        InventoryGrid(ownedSkins) { skin ->
                            val equipped = saveData.blockSkin == skin.id
                            InventoryItemShell(
                                title = skin.displayName,
                                description = skin.description,
                                equipped = equipped,
                                isVault = skin.isEvilShop,
                                isSecret = skin.isSecret,
                                testTag = "inv_skin_${skin.id.lowercase()}",
                                onClick = { onEquipBlockSkin(skin) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xAA080512))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BlockSkinPreviewSwatch(
                                        skin = skin,
                                        photoSensitivity = saveData.photoSensitivity,
                                        threeD = saveData.threeD,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                    )
                                }
                            }
                        }
                        if (ownedTextures.isNotEmpty()) {
                            InventorySectionLabel(stringResource(R.string.shop_section_textures))
                            InventoryGrid(ownedTextures) { tex ->
                                InventoryItemShell(
                                    title = tex.displayName,
                                    description = tex.description,
                                    equipped = saveData.blockTexture == tex.id,
                                    isVault = tex.isEvilShop,
                                    isSecret = tex.isSecret,
                                    testTag = "inv_tex_${tex.id.lowercase()}",
                                    onClick = { onEquipBlockTexture(tex) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF1A1038)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("TEX", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = CosmicOwned)
                                    }
                                }
                            }
                        }
                    }

                    ShopTab.GHOST -> {
                        InventorySectionLabel(stringResource(R.string.shop_section_ghost_style))
                        InventoryGrid(ownedGhosts) { ghost ->
                            InventoryItemShell(
                                title = ghost.displayName,
                                description = ghost.description,
                                equipped = saveData.ghostStyle == ghost.id,
                                isVault = ghost.isEvilShop,
                                testTag = "inv_ghost_${ghost.id.lowercase()}",
                                onClick = { onEquipGhostStyle(ghost) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xAA080512))
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GhostStylePreviewSwatch(
                                        ghostStyle = ghost,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(32.dp)
                                    )
                                }
                            }
                        }
                    }

                    ShopTab.CLEAR_FX -> {
                        InventorySectionLabel(stringResource(R.string.shop_section_clear_fx))
                        InventoryGrid(ownedClearFx) { fx ->
                            InventoryItemShell(
                                title = fx.displayName,
                                description = fx.description,
                                equipped = saveData.clearFx == fx.id,
                                isVault = fx.isEvilShop,
                                isSecret = fx.isSecret,
                                testTag = "inv_fx_${fx.id.lowercase()}",
                                onClick = { onEquipClearFx(fx) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xAA080512)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ClearFxPreviewSwatch(
                                        clearFx = fx,
                                        photoSensitivity = saveData.photoSensitivity,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(28.dp)
                                    )
                                }
                            }
                        }
                        if (ownedParticles.isNotEmpty()) {
                            InventorySectionLabel(stringResource(R.string.shop_section_particles))
                            InventoryGrid(ownedParticles) { p ->
                                InventoryItemShell(
                                    title = p.displayName,
                                    description = p.description,
                                    equipped = saveData.particleStyle == p.id,
                                    isVault = p.isEvilShop,
                                    isSecret = p.isSecret,
                                    testTag = "inv_particle_${p.id.lowercase()}",
                                    onClick = { onEquipParticleStyle(p) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF1A1038)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, null, tint = StardustGold, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    ShopTab.MUSIC -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ownedTracks.forEach { track ->
                                val isAuto = track == GameplayMusicTrack.Auto
                                val equipped = saveData.musicTrack == track.id
                                val isPreviewing = !isAuto && previewingTrackId == track.id
                                InventoryAudioRow(
                                    title = track.label,
                                    description = track.description,
                                    equipped = equipped,
                                    isVault = track.isEvilShop,
                                    isSecret = track.isSecret,
                                    isPreviewing = isPreviewing,
                                    isMusic = true,
                                    showPreview = !isAuto,
                                    testTag = "inv_music_${track.id.lowercase()}",
                                    previewTestTag = "inv_music_preview_${track.id.lowercase()}",
                                    onSelect = { onEquipMusicTrack(track) },
                                    onPreview = {
                                        if (isPreviewing) onStopMusicPreview() else onPreviewMusic(track.id)
                                    }
                                )
                            }
                        }
                    }

                    ShopTab.THEMES -> {
                        InventorySectionLabel(stringResource(R.string.shop_section_themes))
                        InventoryGrid(ownedThemes) { theme ->
                            val equipped = saveData.theme == theme.id
                            val swatchColors = themeSwatchColors(theme)
                            InventoryItemShell(
                                title = theme.displayName,
                                description = theme.description,
                                equipped = equipped,
                                isVault = theme.isEvilShop,
                                isSecret = theme.isSecret,
                                testTag = "inv_theme_${theme.id.lowercase()}",
                                onClick = { onEquipTheme(theme) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.horizontalGradient(swatchColors))
                                        .border(1.dp, theme.starColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                ) {
                                    drawCircle(theme.starColor, 2.2f, Offset(size.width * 0.2f, size.height * 0.35f), alpha = 0.9f)
                                    drawCircle(theme.starColor, 1.5f, Offset(size.width * 0.48f, size.height * 0.68f), alpha = 0.78f)
                                    drawCircle(theme.starColor, 2.5f, Offset(size.width * 0.76f, size.height * 0.32f), alpha = 0.95f)
                                }
                            }
                        }
                        if (ownedBorders.isNotEmpty()) {
                            InventorySectionLabel(stringResource(R.string.shop_section_borders))
                            InventoryGrid(ownedBorders) { b ->
                                InventoryItemShell(
                                    title = b.displayName,
                                    description = b.description,
                                    equipped = saveData.borderStyle == b.id,
                                    isVault = b.isEvilShop,
                                    isSecret = b.isSecret,
                                    testTag = "inv_border_${b.id.lowercase()}",
                                    onClick = { onEquipBorderStyle(b) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(2.dp, b.accentColor, RoundedCornerShape(8.dp))
                                    )
                                }
                            }
                        }
                        if (ownedButtons.isNotEmpty()) {
                            InventorySectionLabel(stringResource(R.string.shop_section_buttons))
                            InventoryGrid(ownedButtons) { btn ->
                                InventoryItemShell(
                                    title = btn.displayName,
                                    description = btn.description,
                                    equipped = saveData.buttonStyle == btn.id,
                                    isVault = btn.isEvilShop,
                                    isSecret = btn.isSecret,
                                    testTag = "inv_button_${btn.id.lowercase()}",
                                    onClick = { onEquipButtonStyle(btn) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF472C94)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("BTN", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    ShopTab.SFX -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ownedSfx.forEach { pack ->
                                val equipped = saveData.blockSfxPack == pack.id
                                InventoryAudioRow(
                                    title = pack.displayName,
                                    description = pack.description,
                                    equipped = equipped,
                                    isVault = pack.isEvilShop,
                                    isSecret = pack.isSecret,
                                    isPreviewing = false,
                                    isMusic = false,
                                    showPreview = true,
                                    testTag = "inv_sfx_${pack.id.lowercase()}",
                                    previewTestTag = "inv_sfx_preview_${pack.id.lowercase()}",
                                    onSelect = { onEquipBlockSfxPack(pack) },
                                    onPreview = { onPreviewSfxPack(pack.id) }
                                )
                            }
                        }
                    }

                    ShopTab.CHARACTER -> {
                        PlayerModelCustomizerSection(
                            saveData = saveData,
                            ownedCharItems = ownedCharItems,
                            onEquipCharacterItem = onEquipCharacterItem,
                            onUpdateColors = onUpdatePlayerModelColors,
                            onResetSlot = onResetPlayerModelSlot,
                            onResetAll = onResetPlayerModelAll
                        )
                    }
                }

                // Collections Panel (save/restore snapshot preset sets)
                Spacer(modifier = Modifier.height(6.dp))
                CollectionsPanel(
                    saveData = saveData,
                    onEquipCollection = onEquipCollection,
                    onUnequipCollection = onUnequipCollection
                )

                Spacer(modifier = Modifier.height(2.dp))

                CosmicButton(
                    text = stringResource(R.string.inventory_open_shop),
                    icon = Icons.Rounded.Storefront,
                    onClick = onOpenShop,
                    testTag = "inventory_visit_shop_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showCreationStudio && ownsCreationRelic) {
        CreationStudioDialog(
            saveData = saveData,
            creationImages = creationImages,
            photoSensitivity = saveData.photoSensitivity,
            onApply = onApplyCreationOverride,
            onPickImage = onPickCreationImage,
            onRestoreDefault = onRestoreCreationDefault,
            onDismiss = { showCreationStudio = false }
        )
    }

    if (showCombinedShop && saveData.brothersReconciled) {
        TwinStarEmporiumDialog(
            saveData = saveData,
            dialogueState = combinedDialogueState,
            photoSensitivity = saveData.photoSensitivity,
            onClose = {
                showCombinedShop = false
                onCloseCombinedShop()
            },
            onContinueDialogue = onCombinedDialogueContinue,
            onTapAvatars = onTapCombinedAvatars,
            onAskAboutPast = onStartCombinedSecretLore,
            onBuyOrEquipTheme = onBuyOrEquipCombinedTheme,
            onBuyOrEquipSkin = onBuyOrEquipCombinedSkin,
            onBuyOrEquipTexture = onBuyOrEquipCombinedTexture,
            onBuyOrEquipParticle = onBuyOrEquipCombinedParticle,
            onBuyOrEquipBorder = onBuyOrEquipCombinedBorder,
            onBuyOrEquipButton = onBuyOrEquipCombinedButton,
            onBuyOrEquipClearFx = onBuyOrEquipCombinedClearFx,
            onBuyOrEquipGhostStyle = onBuyOrEquipCombinedGhost,
            onBuyOrEquipCharacterItem = onBuyOrEquipCombinedCharacter
        )
    }
}

@Composable
private fun InventorySectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.6.sp,
        color = StardustGold,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PlayerModelCustomizerSection(
    saveData: SaveData,
    ownedCharItems: List<CharacterItemDef>,
    onEquipCharacterItem: (CharacterItemDef) -> Unit,
    onUpdateColors: (String, String) -> Unit,
    onResetSlot: (CharacterItemSlot) -> Unit,
    onResetAll: () -> Unit
) {
    var primaryHex by remember(saveData.playerModel.primaryColorHex) {
        mutableStateOf(saveData.playerModel.primaryColorHex)
    }
    var accentHex by remember(saveData.playerModel.accentColorHex) {
        mutableStateOf(saveData.playerModel.accentColorHex)
    }
    val swatches = remember {
        listOf("#8F68FF", "#FFE15B", "#00E5FF", "#FF3366", "#53F3D9", "#FF9E2C")
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerModelCanvas(
                config = saveData.playerModel,
                photoSensitivity = saveData.photoSensitivity,
                modifier = Modifier.size(104.dp),
                testTag = "inventory_player_model_preview"
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "PILOT MODEL",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = StardustGold
                )
                Text(
                    text = "Equip owned headgear, suits, accessories & custom colors.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CosmicMuted
                )
                CosmicButton(
                    text = "RESET ALL",
                    icon = Icons.Rounded.Refresh,
                    onClick = onResetAll,
                    testTag = "player_model_reset_all",
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Primary & Accent color hex + swatches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = primaryHex,
                onValueChange = { raw ->
                    primaryHex = raw.take(7).uppercase()
                    if (HexColorUtils.isValidHex(primaryHex)) {
                        onUpdateColors(primaryHex, accentHex)
                    }
                },
                label = { Text("Primary Hex") },
                singleLine = true,
                isError = !HexColorUtils.isValidHex(primaryHex),
                modifier = Modifier
                    .weight(1f)
                    .testTag("player_model_primary_hex")
            )
            OutlinedTextField(
                value = accentHex,
                onValueChange = { raw ->
                    accentHex = raw.take(7).uppercase()
                    if (HexColorUtils.isValidHex(accentHex)) {
                        onUpdateColors(primaryHex, accentHex)
                    }
                },
                label = { Text("Accent Hex") },
                singleLine = true,
                isError = !HexColorUtils.isValidHex(accentHex),
                modifier = Modifier
                    .weight(1f)
                    .testTag("player_model_accent_hex")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SWATCH:", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = CosmicMuted)
            swatches.forEach { hex ->
                val col = Color(HexColorUtils.parseColorIntOrNull(hex) ?: 0xFF8F68FF.toInt())
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(col)
                        .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .clickable {
                            primaryHex = hex
                            onUpdateColors(hex, accentHex)
                        }
                )
            }
        }

        // Per-slot reset row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CharacterItemSlot.entries.take(3).forEach { slot ->
                CosmicButton(
                    text = "RST ${slot.label.take(3).uppercase()}",
                    onClick = { onResetSlot(slot) },
                    testTag = "player_model_reset_${slot.id}",
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                )
            }
        }

        InventorySectionLabel("OWNED CHARACTER ITEMS (${ownedCharItems.size})")
        InventoryGrid(ownedCharItems) { item ->
            val equipped = item.id in listOf(
                saveData.playerModel.headId,
                saveData.playerModel.faceId,
                saveData.playerModel.hairId,
                saveData.playerModel.outfitId,
                saveData.playerModel.accessoryId,
                saveData.playerModel.materialId
            )
            InventoryItemShell(
                title = item.displayName,
                description = "${item.slot.label}: ${item.description}",
                equipped = equipped,
                isVault = item.isEvilShop,
                isSecret = item.isSecret,
                testTag = "inv_char_${item.id.lowercase()}",
                onClick = { onEquipCharacterItem(item) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(item.previewColor)
                        .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Person, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

private fun themeSwatchColors(option: StarfallThemeOption): List<Color> = when (option) {
    StarfallThemeOption.Classic -> listOf(Color(0xFF0A081C), Color(0xFF211648))
    StarfallThemeOption.Nebula -> listOf(Color(0xFF21104C), Color(0xFF7B31C8))
    StarfallThemeOption.Supernova -> listOf(Color(0xFF3E0B22), Color(0xFF0F3B4C))
    StarfallThemeOption.Void -> listOf(Color(0xFF0D0417), Color(0xFF3D0C5E))
    StarfallThemeOption.Starlight -> listOf(Color(0xFF102446), Color(0xFF4F8CC9))
    StarfallThemeOption.Handheld89 -> listOf(Color(0xFF0F380F), Color(0xFF8BAC0F))
    StarfallThemeOption.AuroraBorealis -> listOf(Color(0xFF041D1D), Color(0xFF19FFB5), Color(0xFF7E4FFF))
    StarfallThemeOption.SolarFlare -> listOf(Color(0xFF280B04), Color(0xFFFF9E2C))
    StarfallThemeOption.CelestialSanctum -> listOf(Color(0xFF0B1C38), Color(0xFF3C6EB5), Color(0xFFFFE15B))
    StarfallThemeOption.EventHorizon -> listOf(Color(0xFF0A0208), Color(0xFFFF3366))
    StarfallThemeOption.CrimsonAbyss -> listOf(Color(0xFF15020C), Color(0xFFD61349))
    StarfallThemeOption.EclipseRift -> listOf(Color(0xFF050108), Color(0xFF00E5FF), Color(0xFFFF3366))
    StarfallThemeOption.DarkNova -> listOf(Color(0xFF12030B), Color(0xFFFF2B60), Color(0xFF7B0E3F))
    StarfallThemeOption.TwinHarmony -> listOf(Color(0xFF2A1648), Color(0xFFFFD56B), Color(0xFF00E5FF))
    StarfallThemeOption.Glitched -> listOf(Color(0xFF04020A), Color(0xFF00F0FF), Color(0xFFFF2B60))
}

@Composable
private fun LoadoutChip(icon: ImageVector, label: String, isVault: Boolean, isSecret: Boolean) {
    val border = when {
        isSecret -> Color(0xFF00F0FF)
        isVault -> QuantumCrimson
        else -> Color(0x887C5CE6)
    }
    val tint = when {
        isSecret -> Color(0xFF00F0FF)
        isVault -> QuantumCyan
        else -> StardustGold
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isVault || isSecret) Color(0xAA240716) else Color(0xAA190F2E))
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(13.dp))
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = CosmicText,
            maxLines = 1
        )
    }
}

@Composable
private fun <T> InventoryGrid(
    items: List<T>,
    card: @Composable (T) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) { card(pair[0]) }
                if (pair.size > 1) {
                    Box(modifier = Modifier.weight(1f)) { card(pair[1]) }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun InventoryItemShell(
    title: String,
    description: String,
    equipped: Boolean,
    isVault: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSecret: Boolean = false,
    preview: @Composable () -> Unit
) {
    val bgBrush = remember(equipped, isVault) {
        when {
            equipped && isVault -> Brush.verticalGradient(listOf(Color(0xEE350A22), Color(0xF5120410)))
            equipped -> Brush.verticalGradient(listOf(Color(0xE6361D6E), Color(0xF01C0E3C)))
            isVault -> Brush.verticalGradient(listOf(Color(0xCC1E0714), Color(0xE00C030A)))
            else -> Brush.verticalGradient(listOf(Color(0xCC211241), Color(0xE0110922)))
        }
    }
    val borderColor = when {
        equipped && (isVault || isSecret) -> QuantumCyan
        equipped -> StardustGold
        isSecret -> Color(0xAA00F0FF)
        isVault -> QuantumCrimson.copy(alpha = 0.72f)
        else -> Color(0xFF9C7CE0)
    }

    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(if (equipped) 1.6.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (isVault || isSecret) QuantumCyan else CosmicOwned),
                onClick = onClick
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        preview()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isSecret) {
                Text(
                    text = stringResource(R.string.inventory_secret_badge),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.sp,
                    color = Color(0xFF00F0FF),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xAA062430))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            } else if (isVault) {
                Text(
                    text = stringResource(R.string.inventory_vault_badge),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.sp,
                    color = QuantumCrimson,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xAA2B0516))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = CosmicMuted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (equipped) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (isVault) QuantumCyan else StardustGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = stringResource(R.string.theme_equipped),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = if (isVault) QuantumCyan else StardustGold
                )
            }
        } else {
            Text(
                text = stringResource(R.string.theme_owned),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (isVault) Color(0xFF53F3D9) else CosmicOwned
            )
        }
    }
}

@Composable
private fun InventoryAudioRow(
    title: String,
    description: String,
    equipped: Boolean,
    isVault: Boolean,
    isPreviewing: Boolean,
    isMusic: Boolean,
    showPreview: Boolean,
    testTag: String,
    previewTestTag: String,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    isSecret: Boolean = false
) {
    val bgBrush = remember(equipped, isVault) {
        when {
            equipped && isVault -> Brush.horizontalGradient(listOf(Color(0xEE350A22), Color(0xF5120410)))
            equipped -> Brush.horizontalGradient(listOf(Color(0xE6361D6E), Color(0xF01C0E3C)))
            isVault -> Brush.horizontalGradient(listOf(Color(0xCC1E0714), Color(0xE00C030A)))
            else -> Brush.horizontalGradient(listOf(Color(0xCC211241), Color(0xE0110922)))
        }
    }
    val borderColor = when {
        equipped && (isVault || isSecret) -> QuantumCyan
        equipped -> StardustGold
        isPreviewing -> Color(0xFF5DE6FF)
        isSecret -> Color(0xAA00F0FF)
        isVault -> QuantumCrimson.copy(alpha = 0.72f)
        else -> Color(0xFF9C7CE0)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(if (equipped || isPreviewing) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = CosmicOwned),
                onClick = onSelect
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showPreview) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag(previewTestTag)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isPreviewing) Color(0xFF1F4E68) else Color(0xFF28184B))
                    .border(
                        1.dp,
                        if (isPreviewing) Color(0xFF66EEFF) else Color(0xFF8160C2),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color(0xFF8AEFFF)),
                        onClick = onPreview
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isPreviewing -> Icons.Rounded.Stop
                        isMusic -> Icons.Rounded.PlayArrow
                        else -> Icons.Rounded.VolumeUp
                    },
                    contentDescription = if (isPreviewing) {
                        stringResource(R.string.shop_preview_stop)
                    } else {
                        stringResource(R.string.shop_preview_play)
                    },
                    tint = if (isPreviewing) Color(0xFF8DF3FF) else StardustGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF28184B))
                    .border(1.dp, Color(0xFF8160C2), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = StardustGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.8.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isSecret) {
                    Text(
                        text = stringResource(R.string.inventory_secret_badge),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.sp,
                        color = Color(0xFF00F0FF),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xAA062430))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                } else if (isVault) {
                    Text(
                        text = stringResource(R.string.inventory_vault_badge),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.sp,
                        color = QuantumCrimson,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xAA2B0516))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = CosmicMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (equipped) {
            Text(
                text = stringResource(R.string.theme_equipped),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = StardustGold
            )
        } else {
            Text(
                text = stringResource(R.string.theme_owned),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = CosmicOwned
            )
        }
    }
}
