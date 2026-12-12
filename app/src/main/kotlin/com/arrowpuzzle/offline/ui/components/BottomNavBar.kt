package com.arrowpuzzle.offline.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

enum class MainBottomTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    MAIN("Main", Icons.Rounded.Home, Icons.Outlined.Home),
    DAILY("Daily", Icons.Rounded.CalendarToday, Icons.Outlined.CalendarToday),
    ME("Me", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle)
}

@Composable
fun BottomTabNavigationBar(
    selectedTab: MainBottomTab,
    onSelectTab: (MainBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalArrowColors.current
    val activeColor = colors.brightAccent
    val inactiveColor = if (colors.isDark) Color(0xFF7F95B5) else Color(0xFF8A94A6)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.cardSurface,
        shadowElevation = if (colors.isDark) 0.dp else 6.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 0.7.dp,
                color = colors.outlineVariant.copy(alpha = if (colors.isDark) 0.8f else 0.6f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainBottomTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val tabScale by animateFloatAsState(
                        targetValue = when {
                            pressed -> 0.90f
                            selected -> 1.04f
                            else -> 1f
                        },
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "tabScale_${tab.name}"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) activeColor else inactiveColor,
                        animationSpec = tween(180),
                        label = "tabTint_${tab.name}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .scale(tabScale)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (selected) activeColor else Color.Transparent)
                        )
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tint
                        )
                    }
                }
            }
        }
    }
}

/**
 * Architectural Labyrinth-Arrow Backdrop for Main & Splash screens:
 * - In Dark Mode: rich midnight obsidian-sapphire gradient with soft radial aurora glow
 *   and refined puzzle-track line-art watermarks.
 * - In Light Mode: crisp alabaster-sky wash with subtle precision labyrinth arrow tracks.
 */
@Composable
fun EmbossedArrowsBackground(modifier: Modifier = Modifier) {
    val colors = LocalArrowColors.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        if (colors.isDark) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060B15),
                        Color(0xFF0A1324),
                        Color(0xFF070D19)
                    )
                )
            )
            // Soft sapphire aurora glow behind center hero
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1D4ED8).copy(alpha = 0.16f),
                        Color(0xFF0EA5E9).copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.44f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.5f, h * 0.44f)
            )
        } else {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF9FBFF),
                        Color(0xFFF1F6FF),
                        Color(0xFFF7FAFF)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3B82F6).copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.5f, h * 0.45f)
            )
        }

        val trackColor = if (colors.isDark) {
            Color(0xFF389BFF).copy(alpha = 0.11f)
        } else {
            Color(0xFF1E40AF).copy(alpha = 0.065f)
        }
        val accentTrackColor = if (colors.isDark) {
            Color(0xFF60A5FA).copy(alpha = 0.16f)
        } else {
            Color(0xFF2582FF).copy(alpha = 0.095f)
        }
        val dotColor = if (colors.isDark) {
            Color(0xFF334E7B).copy(alpha = 0.24f)
        } else {
            Color(0xFF94A3B8).copy(alpha = 0.18f)
        }

        // Subtle decorative grid constellation dots
        val step = w / 9f
        for (r in 1..13) {
            for (c in 1..8) {
                val y = r * step
                if (y < h * 0.92f) {
                    drawCircle(dotColor, radius = 2.1f, center = Offset(c * step, y))
                }
            }
        }

        // Architectural bent labyrinth-arrow tracks around perimeter
        drawWatermarkTrackArrow(
            points = listOf(
                Offset(w * 0.08f, h * 0.28f),
                Offset(w * 0.08f, h * 0.17f),
                Offset(w * 0.30f, h * 0.17f)
            ),
            color = trackColor,
            strokeW = w * 0.022f
        )
        drawWatermarkTrackArrow(
            points = listOf(
                Offset(w * 0.92f, h * 0.22f),
                Offset(w * 0.92f, h * 0.35f),
                Offset(w * 0.72f, h * 0.35f)
            ),
            color = accentTrackColor,
            strokeW = w * 0.022f
        )
        drawWatermarkTrackArrow(
            points = listOf(
                Offset(w * 0.10f, h * 0.62f),
                Offset(w * 0.28f, h * 0.62f),
                Offset(w * 0.28f, h * 0.74f)
            ),
            color = accentTrackColor,
            strokeW = w * 0.022f
        )
        drawWatermarkTrackArrow(
            points = listOf(
                Offset(w * 0.90f, h * 0.78f),
                Offset(w * 0.90f, h * 0.66f),
                Offset(w * 0.66f, h * 0.66f)
            ),
            color = trackColor,
            strokeW = w * 0.022f
        )
    }
}

private fun DrawScope.drawWatermarkTrackArrow(
    points: List<Offset>,
    color: Color,
    strokeW: Float
) {
    if (points.size < 3) return
    val p0 = points[0]
    val p1 = points[1]
    val p2 = points[2]
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Crisp chevron arrowhead at p2
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val px = -uy
    val py = ux
    val headSize = strokeW * 1.65f
    val head = Path().apply {
        moveTo(p2.x - ux * headSize + px * headSize * 0.85f, p2.y - uy * headSize + py * headSize * 0.85f)
        lineTo(p2.x + ux * strokeW * 0.45f, p2.y + uy * strokeW * 0.45f)
        lineTo(p2.x - ux * headSize - px * headSize * 0.85f, p2.y - uy * headSize - py * headSize * 0.85f)
    }
    drawPath(
        path = head,
        color = color,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
