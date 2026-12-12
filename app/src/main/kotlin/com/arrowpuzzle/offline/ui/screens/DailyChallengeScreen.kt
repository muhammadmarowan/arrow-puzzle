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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.data.DailyRecord
import com.arrowpuzzle.offline.data.GameRepository
import com.arrowpuzzle.offline.engine.PuzzleGenerator
import com.arrowpuzzle.offline.ui.board.MiniBoardPreview
import com.arrowpuzzle.offline.ui.components.StitchElevatedCard
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.components.TactilePrimaryButton
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Screen 8: Offline Daily Challenge Screen matching Stitch design. */
@Composable
fun DailyChallengeScreen(
    dailyRecords: Map<Long, DailyRecord>,
    onBack: () -> Unit,
    onPlayToday: (Long) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val today = remember { LocalDate.now() }
    val todayEpoch = today.toEpochDay()
    val todayLevel = remember(todayEpoch) { PuzzleGenerator.generateDailyChallenge(todayEpoch) }
    val todayCompleted = dailyRecords[todayEpoch]?.completed == true
    val streak = remember(dailyRecords, todayEpoch) {
        GameRepository.computeDailyStreak(dailyRecords, todayEpoch)
    }

    val formattedDate = remember(today) {
        today.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.getDefault()))
    }
    val weekStart = remember(today) { today.with(DayOfWeek.MONDAY) }
    val weekDays = remember(weekStart) { (0L..6L).map { weekStart.plusDays(it) } }
    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(colors.backgroundTop, colors.backgroundBottom.copy(alpha = 0.6f))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            StitchTopBar(
                title = strings.dailyChallenge,
                onBack = onBack
            )

            // Main Daily Card
            StitchElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadiusDp = 28
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "TODAY'S OFFLINE PUZZLE",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (todayCompleted) colors.successContainer else colors.warningContainer
                        ) {
                            Text(
                                text = if (todayCompleted) strings.doneBadge else strings.pendingBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (todayCompleted) colors.onSuccessContainer else colors.onWarningContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Live Today Board Silhouette Preview
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.size(164.dp),
                                shape = RoundedCornerShape(18.dp),
                                color = colors.boardCanvasBg,
                                border = BorderStroke(1.5.dp, colors.outlineVariant)
                            ) {
                                MiniBoardPreview(
                                    level = todayLevel,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                )
                            }
                        }
                    }

                    // Grid / Arrows / Difficulty Info Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DailyInfoCell(
                            label = "Shape",
                            value = todayLevel.mask.shape.displayName,
                            modifier = Modifier.weight(1f)
                        )
                        DailyInfoCell(
                            label = "Arrows",
                            value = todayLevel.arrows.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        DailyInfoCell(
                            label = "Difficulty",
                            value = todayLevel.metrics.tier.label,
                            highlight = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TactilePrimaryButton(
                        onClick = { onPlayToday(todayEpoch) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (todayCompleted) Icons.Rounded.Replay else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (todayCompleted) "Replay Today" else strings.playNow,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }

            // Weekly Completion Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "This Week",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$streak Day Streak",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEachIndexed { idx, date ->
                            val isToday = date == today
                            val solved = dailyRecords[date.toEpochDay()]?.completed == true
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = dayLetters[idx],
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (isToday) MaterialTheme.colorScheme.secondary else colors.secondaryText
                                )
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                solved -> colors.successContainer
                                                isToday -> MaterialTheme.colorScheme.secondary
                                                else -> MaterialTheme.colorScheme.primaryContainer
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (solved) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Completed",
                                            tint = colors.onSuccessContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(
                                            text = date.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isToday) MaterialTheme.colorScheme.onSecondary else colors.secondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyInfoCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val colors = LocalArrowColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondaryText
            )
            Text(
                text = value,
                style = if (highlight) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
                color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
