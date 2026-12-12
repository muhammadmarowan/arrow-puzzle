package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.ui.components.StitchElevatedCard
import com.arrowpuzzle.offline.ui.components.TactilePrimaryButton
import com.arrowpuzzle.offline.ui.components.TactileSecondaryButton
import com.arrowpuzzle.offline.ui.components.formatDuration
import com.arrowpuzzle.offline.ui.components.formatNumber
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import com.arrowpuzzle.offline.ui.theme.OnSuccess

/** Screen 5: Level Complete celebration screen matching Stitch design. */
@Composable
fun LevelCompleteScreen(
    session: GameSessionState,
    onNextLevel: () -> Unit,
    onHome: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val badgeScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "completeScale"
    )

    val topPillLabel = if (session.level.isDailyChallenge) {
        "${strings.dailyChallenge} Completed"
    } else {
        "Level ${session.level.levelNumber} Completed"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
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
            // Top Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.successContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.onSuccessContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = topPillLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSuccessContainer
                    )
                }
            }

            // Celebration Centerpiece
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .scale(badgeScale),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .clip(CircleShape)
                            .background(colors.success.copy(alpha = 0.14f))
                    )
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(colors.success.copy(alpha = 0.25f))
                    )
                    Surface(
                        modifier = Modifier.size(92.dp),
                        shape = CircleShape,
                        color = colors.success,
                        shadowElevation = 8.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = OnSuccess,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = strings.congratulations,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.allArrowsCleared,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.secondaryText
                    )
                }

                // 3-Star Rating
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stars = session.stars
                    for (i in 1..3) {
                        val filled = i <= stars
                        Icon(
                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (filled) colors.warning else colors.secondaryText.copy(alpha = 0.4f),
                            modifier = Modifier
                                .size(if (i == 2) 44.dp else 36.dp)
                                .offset(y = if (i == 2) (-4).dp else 0.dp)
                        )
                    }
                }

                // Score, Moves, Time Summary Card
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
                        MetricCol(
                            label = strings.score,
                            value = formatNumber(session.score),
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(40.dp),
                            color = colors.outlineVariant
                        )
                        MetricCol(
                            label = strings.moves,
                            value = session.moves.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(40.dp),
                            color = colors.outlineVariant
                        )
                        MetricCol(
                            label = strings.time,
                            value = formatDuration(session.elapsedSeconds),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TactilePrimaryButton(
                    onClick = onNextLevel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.nextLevel, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(22.dp))
                }

                TactileSecondaryButton(
                    onClick = onHome,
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

@Composable
private fun MetricCol(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val colors = LocalArrowColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.secondaryText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = valueColor
        )
    }
}
