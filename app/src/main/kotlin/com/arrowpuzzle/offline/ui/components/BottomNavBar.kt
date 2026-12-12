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
import androidx.compose.ui.graphics.drawscope.rotate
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
 * Classic minimalist embossed diagonal arrows backdrop matching the original reference game design,
 * refined for both Light Mode and Dark Mode.
 */
@Composable
fun EmbossedArrowsBackground(modifier: Modifier = Modifier) {
    val colors = LocalArrowColors.current
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val w = size.width
        val h = size.height

        if (colors.isDark) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080D18),
                        Color(0xFF0A1120),
                        Color(0xFF080D18)
                    )
                )
            )
        }

        val fillCol = if (colors.isDark) {
            Color(0xFF0E182B)
        } else {
            Color(0xFFF4F7FC)
        }
        val edgeCol = if (colors.isDark) {
            Color(0xFF162540).copy(alpha = 0.75f)
        } else {
            Color(0xFFE9F0FA)
        }

        drawSoftBigArrow(
            center = Offset(w * 0.44f, h * 0.13f),
            angleDeg = 32f,
            scale = w * 0.62f,
            fill = fillCol,
            edge = edgeCol
        )
        drawSoftBigArrow(
            center = Offset(w * 0.36f, h * 0.31f),
            angleDeg = 148f,
            scale = w * 0.64f,
            fill = fillCol,
            edge = edgeCol
        )
        drawSoftBigArrow(
            center = Offset(w * 0.62f, h * 0.72f),
            angleDeg = -148f,
            scale = w * 0.66f,
            fill = fillCol,
            edge = edgeCol
        )
        drawSoftBigArrow(
            center = Offset(w * 0.68f, h * 0.91f),
            angleDeg = -148f,
            scale = w * 0.62f,
            fill = fillCol,
            edge = edgeCol
        )
    }
}

private fun DrawScope.drawSoftBigArrow(
    center: Offset,
    angleDeg: Float,
    scale: Float,
    fill: Color,
    edge: Color
) {
    rotate(degrees = angleDeg, pivot = center) {
        val shaftW = scale * 0.24f
        val shaftL = scale * 0.55f
        val headW = scale * 0.58f
        val headL = scale * 0.46f

        val p = Path().apply {
            moveTo(center.x - shaftL, center.y - shaftW * 0.5f)
            lineTo(center.x + shaftL * 0.1f, center.y - shaftW * 0.5f)
            lineTo(center.x + shaftL * 0.1f, center.y - headW * 0.5f)
            lineTo(center.x + shaftL * 0.1f + headL, center.y)
            lineTo(center.x + shaftL * 0.1f, center.y + headW * 0.5f)
            lineTo(center.x + shaftL * 0.1f, center.y + shaftW * 0.5f)
            lineTo(center.x - shaftL, center.y + shaftW * 0.5f)
            close()
        }
        drawPath(p, color = fill)
        drawPath(
            p,
            color = edge,
            style = Stroke(width = scale * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
