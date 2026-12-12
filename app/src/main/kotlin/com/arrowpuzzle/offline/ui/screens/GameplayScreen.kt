package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.ui.board.PuzzleBoardCanvas
import com.arrowpuzzle.offline.ui.components.CircleIconButton
import com.arrowpuzzle.offline.ui.components.TactileSecondaryButton
import com.arrowpuzzle.offline.ui.components.formatDuration
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

/** Screen 3: Core Gameplay Screen matching Stitch layout with interactive custom board & controls. */
@Composable
fun GameplayScreen(
    session: GameSessionState,
    hintsAvailable: Int,
    onBack: () -> Unit,
    onPause: () -> Unit,
    onArrowTapped: (Int) -> Unit,
    onOpenHint: () -> Unit,
    onUndo: () -> Unit,
    onRestart: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current
    val animatedProgress by animateFloatAsState(
        targetValue = session.progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(260),
        label = "gameplayProgress"
    )

    val titleText = if (session.level.isDailyChallenge) {
        strings.dailyChallenge
    } else {
        "Level ${session.level.levelNumber}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Home",
                onClick = onBack
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${session.clearedCount} / ${session.totalArrows} Cleared • ${session.level.mask.shape.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryText
                )
            }

            CircleIconButton(
                icon = Icons.Rounded.Pause,
                contentDescription = "Pause Game",
                onClick = onPause
            )
        }

        Spacer(Modifier.height(12.dp))

        // Progress Bar, Timer & Lives Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceAtLeast(0.02f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.brightAccent)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = session.level.metrics.tier.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = formatDuration(session.elapsedSeconds),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryText
                    )
                }
            }

            // 3 Hearts Lives Indicator
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..GameSessionState.MAX_LIVES) {
                        val alive = i <= session.livesRemaining
                        Icon(
                            imageVector = if (alive) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (alive) colors.error else colors.secondaryText.copy(alpha = 0.45f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Central Puzzle Board Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f, matchHeightConstraintsFirst = false),
                shape = RoundedCornerShape(28.dp),
                color = colors.boardFrameBg,
                border = BorderStroke(2.dp, colors.outlineVariant),
                shadowElevation = 6.dp
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.boardCanvasBg,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    PuzzleBoardCanvas(
                        level = session.level,
                        clearedArrowIds = session.clearedArrowIds,
                        hintedArrowId = session.hintedArrowId,
                        lastBlockedArrowId = session.lastBlockedArrowId,
                        blockedEventCounter = session.blockedEventCounter,
                        onArrowTapped = onArrowTapped,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
            }
        }

        // Bottom Thumb-Reach Controls: Hint, Undo, Restart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TactileSecondaryButton(
                onClick = onOpenHint,
                modifier = Modifier.weight(1.15f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${strings.hint} ($hintsAvailable)",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            TactileSecondaryButton(
                onClick = onUndo,
                enabled = session.canUndo,
                modifier = Modifier.weight(0.95f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = strings.undo,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            TactileSecondaryButton(
                onClick = onRestart,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = strings.restart,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
