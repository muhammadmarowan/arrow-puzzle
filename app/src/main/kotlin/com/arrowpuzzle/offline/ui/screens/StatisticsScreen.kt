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

internal fun buildAchievementsCatalog(stats: OverallStats): List<AchievementDef> {
    val list = ArrayList<AchievementDef>(32)

    // 1. Auto-Expanding Level Progression Achievements:
    // Shows all unlocked level milestones PLUS the next 4 upcoming level milestones automatically,
    // generating new milestones indefinitely as the player advances through unlimited levels!
    val baseLevelSteps = listOf(1, 3, 5, 10, 15, 20, 30, 40, 50, 65, 80, 100, 125, 150, 175, 200, 250, 300, 400, 500)
    val levelIcons = listOf(
        Icons.Rounded.Bolt,
        Icons.Rounded.Explore,
        Icons.Rounded.Extension,
        Icons.Rounded.AutoAwesome,
        Icons.Rounded.Psychology,
        Icons.Rounded.MilitaryTech,
        Icons.Rounded.WorkspacePremium,
        Icons.Rounded.Diamond,
        Icons.Rounded.RocketLaunch,
        Icons.Rounded.Shield
    )
    val levelAccents = listOf(
        Color(0xFF3B82F6),
        Color(0xFF06B6D4),
        Color(0xFF10B981),
        Color(0xFF8B5CF6),
        Color(0xFFF59E0B),
        Color(0xFFEC4899),
        Color(0xFF6366F1),
        Color(0xFF0EA5E9),
        Color(0xFFF97316),
        Color(0xFF14B8A6)
    )

    fun levelTitleFor(target: Int, idx: Int): String = when (target) {
        1 -> "First Clear"
        3 -> "Triple Clear"
        5 -> "Quick Study"
        10 -> "Pathfinder"
        15 -> "Maze Voyager"
        20 -> "Shape Sculptor"
        30 -> "Logic Artisan"
        40 -> "Grid Tactician"
        50 -> "Half-Century"
        65 -> "Labyrinth Ace"
        80 -> "Master Weaver"
        100 -> "Century Club"
        125 -> "Apex Solver"
        150 -> "Vanguard"
        175 -> "Virtuoso"
        200 -> "Bicentennial"
        250 -> "Grandmaster"
        300 -> "Spartan Mind"
        400 -> " Overlord"
        500 -> "Immortal"
        else -> {
            val titles = listOf("Titan", " Sovereign", "Oracle", "Ascendant", "Mythic Sage", "Infinity Lord")
            "${titles[idx % titles.size]} $target"
        }
    }.trim()

    fun tierForLevel(target: Int): String = when {
        target <= 5 -> "BRONZE"
        target <= 20 -> "SILVER"
        target <= 80 -> "GOLD"
        target <= 200 -> "PLATINUM"
        target <= 500 -> "DIAMOND"
        else -> "MYTHIC"
    }

    val dynamicLevelTargets = ArrayList<Int>()
    var upcomingLevelsAdded = 0
    var idx = 0
    var nextCustomTarget = 600
    while (upcomingLevelsAdded < 4) {
        val target = if (idx < baseLevelSteps.size) {
            baseLevelSteps[idx]
        } else {
            val t = nextCustomTarget
            nextCustomTarget += if (t < 1000) 100 else 250
            t
        }
        dynamicLevelTargets.add(target)
        if (stats.levelsCompleted < target) {
            upcomingLevelsAdded++
        }
        idx++
    }

    dynamicLevelTargets.forEachIndexed { i, target ->
        list.add(
            AchievementDef(
                title = levelTitleFor(target, i),
                tierBadge = tierForLevel(target),
                description = if (target == 1) {
                    "Solve your very first puzzle level"
                } else {
                    "Complete $target procedural arrow levels"
                },
                progress = stats.levelsCompleted,
                target = target,
                icon = levelIcons[i % levelIcons.size],
                accent = levelAccents[i % levelAccents.size]
            )
        )
    }

    // 2. Auto-Expanding Star Mastery Achievements (all unlocked + next 2 upcoming)
    val baseStarSteps = listOf(10, 25, 50, 100, 175, 300, 500, 750, 1000)
    var upcomingStars = 0
    var sIdx = 0
    var extraStarTarget = 1500
    while (upcomingStars < 2) {
        val target = if (sIdx < baseStarSteps.size) {
            baseStarSteps[sIdx]
        } else {
            val t = extraStarTarget
            extraStarTarget += 500
            t
        }
        val starTitle = when (target) {
            10 -> "Rising Star"
            25 -> "Star Gatherer"
            50 -> "Star Collector"
            100 -> "Constellation"
            175 -> "Astral Crown"
            300 -> "Supernova"
            500 -> "Nebula Monarch"
            else -> "Galactic $target★"
        }
        val starTier = when {
            target <= 10 -> "BRONZE"
            target <= 50 -> "SILVER"
            target <= 175 -> "GOLD"
            target <= 300 -> "PLATINUM"
            target <= 750 -> "DIAMOND"
            else -> "MYTHIC"
        }
        list.add(
            AchievementDef(
                title = starTitle,
                tierBadge = starTier,
                description = "Earn $target mastery stars across levels",
                progress = stats.totalStars,
                target = target,
                icon = if (sIdx % 2 == 0) Icons.Rounded.Grade else Icons.Rounded.Flare,
                accent = if (sIdx % 2 == 0) Color(0xFFFBBF24) else Color(0xFFF97316)
            )
        )
        if (stats.totalStars < target) upcomingStars++
        sIdx++
    }

    // 3. Auto-Expanding Daily Challenge Streak Achievements (all unlocked + next 2 upcoming)
    val baseStreakSteps = listOf(1, 3, 7, 14, 30, 60, 100)
    var upcomingStreaks = 0
    var dIdx = 0
    var extraStreak = 150
    while (upcomingStreaks < 2) {
        val target = if (dIdx < baseStreakSteps.size) {
            baseStreakSteps[dIdx]
        } else {
            val t = extraStreak
            extraStreak += 50
            t
        }
        val streakTitle = when (target) {
            1 -> "Daily Spark"
            3 -> "Daily Streak"
            7 -> "Weekly Champ"
            14 -> "Fortnight Ace"
            30 -> "Monthly Legend"
            else -> "${target}-Day Unbroken"
        }
        val streakTier = when {
            target <= 1 -> "BRONZE"
            target <= 3 -> "SILVER"
            target <= 7 -> "GOLD"
            target <= 14 -> "PLATINUM"
            target <= 30 -> "DIAMOND"
            else -> "MYTHIC"
        }
        list.add(
            AchievementDef(
                title = streakTitle,
                tierBadge = streakTier,
                description = if (target == 1) "Win your first Daily Challenge" else "Reach a $target-day Daily streak",
                progress = stats.dailyStreak,
                target = target,
                icon = when {
                    target == 1 -> Icons.Rounded.CalendarMonth
                    dIdx % 2 == 1 -> Icons.Rounded.LocalFireDepartment
                    else -> Icons.Rounded.Whatshot
                },
                accent = if (target == 1) Color(0xFF14B8A6) else Color(0xFFE11D48)
            )
        )
        if (stats.dailyStreak < target) upcomingStreaks++
        dIdx++
    }

    // 4. Score & Session Mastery Milestones (keeps grid balanced)
    list.add(
        AchievementDef(
            title = "High Roller",
            tierBadge = "GOLD",
            description = "Score 1,500+ points in one puzzle",
            progress = stats.bestScore,
            target = 1500,
            icon = Icons.Rounded.EmojiEvents,
            accent = Color(0xFFD97706)
        )
    )
    list.add(
        AchievementDef(
            title = "Dedicated Mind",
            tierBadge = "PLATINUM",
            description = "Play ${maxOf(50, ((stats.puzzlesPlayed / 50) + 1) * 50)} puzzle sessions",
            progress = stats.puzzlesPlayed,
            target = maxOf(50, ((stats.puzzlesPlayed / 50) + 1) * 50),
            icon = Icons.Rounded.Verified,
            accent = Color(0xFFA855F7)
        )
    )

    return list
}

private fun rankTitleForUnlocked(unlocked: Int): String = when {
    unlocked >= 24 -> "Mythic Sovereign"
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
                        text = "New milestones unlock automatically as you advance",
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
        "MYTHIC" -> Color(0xFFEC4899)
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
