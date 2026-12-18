package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DialogueState
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.theme.CosmicBlurple
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicOwned
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ShopDemonBgBottom
import com.example.ui.theme.ShopDemonBgTop
import com.example.ui.theme.ShopDemonBorder
import com.example.ui.theme.ShopPeevedBgBottom
import com.example.ui.theme.ShopPeevedBgTop
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold
import kotlin.math.roundToInt

@Composable
fun ShopScreen(
    saveData: SaveData,
    dialogueState: DialogueState,
    blurpleFlashToken: Int,
    onBack: () -> Unit,
    onTapShopkeeper: () -> Unit,
    onBuyOrEquipTheme: (StarfallThemeOption) -> Unit,
    onToggleDemonMode: () -> Unit,
    onDialogueContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isPeeved = saveData.shopkeeperClicks >= 25
    val isDemon = saveData.demonModeUnlocked && saveData.demonMode
    val showDemonArt = saveData.demonModeUnlocked

    // Blurple flash triggered at click 66 (skipped in photo sensitivity mode)
    val flashAlpha = remember { Animatable(0f) }
    LaunchedEffect(blurpleFlashToken) {
        if (blurpleFlashToken > 0 && !saveData.photoSensitivity) {
            flashAlpha.snapTo(0f)
            flashAlpha.animateTo(0.95f, tween(90))
            flashAlpha.animateTo(0f, tween(360))
        }
    }

    // Subtle demon shake & talking bob
    val infinite = rememberInfiniteTransition(label = "shop_fx")
    val shakeTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(120, easing = LinearEasing), RepeatMode.Restart),
        label = "demon_shake"
    )
    val talkBob by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(180, easing = LinearEasing), RepeatMode.Reverse),
        label = "talk_bob"
    )

    val shakeX = if (showDemonArt && !saveData.photoSensitivity) {
        when (shakeTick.toInt() % 4) { 0 -> -2; 1 -> 2; 2 -> 1; else -> -2 }
    } else 0
    val shakeY = if (showDemonArt && !saveData.photoSensitivity) {
        when (shakeTick.toInt() % 4) { 0 -> 2; 1 -> -1; 2 -> 2; else -> -2 }
    } else 0
    val bobY = if (dialogueState.typing && !saveData.photoSensitivity) talkBob else 0f

    val sceneBrush = when {
        showDemonArt -> Brush.verticalGradient(listOf(ShopDemonBgTop, ShopDemonBgBottom))
        isPeeved -> Brush.verticalGradient(listOf(ShopPeevedBgTop, ShopPeevedBgBottom))
        else -> Brush.verticalGradient(listOf(Color(0xCC0B0617), Color(0xDD12091F)))
    }
    val sceneBorder = when {
        showDemonArt -> ShopDemonBorder
        isPeeved -> Color(0x999B36E9)
        else -> Color(0x776246A0)
    }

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
            CosmicBackRow(
                label = stringResource(R.string.action_back_menu),
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                onClick = onBack,
                testTag = "shop_back_button"
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 980.dp)
                    .offset { IntOffset(shakeX.dp.toPx().roundToInt(), shakeY.dp.toPx().roundToInt()) }
                    .shadow(
                        elevation = if (showDemonArt && !saveData.photoSensitivity) 24.dp else 16.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color.Black,
                        spotColor = if (showDemonArt) Color(0xFFB33CFF) else Color(0xFF5F3BDC)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(sceneBrush)
                    .border(1.dp, sceneBorder, RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                val isWide = maxWidth >= 680.dp

                val shopkeeperContent: @Composable (Modifier) -> Unit = { mod ->
                    Box(
                        modifier = mod
                            .testTag("shopkeeper_button")
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = 1.dp,
                                color = if (showDemonArt) ShopDemonBorder.copy(alpha = 0.7f) else Color(0x557657C9),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = if (showDemonArt) ShopDemonBorder else CosmicBorder),
                                onClick = onTapShopkeeper
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (showDemonArt) R.drawable.img_shopkeeper_demon
                                else R.drawable.img_shopkeeper_normal
                            ),
                            contentDescription = stringResource(R.string.shopkeeper_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isWide) 390.dp else 280.dp)
                                .offset { IntOffset(0, bobY.dp.toPx().roundToInt()) }
                                .scale(if (dialogueState.typing && !saveData.photoSensitivity) 1.02f else 1f)
                        )
                    }
                }

                val standContent: @Composable (Modifier) -> Unit = { mod ->
                    Column(
                        modifier = mod
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xEF24113F), Color(0xF20D0818))))
                            .border(1.dp, Color(0xFF815BC6), RoundedCornerShape(22.dp))
                            .padding(20.dp),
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

                        // 2-column theme grid with full-width final Starlight item
                        val themes = StarfallThemeOption.entries
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (i in 0 until themes.size - 1 step 2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemeShopButton(
                                        option = themes[i],
                                        owned = themes[i].id in saveData.ownedThemes,
                                        equipped = saveData.theme == themes[i].id,
                                        onClick = { onBuyOrEquipTheme(themes[i]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ThemeShopButton(
                                        option = themes[i + 1],
                                        owned = themes[i + 1].id in saveData.ownedThemes,
                                        equipped = saveData.theme == themes[i + 1].id,
                                        onClick = { onBuyOrEquipTheme(themes[i + 1]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            val lastTheme = themes.last()
                            ThemeShopButton(
                                option = lastTheme,
                                owned = lastTheme.id in saveData.ownedThemes,
                                equipped = saveData.theme == lastTheme.id,
                                onClick = { onBuyOrEquipTheme(lastTheme) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Hidden Demon Mode item revealed once unlocked at 66 clicks
                        if (saveData.demonModeUnlocked) {
                            CosmicButton(
                                text = stringResource(R.string.demon_mode_label),
                                icon = Icons.Rounded.Whatshot,
                                subtitle = if (isDemon) stringResource(R.string.demon_active)
                                else stringResource(R.string.demon_unlocked),
                                style = CosmicButtonStyle.Demon,
                                onClick = onToggleDemonMode,
                                testTag = "shop_demon_mode_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Credit line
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
                        shopkeeperContent(Modifier.weight(0.95f))
                        standContent(Modifier.weight(1.05f))
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        shopkeeperContent(Modifier.fillMaxWidth(0.82f))
                        standContent(Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // Typewriter dialogue overlay
        if (dialogueState.visible) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .shadow(16.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFA130B25), Color(0xFA090611))))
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

        // Blurple flash on Demon Mode unlock
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CosmicBlurple.copy(alpha = flashAlpha.value))
            )
        }
    }
}

@Composable
private fun ThemeShopButton(
    option: StarfallThemeOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtitle = when {
        equipped -> stringResource(R.string.theme_equipped)
        owned -> stringResource(R.string.theme_owned)
        option.cost == 0 -> stringResource(R.string.theme_free)
        else -> "${option.cost} *"
    }
    CosmicButton(
        text = option.displayName,
        subtitle = if (!owned && option.cost > 0) "${option.cost} STARDUST" else subtitle,
        style = if (equipped) CosmicButtonStyle.Primary else CosmicButtonStyle.Secondary,
        onClick = onClick,
        testTag = "shop_theme_${option.id.lowercase()}",
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
    )
}
