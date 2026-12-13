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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Replay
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.data.UserSettings
import com.arrowpuzzle.offline.engine.DifficultyTier
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.ui.board.MiniBoardPreview
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * In-Game Cohesive Game Over Screen matching the actual Arrow Puzzle gameplay HUD & capsule design:
 * - Preserves the gameplay top HUD (`Level N`, shape subtitle, remaining count, 0/3 depleted hearts, tier pill)
 * - Shows a soft dimmed silhouette of the active puzzle board in the background
 * - Presents a sculpted elevated game modal card with custom animated vector broken-heart emblem,
 *   board progress summary, refilled 5-hints indicator, signature blue "Try Again" capsule button,
 *   and clean "Main Menu" capsule button.
 */
@Composable
fun GameOverScreen(
    session: GameSessionState,
    onRetry: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onRestartLevel: () -> Unit = onRetry,
    onHome: () -> Unit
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
    val clearedPct = if (session.totalArrows > 0) {
        ((session.clearedCount * 100) / session.totalArrows).coerceIn(0, 99)
    } else 0

    val previewBoard = remember(session.level.seed, session.clearedArrowIds) {
        session.level.copy(arrows = session.remainingArrows)
    }

    val tierDotColor = when (session.level.metrics.tier) {
        DifficultyTier.EASY -> colors.success
        DifficultyTier.MEDIUM -> colors.brightAccent
        DifficultyTier.HARD -> colors.warning
        DifficultyTier.EXPERT -> Color(0xFFF97316)
        DifficultyTier.MASTER -> Color(0xFFE11D48)
    }

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val cardScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
        label = "gameOverCardScale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(180),
        label = "gameOverCardAlpha"
    )

    val floatTrans = rememberInfiniteTransition(label = "brokenHeartFloat")
    val heartBob by floatTrans.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartBob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Authentic Gameplay Top HUD (shows 0 remaining hearts in context)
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
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onHome),
                        shape = CircleShape,
                        color = colors.pillSurface,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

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

                    Spacer(modifier = Modifier.size(40.dp))
                }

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
                                contentDescription = null,
                                tint = colors.brightAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = remainingCount.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.pillContent
                            )
                        }
                    }

                    // 3 Depleted Hearts matching Gameplay HUD
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(GameSessionState.MAX_LIVES) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = colors.error.copy(alpha = if (colors.isDark) 0.22f else 0.16f),
                                modifier = Modifier.size(25.dp)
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

            // 2. Dimmed Board Backdrop + Centered Sculpted Game Modal Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                MiniBoardPreview(
                    level = previewBoard,
                    muteOtherArrows = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp)
                        .graphicsLayer { alpha = if (colors.isDark) 0.28f else 0.34f }
                )

                // Soft radial scrim focusing attention on the game card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            MaterialTheme.colorScheme.background.copy(
                                alpha = if (colors.isDark) 0.55f else 0.45f
                            )
                        )
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = cardAlpha
                        }
                        .shadow(
                            elevation = if (colors.isDark) 24.dp else 20.dp,
                            shape = RoundedCornerShape(30.dp),
                            ambientColor = if (colors.isDark) Color.Black else Color(0x33142238),
                            spotColor = if (colors.isDark) Color.Black else Color(0x33142238)
                        ),
                    shape = RoundedCornerShape(30.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (colors.isDark) colors.outlineVariant else Color(0xFFE6EEF8)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Custom Animated 3D Broken-Heart Game Badge
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .graphicsLayer { translationY = heartBob },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                colors.error.copy(alpha = if (colors.isDark) 0.26f else 0.16f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            BrokenHeartGameEmblem(modifier = Modifier.size(66.dp))
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Out of Lives!",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.4).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.gameOverDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Compact In-Game Progress & Refilled Hints Strip
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.pillSurface.copy(alpha = if (colors.isDark) 0.72f else 0.85f),
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = strings.arrowsCleared,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondaryText
                                        )
                                        Text(
                                            text = "${session.clearedCount} / ${session.totalArrows} ($clearedPct%)",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    // 5 Hints Refilled Pill
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.brightAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                                        border = BorderStroke(1.dp, colors.brightAccent.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = "💡 ${UserSettings.DEFAULT_HINTS_PER_LEVEL} Hints Ready",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.brightAccent,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                // Smooth visual board completion bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.outlineVariant.copy(alpha = 0.45f))
                                ) {
                                    val ratio = if (session.totalArrows > 0) {
                                        (session.clearedCount.toFloat() / session.totalArrows.toFloat()).coerceIn(0.04f, 1f)
                                    } else 0.04f
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(if (session.clearedCount == 0) 0f else ratio)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFF4CA2FF), Color(0xFF1877F2))
                                                )
                                            )
                                    )
                                }
                            }
                        }

                        // Game Capsule Buttons (matching HomeScreen's signature pill aesthetic)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GameCapsulePrimaryButton(
                                text = strings.retry,
                                icon = Icons.Rounded.Replay,
                                onClick = onRetry
                            )

                            GameCapsuleSecondaryButton(
                                text = strings.home,
                                icon = Icons.Rounded.Home,
                                onClick = onHome
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrokenHeartGameEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = size.minDimension * 0.44f

        val heartPath = Path().apply {
            moveTo(cx, cy + r * 0.92f)
            cubicTo(
                cx - r * 1.32f, cy + r * 0.14f,
                cx - r * 1.02f, cy - r * 0.98f,
                cx, cy - r * 0.34f
            )
            cubicTo(
                cx + r * 1.02f, cy - r * 0.98f,
                cx + r * 1.32f, cy + r * 0.14f,
                cx, cy + r * 0.92f
            )
            close()
        }

        // Rich crimson 3D heart fill
        drawPath(
            path = heartPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF5A79), Color(0xFFE11D48)),
                startY = cy - r,
                endY = cy + r
            )
        )

        // Subtle specular highlight on top-left lobe
        drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = r * 0.20f,
            center = Offset(cx - r * 0.42f, cy - r * 0.34f)
        )

        // Crisp lightning-crack down the center of the heart
        val crackPath = Path().apply {
            moveTo(cx + r * 0.04f, cy - r * 0.38f)
            lineTo(cx - r * 0.16f, cy - r * 0.04f)
            lineTo(cx + r * 0.14f, cy + r * 0.24f)
            lineTo(cx - r * 0.06f, cy + r * 0.84f)
        }
        drawPath(
            path = crackPath,
            color = Color.White,
            style = Stroke(
                width = r * 0.14f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun GameCapsulePrimaryButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "primaryCapsuleScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(999.dp),
                ambientColor = Color(0x551877F2),
                spotColor = Color(0x551877F2)
            )
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF288BFF), Color(0xFF1570EF))
                )
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = Color.White
            )
        }
    }
}

@Composable
private fun GameCapsuleSecondaryButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "secondaryCapsuleScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .scale(scale)
            .clip(RoundedCornerShape(999.dp))
            .background(if (colors.isDark) colors.pillSurface else Color(0xFFF4F7FC))
            .border(
                width = 1.dp,
                color = colors.outlineVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(999.dp)
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.brightAccent,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = colors.brightAccent
            )
        }
    }
}
