package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * Redesigned Main Home Screen:
 * - Crisp status-bar-safe layout in both Light & Dark themes
 * - Redesigned Daily Challenge hero card (no green check tick, no "Replay" text — always sleek calendar crest, date, and clean "Play" CTA)
 * - Centered bold "Arrow Puzzle" title + Unlimited Levels pill
 * - Vibrant primary "New Game / Continue" button + Bottom 3-Tab Navigation
 */
@Composable
fun HomeScreen(
    currentLevel: Int,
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
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround
            ) {
                // 1. Redesigned Sleek Daily Challenge Hero Card
                DailyHeroCard(
                    dateText = todayFormatted,
                    playLabel = strings.play,
                    isDark = colors.isDark,
                    onClick = { onPlayTodayDaily(today.toEpochDay()) }
                )

                // 2. Centered Brand Title + Unlimited Levels Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = if (colors.isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF1E2D45)
                    )

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenLevelSelection),
                        shape = RoundedCornerShape(999.dp),
                        color = colors.pillSurface,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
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
                                text = "${strings.levelsTitle} • Lv. $currentLevel",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.pillContent
                            )
                        }
                    }
                }

                // 3. Large Primary Blue Pill Button ("New Game / Continue" + "Level N")
                PrimaryLevelLaunchButton(
                    topLabel = if (hasSavedSession) strings.continuePlaying else "New Game",
                    levelSubtitle = "Level $currentLevel",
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
private fun DailyHeroCard(
    dateText: String,
    playLabel: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(100),
        label = "dailyCardScale"
    )

    val gradientColors = if (isDark) {
        listOf(Color(0xFF2B7FFF), Color(0xFF0E56CC))
    } else {
        listOf(Color(0xFF5CB5FF), Color(0xFF147DF5))
    }

    Box(
        modifier = Modifier
            .width(216.dp)
            .scale(scale)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0xFF1582F8).copy(alpha = 0.36f),
                spotColor = Color(0xFF1582F8).copy(alpha = 0.36f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(colors = gradientColors))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Subtle decorative glass sheen circles inside the card
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.88f, size.height * 0.12f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.30f,
                center = Offset(size.width * 0.12f, size.height * 0.88f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Sleek Golden Calendar Crest Icon (clean & consistent — never turns into a green check)
            Surface(
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(15.dp),
                color = Color.White.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = Color(0xFFFFBE2E)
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

            Spacer(Modifier.height(2.dp))

            Text(
                text = "DAILY CHALLENGE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.0.sp,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White.copy(alpha = 0.82f)
            )

            Text(
                text = dateText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = Color.White
            )

            Spacer(Modifier.height(2.dp))

            // Crisp translucent Play CTA pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Text(
                    text = playLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1476F2),
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun PrimaryLevelLaunchButton(
    topLabel: String,
    levelSubtitle: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(100),
        label = "newGameScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .scale(scale)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(999.dp),
                ambientColor = Color(0xFF2582FF).copy(alpha = 0.4f),
                spotColor = Color(0xFF2582FF).copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF2E8AFF), Color(0xFF1B74F0))
                )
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
                color = Color.White.copy(alpha = 0.82f)
            )
        }
    }
}
