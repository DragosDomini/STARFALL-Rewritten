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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.CharacterItemDef
import com.example.model.ClearFxOption
import com.example.model.GhostStyleOption
import com.example.model.ParticleStyleOption
import com.example.model.ShopTab
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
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
                ShopTab.GHOST -> Icons.Rounded.Visibility
                ShopTab.CLEAR_FX -> Icons.Rounded.Bolt
                ShopTab.MUSIC -> Icons.Rounded.MusicNote
                ShopTab.THEMES -> Icons.Rounded.Palette
                ShopTab.SFX -> Icons.Rounded.GraphicEq
                ShopTab.CHARACTER -> Icons.Rounded.Face
            }
            val labelRes = when (tab) {
                ShopTab.SKINS -> R.string.shop_tab_skins
                ShopTab.GHOST -> R.string.shop_tab_ghost
                ShopTab.CLEAR_FX -> R.string.shop_tab_clear_fx
                ShopTab.MUSIC -> R.string.shop_tab_music
                ShopTab.THEMES -> R.string.shop_tab_themes
                ShopTab.SFX -> R.string.shop_tab_sfx
                ShopTab.CHARACTER -> R.string.shop_tab_character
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
    cost: Int,
    useQuantum: Boolean = false
) {
    when {
        equipped -> Text(
            text = stringResource(R.string.theme_equipped),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (useQuantum) Color(0xFF00E5FF) else StardustGold,
            maxLines = 1
        )
        owned -> Text(
            text = stringResource(R.string.theme_owned),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = CosmicOwned,
            maxLines = 1
        )
        cost == 0 -> Text(
            text = stringResource(R.string.theme_free),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = CosmicOwned,
            maxLines = 1
        )
        else -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                Icons.Rounded.AutoAwesome,
                null,
                tint = if (useQuantum) Color(0xFF00E5FF) else StardustGold,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = if (useQuantum) "$cost QD" else "$cost",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = CosmicText,
                maxLines = 1
            )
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
    evilAccent: Boolean = false,
    content: @Composable () -> Unit
) {
    val bgBrush = remember(equipped, owned, evilAccent) {
        when {
            equipped && evilAccent -> Brush.verticalGradient(listOf(Color(0xE64D0B28), Color(0xF0220512)))
            equipped -> Brush.verticalGradient(listOf(Color(0xE6361D6E), Color(0xF01C0E3C)))
            owned && evilAccent -> Brush.verticalGradient(listOf(Color(0xCC330A1F), Color(0xE018040F)))
            owned -> Brush.verticalGradient(listOf(Color(0xCC211241), Color(0xE0110922)))
            evilAccent -> Brush.verticalGradient(listOf(Color(0xC2210615), Color(0xD60D0209)))
            else -> Brush.verticalGradient(listOf(Color(0xC2170E2B), Color(0xD60C0717)))
        }
    }
    val borderColor = when {
        equipped && evilAccent -> Color(0xFF00E5FF)
        equipped -> StardustGold
        owned && evilAccent -> Color(0xFFFF5E84)
        owned -> Color(0xFF9C7CE0)
        evilAccent -> Color(0x66FF3366)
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
                indication = ripple(color = if (evilAccent) Color(0xFF00E5FF) else CosmicOwned),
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
    threeD: Boolean = true,
    useQuantum: Boolean = false
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_skin_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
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
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
    }
}

@Composable
fun BlockTextureShopCard(
    option: BlockTextureOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_texture_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
    ) {
        val pathBuf = remember { Path() }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF140B29))
                .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
        ) {
            val cellSize = size.height * 0.72f
            val y0 = (size.height - cellSize) * 0.5f
            val startX = (size.width - cellSize * 2.2f) * 0.5f
            listOf(Color(0xFF7D5FFF), Color(0xFF39D0FF)).forEachIndexed { idx, base ->
                val x0 = startX + idx * (cellSize * 1.2f)
                drawRoundRect(base, Offset(x0, y0), Size(cellSize, cellSize), CornerRadius(6f, 6f))
                drawBlockTextureOverlay(
                    texture = option,
                    x0 = x0,
                    y0 = y0,
                    s = cellSize,
                    cornerRadius = CornerRadius(6f, 6f),
                    colIndex = idx,
                    rowIndex = 0,
                    textureTint = null,
                    customTexBitmap = null,
                    customTexScale = 1f,
                    clipPathBuf = pathBuf
                )
            }
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
    }
}

@Composable
fun ParticleStyleShopCard(
    option: ParticleStyleOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    val dotColors = remember(option) {
        when (option) {
            ParticleStyleOption.Classic -> listOf(Color(0xFFB39DFF), Color.White)
            ParticleStyleOption.StarDust -> listOf(Color(0xFFFFE57F), Color(0xFF72F1FF))
            ParticleStyleOption.CometTrail -> listOf(Color(0xFF5DE6FF), Color(0xFF6B8BFF))
            ParticleStyleOption.PrismSpark -> listOf(Color(0xFFFF6AD5), Color(0xFF38E8FF))
            ParticleStyleOption.VoidAsh -> listOf(Color(0xFFFF3366), Color(0xFF9C1641))
            ParticleStyleOption.QuantumBits -> listOf(Color(0xFF00E5FF), Color(0xFFBD67FF))
            ParticleStyleOption.TwinSupernova -> listOf(Color(0xFFFFD56B), Color(0xFF00E5FF))
            ParticleStyleOption.Glitched -> listOf(Color(0xFF00F0FF), Color(0xFFFF2B60))
        }
    }
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_particle_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xAA080512))
        ) {
            for (i in 0..6) {
                val fx = (i + 0.6f) / 7.2f * size.width
                val fy = size.height * (0.28f + ((i * 3) % 4) * 0.14f)
                drawCircle(dotColors[i % dotColors.size], 3.5f + (i % 2) * 2f, Offset(fx, fy))
            }
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
    }
}

@Composable
fun UiBorderShopCard(
    option: UiBorderOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_border_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xAA0A0618))
        ) {
            val pad = 8f
            drawRoundRect(
                color = option.accentColor,
                topLeft = Offset(pad, pad),
                size = Size(size.width - pad * 2f, size.height - pad * 2f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 3.2f)
            )
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
    }
}

@Composable
fun UiButtonShopCard(
    option: UiButtonOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    val pillColors = remember(option) {
        when (option) {
            UiButtonOption.Classic -> listOf(Color(0xFF6B42D8), Color(0xFF9A5CF2))
            UiButtonOption.SolarPlate -> listOf(Color(0xFFB36B1E), Color(0xFFFFD56B))
            UiButtonOption.PrismGlass -> listOf(Color(0xFF4F55D8), Color(0xFF8BE9FD))
            UiButtonOption.VoidEdge -> listOf(Color(0xFF3E0A26), Color(0xFFFF3366))
            UiButtonOption.QuantumTouch -> listOf(Color(0xFF0A4D68), Color(0xFF00E5FF))
            UiButtonOption.TwinFacet -> listOf(Color(0xFFFFD56B), Color(0xFF00E5FF))
            UiButtonOption.Glitched -> listOf(Color(0xFF00F0FF), Color(0xFFFF2B60))
        }
    }
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_button_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.horizontalGradient(pillColors)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "PREVIEW",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = Color.White,
                letterSpacing = 1.sp
            )
        }
        Text(
            text = option.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
    }
}

@Composable
fun CharacterItemShopCard(
    item: CharacterItemDef,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_char_${item.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(item.previewColor)
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            )
            Text(
                text = item.slot.label.uppercase(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = CosmicMuted
            )
        }
        Text(
            text = item.displayName,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) item.quantumCost else item.cost,
            useQuantum = useQuantum
        )
    }
}

@Composable
fun ThemeShopCard(
    option: StarfallThemeOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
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
            StarfallThemeOption.CelestialSanctum -> listOf(Color(0xFF19123B), Color(0xFFFFE57F), Color(0xFF7E4FFF))
            StarfallThemeOption.EventHorizon -> listOf(Color(0xFF0A0208), Color(0xFFFF3366))
            StarfallThemeOption.CrimsonAbyss -> listOf(Color(0xFF15020C), Color(0xFFD61349))
            StarfallThemeOption.EclipseRift -> listOf(Color(0xFF050108), Color(0xFF00E5FF), Color(0xFFFF3366))
            StarfallThemeOption.DarkNova -> listOf(Color(0xFF1A040E), Color(0xFFFF4D6D), Color(0xFF7C123A))
            StarfallThemeOption.TwinHarmony -> listOf(Color(0xFFFFD56B), Color(0xFF321B54), Color(0xFF00E5FF))
            StarfallThemeOption.Glitched -> listOf(Color(0xFF04020A), Color(0xFF00F0FF), Color(0xFFFF2B60))
        }
    }
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_theme_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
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
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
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
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    val bgBrush = remember(equipped, owned, useQuantum) {
        when {
            equipped && useQuantum -> Brush.horizontalGradient(listOf(Color(0xE64D0B28), Color(0xF0220512)))
            equipped -> Brush.horizontalGradient(listOf(Color(0xE6361D6E), Color(0xF01C0E3C)))
            owned -> Brush.horizontalGradient(listOf(Color(0xCC211241), Color(0xE0110922)))
            useQuantum -> Brush.horizontalGradient(listOf(Color(0xC2210615), Color(0xD60D0209)))
            else -> Brush.horizontalGradient(listOf(Color(0xC2170E2B), Color(0xD60C0717)))
        }
    }
    val borderColor = when {
        equipped && useQuantum -> Color(0xFF00E5FF)
        equipped -> StardustGold
        isPreviewing -> Color(0xFF5DE6FF)
        owned -> Color(0xFF9C7CE0)
        useQuantum -> Color(0x66FF3366)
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

        StatusBadgeText(owned = owned, equipped = equipped, cost = cost, useQuantum = useQuantum)
    }
}

@Composable
fun ClearFxShopCard(
    option: ClearFxOption,
    owned: Boolean,
    equipped: Boolean,
    photoSensitivity: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_clearfx_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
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
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
    }
}

@Composable
fun GhostStyleShopCard(
    option: GhostStyleOption,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useQuantum: Boolean = false
) {
    ShopItemShell(
        equipped = equipped,
        owned = owned,
        testTag = "shop_ghost_${option.id.lowercase()}",
        onClick = onClick,
        modifier = modifier,
        evilAccent = useQuantum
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
        StatusBadgeText(
            owned = owned,
            equipped = equipped,
            cost = if (useQuantum) option.quantumCost else option.cost,
            useQuantum = useQuantum
        )
    }
}
