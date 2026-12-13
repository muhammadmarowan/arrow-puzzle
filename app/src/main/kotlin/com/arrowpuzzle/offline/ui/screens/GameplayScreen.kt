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
import androidx.compose.ui.draw.shadow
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
    val emojiStyle: Int,
    val particleStyle: Int
)

private val PRAISE_VARIANTS = listOf(
    PraiseCelebrationVariant("Perfect!", Color(0xFF1D88FF), 0, 1),          // Star-Eyes Face + Star Fireworks
    PraiseCelebrationVariant("Brilliant!", Color(0xFF8B5CF6), 1, 0),        // Cool Sunglasses Face + Confetti
    PraiseCelebrationVariant("Awesome!", Color(0xFF10B981), 2, 0),          // Winking Joy Face + Confetti
    PraiseCelebrationVariant("Genius!", Color(0xFFF59E0B), 3, 3),           // Royal Crown Face + Golden Halo
    PraiseCelebrationVariant("Superb!", Color(0xFFEC4899), 4, 2),           // Heart-Eyes Face + Floating Hearts
    PraiseCelebrationVariant("Fantastic!", Color(0xFF06B6D4), 5, 0),        // Party Hat Face + Confetti
    PraiseCelebrationVariant("Spotless!", Color(0xFF2563EB), 6, 1),         // Sparkle Bliss Face + Star Fireworks
    PraiseCelebrationVariant("Masterpiece!", Color(0xFFD97706), 7, 3),      // Golden Trophy Medallion + Halo
    PraiseCelebrationVariant("Incredible!", Color(0xFF7C3AED), 8, 1),       // Cosmic Orbit Face + Star Fireworks
    PraiseCelebrationVariant("Unstoppable!", Color(0xFFEF4444), 9, 0),      // Blazing Rocket Emblem + Confetti
    PraiseCelebrationVariant("Legendary!", Color(0xFF0EA5E9), 10, 3),       // Cut Blue Diamond Gem + Halo
    PraiseCelebrationVariant("Magnificent!", Color(0xFFEAB308), 11, 3),     // Gold #1 Medal Ribbon + Halo
    PraiseCelebrationVariant("Sharp Mind!", Color(0xFFF97316), 12, 1),      // Electric Thunder Shield + Stars
    PraiseCelebrationVariant("Flawless!", Color(0xFF14B8A6), 13, 2),        // Angel Halo Bliss Face + Hearts
    PraiseCelebrationVariant("Spectacular!", Color(0xFF6366F1), 14, 0),     // Dapper Monocle Scholar + Confetti
    PraiseCelebrationVariant("Phenomenal!", Color(0xFFF59E0B), 15, 1),      // Radiant Sunburst Face + Stars
    PraiseCelebrationVariant("Extraordinary!", Color(0xFFE11D48), 16, 3),   // Ruby Crown Jewel Crest + Halo
    PraiseCelebrationVariant("Mind-Blowing!", Color(0xFF9333EA), 17, 1),    // Swirling Galaxy Nebula + Stars
    PraiseCelebrationVariant("Pure Magic!", Color(0xFF2563EB), 18, 1),      // Sparkling Magic Wand + Stars
    PraiseCelebrationVariant("Bullseye!", Color(0xFFDC2626), 19, 0),        // Golden Target Dart Bullseye + Confetti
    PraiseCelebrationVariant("Grand Slam!", Color(0xFF059669), 20, 0),      // Twin Star-Bliss Grin + Confetti
    PraiseCelebrationVariant("200 IQ!", Color(0xFFD97706), 21, 3),          // Glowing Golden Idea Bulb + Halo
    PraiseCelebrationVariant("Champion!", Color(0xFFB45309), 22, 3),        // Laurel Wreath Victory Shield + Halo
    PraiseCelebrationVariant("Supreme!", Color(0xFF0284C7), 23, 1)          // Prismatic 8-Point Super Star + Stars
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

    // Milestone popup right underneath the 3 hearts ONLY when crossing 30%, 50%, or 70% completion
    fun computeMilestoneBucket(cleared: Int, total: Int): Int {
        if (total <= 0) return 0
        val pct = (cleared * 100) / total
        return when {
            pct >= 70 -> 70
            pct >= 50 -> 50
            pct >= 30 -> 30
            else -> 0
        }
    }

    var highestMilestoneTriggered by remember(session.level.seed) {
        mutableIntStateOf(computeMilestoneBucket(session.clearedCount, session.totalArrows))
    }
    var activeMilestonePopup by remember(session.level.seed) { mutableStateOf<Int?>(null) }
    var milestoneNonce by remember(session.level.seed) { mutableIntStateOf(0) }

    LaunchedEffect(session.clearedCount, session.totalArrows, isCompleted, session.level.seed) {
        if (isCompleted) {
            activeMilestonePopup = null
            return@LaunchedEffect
        }
        val bucket = computeMilestoneBucket(session.clearedCount, session.totalArrows)
        if (bucket > highestMilestoneTriggered) {
            highestMilestoneTriggered = bucket
            activeMilestonePopup = bucket
            milestoneNonce++
        }
    }

    LaunchedEffect(milestoneNonce) {
        if (milestoneNonce > 0 && activeMilestonePopup != null) {
            delay(1400L)
            activeMilestonePopup = null
        }
    }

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
            (session.level.levelNumber - 1) * 7 // gcd(7, 24) == 1 -> cycles through all 24 distinct celebrations!
        } else {
            (session.level.seed.toInt() and 0x7FFFFFFF)
        }
        var idx = (baseSeed + session.mistakes) % PRAISE_VARIANTS.size
        if (session.mistakes > 0 && (idx == 0 || idx == 6 || idx == 13)) {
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
        DifficultyTier.EXPERT -> Color(0xFFF97316)
        DifficultyTier.MASTER -> Color(0xFFE11D48)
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

                // Game-styled Milestone Popup right underneath the 3 hearts at 30%, 50%, and 70%
                var displayedMilestone by remember(session.level.seed) { mutableIntStateOf(30) }
                if (activeMilestonePopup != null) {
                    displayedMilestone = activeMilestonePopup!!
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeMilestonePopup != null && !isCompleted,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    enter = scaleIn(
                        initialScale = 0.74f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f)
                    ) + slideInVertically { -it / 2 } + fadeIn(tween(140)),
                    exit = scaleOut(targetScale = 0.86f, animationSpec = tween(150)) + fadeOut(tween(150))
                ) {
                    MilestoneGamePopupBadge(milestonePercent = displayedMilestone)
                }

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
            .size(74.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        // Elevated 3D Circular Button matching the reference Arrow Puzzle Hint button 1:1
        Box(
            modifier = Modifier
                .size(60.dp)
                .shadow(
                    elevation = if (colors.isDark) 8.dp else 9.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF1D64C8).copy(alpha = if (colors.isDark) 0.35f else 0.22f),
                    spotColor = Color(0xFF1D64C8).copy(alpha = if (colors.isDark) 0.35f else 0.22f)
                )
                .clip(CircleShape)
                .background(
                    if (colors.isDark) {
                        Brush.verticalGradient(listOf(Color(0xFF1A2A47), Color(0xFF121E34)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF4F8FE)))
                    }
                )
                .border(
                    width = if (highlighted) 2.dp else 1.2.dp,
                    color = if (highlighted) {
                        colors.brightAccent
                    } else if (colors.isDark) {
                        Color(0xFF29426B)
                    } else {
                        Color(0xFFE3ECF8)
                    },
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
            Canvas(modifier = Modifier.size(38.dp)) {
                drawReference3DLightbulb(enabled = enabled)
            }
        }

        // Sky-Blue Circular Count Badge at Top-Right (1:1 Reference Style)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 3.dp, end = 3.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color(0xFF338BFF))
                .border(1.6.dp, if (colors.isDark) colors.cardSurface else Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = hintsAvailable.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                ),
                color = Color.White
            )
        }
    }
}

/**
 * Draws the exact 3D tilted (+34°) die-cut sticker golden lightbulb with metallic silver-blue
 * screw threads from the reference Arrow Puzzle gameplay screen (`hint_zoom.png`).
 */
private fun DrawScope.drawReference3DLightbulb(enabled: Boolean) {
    val alphaMul = if (enabled) 1f else 0.45f
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val u = size.minDimension * 0.5f

    rotate(degrees = 34f, pivot = Offset(cx, cy)) {
        // 1. Soft sticker drop shadow
        drawCircle(
            color = Color(0xFF64748B).copy(alpha = 0.22f * alphaMul),
            radius = u * 0.56f,
            center = Offset(cx + u * 0.04f, cy - u * 0.14f)
        )
        drawRoundRect(
            color = Color(0xFF64748B).copy(alpha = 0.22f * alphaMul),
            topLeft = Offset(cx - u * 0.26f + u * 0.04f, cy + u * 0.22f),
            size = Size(u * 0.52f, u * 0.54f),
            cornerRadius = CornerRadius(u * 0.18f, u * 0.18f)
        )

        // 2. Crisp white die-cut sticker outline behind bulb & screw base
        drawCircle(
            color = Color.White.copy(alpha = alphaMul),
            radius = u * 0.55f,
            center = Offset(cx, cy - u * 0.20f)
        )
        val neckSticker = Path().apply {
            moveTo(cx - u * 0.44f, cy - u * 0.02f)
            lineTo(cx + u * 0.44f, cy - u * 0.02f)
            lineTo(cx + u * 0.32f, cy + u * 0.64f)
            quadraticTo(cx, cy + u * 0.80f, cx - u * 0.32f, cy + u * 0.64f)
            close()
        }
        drawPath(neckSticker, Color.White.copy(alpha = alphaMul))

        // 3. Metallic dark contact tip at bottom of screw base
        drawOval(
            color = Color(0xFF3B4F6B).copy(alpha = alphaMul),
            topLeft = Offset(cx - u * 0.17f, cy + u * 0.50f),
            size = Size(u * 0.34f, u * 0.20f)
        )

        // 4. Silver-blue metallic screw threads (2 sculpted bands)
        val screwBrush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF8CA4C0).copy(alpha = alphaMul),
                Color(0xFFDCE8F6).copy(alpha = alphaMul),
                Color(0xFF6C88AA).copy(alpha = alphaMul)
            ),
            startX = cx - u * 0.26f,
            endX = cx + u * 0.26f
        )
        drawRoundRect(
            brush = screwBrush,
            topLeft = Offset(cx - u * 0.25f, cy + u * 0.27f),
            size = Size(u * 0.50f, u * 0.16f),
            cornerRadius = CornerRadius(u * 0.08f, u * 0.08f)
        )
        drawRoundRect(
            brush = screwBrush,
            topLeft = Offset(cx - u * 0.22f, cy + u * 0.41f),
            size = Size(u * 0.44f, u * 0.15f),
            cornerRadius = CornerRadius(u * 0.08f, u * 0.08f)
        )

        // 5. Golden 3D Glass Bulb (bulb globe + tapered neck)
        val bulbNeck = Path().apply {
            moveTo(cx - u * 0.39f, cy - u * 0.05f)
            lineTo(cx + u * 0.39f, cy - u * 0.05f)
            lineTo(cx + u * 0.25f, cy + u * 0.30f)
            lineTo(cx - u * 0.25f, cy + u * 0.30f)
            close()
        }
        val goldBrush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFDE7).copy(alpha = alphaMul),
                Color(0xFFFFD54F).copy(alpha = alphaMul),
                Color(0xFFFF9800).copy(alpha = alphaMul)
            ),
            center = Offset(cx - u * 0.14f, cy - u * 0.30f),
            radius = u * 0.72f
        )
        drawPath(bulbNeck, brush = goldBrush)
        drawCircle(
            brush = goldBrush,
            radius = u * 0.46f,
            center = Offset(cx, cy - u * 0.21f)
        )

        // 6. Specular 3D gloss highlight arc on upper-left of glass globe
        drawOval(
            color = Color.White.copy(alpha = 0.65f * alphaMul),
            topLeft = Offset(cx - u * 0.29f, cy - u * 0.50f),
            size = Size(u * 0.22f, u * 0.13f)
        )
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
            when (variant.particleStyle) {
                1 -> {
                    // Twinkling 5-Point Star Fireworks Ring
                    for (i in 0 until 12) {
                        val angle = Math.toRadians((i * 30.0) + p * 25.0)
                        val dist = size.minDimension * (0.20f + p * 0.33f)
                        val px = cx + (dist * cos(angle)).toFloat()
                        val py = cy + (dist * sin(angle)).toFloat()
                        val alpha = (1f - p * 0.80f).coerceIn(0f, 1f)
                        drawMiniStar(
                            center = Offset(px, py),
                            outerR = (8.5f - p * 3.2f).coerceAtLeast(3f),
                            color = confettiPalette[i % confettiPalette.size].copy(alpha = alpha),
                            rotationDeg = i * 30f + p * 200f
                        )
                    }
                }
                2 -> {
                    // Rising Floating Hearts & Sparkle Orbs
                    for (i in 0 until 12) {
                        val angle = Math.toRadians((i * 30.0) + 12.0)
                        val dist = size.minDimension * (0.19f + p * 0.32f)
                        val px = cx + (dist * cos(angle)).toFloat()
                        val py = cy + (dist * sin(angle)).toFloat() - p * 14f
                        val alpha = (1f - p * 0.80f).coerceIn(0f, 1f)
                        val col = confettiPalette[(i + 3) % confettiPalette.size].copy(alpha = alpha)
                        if (i % 2 == 0) {
                            drawMiniHeart(Offset(px, py), (7.5f - p * 2.5f).coerceAtLeast(3f), col)
                        } else {
                            drawCircle(col, radius = (4.8f - p * 1.8f).coerceAtLeast(2f), center = Offset(px, py))
                        }
                    }
                }
                3 -> {
                    // Expanding Golden Shockwave Ring + Orbiting Diamonds
                    val ringAlpha = (1f - p).coerceIn(0f, 1f) * 0.55f
                    drawCircle(
                        color = variant.accentColor.copy(alpha = ringAlpha),
                        radius = size.minDimension * (0.18f + p * 0.34f),
                        center = Offset(cx, cy),
                        style = Stroke(width = (4.5f * (1f - p * 0.6f)).coerceAtLeast(1.5f))
                    )
                    for (i in 0 until 10) {
                        val angle = Math.toRadians((i * 36.0) - p * 30.0)
                        val dist = size.minDimension * (0.21f + p * 0.31f)
                        val px = cx + (dist * cos(angle)).toFloat()
                        val py = cy + (dist * sin(angle)).toFloat()
                        val alpha = (1f - p * 0.78f).coerceIn(0f, 1f)
                        rotate(degrees = 45f + p * 90f, pivot = Offset(px, py)) {
                            drawRoundRect(
                                color = confettiPalette[i % confettiPalette.size].copy(alpha = alpha),
                                topLeft = Offset(px - 4.5f, py - 4.5f),
                                size = Size(9f, 9f),
                                cornerRadius = CornerRadius(2f, 2f)
                            )
                        }
                    }
                }
                else -> {
                    // Festive Confetti Ribbons & Orbs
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

    // Special Emblem Medallions for Styles 7, 9, 10, 11, 12, 15
    when (style) {
        7 -> {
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
            val cupW = r * 0.88f
            val cupH = r * 0.62f
            drawRoundRect(Color(0xFF78350F), Offset(c.x - cupW * 0.5f, c.y - r * 0.48f), Size(cupW, cupH), CornerRadius(r * 0.22f, r * 0.22f))
            drawRoundRect(Color(0xFF78350F), Offset(c.x - r * 0.11f, c.y + r * 0.10f), Size(r * 0.22f, r * 0.34f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFF78350F), Offset(c.x - r * 0.36f, c.y + r * 0.38f), Size(r * 0.72f, r * 0.16f), CornerRadius(6f, 6f))
            drawMiniStar(Offset(c.x, c.y - r * 0.18f), r * 0.22f * pulse, Color(0xFFFFF59D), phase * 360f)
            return
        }
        9 -> {
            // Style 9: Blazing Rocket Launch Emblem ("Unstoppable!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8), Color(0xFF2563EB), Color(0xFF1E3A8A)),
                    center = Offset(c.x - r * 0.2f, c.y - r * 0.2f),
                    radius = r * 1.3f
                ),
                radius = r,
                center = c
            )
            // Flickering exhaust flame
            val flameH = r * (0.36f + 0.18f * sin(phase * Math.PI * 4.0).toFloat())
            val flame = Path().apply {
                moveTo(c.x - r * 0.18f, c.y + r * 0.34f)
                lineTo(c.x, c.y + r * 0.34f + flameH)
                lineTo(c.x + r * 0.18f, c.y + r * 0.34f)
                close()
            }
            drawPath(flame, Color(0xFFFFCA28))
            // Rocket body & nose
            val body = Path().apply {
                moveTo(c.x, c.y - r * 0.62f)
                quadraticTo(c.x + r * 0.34f, c.y - r * 0.15f, c.x + r * 0.24f, c.y + r * 0.34f)
                lineTo(c.x - r * 0.24f, c.y + r * 0.34f)
                quadraticTo(c.x - r * 0.34f, c.y - r * 0.15f, c.x, c.y - r * 0.62f)
                close()
            }
            drawPath(body, Color.White)
            drawCircle(Color(0xFFEF4444), radius = r * 0.13f, center = Offset(c.x, c.y - r * 0.08f))
            return
        }
        10 -> {
            // Style 10: Faceted Shining Blue Diamond Gem ("Legendary!")
            rotate(degrees = sin(phase * Math.PI * 2.0).toFloat() * 10f, pivot = c) {
                val gem = Path().apply {
                    moveTo(c.x - r * 0.54f, c.y - r * 0.56f)
                    lineTo(c.x + r * 0.54f, c.y - r * 0.56f)
                    lineTo(c.x + r * 0.92f, c.y - r * 0.14f)
                    lineTo(c.x, c.y + r * 0.88f)
                    lineTo(c.x - r * 0.92f, c.y - r * 0.14f)
                    close()
                }
                drawPath(
                    gem,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFF0284C7)),
                        start = Offset(c.x - r, c.y - r),
                        end = Offset(c.x + r, c.y + r)
                    )
                )
                drawLine(Color.White.copy(alpha = 0.7f), Offset(c.x - r * 0.90f, c.y - r * 0.14f), Offset(c.x + r * 0.90f, c.y - r * 0.14f), strokeWidth = 2.5f)
            }
            drawMiniStar(Offset(c.x + r * 0.52f, c.y - r * 0.42f), r * 0.24f * pulse, Color.White, phase * 180f)
            return
        }
        11 -> {
            // Style 11: Golden Medal Ribbon Crest ("Magnificent!")
            val ribLeft = Path().apply {
                moveTo(c.x - r * 0.34f, c.y + r * 0.35f)
                lineTo(c.x - r * 0.56f, c.y + r * 1.02f)
                lineTo(c.x - r * 0.16f, c.y + r * 0.88f)
                close()
            }
            val ribRight = Path().apply {
                moveTo(c.x + r * 0.34f, c.y + r * 0.35f)
                lineTo(c.x + r * 0.56f, c.y + r * 1.02f)
                lineTo(c.x + r * 0.16f, c.y + r * 0.88f)
                close()
            }
            drawPath(ribLeft, Color(0xFFEF4444))
            drawPath(ribRight, Color(0xFFDC2626))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFD97706)),
                    center = Offset(c.x - r * 0.2f, c.y - r * 0.25f),
                    radius = r * 1.2f
                ),
                radius = r * 0.82f,
                center = Offset(c.x, c.y - r * 0.06f)
            )
            drawMiniStar(Offset(c.x, c.y - r * 0.06f), r * 0.40f * pulse, Color(0xFF78350F), phase * 360f)
            return
        }
        12 -> {
            // Style 12: Glowing Electric Lightning Bolt Shield ("Sharp Mind!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF312E81), Color(0xFF1E1B4B)),
                    center = c,
                    radius = r * 1.1f
                ),
                radius = r,
                center = c
            )
            val bolt = Path().apply {
                moveTo(c.x + r * 0.14f, c.y - r * 0.72f)
                lineTo(c.x - r * 0.42f, c.y + r * 0.06f)
                lineTo(c.x + r * 0.02f, c.y + r * 0.06f)
                lineTo(c.x - r * 0.16f, c.y + r * 0.74f)
                lineTo(c.x + r * 0.44f, c.y - r * 0.08f)
                lineTo(c.x + r * 0.02f, c.y - r * 0.08f)
                close()
            }
            scaleIconPath(bolt, pulse, c) {
                drawPath(bolt, Color(0xFFFFD54F))
            }
            return
        }
        15 -> {
            // Style 15: Radiant Rotating Sunburst Smile ("Phenomenal!")
            for (i in 0 until 12) {
                val a = Math.toRadians(i * 30.0 + phase * 360.0)
                val p1 = Offset(c.x + (r * 0.82f * cos(a)).toFloat(), c.y + (r * 0.82f * sin(a)).toFloat())
                val p2 = Offset(c.x + (r * 1.08f * pulse * cos(a)).toFloat(), c.y + (r * 1.08f * pulse * sin(a)).toFloat())
                drawLine(Color(0xFFF59E0B), p1, p2, strokeWidth = r * 0.13f, cap = StrokeCap.Round)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300)),
                    center = Offset(c.x - r * 0.2f, c.y - r * 0.2f),
                    radius = r
                ),
                radius = r * 0.76f,
                center = c
            )
            val ink = Color(0xFF4E2A04)
            drawOval(ink, Offset(c.x - r * 0.30f, c.y - r * 0.22f), Size(r * 0.13f, r * 0.22f))
            drawOval(ink, Offset(c.x + r * 0.17f, c.y - r * 0.22f), Size(r * 0.13f, r * 0.22f))
            drawHappyMouth(c, r * 0.78f, ink, openMouth = true)
            return
        }
        16 -> {
            // Style 16: Ruby Crown Jewel Crest ("Extraordinary!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE4E6), Color(0xFFF43F5E), Color(0xFF9F1239)),
                    center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                    radius = r * 1.3f
                ),
                radius = r,
                center = c
            )
            val crown = Path().apply {
                moveTo(c.x - r * 0.52f, c.y + r * 0.34f)
                lineTo(c.x - r * 0.58f, c.y - r * 0.26f)
                lineTo(c.x - r * 0.22f, c.y + r * 0.02f)
                lineTo(c.x, c.y - r * 0.44f)
                lineTo(c.x + r * 0.22f, c.y + r * 0.02f)
                lineTo(c.x + r * 0.58f, c.y - r * 0.26f)
                lineTo(c.x + r * 0.52f, c.y + r * 0.34f)
                close()
            }
            drawPath(crown, Color(0xFFFFF08A))
            drawMiniStar(Offset(c.x, c.y + r * 0.12f), r * 0.20f * pulse, Color(0xFFE11D48), phase * 360f)
            return
        }
        17 -> {
            // Style 17: Swirling Galaxy Spiral Nebula ("Mind-Blowing!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFC084FC), Color(0xFF6B21A8), Color(0xFF1E1B4B)),
                    center = c,
                    radius = r * 1.15f
                ),
                radius = r,
                center = c
            )
            rotate(degrees = phase * 360f, pivot = c) {
                for (arm in 0 until 3) {
                    val baseA = arm * 120f
                    drawArc(
                        color = Color(0xFFF0ABFC).copy(alpha = 0.85f),
                        startAngle = baseA,
                        sweepAngle = 78f,
                        useCenter = false,
                        topLeft = Offset(c.x - r * 0.62f, c.y - r * 0.62f),
                        size = Size(r * 1.24f, r * 1.24f),
                        style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
                    )
                }
            }
            drawMiniStar(c, r * 0.32f * pulse, Color.White, -phase * 180f)
            return
        }
        18 -> {
            // Style 18: Sparkling Golden Magic Wand ("Pure Magic!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF60A5FA), Color(0xFF1D4ED8), Color(0xFF172554)),
                    center = c,
                    radius = r * 1.15f
                ),
                radius = r,
                center = c
            )
            drawLine(
                color = Color(0xFFFDE68A),
                start = Offset(c.x - r * 0.52f, c.y + r * 0.52f),
                end = Offset(c.x + r * 0.24f, c.y - r * 0.24f),
                strokeWidth = r * 0.16f,
                cap = StrokeCap.Round
            )
            drawMiniStar(Offset(c.x + r * 0.26f, c.y - r * 0.26f), r * 0.42f * pulse, Color(0xFFFFF59D), phase * 360f)
            drawMiniStar(Offset(c.x - r * 0.32f, c.y - r * 0.36f), r * 0.18f, Color.White, -phase * 360f)
            return
        }
        19 -> {
            // Style 19: Archery Bullseye Target & Golden Dart ("Bullseye!")
            drawCircle(Color(0xFFEF4444), radius = r, center = c)
            drawCircle(Color.White, radius = r * 0.72f, center = c)
            drawCircle(Color(0xFFEF4444), radius = r * 0.45f, center = c)
            drawCircle(Color(0xFFFFD54F), radius = r * 0.20f * pulse, center = c)
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(c.x + r * 0.72f, c.y - r * 0.72f),
                end = c,
                strokeWidth = r * 0.11f,
                cap = StrokeCap.Round
            )
            return
        }
        21 -> {
            // Style 21: Glowing Electric Golden Lightbulb ("200 IQ!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309)),
                    center = c,
                    radius = r * 1.2f
                ),
                radius = r,
                center = c
            )
            drawReference3DLightbulb(enabled = true)
            return
        }
        22 -> {
            // Style 22: Golden Laurel Wreath Champion Shield ("Champion!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFBEB), Color(0xFFFBBF24), Color(0xFFB45309)),
                    center = Offset(c.x - r * 0.22f, c.y - r * 0.25f),
                    radius = r * 1.3f
                ),
                radius = r,
                center = c
            )
            drawArc(
                color = Color(0xFF78350F),
                startAngle = 115f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.68f, c.y - r * 0.68f),
                size = Size(r * 1.36f, r * 1.36f),
                style = Stroke(width = r * 0.13f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFF78350F),
                startAngle = -65f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.68f, c.y - r * 0.68f),
                size = Size(r * 1.36f, r * 1.36f),
                style = Stroke(width = r * 0.13f, cap = StrokeCap.Round)
            )
            drawMiniStar(c, r * 0.42f * pulse, Color(0xFF78350F), phase * 180f)
            return
        }
        23 -> {
            // Style 23: Prismatic 8-Point Super Star ("Supreme!")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF0C4A6E)),
                    center = c,
                    radius = r * 1.15f
                ),
                radius = r,
                center = c
            )
            drawMiniStar(c, r * 0.72f * pulse, Color(0xFFFFF08A), phase * 360f)
            drawMiniStar(c, r * 0.46f, Color.White, -phase * 360f)
            return
        }
    }

    // Golden 3D emoji sphere base with upgraded 3D specular gloss for face Styles (0..6, 8, 13, 14, 20)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFCA28), Color(0xFFF59E0B)),
            center = Offset(c.x - r * 0.26f, c.y - r * 0.30f),
            radius = r * 1.35f
        ),
        radius = r,
        center = c
    )
    // Top-left 3D glass gloss highlight
    drawOval(
        color = Color.White.copy(alpha = 0.42f),
        topLeft = Offset(c.x - r * 0.56f, c.y - r * 0.76f),
        size = Size(r * 0.52f, r * 0.24f)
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
        8 -> {
            // Style 8: Cosmic Orbit Starburst Face ("Incredible!")
            val eyeW = r * 0.17f
            val eyeH = r * 0.28f
            drawOval(ink, Offset(c.x - r * 0.34f - eyeW * 0.5f, c.y - r * 0.28f), Size(eyeW, eyeH))
            drawOval(ink, Offset(c.x + r * 0.34f - eyeW * 0.5f, c.y - r * 0.28f), Size(eyeW, eyeH))
            drawHappyMouth(c, r, ink, openMouth = true)
            val orbAngle = phase * Math.PI * 2.0
            val ox = c.x + (r * 0.98f * cos(orbAngle)).toFloat()
            val oy = c.y - r * 0.35f + (r * 0.32f * sin(orbAngle)).toFloat()
            drawMiniStar(Offset(ox, oy), r * 0.24f, Color(0xFF8B5CF6), phase * 360f)
        }
        13 -> {
            // Style 13: Angel Halo Serene Smile Face ("Flawless!")
            val haloBob = sin(phase * Math.PI * 2.0).toFloat() * r * 0.08f
            drawOval(
                color = Color(0xFF38BDF8),
                topLeft = Offset(c.x - r * 0.62f, c.y - r * 1.18f + haloBob),
                size = Size(r * 1.24f, r * 0.30f),
                style = Stroke(width = r * 0.12f)
            )
            drawArc(ink, 200f, 140f, false, Offset(c.x - r * 0.52f, c.y - r * 0.26f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.10f, cap = StrokeCap.Round))
            drawArc(ink, 200f, 140f, false, Offset(c.x + r * 0.18f, c.y - r * 0.26f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.10f, cap = StrokeCap.Round))
            drawHappyMouth(c, r, ink, openMouth = false)
        }
        14 -> {
            // Style 14: Dapper Monocle Scholar Face ("Spectacular!")
            val eyeW = r * 0.17f
            val eyeH = r * 0.28f
            drawOval(ink, Offset(c.x - r * 0.34f - eyeW * 0.5f, c.y - r * 0.28f), Size(eyeW, eyeH))
            drawOval(ink, Offset(c.x + r * 0.34f - eyeW * 0.5f, c.y - r * 0.28f), Size(eyeW, eyeH))
            // Golden monocle over right eye
            drawCircle(Color(0xFFD97706), radius = r * 0.28f * pulse, center = Offset(c.x + r * 0.34f, c.y - r * 0.15f), style = Stroke(width = r * 0.09f))
            drawLine(Color(0xFFD97706), Offset(c.x + r * 0.60f, c.y - r * 0.05f), Offset(c.x + r * 0.62f, c.y + r * 0.45f), strokeWidth = 2.5f)
            drawHappyMouth(c, r, ink, openMouth = false)
        }
        20 -> {
            // Style 20: Twin Star-Cheek Grand Slam Grin ("Grand Slam!")
            drawArc(ink, 200f, 140f, false, Offset(c.x - r * 0.52f, c.y - r * 0.28f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.11f, cap = StrokeCap.Round))
            drawArc(ink, 200f, 140f, false, Offset(c.x + r * 0.18f, c.y - r * 0.28f), Size(r * 0.34f, r * 0.24f), style = Stroke(r * 0.11f, cap = StrokeCap.Round))
            drawHappyMouth(c, r, ink, openMouth = true)
            drawMiniStar(Offset(c.x - r * 0.80f, c.y - r * 0.56f), r * 0.24f * pulse, Color(0xFF10B981), phase * 360f)
            drawMiniStar(Offset(c.x + r * 0.80f, c.y - r * 0.56f), r * 0.24f * pulse, Color(0xFF389BFF), -phase * 360f)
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

private inline fun DrawScope.scaleIconPath(
    @Suppress("UNUSED_PARAMETER") path: Path,
    scaleFactor: Float,
    pivot: Offset,
    block: DrawScope.() -> Unit
) {
    drawContext.transform.scale(scaleFactor, scaleFactor, pivot)
    block()
    drawContext.transform.scale(1f / scaleFactor, 1f / scaleFactor, pivot)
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

@Composable
private fun MilestoneGamePopupBadge(milestonePercent: Int) {
    val (gradStart, gradEnd, labelText) = when {
        milestonePercent >= 70 -> Triple(Color(0xFF10B981), Color(0xFF059669), "70% Completed!")
        milestonePercent >= 50 -> Triple(Color(0xFFF59E0B), Color(0xFFD97706), "50% Halfway!")
        else -> Triple(Color(0xFF2584FF), Color(0xFF1565D8), "30% Completed!")
    }

    val pulse = rememberInfiniteTransition(label = "milestoneStarPulse")
    val starRot by pulse.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "milestoneStarRot"
    )

    Surface(
        modifier = Modifier.shadow(
            elevation = 10.dp,
            shape = RoundedCornerShape(999.dp),
            ambientColor = gradEnd.copy(alpha = 0.45f),
            spotColor = gradEnd.copy(alpha = 0.45f)
        ),
        shape = RoundedCornerShape(999.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(gradStart, gradEnd)))
                .padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                drawMiniStar(
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    outerR = size.minDimension * 0.48f,
                    color = Color(0xFFFFF3B0),
                    rotationDeg = starRot
                )
            }
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp
                ),
                color = Color.White
            )
        }
    }
}
