package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.BlockSkinPreviewSwatch
import com.example.ui.components.BlockTextureShopCard
import com.example.ui.components.CharacterItemShopCard
import com.example.ui.components.ClearFxPreviewSwatch
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.EvilShopkeeperAvatar
import com.example.ui.components.GhostStylePreviewSwatch
import com.example.ui.components.ParticleStyleShopCard
import com.example.ui.components.ShopCategoryTabBar
import com.example.ui.components.UiBorderShopCard
import com.example.ui.components.UiButtonShopCard
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

val QuantumCyan = Color(0xFF00E5FF)
val QuantumCrimson = Color(0xFFFF3366)
private val EvilCardBg = Color(0xDC140712)
private val EvilBorder = Color(0xBBFF3366)
private val EvilOwned = Color(0xFF53F3D9)

/**
 * Secret Void Market hidden behind the Settings screen (and reachable via shortcut from Cosmic Shop once unlocked).
 * Starts shrouded in darkness with only the Evil Twin's glowing crimson eyes visible until the player
 * pays [EVIL_SHOP_REVEAL_COST] Stardust to shatter the veil. Wares exclusively accept Quantum Dust.
 */
@Composable
fun EvilShopScreen(
    saveData: SaveData,
    dialogueState: DialogueState,
    previewingTrackId: String?,
    onBack: () -> Unit,
    onTapEvilShopkeeper: () -> Unit,
    onUnlockEvilShop: () -> Unit,
    onBuyOrEquipEvilTheme: (StarfallThemeOption) -> Unit,
    onBuyOrEquipEvilBlockSkin: (BlockSkinOption) -> Unit,
    onBuyOrEquipEvilBlockTexture: (BlockTextureOption) -> Unit,
    onBuyOrEquipEvilParticleStyle: (ParticleStyleOption) -> Unit,
    onBuyOrEquipEvilBorderStyle: (UiBorderOption) -> Unit,
    onBuyOrEquipEvilButtonStyle: (UiButtonOption) -> Unit,
    onBuyOrEquipEvilMusicTrack: (GameplayMusicTrack) -> Unit,
    onBuyOrEquipEvilBlockSfxPack: (BlockSfxPackOption) -> Unit,
    onBuyOrEquipEvilClearFx: (ClearFxOption) -> Unit,
    onBuyOrEquipEvilGhostStyle: (GhostStyleOption) -> Unit,
    onBuyOrEquipEvilCharacterItem: (CharacterItemDef) -> Unit,
    onPreviewMusic: (String) -> Unit,
    onStopMusicPreview: () -> Unit,
    onPreviewSfxPack: (String) -> Unit,
    onDialogueContinue: () -> Unit,
    onStartSecretLore: () -> Unit,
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
    var previousUnlocked by remember { mutableStateOf(saveData.evilShopUnlocked) }
    val revealFlash = remember { Animatable(0f) }

    LaunchedEffect(saveData.evilShopUnlocked) {
        if (saveData.evilShopUnlocked && !previousUnlocked) {
            previousUnlocked = true
            if (!saveData.photoSensitivity) {
                revealFlash.snapTo(1f)
                revealFlash.animateTo(0f, tween(900, easing = FastOutSlowInEasing))
            }
        }
    }

    val isUnlocked = saveData.evilShopUnlocked
    val isPeeved = saveData.evilShopClicks >= 10
    val sceneBrush = remember {
        Brush.verticalGradient(listOf(Color(0x6612030C), Color(0xC908020A)))
    }
    val standBrush = remember {
        Brush.verticalGradient(listOf(Color(0xE01C0714), Color(0xEE09030A)))
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .padding(bottom = if (dialogueState.visible) 136.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CosmicBackRow(
                label = stringResource(R.string.action_back_settings),
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                onClick = {
                    onStopMusicPreview()
                    onBack()
                },
                testTag = "evil_shop_back_button"
            )

            if (!isUnlocked) {
                // Entire Dark Vault shop & any text is hidden until 6,666 Stardust is paid:
                // Only glowing eyes in total darkness + minimal 6,666 Stardust tribute trigger.
                val canAfford = saveData.stardust >= EVIL_SHOP_REVEAL_COST
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF010003))
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    EvilShopkeeperAvatar(
                        revealed = false,
                        isSpeaking = dialogueState.isSpeaking,
                        voiceAmplitude = dialogueState.voiceAmplitude,
                        photoSensitivity = saveData.photoSensitivity,
                        isPeeved = isPeeved,
                        reactionToken = dialogueState.reactionToken,
                        reactionType = dialogueState.reactionType,
                        revealFlash = revealFlash.value,
                        onTap = onTapEvilShopkeeper,
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .widthIn(max = 270.dp)
                    )

                    Row(
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("evil_shop_unlock_button")
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF090208))
                            .border(
                                width = 1.2.dp,
                                color = if (canAfford) StardustGold else Color(0xFF3A0F20),
                                shape = RoundedCornerShape(999.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = if (canAfford) StardustGold else QuantumCrimson),
                                onClick = onUnlockEvilShop
                            )
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (canAfford) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = "6,666",
                            tint = if (canAfford) StardustGold else QuantumCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (canAfford) StardustGold else Color(0xFF8C6635),
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "6,666",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = if (canAfford) StardustGold else Color(0xFF9C7B52)
                        )
                    }
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1020.dp)
                        .shadow(
                            elevation = 20.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = Color.Black,
                            spotColor = QuantumCrimson
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .border(1.4.dp, Color(0x99FF3366), RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_evil_shop_bg),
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

                    val portraitContent: @Composable (Modifier) -> Unit = { mod ->
                        EvilShopkeeperAvatar(
                            revealed = true,
                            isSpeaking = dialogueState.isSpeaking,
                            voiceAmplitude = dialogueState.voiceAmplitude,
                            photoSensitivity = saveData.photoSensitivity,
                            isPeeved = isPeeved,
                            reactionToken = dialogueState.reactionToken,
                            reactionType = dialogueState.reactionType,
                            revealFlash = revealFlash.value,
                            onTap = onTapEvilShopkeeper,
                            modifier = mod
                        )
                    }

                    val waresContent: @Composable (Modifier) -> Unit = { mod ->
                        Column(
                            modifier = mod
                                .clip(RoundedCornerShape(22.dp))
                                .background(standBrush)
                                .border(1.2.dp, Color(0x88FF3366), RoundedCornerShape(22.dp))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.evil_shop_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFFFD6DF),
                                letterSpacing = 2.sp,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xDD130516))
                                    .border(1.dp, QuantumCyan.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.BlurOn, null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                                Text(
                                    text = stringResource(R.string.quantum_dust_label),
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = Color(0xFFB5F4FF)
                                )
                                Text(
                                    text = saveData.quantumDust.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = QuantumCyan
                                )
                            }

                            // Veteran-only reminder chip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x882E0618))
                                    .border(1.dp, Color(0x55FF3366), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Lock, null, tint = QuantumCrimson, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = stringResource(R.string.evil_shop_veteran_hint),
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFFBCCB),
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Completion Progress + Whisper Past Secret Lore trigger
                            val vaultOwned = remember(saveData) { CatalogCompletion.darkVaultOwnedCount(saveData) }
                            val vaultTotal = remember { CatalogCompletion.darkVaultPurchasableCount() }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.evil_completion_progress, vaultOwned, vaultTotal),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = EvilOwned
                                )
                                val secretLoreUnlocked = remember(saveData) {
                                    SecretLoreGates.canAccessVaultSecretLore(saveData)
                                }
                                if (secretLoreUnlocked) {
                                    Row(
                                        modifier = Modifier
                                            .testTag("evil_secret_lore_button")
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xCC33091B))
                                            .border(1.dp, QuantumCrimson.copy(alpha = 0.72f), RoundedCornerShape(10.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = QuantumCyan),
                                                onClick = onStartSecretLore
                                            )
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Forum, null, tint = QuantumCyan, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = stringResource(R.string.evil_secret_lore_btn),
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = QuantumCyan
                                        )
                                    }
                                }
                            }

                            // 7 Category Tabs matching the Cosmic Shop
                            ShopCategoryTabBar(
                                selectedTab = selectedTab,
                                onSelectTab = { tab ->
                                    if (tab != ShopTab.MUSIC && previewingTrackId != null) {
                                        onStopMusicPreview()
                                    }
                                    selectedTab = tab
                                },
                                evilAccent = true
                            )

                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                                        fadeOut(tween(140, easing = FastOutSlowInEasing))
                                },
                                label = "evil_shop_tab_content",
                                modifier = Modifier.fillMaxWidth()
                            ) { tab ->
                                when (tab) {
                                    ShopTab.SKINS -> {
                                        val skins = remember(saveData.ownedBlockSkins) {
                                            BlockSkinOption.evilItems.filter { it.id !in saveData.ownedBlockSkins }
                                        }
                                        val textures = remember(saveData.ownedBlockTextures) {
                                            BlockTextureOption.evilItems.filter { it.id !in saveData.ownedBlockTextures }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (skins.isEmpty() && textures.isEmpty()) {
                                                EvilEmptyState(
                                                    text = "All vault skins and textures are owned — equip them in Inventory.",
                                                    testTag = "evil_empty_skins"
                                                )
                                            }
                                            if (skins.isNotEmpty()) {
                                                EvilSectionHeader(stringResource(R.string.shop_section_skins))
                                                skins.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { skin ->
                                                            EvilItemShell(
                                                                title = skin.displayName,
                                                                description = skin.description,
                                                                quantumCost = skin.quantumCost,
                                                                owned = false,
                                                                equipped = false,
                                                                testTag = "evil_skin_${skin.id.lowercase()}",
                                                                onClick = { onBuyOrEquipEvilBlockSkin(skin) },
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .height(48.dp)
                                                                        .clip(RoundedCornerShape(10.dp))
                                                                        .background(Color(0xBB09030A))
                                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    BlockSkinPreviewSwatch(
                                                                        skin = skin,
                                                                        photoSensitivity = saveData.photoSensitivity,
                                                                        threeD = saveData.threeD,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(30.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                            if (textures.isNotEmpty()) {
                                                EvilSectionHeader(stringResource(R.string.shop_section_textures))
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
                                                                onClick = { onBuyOrEquipEvilBlockTexture(tex) },
                                                                useQuantum = true,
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
                                            GhostStyleOption.evilItems.filter { it.id !in saveData.ownedGhostStyles }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (ghosts.isEmpty()) {
                                                EvilEmptyState(
                                                    text = "All vault ghost styles are owned — equip them in Inventory.",
                                                    testTag = "evil_empty_ghost"
                                                )
                                            } else {
                                                EvilSectionHeader(stringResource(R.string.shop_section_ghost_style))
                                                ghosts.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { style ->
                                                            EvilItemShell(
                                                                title = style.displayName,
                                                                description = style.description,
                                                                quantumCost = style.quantumCost,
                                                                owned = false,
                                                                equipped = false,
                                                                testTag = "evil_ghost_${style.id.lowercase()}",
                                                                onClick = { onBuyOrEquipEvilGhostStyle(style) },
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .height(44.dp)
                                                                        .clip(RoundedCornerShape(10.dp))
                                                                        .background(Color(0xBB09030A))
                                                                        .padding(horizontal = 8.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    GhostStylePreviewSwatch(
                                                                        ghostStyle = style,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(26.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.CLEAR_FX -> {
                                        val clearFx = remember(saveData.ownedClearFx) {
                                            ClearFxOption.evilItems.filter { it.id !in saveData.ownedClearFx }
                                        }
                                        val particles = remember(saveData.ownedParticleStyles) {
                                            ParticleStyleOption.evilItems.filter { it.id !in saveData.ownedParticleStyles }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (clearFx.isEmpty() && particles.isEmpty()) {
                                                EvilEmptyState(
                                                    text = "All vault effects and particles are owned — equip them in Inventory.",
                                                    testTag = "evil_empty_clear_fx"
                                                )
                                            }
                                            if (clearFx.isNotEmpty()) {
                                                EvilSectionHeader(stringResource(R.string.shop_section_clear_fx))
                                                clearFx.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { fx ->
                                                            EvilItemShell(
                                                                title = fx.displayName,
                                                                description = fx.description,
                                                                quantumCost = fx.quantumCost,
                                                                owned = false,
                                                                equipped = false,
                                                                testTag = "evil_fx_${fx.id.lowercase()}",
                                                                onClick = { onBuyOrEquipEvilClearFx(fx) },
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .height(44.dp)
                                                                        .clip(RoundedCornerShape(10.dp))
                                                                        .background(Color(0xBB09030A))
                                                                        .padding(horizontal = 8.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    ClearFxPreviewSwatch(
                                                                        clearFx = fx,
                                                                        photoSensitivity = saveData.photoSensitivity,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(26.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                            if (particles.isNotEmpty()) {
                                                EvilSectionHeader(stringResource(R.string.shop_section_particles))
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
                                                                onClick = { onBuyOrEquipEvilParticleStyle(p) },
                                                                useQuantum = true,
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
                                            GameplayMusicTrack.evilItems.filter { it.id !in saveData.ownedMusicTracks }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (tracks.isEmpty()) {
                                                EvilEmptyState(
                                                    text = "All vault music tracks are owned — equip them in Inventory.",
                                                    testTag = "evil_empty_music"
                                                )
                                            } else {
                                                Text(
                                                    text = stringResource(R.string.shop_music_hint),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFFB38FA0),
                                                    fontSize = 11.sp
                                                )
                                                tracks.forEach { track ->
                                                    val isPreviewing = previewingTrackId == track.id
                                                    EvilAudioRow(
                                                        title = track.label,
                                                        description = track.description,
                                                        quantumCost = track.quantumCost,
                                                        owned = false,
                                                        equipped = false,
                                                        isPreviewing = isPreviewing,
                                                        isMusic = true,
                                                        testTag = "evil_music_${track.id.lowercase()}",
                                                        previewTestTag = "evil_music_preview_${track.id.lowercase()}",
                                                        onSelect = { onBuyOrEquipEvilMusicTrack(track) },
                                                        onPreview = { onPreviewMusic(track.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.THEMES -> {
                                        val themes = remember(saveData.ownedThemes) {
                                            StarfallThemeOption.evilItems.filter { it.id !in saveData.ownedThemes }
                                        }
                                        val borders = remember(saveData.ownedBorderStyles) {
                                            UiBorderOption.evilItems.filter { it.id !in saveData.ownedBorderStyles }
                                        }
                                        val buttons = remember(saveData.ownedButtonStyles) {
                                            UiButtonOption.evilItems.filter { it.id !in saveData.ownedButtonStyles }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (themes.isEmpty() && borders.isEmpty() && buttons.isEmpty()) {
                                                EvilEmptyState(
                                                    text = "All vault themes, borders, and buttons are owned — equip them in Inventory.",
                                                    testTag = "evil_empty_themes"
                                                )
                                            }
                                            if (themes.isNotEmpty()) {
                                                EvilSectionHeader(stringResource(R.string.shop_section_themes))
                                                themes.forEach { theme ->
                                                    val swatch = when (theme) {
                                                        StarfallThemeOption.EclipseRift -> listOf(Color(0xFF050108), Color(0xFF00E5FF), Color(0xFFFF3366))
                                                        StarfallThemeOption.CrimsonAbyss -> listOf(Color(0xFF15020C), Color(0xFFD61349), Color(0xFF3E0622))
                                                        StarfallThemeOption.DarkNova -> listOf(Color(0xFF12030B), Color(0xFFFF2B60), Color(0xFF7B0E3F))
                                                        else -> listOf(Color(0xFF0A0208), Color(0xFF4A0620), Color(0xFF0B2E3B))
                                                    }
                                                    EvilItemShell(
                                                        title = theme.displayName,
                                                        description = theme.description,
                                                        quantumCost = theme.quantumCost,
                                                        owned = false,
                                                        equipped = false,
                                                        testTag = "evil_theme_${theme.id.lowercase()}",
                                                        onClick = { onBuyOrEquipEvilTheme(theme) },
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Canvas(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(44.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(Brush.horizontalGradient(swatch))
                                                                .border(1.dp, theme.starColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                                        ) {
                                                            drawCircle(theme.starColor, 2.4f, Offset(size.width * 0.2f, size.height * 0.35f))
                                                            drawCircle(QuantumCrimson, 2.0f, Offset(size.width * 0.52f, size.height * 0.65f))
                                                            drawCircle(QuantumCyan, 2.6f, Offset(size.width * 0.8f, size.height * 0.32f))
                                                        }
                                                    }
                                                }
                                            }
                                            if (borders.isNotEmpty()) {
                                                EvilSectionHeader(stringResource(R.string.shop_section_borders))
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
                                                                onClick = { onBuyOrEquipEvilBorderStyle(b) },
                                                                useQuantum = true,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                            if (buttons.isNotEmpty()) {
                                                EvilSectionHeader(stringResource(R.string.shop_section_buttons))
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
                                                                onClick = { onBuyOrEquipEvilButtonStyle(btn) },
                                                                useQuantum = true,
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
                                            BlockSfxPackOption.evilItems.filter { it.id !in saveData.ownedBlockSfxPacks }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (sfxPacks.isEmpty()) {
                                                EvilEmptyState(
                                                    text = "All vault sound packs are owned — equip them in Inventory.",
                                                    testTag = "evil_empty_sfx"
                                                )
                                            } else {
                                                Text(
                                                    text = stringResource(R.string.shop_sfx_hint),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFFB38FA0),
                                                    fontSize = 11.sp
                                                )
                                                sfxPacks.forEach { pack ->
                                                    EvilAudioRow(
                                                        title = pack.displayName,
                                                        description = pack.description,
                                                        quantumCost = pack.quantumCost,
                                                        owned = false,
                                                        equipped = false,
                                                        isPreviewing = false,
                                                        isMusic = false,
                                                        testTag = "evil_sfx_${pack.id.lowercase()}",
                                                        previewTestTag = "evil_sfx_preview_${pack.id.lowercase()}",
                                                        onSelect = { onBuyOrEquipEvilBlockSfxPack(pack) },
                                                        onPreview = { onPreviewSfxPack(pack.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    ShopTab.CHARACTER -> {
                                        val evilCharItems = remember(saveData.ownedCharacterItems) {
                                            STARFALL_CHARACTER_ITEMS.filter {
                                                it.isEvilShop && !it.isSecret &&
                                                    it.id !in saveData.ownedCharacterItems
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (evilCharItems.isEmpty()) {
                                                EvilEmptyState(
                                                    text = "All vault character items are owned — equip them in Inventory.",
                                                    testTag = "evil_empty_character"
                                                )
                                            } else {
                                                EvilSectionHeader(stringResource(R.string.shop_section_character))
                                                evilCharItems.chunked(2).forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        pair.forEach { item ->
                                                            CharacterItemShopCard(
                                                                item = item,
                                                                owned = false,
                                                                equipped = false,
                                                                onClick = { onBuyOrEquipEvilCharacterItem(item) },
                                                                useQuantum = true,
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
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                portraitContent(Modifier.weight(0.42f))
                                waresContent(Modifier.weight(0.58f))
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                portraitContent(
                                    Modifier
                                        .fillMaxWidth(0.76f)
                                        .widthIn(max = 290.dp)
                                )
                                waresContent(Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
        }

        // Evil Dialogue box
        if (dialogueState.visible) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("evil_dialogue_box")
                    .shadow(16.dp, RoundedCornerShape(18.dp), spotColor = QuantumCrimson)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFA1F0616), Color(0xFA0B0208))))
                    .border(1.4.dp, QuantumCrimson, RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = QuantumCyan),
                        onClick = onDialogueContinue
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                color = QuantumCyan
                            )
                        }
                        Text(
                            text = dialogueState.displayedText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = Color(0xFFFFDCE5)
                        )
                    }
                    if (!dialogueState.typing) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = QuantumCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EvilSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.6.sp,
        color = QuantumCrimson,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun EvilItemShell(
    title: String,
    description: String,
    quantumCost: Int,
    owned: Boolean,
    equipped: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit
) {
    val borderColor = when {
        equipped -> QuantumCyan
        owned -> EvilOwned.copy(alpha = 0.7f)
        else -> EvilBorder.copy(alpha = 0.55f)
    }
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(if (equipped) Color(0xEE2B0A22) else EvilCardBg)
            .border(if (equipped) 1.6.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = QuantumCyan),
                onClick = onClick
            )
            .padding(11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        preview()
        Text(
            text = title,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = CosmicText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = description,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 10.sp,
            color = CosmicMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        EvilStatusText(owned = owned, equipped = equipped, quantumCost = quantumCost)
    }
}

@Composable
private fun EvilAudioRow(
    title: String,
    description: String,
    quantumCost: Int,
    owned: Boolean,
    equipped: Boolean,
    isPreviewing: Boolean,
    isMusic: Boolean,
    testTag: String,
    previewTestTag: String,
    onSelect: () -> Unit,
    onPreview: () -> Unit
) {
    val borderColor = when {
        equipped -> QuantumCyan
        isPreviewing -> Color(0xFFFF8BA7)
        owned -> EvilOwned.copy(alpha = 0.72f)
        else -> EvilBorder.copy(alpha = 0.55f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(if (equipped) Color(0xEE2B0A22) else EvilCardBg)
            .border(if (equipped || isPreviewing) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = QuantumCyan),
                onClick = onSelect
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .testTag(previewTestTag)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isPreviewing) Color(0xFF4F0E26) else Color(0xFF28091A))
                .border(1.dp, if (isPreviewing) QuantumCyan else QuantumCrimson, RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = QuantumCyan),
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
                tint = if (isPreviewing) QuantumCyan else Color(0xFFFF9DB5),
                modifier = Modifier.size(22.dp)
            )
        }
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
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        EvilStatusText(owned = owned, equipped = equipped, quantumCost = quantumCost)
    }
}

@Composable
private fun EvilStatusText(owned: Boolean, equipped: Boolean, quantumCost: Int) {
    when {
        equipped -> Text(
            text = stringResource(R.string.theme_equipped),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = QuantumCyan
        )
        owned -> Text(
            text = stringResource(R.string.theme_owned),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = EvilOwned
        )
        else -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(Icons.Rounded.BlurOn, null, tint = QuantumCyan, modifier = Modifier.size(13.dp))
            Text(
                text = "$quantumCost",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = QuantumCyan
            )
        }
    }
}

@Composable
private fun EvilEmptyState(
    text: String,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xBB160512))
            .border(1.dp, EvilOwned.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EvilOwned,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD0A6B8),
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}
