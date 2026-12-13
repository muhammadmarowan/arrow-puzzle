package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.data.LevelRecord
import com.arrowpuzzle.offline.data.OverallStats
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.components.formatNumber
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import kotlin.math.roundToInt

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
        description = "Solve your very first puzzle level",
        progress = stats.levelsCompleted,
        target = 1,
        icon = Icons.Rounded.Bolt,
        accent = Color(0xFF3B82F6)
    ),
    AchievementDef(
        title = "Quick Study",
        tierBadge = "BRONZE",
        description = "Complete 5 arrow labyrinths",
        progress = stats.levelsCompleted,
        target = 5,
        icon = Icons.Rounded.Explore,
        accent = Color(0xFF06B6D4)
    ),
    AchievementDef(
        title = "Pathfinder",
        tierBadge = "SILVER",
        description = "Solve 10 procedural boards",
        progress = stats.levelsCompleted,
        target = 10,
        icon = Icons.Rounded.Extension,
        accent = Color(0xFF10B981)
    ),
    AchievementDef(
        title = "Architect",
        tierBadge = "SILVER",
        description = "Conquer 25 sculpted shapes",
        progress = stats.levelsCompleted,
        target = 25,
        icon = Icons.Rounded.AutoAwesome,
        accent = Color(0xFF8B5CF6)
    ),
    AchievementDef(
        title = "Tactician",
        tierBadge = "GOLD",
        description = "Solve 50 unlimited levels",
        progress = stats.levelsCompleted,
        target = 50,
        icon = Icons.Rounded.Psychology,
        accent = Color(0xFFF59E0B)
    ),
    AchievementDef(
        title = "Century Club",
        tierBadge = "GOLD",
        description = "Reach 100 completed levels",
        progress = stats.levelsCompleted,
        target = 100,
        icon = Icons.Rounded.MilitaryTech,
        accent = Color(0xFFEC4899)
    ),
    AchievementDef(
        title = "Grandmaster",
        tierBadge = "PLATINUM",
        description = "Complete 250 puzzle boards",
        progress = stats.levelsCompleted,
        target = 250,
        icon = Icons.Rounded.WorkspacePremium,
        accent = Color(0xFF6366F1)
    ),
    AchievementDef(
        title = "Immortal",
        tierBadge = "DIAMOND",
        description = "Conquer 500 unlimited levels",
        progress = stats.levelsCompleted,
        target = 500,
        icon = Icons.Rounded.Diamond,
        accent = Color(0xFF0EA5E9)
    ),
    AchievementDef(
        title = "Rising Star",
        tierBadge = "BRONZE",
        description = "Earn 15 stars across levels",
        progress = stats.totalStars,
        target = 15,
        icon = Icons.Rounded.Grade,
        accent = Color(0xFFFBBF24)
    ),
    AchievementDef(
        title = "Star Collector",
        tierBadge = "SILVER",
        description = "Earn 45 stars across levels",
        progress = stats.totalStars,
        target = 45,
        icon = Icons.Rounded.Star,
        accent = Color(0xFFEAB308)
    ),
    AchievementDef(
        title = "Constellation",
        tierBadge = "GOLD",
        description = "Collect 120 mastery stars",
        progress = stats.totalStars,
        target = 120,
        icon = Icons.Rounded.Flare,
        accent = Color(0xFFF97316)
    ),
    AchievementDef(
        title = "Supernova",
        tierBadge = "DIAMOND",
        description = "Amass 300 stars overall",
        progress = stats.totalStars,
        target = 300,
        icon = Icons.Rounded.RocketLaunch,
        accent = Color(0xFFEF4444)
    ),
    AchievementDef(
        title = "Daily Spark",
        tierBadge = "BRONZE",
        description = "Win your first Daily Puzzle",
        progress = stats.dailyStreak,
        target = 1,
        icon = Icons.Rounded.CalendarMonth,
        accent = Color(0xFF14B8A6)
    ),
    AchievementDef(
        title = "Daily Streak",
        tierBadge = "SILVER",
        description = "Reach a 3-day Daily streak",
        progress = stats.dailyStreak,
        target = 3,
        icon = Icons.Rounded.LocalFireDepartment,
        accent = Color(0xFFF43F5E)
    ),
    AchievementDef(
        title = "Weekly Champ",
        tierBadge = "GOLD",
        description = "Reach a 7-day Daily streak",
        progress = stats.dailyStreak,
        target = 7,
        icon = Icons.Rounded.Whatshot,
        accent = Color(0xFFE11D48)
    ),
    AchievementDef(
        title = "Daily Legend",
        tierBadge = "PLATINUM",
        description = "Reach a 14-day Daily streak",
        progress = stats.dailyStreak,
        target = 14,
        icon = Icons.Rounded.Verified,
        accent = Color(0xFFA855F7)
    ),
    AchievementDef(
        title = "High Roller",
        tierBadge = "PLATINUM",
        description = "Score 2,500+ in one puzzle",
        progress = stats.bestScore,
        target = 2500,
        icon = Icons.Rounded.EmojiEvents,
        accent = Color(0xFFD97706)
    ),
    AchievementDef(
        title = "Explorer",
        tierBadge = "GOLD",
        description = "Play 75 puzzle sessions",
        progress = stats.puzzlesPlayed,
        target = 75,
        icon = Icons.Rounded.Shield,
        accent = Color(0xFF2563EB)
    )
)

private fun rankTitleForUnlocked(unlocked: Int): String = when {
    unlocked >= 16 -> "Immortal Legend"
    unlocked >= 12 -> "Grand Architect"
    unlocked >= 8 -> "Labyrinth Master"
    unlocked >= 4 -> "Path Seeker"
    unlocked >= 1 -> "Rising Solver"
    else -> "Arrow Novice"
}

/**
 * Flagship Trophy Room Achievements Screen:
 * - Sculpted Royal-Blue Mastery Hero Banner with live circular progress ring around Hexagon Crest,
 *   dynamic player rank title, and completion percentage pill
 * - 4 color-coded Bento stat tiles (Solved • Stars • Streak • Best)
 * - Segmented Filter Bar (All • Unlocked • Locked)
 * - Clean 2-Column Trophy Medal Grid (18 tiered Bronze–Diamond achievements)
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
    val masteryPercent = (overallRatio * 100f).roundToInt()
    val playerRank = remember(unlockedCount) { rankTitleForUnlocked(unlockedCount) }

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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StitchTopBar(
            title = "Achievements",
            onBack = onBack
        )

        // 1. Sculpted Trophy Room Mastery Hero Banner
        val bannerBrush = if (colors.isDark) {
            Brush.linearGradient(
                colors = listOf(Color(0xFF12264B), Color(0xFF1B3A70), Color(0xFF0E1E3B))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFF2280FF), Color(0xFF1464E6), Color(0xFF0F4EC2))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(bannerBrush)
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.24f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.width * 0.36f,
                    center = Offset(size.width * 0.90f, size.height * 0.15f)
                )
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = 0.09f),
                    radius = size.width * 0.25f,
                    center = Offset(size.width * 0.14f, size.height * 0.88f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Circular Mastery Ring wrapping the Hexagon Star Crest
                Box(
                    modifier = Modifier.size(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 7.dp.toPx()
                        val pad = strokeW * 0.5f
                        val arcSize = Size(size.width - strokeW, size.height - strokeW)
                        drawArc(
                            color = Color.White.copy(alpha = 0.18f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                        if (overallRatio > 0f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color(0xFFFFF08A), Color(0xFFFFB81C), Color(0xFFFFF08A))
                                ),
                                startAngle = -90f,
                                sweepAngle = (360f * overallRatio).coerceAtLeast(12f),
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                    }
                    AchievementCrestBadge(modifier = Modifier.size(56.dp))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = playerRank,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFFFE57F)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$masteryPercent%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }

                    Text(
                        text = "$unlockedCount / ${achievements.size} Unlocked",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        ),
                        color = Color.White
                    )

                    Text(
                        text = "Keep clearing labyrinths to unlock higher tiers",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        // 2. 4-Tile Color-Coded Bento Stats Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            TrophyStatTile(
                icon = Icons.Rounded.CheckCircle,
                value = stats.levelsCompleted.toString(),
                label = "Solved",
                accent = Color(0xFF2582FF),
                modifier = Modifier.weight(1f)
            )
            TrophyStatTile(
                icon = Icons.Rounded.Star,
                value = stats.totalStars.toString(),
                label = "Stars",
                accent = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f)
            )
            TrophyStatTile(
                icon = Icons.Rounded.LocalFireDepartment,
                value = "${stats.dailyStreak}d",
                label = "Streak",
                accent = Color(0xFFF43F5E),
                modifier = Modifier.weight(1f)
            )
            TrophyStatTile(
                icon = Icons.Rounded.EmojiEvents,
                value = formatNumber(stats.bestScore),
                label = "Best",
                accent = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }

        // 3. Segmented Filter Pill Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    "All (${achievements.size})",
                    "Unlocked ($unlockedCount)",
                    "Locked (${achievements.size - unlockedCount})"
                )
                tabs.forEachIndexed { idx, label ->
                    val active = selectedFilter == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) colors.brightAccent else Color.Transparent)
                            .clickable { selectedFilter = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (active) Color.White else colors.secondaryText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4. 2-Column Trophy Medal Grid
        if (filteredList.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = colors.secondaryText.copy(alpha = 0.45f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (selectedFilter == 1) "No achievements unlocked yet" else "All achievements unlocked!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (selectedFilter == 1) "Solve your first puzzle to earn your first medal." else "You have conquered every milestone!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
            }
        } else {
            val rows = filteredList.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TrophyMedalCard(
                            item = pair[0],
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            TrophyMedalCard(
                                item = pair[1],
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun TrophyStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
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
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = colors.secondaryText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TrophyMedalCard(
    item: AchievementDef,
    modifier: Modifier = Modifier
) {
    val colors = LocalArrowColors.current
    val tierColor = when (item.tierBadge) {
        "BRONZE" -> Color(0xFFD97706)
        "SILVER" -> Color(0xFF64748B)
        "GOLD" -> Color(0xFFEAB308)
        "PLATINUM" -> Color(0xFF6366F1)
        else -> Color(0xFF0EA5E9) // DIAMOND
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(
            width = if (item.unlocked) 1.3.dp else 1.dp,
            color = if (item.unlocked) item.accent.copy(alpha = 0.55f) else colors.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Top Row: Medallion Icon + Tier Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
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
                        tint = if (item.unlocked) item.accent else colors.secondaryText.copy(alpha = 0.48f),
                        modifier = Modifier.size(23.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (item.unlocked) tierColor.copy(alpha = 0.16f) else colors.pillSurface
                    ) {
                        Text(
                            text = item.tierBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = if (item.unlocked) tierColor else colors.secondaryText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        imageVector = if (item.unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (item.unlocked) colors.success else colors.secondaryText.copy(alpha = 0.35f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Title & Description
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = colors.secondaryText,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Progress Bar + Counter
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.pillSurface)
                ) {
                    if (item.ratio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(item.ratio)
                                .height(5.5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (item.unlocked) item.accent else colors.brightAccent)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.unlocked) "Unlocked" else "Progress",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (item.unlocked) colors.success else colors.secondaryText
                    )
                    Text(
                        text = "${formatNumber(minOf(item.progress, item.target))}/${formatNumber(item.target)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
