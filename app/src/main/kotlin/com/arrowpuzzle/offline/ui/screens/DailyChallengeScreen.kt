package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Daily Challenges Screen matching Screenshot 2 (1:1 Reference Rules & Progress Ring):
 * - Today-Only Play Rule: Each day's Daily Challenge can ONLY be played on that exact calendar day.
 *   Past missed days and future days are not playable; earned stars on past completed days remain visible.
 * - Live Partial Progress Ring: If the player partially clears today's Daily puzzle and exits,
 *   today's blue calendar circle displays a concentric circular progress arc showing exact completion!
 * - Clean single-line "Play" blue pill CTA at bottom.
 */
@Composable
fun DailyChallengeScreen(
    dailyRecords: Map<Long, DailyRecord>,
    todayDailyProgress: Float = 0f,
    onPlayDate: (Long) -> Unit,
    onSelectBottomTab: (MainBottomTab) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val today = remember { LocalDate.now() }
    val todayMonth = remember(today) { YearMonth.from(today) }
    var displayedMonth by remember { mutableStateOf(todayMonth) }

    val daysInMonth = displayedMonth.lengthOfMonth()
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

    val isTodayMonth = displayedMonth == todayMonth
    val todaySolved = dailyRecords[today.toEpochDay()]?.completed == true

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
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous Month",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        if (displayedMonth.isBefore(todayMonth)) {
                            IconButton(onClick = {
                                displayedMonth = displayedMonth.plusMonths(1)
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

            // 2. Monthly Calendar Section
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
                            color = colors.secondaryText.copy(alpha = 0.68f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Calendar cells (Strictly Today-only playable!)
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
                                Spacer(modifier = Modifier.weight(1f).height(44.dp))
                            } else {
                                val cellDate = displayedMonth.atDay(dayNum)
                                val isToday = cellDate == today
                                val isFuture = cellDate.isAfter(today)
                                val isSolved = dailyRecords[cellDate.toEpochDay()]?.completed == true

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isToday && isSolved -> {
                                            // Today completed: Gold star badge
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFFFF3C4)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = "Solved Today",
                                                    tint = Color(0xFFF59E0B),
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                        }
                                        isToday -> {
                                            // Today active: Solid blue inner circle + Concentric outer progress ring (Screenshot 2!)
                                            TodayProgressDateCell(
                                                dayNumber = dayNum,
                                                progress = todayDailyProgress,
                                                onClick = { onPlayDate(today.toEpochDay()) }
                                            )
                                        }
                                        isSolved -> {
                                            // Past day completed on its own date: earned Gold Star
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (colors.isDark) Color(0xFF2D2410) else Color(0xFFFFF3C4)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = "Completed",
                                                    tint = Color(0xFFF59E0B),
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                        else -> {
                                            // Missed past day (non-clickable slate text) or future day (faded gray text)
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = if (isFuture) FontWeight.Normal else FontWeight.SemiBold,
                                                    fontSize = 15.5.sp
                                                ),
                                                color = if (isFuture) {
                                                    colors.secondaryText.copy(alpha = 0.36f)
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Bottom Pill Button matching Screenshot 2
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val btnScale by animateFloatAsState(
                    targetValue = if (pressed) 0.97f else 1f,
                    animationSpec = tween(100),
                    label = "dailyPlayScale"
                )

                val buttonEnabled = !isTodayMonth || !todaySolved
                val buttonText = when {
                    !isTodayMonth -> "Go to Today"
                    todaySolved -> "Completed Today"
                    else -> strings.play
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .height(54.dp)
                        .scale(btnScale)
                        .then(
                            if (buttonEnabled) {
                                Modifier.shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(999.dp),
                                    ambientColor = Color(0xFF2582FF).copy(alpha = 0.35f),
                                    spotColor = Color(0xFF2582FF).copy(alpha = 0.35f)
                                )
                            } else Modifier
                        )
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (buttonEnabled) Color(0xFF2782F7)
                            else colors.pillSurface
                        )
                        .then(
                            if (buttonEnabled) {
                                Modifier.clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        if (!isTodayMonth) {
                                            displayedMonth = todayMonth
                                        } else {
                                            onPlayDate(today.toEpochDay())
                                        }
                                    }
                                )
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.5.sp
                        ),
                        color = if (buttonEnabled) Color.White else colors.secondaryText
                    )
                }
            }
        }

        BottomTabNavigationBar(
            selectedTab = MainBottomTab.DAILY,
            onSelectTab = onSelectBottomTab
        )
    }
}

/**
 * Exact Concentric Progress Ring Date Cell matching Day 13 in Screenshot 2:
 * - Outer 43dp progress ring: pale sky-blue 360° track (#C9E0FF) + deep royal-blue progress arc (#1870EB)
 *   sweeping clockwise from 12 o'clock as arrows are cleared!
 * - Inner 33dp solid blue circle (#3988F6) with crisp white day number.
 */
@Composable
private fun TodayProgressDateCell(
    dayNumber: Int,
    progress: Float,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val clamped = progress.coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .size(43.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 2.6.dp.toPx()
            val ringRadius = (size.minDimension - strokeW) * 0.5f
            val center = Offset(size.width * 0.5f, size.height * 0.5f)

            // Outer progress track
            val trackCol = if (colors.isDark) Color(0xFF1F365C) else Color(0xFFC9E0FF)
            drawCircle(
                color = trackCol,
                radius = ringRadius,
                center = center,
                style = Stroke(width = strokeW)
            )

            // Active progress arc (Screenshot 2 style!)
            if (clamped > 0.001f) {
                drawArc(
                    color = Color(0xFF1B74F2),
                    startAngle = -90f,
                    sweepAngle = (360f * clamped).coerceAtLeast(18f),
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            } else {
                // Full thin active border ring when at 0%
                drawCircle(
                    color = Color(0xFF3988F6).copy(alpha = 0.45f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = strokeW * 0.8f)
                )
            }

            // Inner solid blue circle
            drawCircle(
                color = Color(0xFF3B89F7),
                radius = ringRadius - strokeW * 1.25f,
                center = center
            )
        }

        Text(
            text = dayNumber.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp
            ),
            color = Color.White
        )
    }
}

@Composable
private fun TrophyHeaderCanvas(
    earned: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "dailyTrophyAndBg")

    // 1. Background animations: rotating volumetric sunbeams, pulsing aura & rising bokeh/stardust
    val rayRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bgRayRotation"
    )
    val auraPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgAuraPulse"
    )
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bgParticlePhase"
    )

    // 2. 3D Trophy animations: floating levitation, gentle tilt, sweeping metallic shine & twinkling stars
    val trophyBob by infinite.animateFloat(
        initialValue = -7.5f,
        targetValue = 7.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophyBob"
    )
    val trophyTilt by infinite.animateFloat(
        initialValue = -1.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophyTilt"
    )
    val shineSweep by infinite.animateFloat(
        initialValue = -1.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "trophyShineSweep"
    )
    val starTwinkle by infinite.animateFloat(
        initialValue = 0.30f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophyStarTwinkle"
    )

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f

        // --- A. ANIMATED ROYAL-SKY BACKGROUND ---
        // Breathing luminous radial aura behind the trophy
        val auraRadius = 185f * auraPulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (earned) Color(0x55FFF099) else Color(0x50B3E5FF),
                    Color(0x1CE0F4FF),
                    Color.Transparent
                ),
                center = Offset(cx, cy - 12f),
                radius = auraRadius
            ),
            radius = auraRadius,
            center = Offset(cx, cy - 12f)
        )

        // Soft rotating volumetric light rays emanating from behind the cup
        val beamCount = 10
        val beamLen = size.maxDimension * 0.72f
        rotate(degrees = rayRotation, pivot = Offset(cx, cy - 14f)) {
            for (i in 0 until beamCount) {
                val baseDeg = i * (360f / beamCount)
                val halfSpreadRad = Math.toRadians(9.5)
                val a1 = Math.toRadians(baseDeg.toDouble()) - halfSpreadRad
                val a2 = Math.toRadians(baseDeg.toDouble()) + halfSpreadRad
                val beamPath = Path().apply {
                    moveTo(cx, cy - 14f)
                    lineTo(cx + (beamLen * cos(a1)).toFloat(), (cy - 14f) + (beamLen * sin(a1)).toFloat())
                    lineTo(cx + (beamLen * cos(a2)).toFloat(), (cy - 14f) + (beamLen * sin(a2)).toFloat())
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy - 14f),
                        radius = beamLen * 0.78f
                    )
                )
            }
        }

        // Animated drifting bokeh orbs & rising stardust particles
        val bokehSeeds = listOf(
            Triple(-0.34f, 0.05f, 40f),
            Triple(0.36f, 0.35f, 56f),
            Triple(-0.40f, 0.58f, 16f),
            Triple(0.27f, 0.75f, 26f),
            Triple(-0.22f, 0.82f, 22f),
            Triple(0.18f, 0.18f, 14f),
            Triple(-0.14f, 0.44f, 11f),
            Triple(0.42f, 0.62f, 13f)
        )
        bokehSeeds.forEachIndexed { idx, (relX, phaseOffset, rad) ->
            val p = (particlePhase + phaseOffset) % 1f
            val y = size.height * (1.08f - p * 1.16f)
            val sway = sin((p * Math.PI * 2.0) + idx) .toFloat() * 16f
            val x = cx + size.width * relX + sway
            val edgeFade = sin(p * Math.PI).toFloat().coerceIn(0f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = (if (rad > 28f) 0.12f else 0.22f) * edgeFade),
                radius = rad,
                center = Offset(x, y)
            )
        }

        // --- B. ANIMATED 3D METALLIC TROPHY ---
        // Inverse-scaled pedestal shadow reacts realistically to levitation height
        val liftNorm = ((7.5f - trophyBob) / 15f).coerceIn(0f, 1f) // 1f when highest, 0f when lowest
        val shadowW = 148f * (1.04f - 0.18f * liftNorm)
        val shadowH = 16f * (1.04f - 0.16f * liftNorm)
        val shadowAlpha = 0.25f - 0.10f * liftNorm
        drawOval(
            color = Color.Black.copy(alpha = shadowAlpha),
            topLeft = Offset(cx - shadowW * 0.5f, cy + 95f),
            size = Size(shadowW, shadowH)
        )

        val metalHighlight = if (earned) Color(0xFFFFF3B0) else Color(0xFF96CAFF)
        val metalLight = if (earned) Color(0xFFFFD54F) else Color(0xFF4C95FF)
        val metalMid = if (earned) Color(0xFFF59E0B) else Color(0xFF163E6C)
        val metalDark = if (earned) Color(0xFFB45309) else Color(0xFF071A30)

        // Sweeping specular gradient across the metallic surface
        val shineCenter = cx + shineSweep * 78f
        val cupBrush = Brush.horizontalGradient(
            0.0f to metalDark,
            ((shineCenter - 36f - (cx - 82f)) / 164f).coerceIn(0.08f, 0.45f) to metalMid,
            ((shineCenter - (cx - 82f)) / 164f).coerceIn(0.22f, 0.78f) to metalHighlight,
            ((shineCenter + 32f - (cx - 82f)) / 164f).coerceIn(0.55f, 0.92f) to metalLight,
            1.0f to metalDark,
            startX = cx - 82f,
            endX = cx + 82f
        )

        withTransform({
            translate(left = 0f, top = trophyBob)
            rotate(degrees = trophyTilt, pivot = Offset(cx, cy + 16f))
        }) {
            val leftHandle = Path().apply {
                moveTo(cx - 64f, cy - 58f)
                cubicTo(cx - 110f, cy - 62f, cx - 102f, cy - 2f, cx - 52f, cy + 4f)
            }
            val rightHandle = Path().apply {
                moveTo(cx + 64f, cy - 58f)
                cubicTo(cx + 110f, cy - 62f, cx + 102f, cy - 2f, cx + 52f, cy + 4f)
            }
            drawPath(leftHandle, brush = cupBrush, style = Stroke(width = 8.5f, cap = StrokeCap.Round))
            drawPath(rightHandle, brush = cupBrush, style = Stroke(width = 8.5f, cap = StrokeCap.Round))

            val bowl = Path().apply {
                moveTo(cx - 68f, cy - 64f)
                lineTo(cx + 68f, cy - 64f)
                cubicTo(cx + 64f, cy - 6f, cx + 32f, cy + 16f, cx, cy + 18f)
                cubicTo(cx - 32f, cy + 16f, cx - 64f, cy - 6f, cx - 68f, cy - 64f)
                close()
            }
            drawPath(bowl, brush = cupBrush)

            // Crisp rim highlight lip along top of trophy cup
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.18f)
                    ),
                    startX = cx - 66f,
                    endX = cx + 66f
                ),
                start = Offset(cx - 65f, cy - 63f),
                end = Offset(cx + 65f, cy - 63f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )

            // Stem collar + stem
            drawRoundRect(
                brush = cupBrush,
                topLeft = Offset(cx - 12f, cy + 16f),
                size = Size(24f, 44f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = metalHighlight.copy(alpha = 0.45f),
                topLeft = Offset(cx - 17f, cy + 20f),
                size = Size(34f, 6.5f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Stepped pedestal base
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

            // Twinkling 4-point star gleams on the trophy rim & upper cup
            drawTwinkleGleam(
                center = Offset(cx - 46f, cy - 56f),
                radius = 12f * starTwinkle,
                alpha = starTwinkle
            )
            val secondaryTwinkle = (1.3f - starTwinkle).coerceIn(0.25f, 1f)
            drawTwinkleGleam(
                center = Offset(cx + 52f, cy - 36f),
                radius = 9.5f * secondaryTwinkle,
                alpha = secondaryTwinkle * 0.9f
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTwinkleGleam(
    center: Offset,
    radius: Float,
    alpha: Float
) {
    if (radius <= 1f) return
    val inner = radius * 0.22f
    val gleam = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(gleam, color = Color.White.copy(alpha = alpha.coerceIn(0f, 1f)))
}
