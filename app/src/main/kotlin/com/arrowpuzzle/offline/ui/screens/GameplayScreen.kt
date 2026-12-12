package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.engine.GameStatus
import com.arrowpuzzle.offline.ui.board.PuzzleBoardCanvas
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Screen 3: Gameplay Screen matching the reference video (gp_002..gp_024):
 * - Pure open full-bleed canvas (no boxed outer card!)
 * - Top bar: blue < back chevron, bold "Level N" title, blue gear outline button
 * - Second HUD row: soft pill [↗ remaining], 3 crimson hearts, soft pill [Normal/Hard/...]
 * - Subtle airy bottom pills for Undo, Hint, and Restart
 * - Inline 3D Smiley + "Perfect!" floating card celebration the instant remaining arrows hit 0!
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
    val pillBg = if (colors.isDark) Color(0xFF172C46) else Color(0xFFF3F5F9)
    val pillTextCol = if (colors.isDark) Color(0xFFD6E4F7) else Color(0xFF334155)
    val isVictoryInline = session.status == GameStatus.COMPLETED || remainingCount == 0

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
            // Top HUD Header
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: < | Level N | Gear
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Back",
                            tint = Color(0xFF2582FF),
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(onClick = onPause) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Game Menu",
                            tint = Color(0xFF2582FF),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                // Row 2: [↗ remaining] | ♥ ♥ ♥ | [Normal]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Remaining arrows pill
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = pillBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NorthEast,
                                contentDescription = "Remaining Arrows",
                                tint = pillTextCol,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = remainingCount.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = pillTextCol
                            )
                        }
                    }

                    // 3 Crimson Hearts
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..GameSessionState.MAX_LIVES) {
                            val alive = i <= session.livesRemaining
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (alive) Color(0xFFF03E57) else pillBg,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }

                    // Difficulty Tier Pill ("Easy", "Normal", "Hard", ...)
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = pillBg
                    ) {
                        Text(
                            text = session.level.metrics.tier.label,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = pillTextCol,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Open Full-Screen Puzzle Canvas + Inline "Perfect!" Celebration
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
                    modifier = Modifier.fillMaxSize()
                )

                // Exact video celebration: 3D beaming smiley + white "Perfect!" pill over the dot grid!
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

            // Airy, Minimal Bottom Helper Bar (Undo, Hint, Restart)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinimalActionPill(
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    label = strings.undo,
                    enabled = session.canUndo && !isVictoryInline,
                    pillBg = pillBg,
                    contentCol = pillTextCol,
                    onClick = onUndo
                )

                MinimalActionPill(
                    icon = Icons.Rounded.Lightbulb,
                    label = "${strings.hint} ($hintsAvailable)",
                    iconTint = Color(0xFFF59E0B),
                    enabled = !isVictoryInline,
                    pillBg = pillBg,
                    contentCol = pillTextCol,
                    onClick = onQuickUseHint
                )

                MinimalActionPill(
                    icon = Icons.Rounded.Refresh,
                    label = strings.restart,
                    enabled = !isVictoryInline,
                    pillBg = pillBg,
                    contentCol = pillTextCol,
                    onClick = onRestart
                )
            }
        }
    }
}

@Composable
private fun MinimalActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    pillBg: Color,
    contentCol: Color,
    onClick: () -> Unit,
    iconTint: Color = contentCol
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(999.dp),
        color = if (enabled) pillBg else pillBg.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) iconTint else contentCol.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) contentCol else contentCol.copy(alpha = 0.35f)
            )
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
        // 3D-shaded Golden Smiley Face matching gp_024.jpg
        Surface(
            modifier = Modifier.size(62.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 6.dp
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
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
                // Warm rosy cheeks
                drawCircle(Color(0xFFFF7043).copy(alpha = 0.32f), radius = r * 0.17f, center = Offset(c.x - r * 0.48f, c.y + r * 0.14f))
                drawCircle(Color(0xFFFF7043).copy(alpha = 0.32f), radius = r * 0.17f, center = Offset(c.x + r * 0.48f, c.y + r * 0.14f))

                // Eyes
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

                // Happy smile arc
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

        // Crisp floating white pill: "Perfect!"
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.cardSurface,
            shadowElevation = 8.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = Color(0xFF2582FF),
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
            )
        }
    }
}
