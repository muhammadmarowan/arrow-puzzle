package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.data.GitHubService
import com.arrowpuzzle.offline.data.OverallStats
import com.arrowpuzzle.offline.data.StableUpdateInfo
import com.arrowpuzzle.offline.data.UpdateCheckResult
import com.arrowpuzzle.offline.ui.components.BottomTabNavigationBar
import com.arrowpuzzle.offline.ui.components.MainBottomTab
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Redesigned Me Tab:
 * - Crisp status-bar-safe layout in both Light & Dark themes
 * - Redesigned custom Hexagon Star Crest Achievements hero card (Awards removed)
 * - Settings & In-App "Check for Updates" (checks ONLY non-prerelease, non-draft GitHub releases & installs in-app)
 * - Clean Level Selection, Help, and About Game card (Privacy Rights & Offline Guarantee removed)
 */
@Composable
fun MeScreen(
    stats: OverallStats,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit,
    onSelectBottomTab: (MainBottomTab) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var downloadingUpdate by remember { mutableStateOf<StableUpdateInfo?>(null) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    val unlockedAchievements = remember(stats) { countUnlockedAchievements(stats) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Status-bar-safe Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.cardSurface,
            shadowElevation = if (colors.isDark) 0.dp else 0.8.dp
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Me",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (colors.isDark) {
                    HorizontalDivider(thickness = 0.6.dp, color = colors.outlineVariant)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Redesigned Achievements Hero Card with Custom Hexagon Star Crest Icon
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenAchievements),
                shape = RoundedCornerShape(18.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(15.dp)
                    ) {
                        AchievementCrestBadge(modifier = Modifier.size(54.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Achievements",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$unlockedAchievements / 6 Unlocked • ${stats.levelsCompleted} Solved",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.secondaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // 2. Settings & Check for Updates Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column {
                    SquircleMenuRow(
                        iconBg = Color(0xFF2582FF),
                        icon = Icons.Rounded.Settings,
                        title = strings.settingsTitle,
                        onClick = onOpenSettings
                    )
                    MenuDivider()
                    SquircleMenuRow(
                        iconBg = Color(0xFF10B981),
                        icon = Icons.Rounded.SystemUpdate,
                        title = "Check for Updates",
                        trailingLoading = isCheckingUpdate,
                        onClick = {
                            if (!isCheckingUpdate) {
                                isCheckingUpdate = true
                                downloadError = null
                                scope.launch {
                                    updateResult = GitHubService.checkForStableUpdate()
                                    isCheckingUpdate = false
                                }
                            }
                        }
                    )
                }
            }

            // 3. Levels, Help, and About Game Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column {
                    SquircleMenuRow(
                        iconBg = Color(0xFF6366F1),
                        icon = Icons.Rounded.GridView,
                        title = strings.levelSelection,
                        onClick = onOpenLevels
                    )
                    MenuDivider()
                    SquircleMenuRow(
                        iconBg = Color(0xFFF59E0B),
                        icon = Icons.AutoMirrored.Rounded.Help,
                        title = "Help",
                        onClick = onOpenHelp
                    )
                    MenuDivider()
                    SquircleMenuRow(
                        iconBg = Color(0xFF0EA5E9),
                        icon = Icons.Rounded.Info,
                        title = strings.aboutGameTitle,
                        onClick = onOpenAbout
                    )
                }
            }
        }

        BottomTabNavigationBar(
            selectedTab = MainBottomTab.ME,
            onSelectTab = onSelectBottomTab
        )
    }

    // Update Check Result Dialog (Stable Releases Only)
    val currentUpdateResult = updateResult
    if (currentUpdateResult != null && downloadingUpdate == null) {
        when (currentUpdateResult) {
            is UpdateCheckResult.UpdateAvailable -> {
                val info = currentUpdateResult.info
                AlertDialog(
                    onDismissRequest = { updateResult = null },
                    containerColor = colors.cardSurface,
                    title = {
                        Text(
                            text = "Update Available (${info.tagName})",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (info.releaseNotes.isNotBlank()) {
                                    info.releaseNotes.take(360)
                                } else {
                                    "A new official release of Arrow Puzzle is ready to install."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText
                            )
                            if (downloadError != null) {
                                Text(
                                    text = downloadError!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.error
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            downloadingUpdate = info
                            downloadProgress = 0f
                            downloadError = null
                            scope.launch {
                                val res = GitHubService.downloadUpdateApk(
                                    context = context,
                                    info = info,
                                    onProgress = { p -> downloadProgress = p }
                                )
                                downloadingUpdate = null
                                res.fold(
                                    onSuccess = { apkFile ->
                                        updateResult = null
                                        GitHubService.installDownloadedApk(context, apkFile)
                                    },
                                    onFailure = { err ->
                                        downloadError = err.message ?: "Failed to download update APK."
                                    }
                                )
                            }
                        }) {
                            Text("Update Now", color = colors.brightAccent, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { updateResult = null }) {
                            Text("Later", color = colors.secondaryText)
                        }
                    }
                )
            }

            is UpdateCheckResult.UpToDate -> {
                AlertDialog(
                    onDismissRequest = { updateResult = null },
                    containerColor = colors.cardSurface,
                    title = {
                        Text(
                            text = "Up to Date",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    text = {
                        Text(
                            text = "You are running the latest official release of Arrow Puzzle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { updateResult = null }) {
                            Text("OK", color = colors.brightAccent)
                        }
                    }
                )
            }

            is UpdateCheckResult.Error -> {
                AlertDialog(
                    onDismissRequest = { updateResult = null },
                    containerColor = colors.cardSurface,
                    title = {
                        Text(
                            text = "Update Check Failed",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    text = {
                        Text(
                            text = currentUpdateResult.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { updateResult = null }) {
                            Text("OK", color = colors.brightAccent)
                        }
                    }
                )
            }
        }
    }

    // Active In-App Download Progress Dialog
    val activeDownload = downloadingUpdate
    if (activeDownload != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = "Downloading ${activeDownload.tagName}…",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = colors.brightAccent,
                        trackColor = colors.pillSurface
                    )
                    Text(
                        text = "${(downloadProgress * 100).roundToInt()}% complete",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryText
                    )
                }
            },
            confirmButton = {}
        )
    }
}

/**
 * Custom vector Hexagon-Star Crest Badge replacing the old controller icon.
 */
@Composable
fun AchievementCrestBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val rOuter = size.minDimension * 0.48f

        // Soft glowing backdrop circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x33389BFF), Color(0x00389BFF)),
                center = Offset(cx, cy),
                radius = rOuter * 1.1f
            ),
            radius = rOuter
        )

        // Royal-Blue to Indigo Hexagon Shield
        val hexPath = Path()
        for (i in 0 until 6) {
            val angle = Math.toRadians((60.0 * i - 90.0))
            val x = cx + (rOuter * 0.90f * cos(angle)).toFloat()
            val y = cy + (rOuter * 0.90f * sin(angle)).toFloat()
            if (i == 0) hexPath.moveTo(x, y) else hexPath.lineTo(x, y)
        }
        hexPath.close()

        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )

        // Inner Golden 5-Pointed Star Crest
        val starPath = Path()
        val rStarOuter = rOuter * 0.46f
        val rStarInner = rOuter * 0.21f
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) rStarOuter else rStarInner
            val angle = Math.toRadians((36.0 * i - 90.0))
            val x = cx + (rad * cos(angle)).toFloat()
            val y = cy + (rad * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()

        drawPath(
            path = starPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF08A), Color(0xFFF59E0B))
            )
        )
    }
}

private fun countUnlockedAchievements(stats: OverallStats): Int {
    val checks = listOf(
        stats.levelsCompleted >= 1,
        stats.levelsCompleted >= 10,
        stats.levelsCompleted >= 25,
        stats.levelsCompleted >= 50,
        stats.totalStars >= 30,
        stats.dailyStreak >= 3
    )
    return checks.count { it }
}

@Composable
private fun SquircleMenuRow(
    iconBg: Color,
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    trailingLoading: Boolean = false
) {
    val colors = LocalArrowColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (trailingLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = colors.brightAccent
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.secondaryText.copy(alpha = 0.65f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MenuDivider() {
    val colors = LocalArrowColors.current
    HorizontalDivider(
        modifier = Modifier.padding(start = 64.dp),
        thickness = 0.6.dp,
        color = colors.outlineVariant.copy(alpha = 0.6f)
    )
}
