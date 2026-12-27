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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.ClearFxOption
import com.example.model.DialogueState
import com.example.model.EVIL_SHOP_REVEAL_COST
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.SaveData
import com.example.model.ShopTab
import com.example.model.StarfallThemeOption
import com.example.ui.components.AudioShopRowCard
import com.example.ui.components.BlockSkinShopCard
import com.example.ui.components.ClearFxShopCard
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.GhostStyleShopCard
import com.example.ui.components.ShopCategoryTabBar
import com.example.ui.components.ThemeShopCard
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
    onBuyOrEquipMusicTrack: (GameplayMusicTrack) -> Unit,
    onBuyOrEquipBlockSfxPack: (BlockSfxPackOption) -> Unit,
    onBuyOrEquipClearFx: (ClearFxOption) -> Unit,
    onBuyOrEquipGhostStyle: (GhostStyleOption) -> Unit,
    onPreviewMusic: (String) -> Unit,
    onStopMusicPreview: () -> Unit,
    onPreviewSfxPack: (String) -> Unit,
    onDialogueContinue: () -> Unit,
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
                                        val skins = BlockSkinOption.cosmicItems
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            skins.chunked(2).forEach { pair ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    pair.forEach { skin ->
                                                        BlockSkinShopCard(
                                                            option = skin,
                                                            owned = skin.id in saveData.ownedBlockSkins,
                                                            equipped = saveData.blockSkin == skin.id,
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
                                    }

                                    ShopTab.MUSIC -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.shop_music_hint),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CosmicMuted,
                                                fontSize = 11.sp
                                            )
                                            GameplayMusicTrack.cosmicShopTracks.forEach { track ->
                                                AudioShopRowCard(
                                                    title = track.label,
                                                    description = track.description,
                                                    cost = track.cost,
                                                    owned = track.id in saveData.ownedMusicTracks,
                                                    equipped = saveData.musicTrack == track.id,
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

                                    ShopTab.THEMES -> {
                                        val themes = StarfallThemeOption.cosmicItems
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            themes.chunked(2).forEach { pair ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    pair.forEach { theme ->
                                                        ThemeShopCard(
                                                            option = theme,
                                                            owned = theme.id in saveData.ownedThemes,
                                                            equipped = saveData.theme == theme.id,
                                                            onClick = { onBuyOrEquipTheme(theme) },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.SFX -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.shop_sfx_hint),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CosmicMuted,
                                                fontSize = 11.sp
                                            )
                                            BlockSfxPackOption.cosmicItems.forEach { pack ->
                                                AudioShopRowCard(
                                                    title = pack.displayName,
                                                    description = pack.description,
                                                    cost = pack.cost,
                                                    owned = pack.id in saveData.ownedBlockSfxPacks,
                                                    equipped = saveData.blockSfxPack == pack.id,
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

                                    ShopTab.MORE -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.shop_section_clear_fx),
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                letterSpacing = 1.4.sp,
                                                color = StardustGold
                                            )
                                            ClearFxOption.cosmicItems.chunked(2).forEach { pair ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    pair.forEach { fx ->
                                                        ClearFxShopCard(
                                                            option = fx,
                                                            owned = fx.id in saveData.ownedClearFx,
                                                            equipped = saveData.clearFx == fx.id,
                                                            photoSensitivity = saveData.photoSensitivity,
                                                            onClick = { onBuyOrEquipClearFx(fx) },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }

                                            Text(
                                                text = stringResource(R.string.shop_section_ghost_style),
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                letterSpacing = 1.4.sp,
                                                color = StardustGold,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                            GhostStyleOption.cosmicItems.chunked(2).forEach { pair ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    pair.forEach { style ->
                                                        GhostStyleShopCard(
                                                            option = style,
                                                            owned = style.id in saveData.ownedGhostStyles,
                                                            equipped = saveData.ghostStyle == style.id,
                                                            onClick = { onBuyOrEquipGhostStyle(style) },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }

                                            // Dark Vault shortcut inside MORE tab (only shown after Dark Vault is unlocked)
                                            if (saveData.evilShopUnlocked) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 6.dp)
                                                        .testTag("shop_more_dark_vault_card")
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(
                                                            Brush.horizontalGradient(
                                                                listOf(Color(0xEE2B0719), Color(0xEE11030E))
                                                            )
                                                        )
                                                        .border(
                                                            1.2.dp,
                                                            QuantumCyan,
                                                            RoundedCornerShape(16.dp)
                                                        )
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
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.BlurOn,
                                                        contentDescription = null,
                                                        tint = QuantumCyan,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = stringResource(R.string.shop_dark_vault_shortcut),
                                                            fontFamily = SpaceGroteskFontFamily,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 12.sp,
                                                            letterSpacing = 1.2.sp,
                                                            color = Color(0xFFFFD6DF)
                                                        )
                                                        Text(
                                                            text = stringResource(R.string.shop_dark_vault_open_desc),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontSize = 10.sp,
                                                            color = Color(0xFFB38FA0),
                                                            maxLines = 2
                                                        )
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
                Text(
                    text = dialogueState.displayedText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CosmicText,
                    lineHeight = 21.sp,
                    modifier = Modifier.weight(1f)
                )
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

