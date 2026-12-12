package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.data.LevelRecord
import com.arrowpuzzle.offline.data.OverallStats
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.components.formatNumber
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

internal data class AchievementDef(
    val title: String,
    val tierBadge: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val icon: ImageVector,
    val accent: Color
) {
    val unlocked: Boolean get() = progress >= target
    val ratio: Float get() = (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

internal fun buildAchievementsCatalog(stats: OverallStats): List<AchievementDef> = listOf(
    AchievementDef(
        title = "First Clear",
        tierBadge = "BRONZE",
        description = "Solve your very first arrow puzzle level",
        progress = stats.levelsCompleted,
        target = 1,
        icon = Icons.Rounded.Bolt,
        accent = Color(0xFF3B82F6)
    ),
    AchievementDef(
        title = "Quick Study",
        tierBadge = "BRONZE",
        description = "Complete 5 procedural arrow labyrinths",
        progress = stats.levelsCompleted,
        target = 5,
        icon = Icons.Rounded.Explore,
        accent = Color(0xFF06B6D4)
    ),
    AchievementDef(
        title = "Pathfinder",
        tierBadge = "SILVER",
        description = "Solve 10 procedural puzzle boards",
        progress = stats.levelsCompleted,
        target = 10,
        icon = Icons.Rounded.Extension,
        accent = Color(0xFF10B981)
    ),
    AchievementDef(
        title = "Labyrinth Architect",
        tierBadge = "SILVER",
        description = "Conquer 25 sculpted board silhouettes",
        progress = stats.levelsCompleted,
        target = 25,
        icon = Icons.Rounded.AutoAwesome,
        accent = Color(0xFF8B5CF6)
    ),
    AchievementDef(
        title = "Master Tactician",
        tierBadge = "GOLD",
        description = "Solve 50 unlimited arrow puzzle levels",
        progress = stats.levelsCompleted,
        target = 50,
        icon = Icons.Rounded.Psychology,
        accent = Color(0xFFF59E0B)
    ),
    AchievementDef(
        title = "Century Club",
        tierBadge = "GOLD",
        description = "Reach 100 completed puzzle levels",
        progress = stats.levelsCompleted,
        target = 100,
        icon = Icons.Rounded.MilitaryTech,
        accent = Color(0xFFEC4899)
    ),
    AchievementDef(
        title = "Grandmaster",
        tierBadge = "PLATINUM",
        description = "Complete 250 procedural arrow labyrinths",
        progress = stats.levelsCompleted,
        target = 250,
        icon = Icons.Rounded.WorkspacePremium,
        accent = Color(0xFF6366F1)
    ),
    AchievementDef(
        title = "Immortal Legend",
        tierBadge = "DIAMOND",
        description = "Conquer 500 unlimited puzzle levels",
        progress = stats.levelsCompleted,
        target = 500,
        icon = Icons.Rounded.Diamond,
        accent = Color(0xFF0EA5E9)
    ),
    AchievementDef(
        title = "Rising Star",
        tierBadge = "BRONZE",
        description = "Earn 15 stars across completed puzzles",
        progress = stats.totalStars,
        target = 15,
        icon = Icons.Rounded.Grade,
        accent = Color(0xFFFBBF24)
    ),
    AchievementDef(
        title = "Star Collector",
        tierBadge = "SILVER",
        description = "Earn 45 stars across completed puzzles",
        progress = stats.totalStars,
        target = 45,
        icon = Icons.Rounded.Star,
        accent = Color(0xFFEAB308)
    ),
    AchievementDef(
        title = "Constellation",
        tierBadge = "GOLD",
        description = "Collect 120 stars with sharp accuracy",
        progress = stats.totalStars,
        target = 120,
        icon = Icons.Rounded.Flare,
        accent = Color(0xFFF97316)
    ),
    AchievementDef(
        title = "Supernova",
        tierBadge = "DIAMOND",
        description = "Amass 300 stars across unlimited levels",
        progress = stats.totalStars,
        target = 300,
        icon = Icons.Rounded.RocketLaunch,
        accent = Color(0xFFEF4444)
    ),
    AchievementDef(
        title = "Daily Challenger",
        tierBadge = "BRONZE",
        description = "Win your first Daily Challenge puzzle",
        progress = stats.dailyStreak,
        target = 1,
        icon = Icons.Rounded.CalendarMonth,
        accent = Color(0xFF14B8A6)
    ),
    AchievementDef(
        title = "Daily Dedication",
        tierBadge = "SILVER",
        description = "Maintain a 3-day Daily Challenge streak",
        progress = stats.dailyStreak,
        target = 3,
        icon = Icons.Rounded.LocalFireDepartment,
        accent = Color(0xFFF43F5E)
    ),
    AchievementDef(
        title = "Weekly Champion",
        tierBadge = "GOLD",
        description = "Maintain a 7-day Daily Challenge streak",
        progress = stats.dailyStreak,
        target = 7,
        icon = Icons.Rounded.Whatshot,
        accent = Color(0xFFE11D48)
    ),
    AchievementDef(
        title = "High Roller",
        tierBadge = "PLATINUM",
        description = "Score 2,500+ points in a single puzzle",
        progress = stats.bestScore,
        target = 2500,
        icon = Icons.Rounded.EmojiEvents,
        accent = Color(0xFFD97706)
    ),
    AchievementDef(
        title = "Unstoppable Explorer",
        tierBadge = "GOLD",
        description = "Play 75 puzzle sessions across modes",
        progress = stats.puzzlesPlayed,
        target = 75,
        icon = Icons.Rounded.Shield,
        accent = Color(0xFF2563EB)
    )
)

/**
 * Expanded Achievements & Player Statistics Screen (17 tiered achievements + live category filters).
 */
@Composable
fun StatisticsScreen(
    stats: OverallStats,
    @Suppress("UNUSED_PARAMETER") levelRecords: Map<Int, LevelRecord>,
    onBack: () -> Unit
) {
    val colors = LocalArrowColors.current
    val achievements = remember(stats) { buildAchievementsCatalog(stats) }
    val unlockedCount = achievements.count { it.unlocked }
    val overallRatio = (unlockedCount.toFloat() / achievements.size.toFloat()).coerceIn(0f, 1f)

    // 0 = All, 1 = Unlocked, 2 = In Progress
    var selectedFilter by remember { mutableIntStateOf(0) }
    val filteredList = remember(achievements, selectedFilter) {
        when (selectedFilter) {
            1 -> achievements.filter { it.unlocked }
            2 -> achievements.filter { !it.unlocked }
            else -> achievements
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StitchTopBar(
            title = "Achievements",
            onBack = onBack
        )

        // Hero Crest Summary Card with Overall Completion Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    AchievementCrestBadge(modifier = Modifier.size(62.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "$unlockedCount of ${achievements.size} Unlocked",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${stats.levelsCompleted} Solved • Best Score ${formatNumber(stats.bestScore)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }
                }

                // Overall Mastery Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.pillSurface)
                ) {
                    if (overallRatio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(overallRatio)
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF389BFF), Color(0xFF2563EB))
                                    )
                                )
                        )
                    }
                }
            }
        }

        // Quick Stats Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStatCard(
                value = stats.levelsCompleted.toString(),
                label = "Solved",
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                value = stats.totalStars.toString(),
                label = "Stars",
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                value = "${stats.dailyStreak}d",
                label = "Streak",
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                value = formatNumber(stats.bestScore),
                label = "Best",
                modifier = Modifier.weight(1f)
            )
        }

        // Filter Chips: All / Unlocked / In Progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                "All (${achievements.size})",
                "Unlocked ($unlockedCount)",
                "Locked (${achievements.size - unlockedCount})"
            )
            filters.forEachIndexed { idx, label ->
                val active = selectedFilter == idx
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { selectedFilter = idx },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) colors.brightAccent else colors.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (active) colors.brightAccent else colors.outlineVariant
                    )
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (active) Color.White else colors.secondaryText,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Achievement Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredList.forEach { item ->
                AchievementRowCard(item)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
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
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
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
            color = if (item.unlocked) item.accent.copy(alpha = 0.48f) else colors.outlineVariant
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
                            .size(46.dp)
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
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (item.unlocked) item.accent.copy(alpha = 0.16f) else colors.pillSurface
                            ) {
                                Text(
                                    text = item.tierBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = if (item.unlocked) item.accent else colors.secondaryText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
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
                    tint = if (item.unlocked) colors.success else colors.secondaryText.copy(alpha = 0.38f),
                    modifier = Modifier.size(22.dp)
                )
            }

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
                    text = "${formatNumber(minOf(item.progress, item.target))}/${formatNumber(item.target)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.secondaryText
                )
            }
        }
    }
}
