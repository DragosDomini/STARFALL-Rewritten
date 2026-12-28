package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.STARFALL_LORE_CHAPTERS
import com.example.model.SaveData
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

@Composable
fun LoreBookScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onPageTurn: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentChapter = STARFALL_LORE_CHAPTERS.getOrElse(selectedIndex) { STARFALL_LORE_CHAPTERS.first() }

    val unlockedCount = remember(saveData) {
        STARFALL_LORE_CHAPTERS.count { it.isUnlocked(saveData) }
    }
    val totalCount = STARFALL_LORE_CHAPTERS.size
    val progress = if (totalCount > 0) unlockedCount.toFloat() / totalCount else 0f

    val isCurrentUnlocked = remember(saveData, currentChapter) {
        currentChapter.isUnlocked(saveData)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("lore_book_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CosmicBackRow(
            label = "BACK TO MENU",
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            onClick = onBack,
            testTag = "lore_back_button"
        )

        // Header Title Card
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = StardustGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "LORE BOOK: CHRONICLES OF DUALITY",
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = CosmicText,
                        letterSpacing = 1.5.sp
                    )
                }

                Text(
                    text = "The sacred records of Cyndyr's radiant light and Dragos's world-swallowing shadows.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CosmicMuted,
                    textAlign = TextAlign.Center
                )

                // Progress Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$unlockedCount / $totalCount CHAPTERS DISCOVERED",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = StardustGold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF261A40))
                ) {
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(StardustGold, Color(0xFF00E5FF), Color(0xFFFF3366))
                                    )
                                )
                        )
                    }
                }
            }
        }

        // Chapter Selection Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            STARFALL_LORE_CHAPTERS.forEachIndexed { index, chapter ->
                val isSelected = index == selectedIndex
                val unlocked = chapter.isUnlocked(saveData)
                val chipAccent = if (unlocked) chapter.accentColor else Color(0xFF6B588C)

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("lore_tab_${chapter.id}")
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) Color(0xFF351F5C) else Color(0xCC150B28)
                        )
                        .border(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) chipAccent else Color(0x44765DA3),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = chipAccent)
                        ) {
                            if (index != selectedIndex) {
                                selectedIndex = index
                                onPageTurn()
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!unlocked) {
                            Icon(Icons.Rounded.Lock, null, tint = CosmicMuted, modifier = Modifier.size(14.dp))
                        }
                        Text(
                            text = "CH. ${chapter.romanNumeral}",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isSelected) Color.White else if (unlocked) chipAccent else CosmicMuted
                        )
                    }
                }
            }
        }

        // Active Chapter Reader Card
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .testTag("lore_chapter_reader")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isCurrentUnlocked) {
                    // Chapter Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = currentChapter.accentColor, modifier = Modifier.size(20.dp))
                        Text(
                            text = "CHAPTER ${currentChapter.romanNumeral}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 2.sp,
                            color = currentChapter.accentColor
                        )
                    }

                    Text(
                        text = currentChapter.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Text(
                        text = currentChapter.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CosmicMuted
                    )

                    HorizontalDivider(color = currentChapter.accentColor.copy(alpha = 0.35f))

                    // Quote callout if available
                    currentChapter.quote?.let { q ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1F1238))
                                .border(1.dp, currentChapter.accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = q,
                                fontFamily = SpaceGroteskFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = Color(0xFFFFEDAA)
                            )
                            currentChapter.quoteAuthor?.let { author ->
                                Text(
                                    text = "— $author",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = CosmicMuted,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Story Paragraphs
                    currentChapter.paragraphs.forEach { p ->
                        Text(
                            text = p,
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 24.sp,
                            color = Color(0xFFEFE9FF)
                        )
                    }
                } else {
                    // Locked / Spoiler Protected Chapter View
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2C1330))
                                .border(1.4.dp, Color(0xFFFF4070), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked Chapter",
                                tint = Color(0xFFFF80A0),
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Text(
                            text = if (currentChapter.isCriticalSpoiler) {
                                "CHAPTER ${currentChapter.romanNumeral}: [SEALED RECORD]"
                            } else {
                                "CHAPTER ${currentChapter.romanNumeral}: ${currentChapter.title}"
                            },
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFFFFB3C6),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = if (currentChapter.isCriticalSpoiler) {
                                "This record is sealed behind deeper secrets. Earn the right to uncover it."
                            } else {
                                currentChapter.subtitle
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CosmicMuted,
                            textAlign = TextAlign.Center
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x99180B22))
                                .border(1.dp, Color(0xFF4C306E), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (currentChapter.isCriticalSpoiler) "CRYPTIC CLUE" else "HOW TO UNLOCK",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = StardustGold
                            )
                            Text(
                                text = currentChapter.unlockHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                HorizontalDivider(color = CosmicBorder)

                // Chapter Navigation (Previous / Next)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedIndex > 0) {
                        CosmicButton(
                            text = "PREVIOUS",
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            onClick = {
                                selectedIndex--
                                onPageTurn()
                            },
                            testTag = "lore_prev_chapter_button"
                        )
                    } else {
                        Spacer(modifier = Modifier.widthIn(min = 90.dp))
                    }

                    Text(
                        text = "${selectedIndex + 1} / $totalCount",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = CosmicMuted
                    )

                    if (selectedIndex < totalCount - 1) {
                        CosmicButton(
                            text = "NEXT",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = {
                                selectedIndex++
                                onPageTurn()
                            },
                            testTag = "lore_next_chapter_button"
                        )
                    } else {
                        Spacer(modifier = Modifier.widthIn(min = 90.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}
