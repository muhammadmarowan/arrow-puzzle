package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.R
import com.arrowpuzzle.offline.ui.components.BottomTabNavigationBar
import com.arrowpuzzle.offline.ui.components.EmbossedArrowsBackground
import com.arrowpuzzle.offline.ui.components.MainBottomTab
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Flagship Main Home Screen (Light & Dark optimized):
 * - Authentic Puzzle-Game Daily Challenge Card with tactile tear-off calendar leaf,
 *   labyrinth watermark, trophy badge, and springy Play CTA
 * - Refined Dark & Light centerpiece with app logo crest, animated breath halo,
 *   bold "Arrow Puzzle" title, and interactive Level Selection pill
 * - Tactile primary "New Game / Continue" launch button + 3-Tab Bottom Bar
 */
@Composable
fun HomeScreen(
    currentLevel: Int,
    solvedCount: Int = 0,
    hasSavedSession: Boolean,
    onContinuePlaying: () -> Unit,
    onPlayFresh: () -> Unit,
    onPlayTodayDaily: (Long) -> Unit,
    onOpenLevelSelection: () -> Unit,
    onSelectBottomTab: (MainBottomTab) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val today = remember { LocalDate.now() }
    val monthAbbrev = remember(today) {
        today.format(DateTimeFormatter.ofPattern("MMM", Locale.getDefault())).uppercase(Locale.getDefault())
    }
    val dayNumber = remember(today) { today.dayOfMonth.toString() }
    val fullDateFormatted = remember(today) {
        today.format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault()))
    }

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entranceAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "homeEntranceAlpha"
    )
    val entranceOffset by animateFloatAsState(
        targetValue = if (entered) 0f else 22f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "homeEntranceOffset"
    )

    val inf = rememberInfiniteTransition(label = "homeCrestBreath")
    val crestBreath by inf.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crestBreathScale"
    )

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
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .graphicsLayer {
                        alpha = entranceAlpha
                        translationY = entranceOffset
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Completely Redesigned Authentic Puzzle-Game Daily Challenge Card
                PuzzleDailyChallengeCard(
                    monthAbbrev = monthAbbrev,
                    dayNumber = dayNumber,
                    fullDateText = fullDateFormatted,
                    playLabel = strings.play,
                    isDark = colors.isDark,
                    onClick = { onPlayTodayDaily(today.toEpochDay()) }
                )

                // 2. Centerpiece Emblem + Title + Level Explorer Chip
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(crestBreath),
                        contentAlignment = Alignment.Center
                    ) {
                        // Soft ambient glow ring behind logo in Dark Mode
                        if (colors.isDark) {
                            Canvas(modifier = Modifier.size(96.dp)) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF389BFF).copy(alpha = 0.28f),
                                            Color.Transparent
                                        )
                                    ),
                                    radius = size.minDimension * 0.5f
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.size(80.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White,
                            border = BorderStroke(
                                width = 1.2.dp,
                                color = if (colors.isDark) Color(0xFF2B4772) else colors.outlineVariant
                            ),
                            shadowElevation = if (colors.isDark) 0.dp else 6.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_app_logo),
                                contentDescription = strings.appTitle,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp
                        ),
                        color = if (colors.isDark) Color(0xFFF4F8FF) else Color(0xFF13233F)
                    )

                    LevelExplorerPill(
                        label = if (solvedCount > 0) {
                            "${strings.levelsTitle} • $solvedCount Solved"
                        } else {
                            "${strings.levelsTitle} • Lv. $currentLevel"
                        },
                        onClick = onOpenLevelSelection
                    )
                }

                // 3. Large Primary Launch Button ("New Game / Continue" + "Level N")
                PrimaryLevelLaunchButton(
                    topLabel = if (hasSavedSession) strings.continuePlaying else "New Game",
                    levelSubtitle = "Level $currentLevel",
                    isDark = colors.isDark,
                    onClick = if (hasSavedSession) onContinuePlaying else onPlayFresh
                )
            }

            BottomTabNavigationBar(
                selectedTab = MainBottomTab.MAIN,
                onSelectTab = onSelectBottomTab
            )
        }
    }
}

@Composable
private fun LevelExplorerPill(
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "levelPillScale"
    )

    Surface(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(999.dp),
        color = if (colors.isDark) Color(0xFF13223A) else colors.pillSurface,
        border = BorderStroke(
            1.dp,
            if (colors.isDark) Color(0xFF28426B) else colors.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GridView,
                contentDescription = null,
                tint = colors.brightAccent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.pillContent
            )
        }
    }
}

/**
 * Completely redesigned Daily Challenge Card inspired by flagship mobile puzzle games:
 * Horizontal tactile card featuring a 3D tear-off calendar date tile on the left,
 * golden trophy tag + "Daily Challenge" & today's date in the center, subtle labyrinth
 * arrow artwork etched into the background, and a crisp "Play" pill CTA on the right.
 */
@Composable
private fun PuzzleDailyChallengeCard(
    monthAbbrev: String,
    dayNumber: String,
    fullDateText: String,
    playLabel: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dailyChallengeCardScale"
    )

    val cardBrush = if (isDark) {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF12213B), Color(0xFF183059), Color(0xFF14284C))
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF1E78FF), Color(0xFF1261DF), Color(0xFF0E52C4))
        )
    }

    val borderCol = if (isDark) Color(0xFF2C4D82) else Color(0xFF63A8FF).copy(alpha = 0.55f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .background(cardBrush)
            .border(1.2.dp, borderCol, RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Subtle etched puzzle-arrow motif & warm golden sheen on the right
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF60A5FA).copy(alpha = if (isDark) 0.18f else 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.86f, h * 0.2f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.86f, h * 0.2f)
            )
            // Etched miniature bent puzzle arrow in background
            val motifCol = Color.White.copy(alpha = if (isDark) 0.06f else 0.10f)
            val p = Path().apply {
                moveTo(w * 0.56f, h * 0.84f)
                lineTo(w * 0.56f, h * 0.30f)
                lineTo(w * 0.75f, h * 0.30f)
            }
            drawPath(p, motifCol, style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Tear-off Calendar Date Leaf Tile
                CalendarLeafBadge(
                    monthAbbrev = monthAbbrev,
                    dayNumber = dayNumber,
                    isDark = isDark
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFCF48),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "DAILY PUZZLE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.9.sp
                            ),
                            color = Color(0xFFFFDF7E)
                        )
                    }

                    Text(
                        text = "Daily Challenge",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.5.sp
                        ),
                        color = Color.White
                    )

                    Text(
                        text = fullDateText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Tactile Play CTA Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (isDark) Color(0xFF2582FF) else Color.White
                    )
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isDark) Color.White else Color(0xFF1261DF),
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = playLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isDark) Color.White else Color(0xFF1261DF)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarLeafBadge(
    monthAbbrev: String,
    dayNumber: String,
    isDark: Boolean
) {
    Column(
        modifier = Modifier
            .width(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDark) Color(0xFF0B1528) else Color.White)
            .border(
                width = 1.dp,
                color = if (isDark) Color(0xFF335894) else Color.White.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Calendar top ribbon
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFF59E0B), Color(0xFFEA580C))
                    )
                )
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = monthAbbrev,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                ),
                color = Color.White
            )
        }

        // Day number face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = dayNumber,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp
                ),
                color = if (isDark) Color(0xFFF0F6FF) else Color(0xFF0F2547)
            )
        }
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
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "newGameScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .scale(scale)
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    if (isDark) {
                        listOf(Color(0xFF3392FF), Color(0xFF1A6FEF))
                    } else {
                        listOf(Color(0xFF2E8AFF), Color(0xFF176EEB))
                    }
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (isDark) 0.22f else 0.16f),
                shape = RoundedCornerShape(999.dp)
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
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = levelSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}
