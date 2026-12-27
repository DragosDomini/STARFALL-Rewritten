package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.ClearFxOption
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.ShopTab
import com.example.model.StarfallThemeOption
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicOwned
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

@Composable
fun ShopCategoryTabBar(
    selectedTab: ShopTab,
    onSelectTab: (ShopTab) -> Unit,
    modifier: Modifier = Modifier,
    evilAccent: Boolean = false
) {
    val scrollState = rememberScrollState()
    val accentPrimary = if (evilAccent) Color(0xFF00E5FF) else StardustGold
    val testPrefix = if (evilAccent) "evil_shop_tab_" else "shop_tab_"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ShopTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val icon: ImageVector = when (tab) {
                ShopTab.SKINS -> Icons.Rounded.GridView
                ShopTab.MUSIC -> Icons.Rounded.MusicNote
                ShopTab.THEMES -> Icons.Rounded.Palette
                ShopTab.SFX -> Icons.Rounded.GraphicEq
                ShopTab.MORE -> Icons.Rounded.AutoAwesome
            }
            val labelRes = when (tab) {
                ShopTab.SKINS -> R.string.shop_tab_skins
                ShopTab.MUSIC -> R.string.shop_tab_music
                ShopTab.THEMES -> R.string.shop_tab_themes
                ShopTab.SFX -> R.string.shop_tab_sfx
                ShopTab.MORE -> R.string.shop_tab_more
            }
            val bgBrush = remember(selected, evilAccent) {
                when {
                    selected && evilAccent -> Brush.horizontalGradient(listOf(Color(0xFF6B092C), Color(0xFFB3124A)))
                    selected -> Brush.horizontalGradient(listOf(Color(0xFF6B42D8), Color(0xFF9A5CF2)))
                    evilAccent -> Brush.horizontalGradient(listOf(Color(0xCC1A0612), Color(0xCC0D030A)))
                    else -> Brush.horizontalGradient(listOf(Color(0xAA190F2D), Color(0xAA100A1F)))
                }
            }
            val borderColor = when {
                selected -> accentPrimary
                evilAccent -> Color(0x77FF3366)
                else -> Color(0x668C6FB8)
            }

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .testTag("$testPrefix${tab.id}")
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgBrush)
                    .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = accentPrimary),
                        onClick = { onSelectTab(tab) }
                    )
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) accentPrimary else if (evilAccent) Color(0xFFFF98B5) else CosmicMuted,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(labelRes),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = if (selected) Color.White else if (evilAccent) Color(0xFFFFD1DF) else Color(0xFFCBBEE6),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StatusBadgeText(
    owned: Boolean,
    equipped: Boolean,
    cost: Int
) {
    when {
        equipped -> {
            Text(
                text = stringResource(R.string.theme_equipped),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = StardustGold,
                maxLines = 1
            )
        }
        owned -> {
            Text(
                text = stringResource(R.string.theme_owned),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = CosmicOwned,
                maxLines = 1
            )
        }
        cost == 0 -> {
            Text(
                text = stringResource(R.string.theme_free),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = CosmicOwned,
                maxLines = 1
            )
        }
        else -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = StardustGold, modifier = Modifier.size(12.dp))
                Text(
                    text = "$cost",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = CosmicText,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ShopItemShell(
    equipped: Boolean,
    owned: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgBrush = remember(equipped, owned) {
        when {
            equipped -> Brush.verticalGradient(listOf(Color(0xE6361D6E), Color(0xF01C0E3C)))
            owned -> Brush.verticalGradient(listOf(Color(0xCC211241), Color(0xE0110922)))
            else -> Brush.verticalGradient(listOf(Color(0xC2170E2B), Color(0xD60C0717)))
        }
    }
    val borderColor = when {
        equipped -> StardustGold
        owned -> Color(0xFF9C7CE0)
        else -> Color(0x6674589E)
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
                indication = ripple(color = CosmicOwned),
                onClick = onClick
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        content()
    }
}

@Composable
fun BlockSkinShopCard(
    option: BlockSkinOption,
    owned: Boolean,
    equipped: Boolean,
    photoSensitivity: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    threeD: Boolean = true
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_skin_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier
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
                skin = option,
                photoSensitivity = photoSensitivity,
                threeD = threeD,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
            )
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = option.description,
            style = MaterialTheme.typography.bodySmall,
            color = CosmicMuted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        StatusBadgeText(owned = owned, equipped = equipped, cost = option.cost)
    }
}

@Composable
fun ThemeShopCard(
    option: StarfallThemeOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatchColors = remember(option) {
        when (option) {
            StarfallThemeOption.Classic -> listOf(Color(0xFF0A081C), Color(0xFF211648))
            StarfallThemeOption.Nebula -> listOf(Color(0xFF21104C), Color(0xFF7B31C8))
            StarfallThemeOption.Supernova -> listOf(Color(0xFF3E0B22), Color(0xFF0F3B4C))
            StarfallThemeOption.Void -> listOf(Color(0xFF0D0417), Color(0xFF3D0C5E))
            StarfallThemeOption.Starlight -> listOf(Color(0xFF102446), Color(0xFF4F8CC9))
            StarfallThemeOption.Handheld89 -> listOf(Color(0xFF0F380F), Color(0xFF8BAC0F))
            StarfallThemeOption.AuroraBorealis -> listOf(Color(0xFF041D1D), Color(0xFF19FFB5), Color(0xFF7E4FFF))
            StarfallThemeOption.SolarFlare -> listOf(Color(0xFF280B04), Color(0xFFFF9E2C))
            StarfallThemeOption.EventHorizon -> listOf(Color(0xFF0A0208), Color(0xFFFF3366))
            StarfallThemeOption.CrimsonAbyss -> listOf(Color(0xFF15020C), Color(0xFFD61349))
            StarfallThemeOption.EclipseRift -> listOf(Color(0xFF050108), Color(0xFF00E5FF), Color(0xFFFF3366))
            StarfallThemeOption.Glitched -> listOf(Color(0xFF04020A), Color(0xFF00F0FF), Color(0xFFFF2B60))
        }
    }
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_theme_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.horizontalGradient(swatchColors))
                .border(1.dp, option.starColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
        ) {
            drawCircle(option.starColor, 2.2f, Offset(size.width * 0.2f, size.height * 0.35f), alpha = 0.9f)
            drawCircle(option.starColor, 1.5f, Offset(size.width * 0.45f, size.height * 0.68f), alpha = 0.75f)
            drawCircle(option.starColor, 2.6f, Offset(size.width * 0.72f, size.height * 0.30f), alpha = 0.95f)
            drawCircle(option.starColor, 1.6f, Offset(size.width * 0.85f, size.height * 0.72f), alpha = 0.8f)
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = option.description,
            style = MaterialTheme.typography.bodySmall,
            color = CosmicMuted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        StatusBadgeText(owned = owned, equipped = equipped, cost = option.cost)
    }
}

@Composable
fun AudioShopRowCard(
    title: String,
    description: String,
    cost: Int,
    owned: Boolean,
    equipped: Boolean,
    isPreviewing: Boolean,
    isMusic: Boolean,
    testTag: String,
    previewTestTag: String,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = remember(equipped, owned) {
        when {
            equipped -> Brush.horizontalGradient(listOf(Color(0xE6361D6E), Color(0xF01C0E3C)))
            owned -> Brush.horizontalGradient(listOf(Color(0xCC211241), Color(0xE0110922)))
            else -> Brush.horizontalGradient(listOf(Color(0xC2170E2B), Color(0xD60C0717)))
        }
    }
    val borderColor = when {
        equipped -> StardustGold
        isPreviewing -> Color(0xFF5DE6FF)
        owned -> Color(0xFF9C7CE0)
        else -> Color(0x6674589E)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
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
        // Real audio preview control (48.dp minimum touch target)
        Box(
            modifier = Modifier
                .size(48.dp)
                .testTag(previewTestTag)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isPreviewing) Color(0xFF1F4E68) else Color(0xFF28184B))
                .border(1.dp, if (isPreviewing) Color(0xFF66EEFF) else Color(0xFF8160C2), RoundedCornerShape(12.dp))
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

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.8.sp,
                color = Color.White,
                maxLines = 2,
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

        StatusBadgeText(owned = owned, equipped = equipped, cost = cost)
    }
}

@Composable
fun ClearFxShopCard(
    option: ClearFxOption,
    owned: Boolean,
    equipped: Boolean,
    photoSensitivity: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_clearfx_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xAA080512)),
            contentAlignment = Alignment.Center
        ) {
            ClearFxPreviewSwatch(
                clearFx = option,
                photoSensitivity = photoSensitivity,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
            )
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.7.sp,
            color = Color.White,
            maxLines = 1
        )
        StatusBadgeText(owned = owned, equipped = equipped, cost = option.cost)
    }
}

@Composable
fun GhostStyleShopCard(
    option: GhostStyleOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_ghost_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier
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
                ghostStyle = option,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            )
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.7.sp,
            color = Color.White,
            maxLines = 1
        )
        StatusBadgeText(owned = owned, equipped = equipped, cost = option.cost)
    }
}
