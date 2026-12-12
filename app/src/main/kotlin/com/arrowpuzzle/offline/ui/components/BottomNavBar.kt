package com.arrowpuzzle.offline.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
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
    val activeColor = Color(0xFF2582FF)
    val inactiveColor = if (colors.isDark) Color(0xFF8CA2C0) else Color(0xFF8A94A6)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.cardSurface,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 0.8.dp,
                color = colors.outlineVariant.copy(alpha = 0.6f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainBottomTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = if (selected) activeColor else inactiveColor,
                            modifier = Modifier.size(25.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) activeColor else inactiveColor
                        )
                    }
                }
            }
        }
    }
}

/**
 * Soft embossed 3D-like large diagonal background arrows matching the Splash & Main screens in the video.
 */
@Composable
fun EmbossedArrowsBackground(modifier: Modifier = Modifier) {
    val colors = LocalArrowColors.current
    Canvas(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val fillCol = if (colors.isDark) {
            Color(0xFF132945).copy(alpha = 0.55f)
        } else {
            Color(0xFFF3F6FB)
        }
        val shadowCol = if (colors.isDark) {
            Color(0xFF071322).copy(alpha = 0.45f)
        } else {
            Color(0xFFE7EEF8)
        }

        val w = size.width
        val h = size.height

        drawSoftBigArrow(
            center = Offset(w * 0.44f, h * 0.13f),
            angleDeg = 32f,
            scale = w * 0.62f,
            fill = fillCol,
            edge = shadowCol
        )
        drawSoftBigArrow(
            center = Offset(w * 0.36f, h * 0.31f),
            angleDeg = 148f,
            scale = w * 0.64f,
            fill = fillCol,
            edge = shadowCol
        )
        drawSoftBigArrow(
            center = Offset(w * 0.62f, h * 0.72f),
            angleDeg = -148f,
            scale = w * 0.66f,
            fill = fillCol,
            edge = shadowCol
        )
        drawSoftBigArrow(
            center = Offset(w * 0.68f, h * 0.91f),
            angleDeg = -148f,
            scale = w * 0.62f,
            fill = fillCol,
            edge = shadowCol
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
            style = Stroke(width = scale * 0.03f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
