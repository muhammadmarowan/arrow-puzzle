package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.data.LevelRecord
import com.arrowpuzzle.offline.data.OverallStats
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.components.formatNumber
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

private data class AchievementDef(
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val icon: ImageVector,
    val accent: Color
) {
    val unlocked: Boolean get() = progress >= target
    val ratio: Float get() = (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

/** Redesigned Achievements & Statistics Screen with pro Light & Dark styling. */
@Composable
fun StatisticsScreen(
    stats: OverallStats,
    levelRecords: Map<Int, LevelRecord>,
    onBack: () -> Unit
) {
    val colors = LocalArrowColors.current

    val achievements = remember(stats, levelRecords) {
        listOf(
            AchievementDef(
                title = "First Clear",
                description = "Complete your very first puzzle level",
                progress = stats.levelsCompleted,
                target = 1,
                icon = Icons.Rounded.Bolt,
                accent = Color(0xFF3B82F6)
            ),
            AchievementDef(
                title = "Pathfinder",
                description = "Solve 10 procedural arrow puzzles",
                progress = stats.levelsCompleted,
                target = 10,
                icon = Icons.Rounded.Extension,
                accent = Color(0xFF10B981)
            ),
            AchievementDef(
                title = "Labyrinth Architect",
                description = "Solve 25 sculpted board shapes",
                progress = stats.levelsCompleted,
                target = 25,
                icon = Icons.Rounded.AutoAwesome,
                accent = Color(0xFF8B5CF6)
            ),
            AchievementDef(
                title = "Grandmaster",
                description = "Complete 50 unlimited puzzle levels",
                progress = stats.levelsCompleted,
                target = 50,
                icon = Icons.Rounded.WorkspacePremium,
                accent = Color(0xFFF59E0B)
            ),
            AchievementDef(
                title = "Star Collector",
                description = "Earn 30 stars across completed levels",
                progress = stats.totalStars,
                target = 30,
                icon = Icons.Rounded.Star,
                accent = Color(0xFFEAB308)
            ),
            AchievementDef(
                title = "Daily Dedication",
                description = "Reach a 3-day Daily Challenge streak",
                progress = stats.dailyStreak,
                target = 3,
                icon = Icons.Rounded.LocalFireDepartment,
                accent = Color(0xFFF43F5E)
            )
        )
    }

    val unlockedCount = achievements.count { it.unlocked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StitchTopBar(
            title = "Achievements",
            onBack = onBack
        )

        // Hero Crest Summary Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AchievementCrestBadge(modifier = Modifier.size(64.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$unlockedCount of ${achievements.size} Unlocked",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${stats.levelsCompleted} Levels Solved • Best Score ${formatNumber(stats.bestScore)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
            }
        }

        // Quick Stats Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiniStatCard(
                value = stats.levelsCompleted.toString(),
                label = "Levels Solved",
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                value = stats.totalStars.toString(),
                label = "Total Stars",
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                value = "${stats.dailyStreak}d",
                label = "Daily Streak",
                modifier = Modifier.weight(1f)
            )
        }

        // Unlockable Achievement Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            achievements.forEach { item ->
                AchievementRowCard(item)
            }
        }
    }
}

@Composable
private fun MiniStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalArrowColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.brightAccent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondaryText
            )
        }
    }
}

@Composable
private fun AchievementRowCard(item: AchievementDef) {
    val colors = LocalArrowColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.unlocked) item.accent.copy(alpha = 0.45f) else colors.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (item.unlocked) item.accent.copy(alpha = 0.18f)
                                else colors.pillSurface
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (item.unlocked) item.accent else colors.secondaryText.copy(alpha = 0.55f),
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }
                }

                Icon(
                    imageVector = if (item.unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (item.unlocked) colors.success else colors.secondaryText.copy(alpha = 0.4f),
                    modifier = Modifier.size(22.dp)
                )
            }

            // Progress bar + counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.pillSurface)
                ) {
                    if (item.ratio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(item.ratio)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (item.unlocked) item.accent else colors.brightAccent)
                        )
                    }
                }
                Text(
                    text = "${minOf(item.progress, item.target)}/${item.target}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryText
                )
            }
        }
    }
}
