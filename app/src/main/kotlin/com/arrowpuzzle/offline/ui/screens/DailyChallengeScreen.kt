package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.data.DailyRecord
import com.arrowpuzzle.offline.ui.components.BottomTabNavigationBar
import com.arrowpuzzle.offline.ui.components.MainBottomTab
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * Screen 8: Daily Challenges Tab matching the reference video:
 * - Glowing royal-to-sky blue banner with 3D metallic Trophy Cup illustration & month arrows
 * - Full interactive monthly calendar grid (S M T W T F S) where any day up to today can be tapped
 * - Completed star counter (e.g. ★ 0/31)
 * - Vibrant blue "Play" pill button + Bottom 3-tab navigation bar
 */
@Composable
fun DailyChallengeScreen(
    dailyRecords: Map<Long, DailyRecord>,
    onPlayDate: (Long) -> Unit,
    onSelectBottomTab: (MainBottomTab) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val today = remember { LocalDate.now() }
    var displayedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }

    // If the currently selected day is completed, automatically highlight the latest unsolved day in this month (if any)
    LaunchedEffect(dailyRecords, displayedMonth) {
        if (dailyRecords[selectedDate.toEpochDay()]?.completed == true) {
            val maxDay = if (displayedMonth == YearMonth.from(today)) today.dayOfMonth else displayedMonth.lengthOfMonth()
            val nextUnsolved = (maxDay downTo 1)
                .map { displayedMonth.atDay(it) }
                .firstOrNull { dailyRecords[it.toEpochDay()]?.completed != true }
            if (nextUnsolved != null) {
                selectedDate = nextUnsolved
            }
        }
    }

    val daysInMonth = displayedMonth.lengthOfMonth()
    // Sunday = 0 .. Saturday = 6 matching the video's S M T W T F S columns
    val firstDayOffset = displayedMonth.atDay(1).dayOfWeek.value % 7
    val completedInMonth = remember(dailyRecords, displayedMonth) {
        (1..daysInMonth).count { day ->
            val epoch = displayedMonth.atDay(day).toEpochDay()
            dailyRecords[epoch]?.completed == true
        }
    }

    val monthTitle = remember(displayedMonth) {
        val mName = displayedMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        "$mName ${displayedMonth.year}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Royal-to-Sky Blue Trophy Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(265.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF7AC6FF),
                                Color(0xFF288DFB),
                                Color(0xFF1072EB)
                            ),
                            radius = 520f
                        )
                    )
            ) {
                // Bokeh light particles + Gleaming Metallic Trophy Cup
                TrophyHeaderCanvas(
                    earned = completedInMonth >= daysInMonth,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 12.dp, start = 8.dp, end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily Challenges",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 64.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            displayedMonth = displayedMonth.minusMonths(1)
                            val targetDay = minOf(selectedDate.dayOfMonth, displayedMonth.lengthOfMonth())
                            val candidate = displayedMonth.atDay(targetDay)
                            selectedDate = if (candidate.isAfter(today)) today else candidate
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous Month",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        if (displayedMonth.isBefore(YearMonth.from(today))) {
                            IconButton(onClick = {
                                displayedMonth = displayedMonth.plusMonths(1)
                                val targetDay = minOf(selectedDate.dayOfMonth, displayedMonth.lengthOfMonth())
                                val candidate = displayedMonth.atDay(targetDay)
                                selectedDate = if (candidate.isAfter(today)) today else candidate
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Next Month",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.size(48.dp))
                        }
                    }
                }
            }

            // 2. White Monthly Calendar Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Month Title + Star Counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(22.dp),
                            shape = CircleShape,
                            color = Color(0xFFFFB81C)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = "$completedInMonth/$daysInMonth",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Weekday headers: S M T W T F S
                val weekHeaders = listOf("S", "M", "T", "W", "T", "F", "S")
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekHeaders.forEach { h ->
                        Text(
                            text = h,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Calendar cells (up to 6 weeks)
                val totalSlots = ((firstDayOffset + daysInMonth + 6) / 7) * 7
                for (week in 0 until (totalSlots / 7)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (dow in 0..6) {
                            val cellIdx = week * 7 + dow
                            val dayNum = cellIdx - firstDayOffset + 1
                            if (dayNum !in 1..daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f).height(42.dp))
                            } else {
                                val cellDate = displayedMonth.atDay(dayNum)
                                val isFuture = cellDate.isAfter(today)
                                val isSelected = cellDate == selectedDate
                                val isSolved = dailyRecords[cellDate.toEpochDay()]?.completed == true

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> Color(0xFF2B82F6)
                                                    isSolved -> Color(0xFFFFF3C4)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .then(
                                                if (!isFuture) {
                                                    Modifier.clickable { selectedDate = cellDate }
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSolved && !isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = "Solved",
                                                tint = Color(0xFFF59E0B),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 15.sp
                                                ),
                                                color = when {
                                                    isSelected -> Color.White
                                                    isFuture -> colors.secondaryText.copy(alpha = 0.38f)
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Big Blue Play Button (Always shows "Play" + "Level N" — never "Replay"!)
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val btnScale by animateFloatAsState(
                    targetValue = if (pressed) 0.97f else 1f,
                    animationSpec = tween(100),
                    label = "dailyPlayScale"
                )
                val dailyLevelNumber = selectedDate.dayOfMonth

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .height(60.dp)
                        .scale(btnScale)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(999.dp),
                            ambientColor = Color(0xFF2582FF).copy(alpha = 0.35f),
                            spotColor = Color(0xFF2582FF).copy(alpha = 0.35f)
                        )
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF338FFF), Color(0xFF1B74F0))
                            )
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onPlayDate(selectedDate.toEpochDay()) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = strings.play,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Level $dailyLevelNumber",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        BottomTabNavigationBar(
            selectedTab = MainBottomTab.DAILY,
            onSelectTab = onSelectBottomTab
        )
    }
}

@Composable
private fun TrophyHeaderCanvas(
    earned: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f

        // Soft floating bokeh circles
        drawCircle(Color.White.copy(alpha = 0.14f), radius = 44f, center = Offset(cx - 110f, cy - 55f))
        drawCircle(Color.White.copy(alpha = 0.10f), radius = 64f, center = Offset(cx + 125f, cy + 35f))
        drawCircle(Color.White.copy(alpha = 0.18f), radius = 14f, center = Offset(cx - 135f, cy + 48f))
        drawCircle(Color.White.copy(alpha = 0.16f), radius = 28f, center = Offset(cx + 85f, cy - 65f))

        // Metallic Trophy Silhouette (Golden when month complete, sleek dark-chrome metallic otherwise matching video!)
        val metalLight = if (earned) Color(0xFFFFE082) else Color(0xFF5A9BFF)
        val metalMid = if (earned) Color(0xFFF59E0B) else Color(0xFF163C66)
        val metalDark = if (earned) Color(0xFFB45309) else Color(0xFF071A30)

        val cupBrush = Brush.horizontalGradient(
            colors = listOf(metalDark, metalLight, metalMid, metalDark),
            startX = cx - 75f,
            endX = cx + 75f
        )

        // Shadow ellipse under pedestal
        drawOval(
            color = Color.Black.copy(alpha = 0.22f),
            topLeft = Offset(cx - 72f, cy + 92f),
            size = Size(144f, 16f)
        )

        // Handles
        val leftHandle = Path().apply {
            moveTo(cx - 64f, cy - 58f)
            cubicTo(cx - 110f, cy - 62f, cx - 102f, cy - 2f, cx - 52f, cy + 4f)
        }
        val rightHandle = Path().apply {
            moveTo(cx + 64f, cy - 58f)
            cubicTo(cx + 110f, cy - 62f, cx + 102f, cy - 2f, cx + 52f, cy + 4f)
        }
        drawPath(leftHandle, brush = cupBrush, style = Stroke(width = 8f, cap = StrokeCap.Round))
        drawPath(rightHandle, brush = cupBrush, style = Stroke(width = 8f, cap = StrokeCap.Round))

        // Cup bowl
        val bowl = Path().apply {
            moveTo(cx - 68f, cy - 64f)
            lineTo(cx + 68f, cy - 64f)
            cubicTo(cx + 64f, cy - 6f, cx + 32f, cy + 16f, cx, cy + 18f)
            cubicTo(cx - 32f, cy + 16f, cx - 64f, cy - 6f, cx - 68f, cy - 64f)
            close()
        }
        drawPath(bowl, brush = cupBrush)

        // Stem
        drawRoundRect(
            brush = cupBrush,
            topLeft = Offset(cx - 12f, cy + 16f),
            size = Size(24f, 44f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Pedestal base tiers
        drawRoundRect(
            brush = cupBrush,
            topLeft = Offset(cx - 42f, cy + 56f),
            size = Size(84f, 26f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = metalDark,
            topLeft = Offset(cx - 54f, cy + 80f),
            size = Size(108f, 16f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
}
