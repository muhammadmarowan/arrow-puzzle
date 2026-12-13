package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.ui.components.BottomTabNavigationBar
import com.arrowpuzzle.offline.ui.components.EmbossedArrowsBackground
import com.arrowpuzzle.offline.ui.components.MainBottomTab
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Main Home Screen matching Screenshot 1 (1:1 Reference Layout):
 * - Soft embossed diagonal arrows backdrop
 * - Top centered Daily Challenge card with yellow 3D calendar-star progress icon,
 *   "DAILY CHALLENGE", today's date, and frosted "Continue" / "Play" pill button
 * - Clean centered "Arrow Puzzle" brand title
 * - Bottom 2-button stack: primary blue "Continue Game / Level N" pill + white elevated "Restart Game" pill
 * - Bottom 3-tab bar (Main, Daily, Me)
 */
@Composable
fun HomeScreen(
    currentLevel: Int,
    hasSavedSession: Boolean,
    todayDailyProgress: Float = 0f,
    todayDailyCompleted: Boolean = false,
    onContinuePlaying: () -> Unit,
    onPlayFresh: () -> Unit,
    onRestartWholeGame: () -> Unit,
    onPlayTodayDaily: (Long) -> Unit,
    onSelectBottomTab: (MainBottomTab) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val today = remember { LocalDate.now() }
    val todayFormatted = remember(today) {
        today.format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault()))
    }

    var showRestartConfirm by remember { mutableStateOf(false) }
    val isInProgressGame = hasSavedSession || currentLevel > 1

    val dailyCtaLabel = when {
        todayDailyCompleted -> "Completed"
        todayDailyProgress > 0.001f -> "Continue"
        else -> strings.play
    }

    Box(modifier = Modifier.fillMaxSize()) {
        EmbossedArrowsBackground()

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround
            ) {
                // 1. Top Centered Daily Challenge Card (Exact Screenshot 1 Design)
                ReferenceDailyHeroCard(
                    dateText = todayFormatted,
                    ctaLabel = dailyCtaLabel,
                    dailyProgress = todayDailyProgress,
                    dailyCompleted = todayDailyCompleted,
                    isDark = colors.isDark,
                    onClick = {
                        if (todayDailyCompleted) {
                            onSelectBottomTab(MainBottomTab.DAILY)
                        } else {
                            onPlayTodayDaily(today.toEpochDay())
                        }
                    }
                )

                // 2. Clean Centered "Arrow Puzzle" Title
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = if (colors.isDark) Color(0xFFF2F7FF) else Color(0xFF283A52)
                )

                // 3. Bottom Action Stack: "Continue Game / Level N" + "Restart Game"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PrimaryLevelLaunchButton(
                        topLabel = if (isInProgressGame) "Continue Game" else "New Game",
                        levelSubtitle = "Level $currentLevel",
                        isDark = colors.isDark,
                        onClick = if (hasSavedSession) onContinuePlaying else onPlayFresh
                    )

                    RestartGamePillButton(
                        isDark = colors.isDark,
                        onClick = {
                            if (currentLevel > 1 || hasSavedSession) {
                                showRestartConfirm = true
                            } else {
                                onRestartWholeGame()
                            }
                        }
                    )
                }
            }

            BottomTabNavigationBar(
                selectedTab = MainBottomTab.MAIN,
                onSelectTab = onSelectBottomTab
            )
        }
    }

    if (showRestartConfirm) {
        AlertDialog(
            onDismissRequest = { showRestartConfirm = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = "Restart Game?",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "This will reset your level progression and start a fresh game from Level 1.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showRestartConfirm = false
                    onRestartWholeGame()
                }) {
                    Text("Restart", color = colors.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirm = false }) {
                    Text("Cancel", color = colors.secondaryText)
                }
            }
        )
    }
}

@Composable
private fun ReferenceDailyHeroCard(
    dateText: String,
    ctaLabel: String,
    dailyProgress: Float,
    dailyCompleted: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dailyCardScale"
    )

    val gradientColors = if (isDark) {
        listOf(Color(0xFF429EFF), Color(0xFF1A74EC), Color(0xFF0E58C8))
    } else {
        listOf(Color(0xFF5AB4FF), Color(0xFF2188FA), Color(0xFF0B74F2))
    }

    Box(
        modifier = Modifier
            .width(214.dp)
            .scale(scale)
            .shadow(
                elevation = if (isDark) 12.dp else 16.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0xFF1582F8).copy(alpha = 0.34f),
                spotColor = Color(0xFF1582F8).copy(alpha = 0.34f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(colors = gradientColors))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Exact Yellow Calendar Frame + White Sheet + Circular Progress Arc around Star (Screenshot 1!)
            DailyCalendarProgressIcon(
                progress = dailyProgress,
                completed = dailyCompleted,
                modifier = Modifier.size(48.dp)
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = "DAILY CHALLENGE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.9.sp,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White.copy(alpha = 0.78f)
            )

            Text(
                text = dateText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                color = Color.White
            )

            Spacer(Modifier.height(2.dp))

            // Frosted Translucent Blue Pill CTA ("Continue" / "Play") matching Screenshot 1
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 26.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun DailyCalendarProgressIcon(
    progress: Float,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Yellow rounded calendar body
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFCC33), Color(0xFFF59E0B))
            ),
            topLeft = Offset(0f, h * 0.06f),
            size = Size(w, h * 0.94f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )

        // Two little white/gold calendar binder rings at the top
        val ringW = w * 0.11f
        val ringH = h * 0.14f
        drawRoundRect(
            color = Color(0xFFFFF8E1),
            topLeft = Offset(w * 0.26f, h * 0.02f),
            size = Size(ringW, ringH),
            cornerRadius = CornerRadius(ringW * 0.5f, ringW * 0.5f)
        )
        drawRoundRect(
            color = Color(0xFFFFF8E1),
            topLeft = Offset(w * 0.63f, h * 0.02f),
            size = Size(ringW, ringH),
            cornerRadius = CornerRadius(ringW * 0.5f, ringW * 0.5f)
        )

        // White inner calendar page
        val pagePadX = w * 0.11f
        val pageTop = h * 0.22f
        val pageH = h * 0.67f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(pagePadX, pageTop),
            size = Size(w - pagePadX * 2f, pageH),
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f)
        )

        // Circular progress track + blue progress arc + center star
        val cx = w * 0.5f
        val cy = pageTop + pageH * 0.50f
        val ringR = w * 0.22f
        val strokeW = w * 0.070f

        drawCircle(
            color = Color(0xFFDCE6F4),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = strokeW)
        )

        val clamped = if (completed) 1f else progress.coerceIn(0f, 1f)
        if (clamped > 0.001f) {
            drawArc(
                color = if (completed) Color(0xFFF59E0B) else Color(0xFF2185FA),
                startAngle = -90f,
                sweepAngle = (360f * clamped).coerceAtLeast(22f),
                useCenter = false,
                topLeft = Offset(cx - ringR, cy - ringR),
                size = Size(ringR * 2f, ringR * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        // Center 5-pointed star
        val starOuter = ringR * 0.54f
        val starInner = starOuter * 0.44f
        val starPath = Path()
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) starOuter else starInner
            val a = Math.toRadians(i * 36.0 - 90.0)
            val sx = cx + (rad * cos(a)).toFloat()
            val sy = cy + (rad * sin(a)).toFloat()
            if (i == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
        }
        starPath.close()
        drawPath(
            path = starPath,
            color = if (completed) Color(0xFFF59E0B) else Color(0xFFC5D2E4)
        )
    }
}

@Composable
private fun PrimaryLevelLaunchButton(
    topLabel: String,
    levelSubtitle: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "continueGameScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .scale(scale)
            .shadow(
                elevation = if (isDark) 10.dp else 12.dp,
                shape = RoundedCornerShape(999.dp),
                ambientColor = Color(0xFF2582FF).copy(alpha = 0.36f),
                spotColor = Color(0xFF2582FF).copy(alpha = 0.36f)
            )
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF2E8AFF), Color(0xFF1D78F2))
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = topLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                color = Color.White
            )
            Text(
                text = levelSubtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                color = Color.White.copy(alpha = 0.80f)
            )
        }
    }
}

@Composable
private fun RestartGamePillButton(
    isDark: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "restartGameScale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .shadow(
                elevation = if (isDark) 4.dp else 8.dp,
                shape = RoundedCornerShape(999.dp),
                ambientColor = Color(0xFF1565C0).copy(alpha = if (isDark) 0.22f else 0.14f),
                spotColor = Color(0xFF1565C0).copy(alpha = if (isDark) 0.22f else 0.14f)
            )
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(999.dp),
        color = if (isDark) colors.cardSurface else Color.White,
        border = if (isDark) BorderStroke(1.dp, colors.outlineVariant) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "Restart Game",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.5.sp
                ),
                color = Color(0xFF1E7CF5)
            )
        }
    }
}
