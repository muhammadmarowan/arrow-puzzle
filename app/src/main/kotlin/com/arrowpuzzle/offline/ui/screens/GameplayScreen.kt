package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.engine.DifficultyTier
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.engine.GameStatus
import com.arrowpuzzle.offline.ui.board.PuzzleBoardCanvas
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Refined Pro Gameplay Screen (Light & Dark optimized):
 * - Sleek tactile top header with level title & subtle board silhouette subtitle
 * - Animated remaining-arrow counter, elastic heart-loss shake feedback, semantic difficulty pill
 * - Floating glassmorphic bottom dock (Undo, Smart Hint with badge, Zoom Reset when zoomed, Restart)
 * - Animated 3D Smiley + "Perfect!" celebration with celebratory sparkle burst!
 */
@Composable
fun GameplayScreen(
    session: GameSessionState,
    hintsAvailable: Int,
    onBack: () -> Unit,
    onPause: () -> Unit,
    onArrowTapped: (Int) -> Unit,
    onQuickUseHint: () -> Unit,
    onUndo: () -> Unit,
    onRestart: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val titleText = if (session.level.isDailyChallenge && session.level.dailyEpochDay != null) {
        LocalDate.ofEpochDay(session.level.dailyEpochDay)
            .format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault()))
    } else {
        "Level ${session.level.levelNumber}"
    }

    val remainingCount = (session.totalArrows - session.clearedCount).coerceAtLeast(0)
    val isVictoryInline = session.status == GameStatus.COMPLETED || remainingCount == 0

    var currentZoom by remember(session.level.seed) { mutableFloatStateOf(1f) }
    var resetZoomNonce by remember(session.level.seed) { mutableIntStateOf(0) }

    // Shake hearts bar when a mistake occurs
    val heartShake = remember { Animatable(0f) }
    LaunchedEffect(session.blockedEventCounter) {
        if (session.blockedEventCounter > 0) {
            heartShake.snapTo(0f)
            heartShake.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
            heartShake.snapTo(0f)
        }
    }
    val heartOffsetX = (sin(heartShake.value * Math.PI * 4.0) * (1f - heartShake.value) * 18f).roundToInt()

    val tierDotColor = when (session.level.metrics.tier) {
        DifficultyTier.EASY -> colors.success
        DifficultyTier.MEDIUM -> colors.brightAccent
        DifficultyTier.HARD -> colors.warning
        DifficultyTier.EXPERT, DifficultyTier.MASTER -> colors.error
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Polished Top HUD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Row 1: Tactile < | Level Title & Shape | Tactile Gear
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HudCircleButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        iconSizeDp = 28,
                        onClick = onBack
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = session.level.mask.shape.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText
                        )
                    }

                    HudCircleButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = "Menu",
                        iconSizeDp = 22,
                        onClick = onPause
                    )
                }

                // Row 2: [↗ Remaining] | ♥ ♥ ♥ | [● Normal]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Animated Remaining Arrows Counter Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.pillSurface,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NorthEast,
                                contentDescription = "Remaining Arrows",
                                tint = colors.brightAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            AnimatedContent(
                                targetState = remainingCount,
                                transitionSpec = {
                                    (slideInVertically { -it } + fadeIn()) togetherWith
                                        (slideOutVertically { it } + fadeOut())
                                },
                                label = "remainingCountRoll"
                            ) { count ->
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.pillContent
                                )
                            }
                        }
                    }

                    // 3 Crimson Hearts with shake & scale transitions
                    Row(
                        modifier = Modifier.offset { IntOffset(heartOffsetX, 0) },
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..GameSessionState.MAX_LIVES) {
                            val alive = i <= session.livesRemaining
                            val heartScale by animateFloatAsState(
                                targetValue = if (alive) 1f else 0.84f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "heartScale$i"
                            )
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (alive) colors.error else colors.pillSurface,
                                modifier = Modifier
                                    .size(25.dp)
                                    .scale(heartScale)
                            )
                        }
                    }

                    // Semantic Difficulty Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.pillSurface,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(tierDotColor)
                            )
                            Text(
                                text = session.level.metrics.tier.label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.pillContent
                            )
                        }
                    }
                }
            }

            // 2. Open Full-Screen Puzzle Canvas + Celebratory Inline "Perfect!" Badge
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                PuzzleBoardCanvas(
                    level = session.level,
                    clearedArrowIds = session.clearedArrowIds,
                    hintedArrowId = session.hintedArrowId,
                    lastBlockedArrowId = session.lastBlockedArrowId,
                    blockedEventCounter = session.blockedEventCounter,
                    onArrowTapped = onArrowTapped,
                    onZoomChanged = { currentZoom = it },
                    resetZoomNonce = resetZoomNonce,
                    modifier = Modifier.fillMaxSize()
                )

                // Reset Zoom floating chip when zoomed in
                if (currentZoom > 1.06f && !isVictoryInline) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { resetZoomNonce++ },
                        shape = RoundedCornerShape(999.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusStrong,
                                contentDescription = "Reset Zoom",
                                tint = colors.brightAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${(currentZoom * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = isVictoryInline,
                    enter = scaleIn(
                        initialScale = 0.55f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn()
                ) {
                    PerfectCelebrationBadge(
                        label = if (session.mistakes == 0) "Perfect!" else "Awesome!"
                    )
                }
            }

            // 3. Elevated Floating Bottom Control Dock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.8f)),
                    shadowElevation = if (colors.isDark) 8.dp else 5.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DockActionButton(
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            label = strings.undo,
                            enabled = session.canUndo && !isVictoryInline,
                            onClick = onUndo
                        )

                        DockActionButton(
                            icon = Icons.Rounded.Lightbulb,
                            label = strings.hint,
                            badgeText = hintsAvailable.toString(),
                            accentTint = colors.warning,
                            highlighted = session.hintedArrowId != null,
                            enabled = !isVictoryInline,
                            onClick = onQuickUseHint
                        )

                        DockActionButton(
                            icon = Icons.Rounded.Refresh,
                            label = strings.restart,
                            enabled = !isVictoryInline,
                            onClick = onRestart
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudCircleButton(
    icon: ImageVector,
    contentDescription: String,
    iconSizeDp: Int,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(90),
        label = "hudCircleScale"
    )

    Surface(
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        color = colors.pillSurface,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.brightAccent,
                modifier = Modifier.size(iconSizeDp.dp)
            )
        }
    }
}

@Composable
private fun DockActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    badgeText: String? = null,
    accentTint: Color? = null,
    highlighted: Boolean = false
) {
    val colors = LocalArrowColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = tween(90),
        label = "dockBtnScale"
    )

    val bg = when {
        highlighted -> colors.brightAccent.copy(alpha = 0.16f)
        else -> colors.pillSurface.copy(alpha = if (enabled) 0.85f else 0.40f)
    }
    val fg = if (enabled) colors.pillContent else colors.pillContent.copy(alpha = 0.35f)
    val iconCol = if (enabled) (accentTint ?: colors.brightAccent) else fg

    Surface(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(999.dp))
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconCol,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fg
            )
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.brightAccent.copy(alpha = if (enabled) 0.16f else 0.08f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (enabled) colors.brightAccent else fg,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PerfectCelebrationBadge(label: String) {
    val colors = LocalArrowColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-6).dp)
    ) {
        Surface(
            modifier = Modifier.size(66.dp),
            shape = CircleShape,
            color = colors.cardSurface,
            border = BorderStroke(1.5.dp, colors.outlineVariant),
            shadowElevation = 10.dp
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                val r = size.minDimension * 0.5f
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF176), Color(0xFFFFCA28), Color(0xFFF59E0B)),
                        center = Offset(c.x - r * 0.25f, c.y - r * 0.3f),
                        radius = r * 1.35f
                    ),
                    radius = r,
                    center = c
                )
                drawCircle(Color(0xFFFF7043).copy(alpha = 0.32f), radius = r * 0.17f, center = Offset(c.x - r * 0.48f, c.y + r * 0.14f))
                drawCircle(Color(0xFFFF7043).copy(alpha = 0.32f), radius = r * 0.17f, center = Offset(c.x + r * 0.48f, c.y + r * 0.14f))

                val eyeW = r * 0.17f
                val eyeH = r * 0.30f
                drawOval(
                    color = Color(0xFF4E2A04),
                    topLeft = Offset(c.x - r * 0.34f - eyeW * 0.5f, c.y - r * 0.30f),
                    size = Size(eyeW, eyeH)
                )
                drawOval(
                    color = Color(0xFF4E2A04),
                    topLeft = Offset(c.x + r * 0.34f - eyeW * 0.5f, c.y - r * 0.30f),
                    size = Size(eyeW, eyeH)
                )
                drawArc(
                    color = Color(0xFF4E2A04),
                    startAngle = 22f,
                    sweepAngle = 136f,
                    useCenter = false,
                    topLeft = Offset(c.x - r * 0.40f, c.y - r * 0.12f),
                    size = Size(r * 0.80f, r * 0.65f),
                    style = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.outlineVariant),
            shadowElevation = 10.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp
                ),
                color = colors.brightAccent,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 9.dp)
            )
        }
    }
}
