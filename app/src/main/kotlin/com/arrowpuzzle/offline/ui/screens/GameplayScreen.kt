package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.engine.DifficultyTier
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.engine.GameStatus
import com.arrowpuzzle.offline.ui.board.PuzzleBoardCanvas
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class PraiseCelebrationVariant(
    val title: String,
    val accentColor: Color,
    val emojiStyle: Int
)

private val PRAISE_VARIANTS = listOf(
    PraiseCelebrationVariant("Perfect!", Color(0xFF1D88FF), 0),      // Star-Eyes Face
    PraiseCelebrationVariant("Brilliant!", Color(0xFF8B5CF6), 1),    // Cool Sunglasses Face
    PraiseCelebrationVariant("Awesome!", Color(0xFF10B981), 2),      // Winking Joy Face
    PraiseCelebrationVariant("Genius!", Color(0xFFF59E0B), 3),       // Royal Crown Face
    PraiseCelebrationVariant("Superb!", Color(0xFFEC4899), 4),       // Heart-Eyes Face
    PraiseCelebrationVariant("Fantastic!", Color(0xFF06B6D4), 5),    // Party Hat Confetti Face
    PraiseCelebrationVariant("Spotless!", Color(0xFF2563EB), 6),     // Sparkle Bliss Face
    PraiseCelebrationVariant("Masterpiece!", Color(0xFFD97706), 7)   // Golden Trophy Medallion
)

/**
 * Refined Pro Gameplay Screen (Light & Dark optimized):
 * - Tactile top header with smooth animated level transitions & accurate difficulty badge
 * - Single clean floating Smart Hint button with badge (Undo & Restart removed from bottom bar)
 * - Glitch-free, continuously animated varied emoji + varied praise celebration overlay
 *   that auto-advances seamlessly to the next puzzle!
 */
@Composable
fun GameplayScreen(
    session: GameSessionState,
    hintsAvailable: Int,
    onBack: () -> Unit,
    onPause: () -> Unit,
    onArrowTapped: (Int) -> Unit,
    onQuickUseHint: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onUndo: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onRestart: () -> Unit = {}
) {
    val colors = LocalArrowColors.current

    val titleText = if (session.level.isDailyChallenge && session.level.dailyEpochDay != null) {
        LocalDate.ofEpochDay(session.level.dailyEpochDay)
            .format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault()))
    } else {
        "Level ${session.level.levelNumber}"
    }

    val remainingCount = (session.totalArrows - session.clearedCount).coerceAtLeast(0)
    val isCompleted = session.status == GameStatus.COMPLETED || remainingCount == 0

    // Let the last arrow finish zipping off-screen (~160ms) before popping the glitch-free celebration
    var showCelebration by remember(session.level.seed) { mutableStateOf(false) }
    LaunchedEffect(isCompleted, session.level.seed) {
        if (isCompleted) {
            delay(150L)
            showCelebration = true
        } else {
            showCelebration = false
        }
    }

    val praiseVariant = remember(session.level.seed, session.mistakes) {
        val baseSeed = if (session.level.levelNumber > 0) {
            (session.level.levelNumber - 1) * 3
        } else {
            (session.level.seed.toInt() and 0x7FFFFFFF)
        }
        var idx = (baseSeed + session.mistakes) % PRAISE_VARIANTS.size
        // Avoid "Perfect!" / "Spotless!" if player lost a heart on this level
        if (session.mistakes > 0 && (idx == 0 || idx == 6)) {
            idx = (idx + 1) % PRAISE_VARIANTS.size
        }
        PRAISE_VARIANTS[idx]
    }

    var currentZoom by remember(session.level.seed) { mutableFloatStateOf(1f) }
    var resetZoomNonce by remember(session.level.seed) { mutableIntStateOf(0) }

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

                    AnimatedContent(
                        targetState = titleText to session.level.mask.shape.displayName,
                        transitionSpec = {
                            (slideInVertically { it / 2 } + fadeIn(tween(200))) togetherWith
                                (slideOutVertically { -it / 2 } + fadeOut(tween(150)))
                        },
                        label = "levelHeaderTransition"
                    ) { (lvlTitle, shapeName) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = lvlTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = shapeName,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryText
                            )
                        }
                    }

                    HudCircleButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = "Menu",
                        iconSizeDp = 22,
                        onClick = onPause
                    )
                }

                // Row 2: [↗ Remaining] | ♥ ♥ ♥ | [● Easy/Normal/Hard/Expert]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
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

            // 2. Open Full-Screen Puzzle Canvas + Glitch-Free Animated Celebration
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

                if (currentZoom > 1.06f && !isCompleted) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { resetZoomNonce++ },
                        shape = RoundedCornerShape(999.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.outlineVariant)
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
                    visible = showCelebration,
                    enter = scaleIn(
                        initialScale = 0.72f,
                        animationSpec = spring(
                            dampingRatio = 0.62f,
                            stiffness = 380f
                        )
                    ) + fadeIn(tween(150)),
                    exit = scaleOut(targetScale = 0.88f, animationSpec = tween(130)) + fadeOut(tween(120))
                ) {
                    AnimatedCelebrationOverlay(variant = praiseVariant)
                }
            }

            // 3. Clean Centered Smart Hint Button ONLY (Undo & Restart removed per user design)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp, top = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                CenteredHintOrbButton(
                    hintsAvailable = hintsAvailable,
                    highlighted = session.hintedArrowId != null,
                    enabled = !isCompleted,
                    onClick = onQuickUseHint
                )
            }
        }
    }
}

@Composable
private fun CenteredHintOrbButton(
    hintsAvailable: Int,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.91f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "hintOrbScale"
    )

    Box(
        modifier = Modifier
            .size(72.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        // Outer soft halo ring
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(
                    if (highlighted) colors.brightAccent.copy(alpha = 0.16f)
                    else colors.cardSurface
                )
                .border(
                    width = 1.5.dp,
                    color = if (highlighted) colors.brightAccent else colors.outlineVariant.copy(alpha = 0.85f),
                    shape = CircleShape
                )
                .then(
                    if (enabled) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Lightbulb,
                contentDescription = "Hint",
                tint = if (enabled) {
                    if (colors.isDark) Color(0xFFFFCA28) else colors.arrowPrimary
                } else {
                    colors.secondaryText.copy(alpha = 0.4f)
                },
                modifier = Modifier.size(28.dp)
            )
        }

        // Crisp circular count badge at top-right (matching reference puzzle screenshots)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 2.dp, end = 2.dp)
                .size(23.dp)
                .clip(CircleShape)
                .background(colors.brightAccent)
                .border(1.8.dp, MaterialTheme.colorScheme.background, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = hintsAvailable.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = Color.White
            )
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

/**
 * Glitch-free single-layer celebration overlay with continuous 60/120fps emoji animation,
 * bursting confetti sparkles, and 8 rotating praise expressions.
 * Avoids Android hardware shadowElevation clipping/dark-box flicker during scale+fade entrance.
 */
@Composable
private fun AnimatedCelebrationOverlay(variant: PraiseCelebrationVariant) {
    val colors = LocalArrowColors.current

    // One-shot confetti burst outward (0f -> 1f)
    val burst = remember { Animatable(0f) }
    LaunchedEffect(variant) {
        burst.snapTo(0f)
        burst.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
    }

    // Continuous lively emoji bounce, tilt, and feature animation
    val inf = rememberInfiniteTransition(label = "celebrationEmojiAnim")
    val tiltDeg by inf.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emojiTilt"
    )
    val bounceY by inf.animateFloat(
        initialValue = -5f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(290, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emojiBounce"
    )
    val featurePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emojiFeaturePhase"
    )

    Box(
        modifier = Modifier.size(250.dp, 210.dp),
        contentAlignment = Alignment.Center
    ) {
        // Confetti & soft radial aura painted on a single glitch-free Canvas behind the badge
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        variant.accentColor.copy(alpha = if (colors.isDark) 0.28f else 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f,
                center = Offset(cx, cy)
            )

            val p = burst.value
            val confettiPalette = listOf(
                Color(0xFF389BFF),
                Color(0xFFFFCA28),
                Color(0xFF10B981),
                Color(0xFFEC4899),
                Color(0xFF8B5CF6),
                Color(0xFFF97316)
            )
            for (i in 0 until 14) {
                val angle = Math.toRadians((i * (360.0 / 14.0)) + 15.0)
                val dist = size.minDimension * (0.20f + p * 0.32f)
                val px = cx + (dist * cos(angle)).toFloat()
                val py = cy + (dist * sin(angle)).toFloat()
                val alpha = (1f - p * 0.82f).coerceIn(0f, 1f)
                val dotCol = confettiPalette[i % confettiPalette.size].copy(alpha = alpha)
                if (i % 2 == 0) {
                    drawCircle(color = dotCol, radius = (5.5f - p * 2.2f).coerceAtLeast(2f), center = Offset(px, py))
                } else {
                    rotate(degrees = i * 25f + p * 140f, pivot = Offset(px, py)) {
                        drawRoundRect(
                            color = dotCol,
                            topLeft = Offset(px - 5f, py - 2.5f),
                            size = Size(10f, 5f),
                            cornerRadius = CornerRadius(2.5f, 2.5f)
                        )
                    }
                }
            }
        }

        // Unified single card (zero overlapping hardware shadows = zero popup glitch!)
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(colors.cardSurface)
                .border(
                    width = 1.4.dp,
                    color = variant.accentColor.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 28.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .size(68.dp)
                    .graphicsLayer {
                        translationY = bounceY
                        rotationZ = tiltDeg
                    }
            ) {
                drawAnimatedEmojiVariant(
                    style = variant.emojiStyle,
                    phase = featurePhase
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = variant.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp
                ),
                color = variant.accentColor
            )
        }
    }
}

private fun DrawScope.drawAnimatedEmojiVariant(style: Int, phase: Float) {
    val r = size.minDimension * 0.44f
    val c = Offset(size.width * 0.5f, size.height * 0.52f)
    val pulse = 1f + 0.12f * sin(phase * Math.PI * 2.0).toFloat()

    if (style == 7) {
        // Style 7: Animated Golden Trophy Medallion ("Masterpiece!")
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF8E1), Color(0xFFFFD54F), Color(0xFFF59E0B)),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.28f),
                radius = r * 1.35f
            ),
            radius = r,
            center = c
        )
        // Cup bowl
        val cupW = r * 0.88f
        val cupH = r * 0.62f
        drawRoundRect(
            color = Color(0xFF78350F),
            topLeft = Offset(c.x - cupW * 0.5f, c.y - r * 0.48f),
            size = Size(cupW, cupH),
            cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
        )
        // Stem & pedestal
        drawRoundRect(
            color = Color(0xFF78350F),
            topLeft = Offset(c.x - r * 0.11f, c.y + r * 0.10f),
            size = Size(r * 0.22f, r * 0.34f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF78350F),
            topLeft = Offset(c.x - r * 0.36f, c.y + r * 0.38f),
            size = Size(r * 0.72f, r * 0.16f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Spinning star on trophy chest
        drawMiniStar(
            center = Offset(c.x, c.y - r * 0.18f),
            outerR = r * 0.22f * pulse,
            color = Color(0xFFFFF59D),
            rotationDeg = phase * 360f
        )
        return
    }

    // Golden 3D emoji sphere base for Styles 0..6
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFF59E0B)),
            center = Offset(c.x - r * 0.26f, c.y - r * 0.30f),
            radius = r * 1.35f
        ),
        radius = r,
        center = c
    )
    // Rosy cheeks
    drawCircle(Color(0xFFFF7043).copy(alpha = 0.34f), radius = r * 0.17f, center = Offset(c.x - r * 0.48f, c.y + r * 0.14f))
    drawCircle(Color(0xFFFF7043).copy(alpha = 0.34f), radius = r * 0.17f, center = Offset(c.x + r * 0.48f, c.y + r * 0.14f))

    val ink = Color(0xFF4E2A04)

    when (style) {
        0 -> {
            // Style 0: Spinning Star-Eyes ("Perfect!")
            drawMiniStar(Offset(c.x - r * 0.34f, c.y - r * 0.16f), r * 0.26f * pulse, Color(0xFFD97706), phase * 360f)
            drawMiniStar(Offset(c.x - r * 0.34f, c.y - r * 0.16f), r * 0.20f * pulse, Color(0xFFFFFDE7), phase * 360f)
            drawMiniStar(Offset(c.x + r * 0.34f, c.y - r * 0.16f), r * 0.26f * pulse, Color(0xFFD97706), -phase * 360f)
            drawMiniStar(Offset(c.x + r * 0.34f, c.y - r * 0.16f), r * 0.20f * pulse, Color(0xFFFFFDE7), -phase * 360f)
            drawHappyMouth(c, r, ink, openMouth = true)
        }
        1 -> {
            // Style 1: Cool Sunglasses with Animated Shine Gleam ("Brilliant!")
            val lensW = r * 0.48f
            val lensH = r * 0.34f
            val lensY = c.y - r * 0.32f
            drawRoundRect(Color(0xFF1E293B), Offset(c.x - r * 0.58f, lensY), Size(lensW, lensH), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF1E293B), Offset(c.x + r * 0.10f, lensY), Size(lensW, lensH), CornerRadius(8f, 8f))
            drawLine(Color(0xFF1E293B), Offset(c.x - r * 0.12f, lensY + lensH * 0.35f), Offset(c.x + r * 0.12f, lensY + lensH * 0.35f), strokeWidth = r * 0.09f)
            // Animated lens highlight sweep
            val gleamX = (phase * lensW * 0.7f)
            drawLine(
                Color.White.copy(alpha = 0.65f),
                Offset(c.x - r * 0.52f + gleamX, lensY + 4f),
                Offset(c.x - r * 0.42f + gleamX, lensY + lensH - 4f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
            drawHappyMouth(c, r, ink, openMouth = false)
        }
        2 -> {
            // Style 2: Animated Winking Joy Face ("Awesome!")
            val eyeW = r * 0.17f
            val eyeH = r * 0.29f
            drawOval(ink, Offset(c.x - r * 0.34f - eyeW * 0.5f, c.y - r * 0.30f), Size(eyeW, eyeH))
            val winkSquash = (0.18f + 0.82f * kotlin.math.abs(sin(phase * Math.PI))).toFloat()
            if (winkSquash < 0.45f) {
                drawArc(
                    color = ink,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(c.x + r * 0.16f, c.y - r * 0.24f),
                    size = Size(r * 0.36f, r * 0.22f),
                    style = Stroke(width = r * 0.10f, cap = StrokeCap.Round)
                )
            } else {
                val h = eyeH * winkSquash
                drawOval(ink, Offset(c.x + r * 0.34f - eyeW * 0.5f, c.y - r * 0.16f - h * 0.5f), Size(eyeW, h))
            }
            drawHappyMouth(c, r, ink, openMouth = true)
        }
        3 -> {
            // Style 3: Floating Royal Crown Face ("Genius!")
            val crownBob = sin(phase * Math.PI * 2.0).toFloat() * r * 0.08f
            val crownBaseY = c.y - r * 0.82f + crownBob
            val crownPath = Path().apply {
                moveTo(c.x - r * 0.42f, crownBaseY)
                lineTo(c.x - r * 0.48f, crownBaseY - r * 0.36f)
                lineTo(c.x - r * 0.18f, crownBaseY - r * 0.16f)
                lineTo(c.x, crownBaseY - r * 0.44f)
                lineTo(c.x + r * 0.18f, crownBaseY - r * 0.16f)
                lineTo(c.x + r * 0.48f, crownBaseY - r * 0.36f)
                lineTo(c.x + r * 0.42f, crownBaseY)
                close()
            }
            drawPath(crownPath, Color(0xFFFFB300))
            drawPath(crownPath, ink, style = Stroke(width = 2.2f))
            val eyeW = r * 0.17f
            val eyeH = r * 0.28f
            drawOval(ink, Offset(c.x - r * 0.34f - eyeW * 0.5f, c.y - r * 0.28f), Size(eyeW, eyeH))
            drawOval(ink, Offset(c.x + r * 0.34f - eyeW * 0.5f, c.y - r * 0.28f), Size(eyeW, eyeH))
            drawHappyMouth(c, r, ink, openMouth = false)
        }
        4 -> {
            // Style 4: Pulsing Heart-Eyes ("Superb!")
            drawMiniHeart(Offset(c.x - r * 0.34f, c.y - r * 0.18f), r * 0.24f * pulse, Color(0xFFE11D48))
            drawMiniHeart(Offset(c.x + r * 0.34f, c.y - r * 0.18f), r * 0.24f * pulse, Color(0xFFE11D48))
            drawHappyMouth(c, r, ink, openMouth = true)
        }
        5 -> {
            // Style 5: Festive Party Hat Face ("Fantastic!")
            val hatPath = Path().apply {
                moveTo(c.x - r * 0.36f, c.y - r * 0.78f)
                lineTo(c.x + r * 0.08f, c.y - r * 1.32f)
                lineTo(c.x + r * 0.44f, c.y - r * 0.72f)
                close()
            }
            drawPath(hatPath, Color(0xFF8B5CF6))
            drawCircle(Color(0xFFEC4899), radius = r * 0.12f * pulse, center = Offset(c.x + r * 0.08f, c.y - r * 1.32f))
            drawArc(ink, 200f, 140f, false, Offset(c.x - r * 0.52f, c.y - r * 0.26f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.10f, cap = StrokeCap.Round))
            drawArc(ink, 200f, 140f, false, Offset(c.x + r * 0.18f, c.y - r * 0.26f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.10f, cap = StrokeCap.Round))
            drawHappyMouth(c, r, ink, openMouth = true)
        }
        else -> {
            // Style 6: Sparkle Bliss Face ("Spotless!")
            drawArc(ink, 200f, 140f, false, Offset(c.x - r * 0.52f, c.y - r * 0.26f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.10f, cap = StrokeCap.Round))
            drawArc(ink, 200f, 140f, false, Offset(c.x + r * 0.18f, c.y - r * 0.26f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.10f, cap = StrokeCap.Round))
            drawHappyMouth(c, r, ink, openMouth = false)
            drawMiniStar(Offset(c.x + r * 0.82f, c.y - r * 0.62f), r * 0.22f * pulse, Color(0xFF389BFF), phase * 180f)
            drawMiniStar(Offset(c.x - r * 0.82f, c.y - r * 0.48f), r * 0.18f * pulse, Color(0xFFF59E0B), -phase * 180f)
        }
    }
}

private fun DrawScope.drawHappyMouth(c: Offset, r: Float, ink: Color, openMouth: Boolean) {
    if (openMouth) {
        val mouthPath = Path().apply {
            moveTo(c.x - r * 0.38f, c.y + r * 0.12f)
            lineTo(c.x + r * 0.38f, c.y + r * 0.12f)
            quadraticTo(c.x, c.y + r * 0.66f, c.x - r * 0.38f, c.y + r * 0.12f)
            close()
        }
        drawPath(mouthPath, ink)
        drawOval(
            color = Color(0xFFFB7185),
            topLeft = Offset(c.x - r * 0.18f, c.y + r * 0.28f),
            size = Size(r * 0.36f, r * 0.18f)
        )
    } else {
        drawArc(
            color = ink,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.40f, c.y - r * 0.10f),
            size = Size(r * 0.80f, r * 0.62f),
            style = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawMiniStar(center: Offset, outerR: Float, color: Color, rotationDeg: Float) {
    val innerR = outerR * 0.44f
    rotate(degrees = rotationDeg, pivot = center) {
        val path = Path()
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) outerR else innerR
            val a = Math.toRadians(i * 36.0 - 90.0)
            val x = center.x + (rad * cos(a)).toFloat()
            val y = center.y + (rad * sin(a)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color)
    }
}

private fun DrawScope.drawMiniHeart(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + r * 0.85f)
        cubicTo(
            center.x - r * 1.25f, center.y + r * 0.10f,
            center.x - r * 0.95f, center.y - r * 0.95f,
            center.x, center.y - r * 0.30f
        )
        cubicTo(
            center.x + r * 0.95f, center.y - r * 0.95f,
            center.x + r * 1.25f, center.y + r * 0.10f,
            center.x, center.y + r * 0.85f
        )
        close()
    }
    drawPath(path, color)
}
