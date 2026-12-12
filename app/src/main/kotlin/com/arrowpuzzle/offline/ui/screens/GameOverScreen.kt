package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.ui.components.StitchElevatedCard
import com.arrowpuzzle.offline.ui.components.TactilePrimaryButton
import com.arrowpuzzle.offline.ui.components.TactileSecondaryButton
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

/** Screen 6: Game Over screen matching Stitch design. */
@Composable
fun GameOverScreen(
    session: GameSessionState,
    onRetry: () -> Unit,
    onRestartLevel: () -> Unit,
    onHome: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val badgeTitle = if (session.level.isDailyChallenge) {
        "${strings.dailyChallenge} • Path Blocked"
    } else {
        "Level ${session.level.levelNumber} • Path Blocked"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.errorContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Error Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.errorContainer,
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Error,
                        contentDescription = null,
                        tint = colors.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = badgeTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onErrorContainer
                    )
                }
            }

            // Centerpiece
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(128.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .clip(CircleShape)
                            .background(colors.error.copy(alpha = 0.14f))
                    )
                    Surface(
                        modifier = Modifier.size(92.dp),
                        shape = CircleShape,
                        color = colors.errorContainer,
                        border = BorderStroke(2.dp, colors.error),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = null,
                                tint = colors.errorText,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.gameOver,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.gameOverDesc,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.secondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                StitchElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadiusDp = 24
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.arrowsCleared,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryText
                            )
                            Text(
                                text = "${session.clearedCount} / ${session.totalArrows}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        VerticalDivider(
                            modifier = Modifier.height(40.dp),
                            color = colors.outlineVariant
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.mistakes,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryText
                            )
                            Text(
                                text = "${session.mistakes} / ${GameSessionState.MAX_LIVES}",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.errorText
                            )
                        }
                    }
                }
            }

            // Bottom Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactilePrimaryButton(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Replay, null, Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.retry, style = MaterialTheme.typography.titleLarge)
                }

                TactileSecondaryButton(
                    onClick = onRestartLevel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.restartLevel, style = MaterialTheme.typography.labelLarge)
                }

                TactileSecondaryButton(
                    onClick = onHome,
                    containerColor = colors.cardSurface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Home, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.home, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
