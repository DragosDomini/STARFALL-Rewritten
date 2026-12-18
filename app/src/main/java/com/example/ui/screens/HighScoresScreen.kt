package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HighScoreEntry
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.components.CosmicCard
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicPanelSolid
import com.example.ui.theme.CosmicRedBright
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

@Composable
fun HighScoresScreen(
    highscores: List<HighScoreEntry>,
    onBack: () -> Unit,
    onClearScores: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CosmicBackRow(
            label = stringResource(R.string.action_back_menu),
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            onClick = onBack,
            testTag = "highscores_back_button"
        )

        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            borderColor = Color(0xFF7352BD)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = StardustGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = stringResource(R.string.highscores_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CosmicText
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.highscores_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CosmicMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (highscores.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFF5D4A8A),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = stringResource(R.string.highscores_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = CosmicMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        highscores.forEachIndexed { index, entry ->
                            val isFirst = index == 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .let { m ->
                                        if (isFirst) m.shadow(10.dp, RoundedCornerShape(12.dp), spotColor = Color(0xFF8D5DFF))
                                        else m
                                    }
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xDD0D0819))
                                    .border(
                                        1.dp,
                                        if (isFirst) Color(0xFFA47AFF) else Color(0xFF342352),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = (index + 1).toString().padStart(2, '0'),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isFirst) StardustGold else Color(0xFF9D83DC)
                                )
                                Text(
                                    text = entry.name,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.4.sp,
                                    color = CosmicText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = entry.score.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = CosmicText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                CosmicButton(
                    text = stringResource(R.string.action_clear_scores),
                    icon = Icons.Rounded.DeleteOutline,
                    style = CosmicButtonStyle.Danger,
                    onClick = { showConfirmDialog = true },
                    testTag = "clear_highscores_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = CosmicPanelSolid,
            title = { Text(stringResource(R.string.clear_scores_confirm_title), color = CosmicText) },
            text = { Text(stringResource(R.string.clear_scores_confirm_body), color = CosmicMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    onClearScores()
                }) {
                    Text(stringResource(R.string.action_clear), color = CosmicRedBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = CosmicText)
                }
            }
        )
    }
}
