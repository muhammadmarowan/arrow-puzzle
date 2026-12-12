package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Star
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
 * Screen 2: Main Home Tab matching the reference video:
 * - Soft embossed diagonal background arrows
 * - Floating sky-to-royal blue Daily Challenge card at top (Calendar star badge, date, Play pill)
 * - Centered bold "Arrow Puzzle" title (+ quick Levels pill)
 * - Large rounded blue CTA pill at bottom ("New Game" / "Continue" + "Level N")
 * - Bottom 3-tab bar (Main, Daily, Me)
 */
@Composable
fun HomeScreen(
    currentLevel: Int,
    hasSavedSession: Boolean,
    dailyCompletedToday: Boolean,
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
                // 1. Floating Blue Gradient Daily Challenge Card
                DailyHeroCard(
                    dateText = todayFormatted,
                    completed = dailyCompletedToday,
                    playLabel = strings.play,
                    onClick = { onPlayTodayDaily(today.toEpochDay()) }
                )

                // 2. Centered Brand Title + Quick Levels Map Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 33.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = if (colors.isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF283747)
                    )

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenLevelSelection),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = null,
                                tint = Color(0xFF2582FF),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${strings.levelsTitle} • Lv. $currentLevel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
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
    completed: Boolean,
    playLabel: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(100),
        label = "dailyCardScale"
    )

    Box(
        modifier = Modifier
            .width(210.dp)
            .scale(scale)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0xFF1582F8).copy(alpha = 0.35f),
                spotColor = Color(0xFF1582F8).copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF63B8FF), Color(0xFF1283F8))
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 22.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Golden Calendar-Star Badge
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(13.dp),
                color = Color(0xFFFFB81C),
                shadowElevation = 3.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xFFFFFDF7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (completed) Color(0xFF22C55E) else Color(0xFFFFB81C),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text = "DAILY CHALLENGE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.8.sp,
                    fontSize = 11.sp
                ),
                color = Color.White.copy(alpha = 0.78f)
            )

            Text(
                text = dateText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                color = Color.White
            )

            Spacer(Modifier.height(2.dp))

            // Translucent inner Play pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.24f)
            ) {
                Text(
                    text = if (completed) "Replay" else playLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp)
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
                    listOf(Color(0xFF2D88FF), Color(0xFF1F78F2))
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
                color = Color.White.copy(alpha = 0.80f)
            )
        }
    }
}
