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

enum class CosmicButtonStyle {
    Primary,
    Secondary,
    Danger,
    Demon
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
    val brush = when (style) {
        CosmicButtonStyle.Primary -> Brush.verticalGradient(listOf(CosmicPrimaryTop, CosmicPrimaryBottom))
        CosmicButtonStyle.Secondary -> Brush.verticalGradient(listOf(CosmicButtonTop, CosmicButtonBottom))
        CosmicButtonStyle.Danger -> Brush.verticalGradient(listOf(CosmicRedBgTop, CosmicRedBgBottom))
        CosmicButtonStyle.Demon -> Brush.verticalGradient(listOf(Color(0xFF55106B), Color(0xFF23072D)))
    }
    val borderColor = when (style) {
        CosmicButtonStyle.Primary -> CosmicBorderPrimary
        CosmicButtonStyle.Secondary -> CosmicBorder
        CosmicButtonStyle.Danger -> CosmicRedGlow
        CosmicButtonStyle.Demon -> Color(0xFFC64CFF)
    }

    val shape = RoundedCornerShape(12.dp)
    val baseModifier = modifier
        .let { if (testTag != null) it.testTag(testTag) else it }
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .shadow(6.dp, shape, ambientColor = Color.Black, spotColor = borderColor.copy(alpha = 0.45f))
        .clip(shape)
        .background(brush)
        .border(BorderStroke(1.dp, borderColor), shape)
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = CosmicBorderPrimary),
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
                    color = if (style == CosmicButtonStyle.Demon) Color(0xFFE6A8FF) else Color(0xFFAAA0C5),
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
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .shadow(18.dp, shape, ambientColor = Color.Black, spotColor = Color(0x406E48D3))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(CosmicPanelLight, CosmicPanelDark)
                )
            )
            .border(1.dp, borderColor, shape)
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
