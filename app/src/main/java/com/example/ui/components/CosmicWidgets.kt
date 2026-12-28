package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.HexColorUtils
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.CosmicBorderSoft
import com.example.ui.theme.CosmicButtonBottom
import com.example.ui.theme.CosmicButtonTop
import com.example.ui.theme.CosmicPanelDark
import com.example.ui.theme.CosmicPanelLight
import com.example.ui.theme.CosmicPrimaryBottom
import com.example.ui.theme.CosmicPrimaryTop
import com.example.ui.theme.CosmicRedBgBottom
import com.example.ui.theme.CosmicRedBgTop
import com.example.ui.theme.CosmicRedGlow
import com.example.ui.theme.CosmicText
import com.example.ui.theme.SpaceGroteskFontFamily

@Immutable
data class StarfallChromeState(
    val buttonStyleId: String = UiButtonOption.Classic.id,
    val borderStyleId: String = UiBorderOption.Classic.id,
    val creationOverrides: Map<String, BlockCreationOverride> = emptyMap()
)

val LocalStarfallChrome = compositionLocalOf { StarfallChromeState() }

enum class CosmicButtonStyle {
    Primary,
    Secondary,
    Danger
}

@Composable
fun CosmicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CosmicButtonStyle = CosmicButtonStyle.Secondary,
    icon: ImageVector? = null,
    subtitle: String? = null,
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
) {
    val chrome = LocalStarfallChrome.current
    val btnOption = UiButtonOption.fromId(chrome.buttonStyleId)
    val customBtnHex = chrome.creationOverrides[BlockCreationOverride.buildKey(BlockCreationSlot.BUTTON, btnOption.id)]?.customColorHex
    val customBtnColor = customBtnHex?.let { HexColorUtils.parseColorIntOrNull(it)?.let { c -> Color(c) } }

    val shape = when (btnOption) {
        UiButtonOption.VoidEdge, UiButtonOption.Glitched -> RoundedCornerShape(6.dp)
        UiButtonOption.PrismGlass, UiButtonOption.TwinFacet -> RoundedCornerShape(18.dp)
        else -> RoundedCornerShape(12.dp)
    }

    val brush = remember(style, btnOption, customBtnColor) {
        when (style) {
            CosmicButtonStyle.Danger -> Brush.verticalGradient(listOf(CosmicRedBgTop, CosmicRedBgBottom))
            CosmicButtonStyle.Primary -> {
                val top = customBtnColor?.copy(alpha = 0.92f) ?: when (btnOption) {
                    UiButtonOption.Classic -> CosmicPrimaryTop
                    UiButtonOption.SolarPlate -> Color(0xFFB36B1E)
                    UiButtonOption.PrismGlass -> Color(0xFF4F55D8)
                    UiButtonOption.VoidEdge -> Color(0xFF3E0A26)
                    UiButtonOption.QuantumTouch -> Color(0xFF0A4D68)
                    UiButtonOption.TwinFacet -> Color(0xFF6B3A8C)
                    UiButtonOption.Glitched -> Color(0xFF0A3D4D)
                }
                val bot = when (btnOption) {
                    UiButtonOption.Classic -> CosmicPrimaryBottom
                    UiButtonOption.SolarPlate -> Color(0xFF6B3B0B)
                    UiButtonOption.PrismGlass -> Color(0xFF282B7E)
                    UiButtonOption.VoidEdge -> Color(0xFF190411)
                    UiButtonOption.QuantumTouch -> Color(0xFF062333)
                    UiButtonOption.TwinFacet -> Color(0xFF172C4C)
                    UiButtonOption.Glitched -> Color(0xFF2A081A)
                }
                Brush.verticalGradient(listOf(top, bot))
            }
            CosmicButtonStyle.Secondary -> {
                val top = customBtnColor?.copy(alpha = 0.48f) ?: when (btnOption) {
                    UiButtonOption.Classic -> CosmicButtonTop
                    UiButtonOption.SolarPlate -> Color(0xFF3A2512)
                    UiButtonOption.PrismGlass -> Color(0xFF1D2246)
                    UiButtonOption.VoidEdge -> Color(0xFF1B0714)
                    UiButtonOption.QuantumTouch -> Color(0xFF0E2331)
                    UiButtonOption.TwinFacet -> Color(0xFF24163A)
                    UiButtonOption.Glitched -> Color(0xFF121829)
                }
                val bot = when (btnOption) {
                    UiButtonOption.Classic -> CosmicButtonBottom
                    else -> CosmicButtonBottom
                }
                Brush.verticalGradient(listOf(top, bot))
            }
        }
    }

    val borderColor = when (style) {
        CosmicButtonStyle.Danger -> CosmicRedGlow
        CosmicButtonStyle.Primary -> customBtnColor ?: when (btnOption) {
            UiButtonOption.Classic -> CosmicBorderPrimary
            UiButtonOption.SolarPlate -> Color(0xFFFFD56B)
            UiButtonOption.PrismGlass -> Color(0xFF8BE9FD)
            UiButtonOption.VoidEdge -> Color(0xFFFF3366)
            UiButtonOption.QuantumTouch -> Color(0xFF00E5FF)
            UiButtonOption.TwinFacet -> Color(0xFFFFD56B)
            UiButtonOption.Glitched -> Color(0xFF00F0FF)
        }
        CosmicButtonStyle.Secondary -> customBtnColor?.copy(alpha = 0.7f) ?: when (btnOption) {
            UiButtonOption.Classic -> CosmicBorder
            UiButtonOption.SolarPlate -> Color(0x99FFD56B)
            UiButtonOption.PrismGlass -> Color(0x888BE9FD)
            UiButtonOption.VoidEdge -> Color(0x88FF3366)
            UiButtonOption.QuantumTouch -> Color(0x8800E5FF)
            UiButtonOption.TwinFacet -> Color(0x99B48DFF)
            UiButtonOption.Glitched -> Color(0x885BFF7B)
        }
    }

    val baseModifier = modifier
        .let { if (testTag != null) it.testTag(testTag) else it }
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .shadow(6.dp, shape, ambientColor = Color.Black, spotColor = borderColor.copy(alpha = 0.45f))
        .clip(shape)
        .background(brush)
        .border(BorderStroke(1.dp, borderColor), shape)
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = borderColor),
            onClick = onClick
        )
        .padding(contentPadding)

    Box(modifier = baseModifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = CosmicText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = text,
                    color = CosmicText,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFAAA0C5),
                    modifier = Modifier.padding(top = 3.dp),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CosmicCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CosmicBorderSoft,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val chrome = LocalStarfallChrome.current
    val borderOpt = UiBorderOption.fromId(chrome.borderStyleId)
    val customBorderHex = chrome.creationOverrides[BlockCreationOverride.buildKey(BlockCreationSlot.BORDER, borderOpt.id)]?.customColorHex
    val effectiveBorder = when {
        customBorderHex != null -> HexColorUtils.parseColorIntOrNull(customBorderHex)?.let { Color(it).copy(alpha = 0.72f) } ?: borderColor
        borderColor == CosmicBorderSoft && borderOpt != UiBorderOption.Classic -> borderOpt.accentColor.copy(alpha = 0.62f)
        else -> borderColor
    }
    val shape = when (borderOpt) {
        UiBorderOption.ObsidianEdge, UiBorderOption.Glitched -> RoundedCornerShape(12.dp)
        else -> RoundedCornerShape(24.dp)
    }

    Column(
        modifier = modifier
            .shadow(18.dp, shape, ambientColor = Color.Black, spotColor = effectiveBorder.copy(alpha = 0.25f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(CosmicPanelLight, CosmicPanelDark)
                )
            )
            .border(1.dp, effectiveBorder, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun CosmicBackRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CosmicButton(
            text = label,
            icon = icon,
            onClick = onClick,
            testTag = testTag,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}
