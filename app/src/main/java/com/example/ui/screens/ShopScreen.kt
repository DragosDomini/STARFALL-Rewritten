package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.CatalogCompletion
import com.example.model.CharacterItemDef
import com.example.model.ClearFxOption
import com.example.model.DialogueState
import com.example.model.EVIL_SHOP_REVEAL_COST
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.ParticleStyleOption
import com.example.model.STARFALL_CHARACTER_ITEMS
import com.example.model.SaveData
import com.example.model.SecretLoreGates
import com.example.model.ShopTab
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.ui.components.AudioShopRowCard
import com.example.ui.components.BlockSkinShopCard
import com.example.ui.components.BlockTextureShopCard
import com.example.ui.components.CharacterItemShopCard
import com.example.ui.components.ClearFxShopCard
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.GhostStyleShopCard
import com.example.ui.components.ParticleStyleShopCard
import com.example.ui.components.ShopCategoryTabBar
import com.example.ui.components.ThemeShopCard
import com.example.ui.components.UiBorderShopCard
import com.example.ui.components.UiButtonShopCard
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicOwned
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

@Composable
fun ShopScreen(
    saveData: SaveData,
    dialogueState: DialogueState,
    previewingTrackId: String?,
    onBack: () -> Unit,
    onTapShopkeeper: () -> Unit,
    onBuyOrEquipTheme: (StarfallThemeOption) -> Unit,
    onBuyOrEquipBlockSkin: (BlockSkinOption) -> Unit,
    onBuyOrEquipBlockTexture: (BlockTextureOption) -> Unit,
    onBuyOrEquipParticleStyle: (ParticleStyleOption) -> Unit,
    onBuyOrEquipBorderStyle: (UiBorderOption) -> Unit,
    onBuyOrEquipButtonStyle: (UiButtonOption) -> Unit,
    onBuyOrEquipMusicTrack: (GameplayMusicTrack) -> Unit,
    onBuyOrEquipBlockSfxPack: (BlockSfxPackOption) -> Unit,
    onBuyOrEquipClearFx: (ClearFxOption) -> Unit,
    onBuyOrEquipGhostStyle: (GhostStyleOption) -> Unit,
    onBuyOrEquipCharacterItem: (CharacterItemDef) -> Unit,
    onPreviewMusic: (String) -> Unit,
    onStopMusicPreview: () -> Unit,
    onPreviewSfxPack: (String) -> Unit,
    onDialogueContinue: () -> Unit,
    onStartSecretLore: () -> Unit,
    onOpenEvilShop: () -> Unit,
    onUnlockEvilShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onStopMusicPreview()
        onBack()
    }
    DisposableEffect(Unit) {
        onDispose { onStopMusicPreview() }
    }

    var selectedTab by remember { mutableStateOf(ShopTab.SKINS) }
    val context = LocalContext.current
    val isPeeved = saveData.shopkeeperClicks >= 25

    val sceneBrush = remember(isPeeved) {
        if (isPeeved) {
            Brush.verticalGradient(listOf(Color(0x8E160828), Color(0xC612061E)))
        } else {
            Brush.verticalGradient(listOf(Color(0x5A0A0616), Color(0xA8110820)))
        }
    }
    val standBrush = remember {
        Brush.verticalGradient(listOf(Color(0xD6211136), Color(0xE80C0716)))
    }
    val dialogueBrush = remember {
        Brush.verticalGradient(listOf(Color(0xFA130B25), Color(0xFA090611)))
    }
    val sceneBorder = if (isPeeved) Color(0x999B36E9) else Color(0x88C8A16E)
    val standBorder = Color(0x99B48C66)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .padding(bottom = if (dialogueState.visible) 130.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CosmicBackRow(
                    label = stringResource(R.string.action_back_menu),
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    onClick = {
                        onStopMusicPreview()
                        onBack()
                    },
                    testTag = "shop_back_button",
                    modifier = Modifier.weight(1f)
                )
                if (saveData.evilShopUnlocked) {
                    Row(
                        modifier = Modifier
                            .testTag("shop_dark_vault_shortcut")
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xE63D0920), Color(0xE6140614))))
                            .border(1.2.dp, QuantumCrimson, RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = QuantumCyan),
                                onClick = {
                                    onStopMusicPreview()
                                    onOpenEvilShop()
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BlurOn,
                            contentDescription = null,
                            tint = QuantumCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.shop_dark_vault_shortcut),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = Color(0xFFFFD1DF)
                        )
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color.Black,
                        spotColor = Color(0xFF5F3BDC)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.2.dp, sceneBorder, RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cosmic_shop_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(sceneBrush)
                )
                val isWide = maxWidth >= 700.dp
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    val shopkeeperContent: @Composable (Modifier) -> Unit = { mod ->
                        com.example.ui.components.ShopkeeperAvatar(
                            isSpeaking = dialogueState.isSpeaking,
                            voiceAmplitude = dialogueState.voiceAmplitude,
                            photoSensitivity = saveData.photoSensitivity,
                            isPeeved = isPeeved,
                            reactionToken = dialogueState.reactionToken,
                            reactionType = dialogueState.reactionType,
                            dialogueText = dialogueState.fullText,
                            activeAction = dialogueState.activeAction,
                            actionToken = dialogueState.actionToken,
                            onTap = onTapShopkeeper,
                            modifier = mod
                        )
                    }

                    val standContent: @Composable (Modifier) -> Unit = { mod ->
                        Column(
                            modifier = mod
                                .clip(RoundedCornerShape(22.dp))
                                .background(standBrush)
                                .border(1.2.dp, standBorder, RoundedCornerShape(22.dp))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = CosmicOwned, modifier = Modifier.size(18.dp))
                                Text(
                                    text = stringResource(R.string.shop_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CosmicText
                                )
                                Icon(Icons.Rounded.AutoAwesome, null, tint = CosmicOwned, modifier = Modifier.size(18.dp))
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.shop_stardust_label),
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.2.sp,
                                    color = CosmicMuted
                                )
                                Icon(Icons.Rounded.AutoAwesome, null, tint = StardustGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = saveData.stardust.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = CosmicText
                                )
                            }

                            // Shop Completion Progress + Secret Lore Button
                            val cosmicOwned = remember(saveData) { CatalogCompletion.cosmicOwnedCount(saveData) }
                            val cosmicTotal = remember { CatalogCompletion.cosmicPurchasableCount() }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.shop_completion_progress, cosmicOwned, cosmicTotal),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = CosmicOwned
                                )
                                val secretLoreUnlocked = remember(saveData) {
                                    SecretLoreGates.canAccessCosmicSecretLore(saveData)
                                }
                                if (secretLoreUnlocked) {
                                    Row(
                                        modifier = Modifier
                                            .testTag("shop_secret_lore_button")
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xBB2C1854))
                                            .border(1.dp, StardustGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = StardustGold),
                                                onClick = onStartSecretLore
                                            )
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Forum, null, tint = StardustGold, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = stringResource(R.string.shop_secret_lore_btn),
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = StardustGold
                                        )
                                    }
                                }
                            }

                            ShopCategoryTabBar(
                                selectedTab = selectedTab,
                                onSelectTab = { tab ->
                                    if (tab != ShopTab.MUSIC && previewingTrackId != null) {
                                        onStopMusicPreview()
                                    }
                                    selectedTab = tab
                                }
                            )

                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                                        fadeOut(tween(140, easing = FastOutSlowInEasing))
                                },
                                label = "shop_tab_content",
                                modifier = Modifier.fillMaxWidth()
                            ) { tab ->
                                when (tab) {
                                    ShopTab.SKINS -> {
                                        val skins = remember(saveData.ownedBlockSkins) {
                                            BlockSkinOption.cosmicItems.filter { it.id !in saveData.ownedBlockSkins }
                                        }
                                        val textures = remember(saveData.ownedBlockTextures) {
                                            BlockTextureOption.cosmicItems.filter { it.id !in saveData.ownedBlockTextures }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (skins.isEmpty() && textures.isEmpty()) {
                                                ShopEmptyState(
                                                    text = "All skins and textures are owned — equip them in Inventory.",
                                                    testTag = "shop_empty_skins"
                                                )
                                            }
                                            if (skins.isNotEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.shop_section_skins),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold
                                                )
                                                skins.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { skin ->
                                                            BlockSkinShopCard(
                                                                option = skin,
                                                                owned = false,
                                                                equipped = false,
                                                                photoSensitivity = saveData.photoSensitivity,
                                                                threeD = saveData.threeD,
                                                                onClick = { onBuyOrEquipBlockSkin(skin) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                            if (textures.isNotEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.shop_section_textures),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold,
                                                    modifier = Modifier.padding(top = if (skins.isNotEmpty()) 4.dp else 0.dp)
                                                )
                                                textures.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { tex ->
                                                            BlockTextureShopCard(
                                                                option = tex,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipBlockTexture(tex) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.GHOST -> {
                                        val ghosts = remember(saveData.ownedGhostStyles) {
                                            GhostStyleOption.cosmicItems.filter { it.id !in saveData.ownedGhostStyles }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (ghosts.isEmpty()) {
                                                ShopEmptyState(
                                                    text = "All ghost styles are owned — equip them in Inventory.",
                                                    testTag = "shop_empty_ghost"
                                                )
                                            } else {
                                                Text(
                                                    text = stringResource(R.string.shop_section_ghost_style),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold
                                                )
                                                ghosts.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { style ->
                                                            GhostStyleShopCard(
                                                                option = style,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipGhostStyle(style) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.CLEAR_FX -> {
                                        val clearFx = remember(saveData.ownedClearFx) {
                                            ClearFxOption.cosmicItems.filter { it.id !in saveData.ownedClearFx }
                                        }
                                        val particles = remember(saveData.ownedParticleStyles) {
                                            ParticleStyleOption.cosmicItems.filter { it.id !in saveData.ownedParticleStyles }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (clearFx.isEmpty() && particles.isEmpty()) {
                                                ShopEmptyState(
                                                    text = "All clear effects and particles are owned — equip them in Inventory.",
                                                    testTag = "shop_empty_clear_fx"
                                                )
                                            }
                                            if (clearFx.isNotEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.shop_section_clear_fx),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold
                                                )
                                                clearFx.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { fx ->
                                                            ClearFxShopCard(
                                                                option = fx,
                                                                owned = false,
                                                                equipped = false,
                                                                photoSensitivity = saveData.photoSensitivity,
                                                                onClick = { onBuyOrEquipClearFx(fx) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                            if (particles.isNotEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.shop_section_particles),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold,
                                                    modifier = Modifier.padding(top = if (clearFx.isNotEmpty()) 4.dp else 0.dp)
                                                )
                                                particles.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { p ->
                                                            ParticleStyleShopCard(
                                                                option = p,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipParticleStyle(p) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.MUSIC -> {
                                        val tracks = remember(saveData.ownedMusicTracks) {
                                            GameplayMusicTrack.cosmicShopTracks.filter { it.id !in saveData.ownedMusicTracks }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (tracks.isEmpty()) {
                                                ShopEmptyState(
                                                    text = "All music tracks are owned — equip them in Inventory.",
                                                    testTag = "shop_empty_music"
                                                )
                                            } else {
                                                Text(
                                                    text = stringResource(R.string.shop_music_hint),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = CosmicMuted,
                                                    fontSize = 11.sp
                                                )
                                                tracks.forEach { track ->
                                                    AudioShopRowCard(
                                                        title = track.label,
                                                        description = track.description,
                                                        cost = track.cost,
                                                        owned = false,
                                                        equipped = false,
                                                        isPreviewing = previewingTrackId == track.id,
                                                        isMusic = true,
                                                        testTag = "shop_music_${track.id.lowercase()}",
                                                        previewTestTag = "shop_music_preview_${track.id.lowercase()}",
                                                        onSelect = { onBuyOrEquipMusicTrack(track) },
                                                        onPreview = { onPreviewMusic(track.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.THEMES -> {
                                        val themes = remember(saveData.ownedThemes) {
                                            StarfallThemeOption.cosmicItems.filter { it.id !in saveData.ownedThemes }
                                        }
                                        val borders = remember(saveData.ownedBorderStyles) {
                                            UiBorderOption.cosmicItems.filter { it.id !in saveData.ownedBorderStyles }
                                        }
                                        val buttons = remember(saveData.ownedButtonStyles) {
                                            UiButtonOption.cosmicItems.filter { it.id !in saveData.ownedButtonStyles }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (themes.isEmpty() && borders.isEmpty() && buttons.isEmpty()) {
                                                ShopEmptyState(
                                                    text = "All themes, borders, and buttons are owned — equip them in Inventory.",
                                                    testTag = "shop_empty_themes"
                                                )
                                            }
                                            if (themes.isNotEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.shop_section_themes),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold
                                                )
                                                themes.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { theme ->
                                                            ThemeShopCard(
                                                                option = theme,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipTheme(theme) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                            if (borders.isNotEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.shop_section_borders),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold,
                                                    modifier = Modifier.padding(top = if (themes.isNotEmpty()) 4.dp else 0.dp)
                                                )
                                                borders.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { b ->
                                                            UiBorderShopCard(
                                                                option = b,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipBorderStyle(b) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                            if (buttons.isNotEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.shop_section_buttons),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold,
                                                    modifier = Modifier.padding(top = if (themes.isNotEmpty() || borders.isNotEmpty()) 4.dp else 0.dp)
                                                )
                                                buttons.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { btn ->
                                                            UiButtonShopCard(
                                                                option = btn,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipButtonStyle(btn) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.SFX -> {
                                        val sfxPacks = remember(saveData.ownedBlockSfxPacks) {
                                            BlockSfxPackOption.cosmicItems.filter { it.id !in saveData.ownedBlockSfxPacks }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (sfxPacks.isEmpty()) {
                                                ShopEmptyState(
                                                    text = "All sound packs are owned — equip them in Inventory.",
                                                    testTag = "shop_empty_sfx"
                                                )
                                            } else {
                                                Text(
                                                    text = stringResource(R.string.shop_sfx_hint),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = CosmicMuted,
                                                    fontSize = 11.sp
                                                )
                                                sfxPacks.forEach { pack ->
                                                    AudioShopRowCard(
                                                        title = pack.displayName,
                                                        description = pack.description,
                                                        cost = pack.cost,
                                                        owned = false,
                                                        equipped = false,
                                                        isPreviewing = false,
                                                        isMusic = false,
                                                        testTag = "shop_sfx_${pack.id.lowercase()}",
                                                        previewTestTag = "shop_sfx_preview_${pack.id.lowercase()}",
                                                        onSelect = { onBuyOrEquipBlockSfxPack(pack) },
                                                        onPreview = { onPreviewSfxPack(pack.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.CHARACTER -> {
                                        val cosmicCharItems = remember(saveData.ownedCharacterItems) {
                                            STARFALL_CHARACTER_ITEMS.filter {
                                                !it.isEvilShop && !it.isCombinedShop && !it.isSecret &&
                                                    it.id !in saveData.ownedCharacterItems
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (cosmicCharItems.isEmpty()) {
                                                ShopEmptyState(
                                                    text = "All character items here are owned — equip them in Inventory.",
                                                    testTag = "shop_empty_character"
                                                )
                                            } else {
                                                Text(
                                                    text = stringResource(R.string.shop_section_character),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 1.4.sp,
                                                    color = StardustGold
                                                )
                                                cosmicCharItems.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { item ->
                                                            CharacterItemShopCard(
                                                                item = item,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipCharacterItem(item) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.shop_credit_prefix),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CosmicMuted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = stringResource(R.string.shop_credit_author),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = TextDecoration.Underline
                                    ),
                                    color = Color(0xFFC1ADFF),
                                    fontSize = 12.sp,
                                    modifier = Modifier.clickable {
                                        runCatching {
                                            val intent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://guns.lol/cyndyraeternum")
                                            )
                                            context.startActivity(intent)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            shopkeeperContent(Modifier.weight(0.90f))
                            standContent(Modifier.weight(1.10f))
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            shopkeeperContent(Modifier.fillMaxWidth(0.76f))
                            standContent(Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }

        if (dialogueState.visible) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .shadow(16.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(dialogueBrush)
                    .border(2.dp, Color(0xFF9D73EB), RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = CosmicOwned),
                        onClick = onDialogueContinue
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (!dialogueState.speakerLabel.isNullOrBlank() || dialogueState.chainTotalSteps > 0) {
                        val headerText = buildString {
                            if (!dialogueState.speakerLabel.isNullOrBlank()) append(dialogueState.speakerLabel)
                            if (dialogueState.chainTotalSteps > 0) {
                                if (isNotEmpty()) append(" • ")
                                append("${dialogueState.chainStepIndex + 1}/${dialogueState.chainTotalSteps}")
                            }
                        }
                        Text(
                            text = headerText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = StardustGold
                        )
                    }
                    Text(
                        text = dialogueState.displayedText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CosmicText,
                        lineHeight = 21.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dialogue_continue_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF231347))
                        .border(1.dp, CosmicBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Continue dialogue",
                        tint = CosmicText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopEmptyState(
    text: String,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x99190E33))
            .border(1.dp, CosmicOwned.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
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
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = CosmicMuted,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}
