package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GridView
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.ui.components.BottomTabNavigationBar
import com.arrowpuzzle.offline.ui.components.EmbossedArrowsBackground
import com.arrowpuzzle.offline.ui.components.MainBottomTab
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Classic Main Home Screen (Restored to the clean original layout & elevated professionally):
 * - Soft embossed diagonal arrows backdrop
 * - Centered sculpted vertical Daily Challenge card at top (golden calendar crest, date, crisp Play pill)
 * - Clean centered "Arrow Puzzle" brand typography + interactive Levels pill
 * - Tactile primary blue launch button ("Continue / Play" + "Level N") + 3-Tab Bottom Navigation
 */
@Composable
fun HomeScreen(
    currentLevel: Int,
    @Suppress("UNUSED_PARAMETER") solvedCount: Int = 0,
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
    val todayFormatted = remember(today) {
        today.format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault()))
    }

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entranceAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "homeEntranceAlpha"
    )
    val entranceOffset by animateFloatAsState(
        targetValue = if (entered) 0f else 18f,
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "homeEntranceOffset"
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
                    .padding(horizontal = 28.dp, vertical = 20.dp)
                    .graphicsLayer {
                        alpha = entranceAlpha
                        translationY = entranceOffset
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround
            ) {
                // 1. Classic Centered Vertical Daily Challenge Hero Card (Polished Pro Edition)
                ClassicDailyHeroCard(
                    dateText = todayFormatted,
                    playLabel = strings.play,
                    isDark = colors.isDark,
                    onClick = { onPlayTodayDaily(today.toEpochDay()) }
                )

                // 2. Clean Minimalist Centered Brand Title + Levels Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp
                        ),
                        color = if (colors.isDark) Color(0xFFF2F7FF) else Color(0xFF192841)
                    )

                    LevelQuickPill(
                        label = "${strings.levelsTitle} • Lv. $currentLevel",
                        onClick = onOpenLevelSelection
                    )
                }

                // 3. Large Primary Blue Pill Button ("Continue / New Game" + "Level N")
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
private fun ClassicDailyHeroCard(
    dateText: String,
    playLabel: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dailyCardScale"
    )

    val gradientColors = if (isDark) {
        listOf(Color(0xFF338BFF), Color(0xFF1664DC), Color(0xFF104EB3))
    } else {
        listOf(Color(0xFF63BAFF), Color(0xFF2386FA), Color(0xFF136CE6))
    }

    Box(
        modifier = Modifier
            .width(222.dp)
            .scale(scale)
            .shadow(
                elevation = if (isDark) 12.dp else 16.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = Color(0xFF1582F8).copy(alpha = 0.36f),
                spotColor = Color(0xFF1582F8).copy(alpha = 0.36f)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.verticalGradient(colors = gradientColors))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (isDark) 0.22f else 0.30f),
                shape = RoundedCornerShape(26.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Soft glass light arcs inside card
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = size.width * 0.46f,
                center = Offset(size.width * 0.88f, size.height * 0.10f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.10f, size.height * 0.90f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Golden Calendar Medallion
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = CircleShape,
                        color = Color(0xFFFFC130)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFF422006),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(1.dp))

            Text(
                text = "DAILY CHALLENGE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.1.sp,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White.copy(alpha = 0.86f)
            )

            Text(
                text = dateText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                ),
                color = Color.White
            )

            Spacer(Modifier.height(2.dp))

            // Crisp White Play Pill CTA
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Text(
                    text = playLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF136FE8),
                    modifier = Modifier.padding(horizontal = 36.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun LevelQuickPill(
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "levelQuickPillScale"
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
        color = colors.pillSurface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GridView,
                contentDescription = null,
                tint = colors.brightAccent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.pillContent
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
            .shadow(
                elevation = if (isDark) 10.dp else 14.dp,
                shape = RoundedCornerShape(999.dp),
                ambientColor = Color(0xFF2582FF).copy(alpha = 0.38f),
                spotColor = Color(0xFF2582FF).copy(alpha = 0.38f)
            )
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF338FFF), Color(0xFF1870EC))
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (isDark) 0.20f else 0.15f),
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
                color = Color.White.copy(alpha = 0.84f)
            )
        }
    }
}
