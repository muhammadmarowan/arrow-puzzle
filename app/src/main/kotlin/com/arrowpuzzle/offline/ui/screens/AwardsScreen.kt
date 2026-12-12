package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.data.DailyRecord
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AwardsScreen(
    dailyRecords: Map<Long, DailyRecord>,
    onBack: () -> Unit
) {
    val colors = LocalArrowColors.current
    val today = remember { LocalDate.now() }
    val months = remember(today) {
        (0L..5L).map { YearMonth.from(today).minusMonths(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (colors.isDark) MaterialTheme.colorScheme.background else Color(0xFFF2F4F8))
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StitchTopBar(title = "Awards", onBack = onBack)

        Text(
            text = "Complete Daily Challenges each month to unlock gleaming Monthly Trophy Cups.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText
        )

        months.forEach { ym ->
            val totalDays = ym.lengthOfMonth()
            val solvedDays = (1..totalDays).count { d ->
                dailyRecords[ym.atDay(d).toEpochDay()]?.completed == true
            }
            val earned = solvedDays >= totalDays
            val bronze = solvedDays >= 5
            val silver = solvedDays >= 15
            val mName = ym.month.getDisplayName(TextStyle.FULL, Locale.getDefault())

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        earned -> Color(0xFFFFF3C4)
                                        silver -> Color(0xFFE2E8F0)
                                        bronze -> Color(0xFFFFEDD5)
                                        else -> MaterialTheme.colorScheme.primaryContainer
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = when {
                                    earned -> Color(0xFFF59E0B)
                                    silver -> Color(0xFF64748B)
                                    bronze -> Color(0xFFD97706)
                                    else -> colors.secondaryText.copy(alpha = 0.45f)
                                },
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "$mName ${ym.year}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    earned -> "Gold Trophy Unlocked!"
                                    silver -> "Silver Tier • ${totalDays - solvedDays} left for Gold"
                                    bronze -> "Bronze Tier • Keep going!"
                                    else -> "$solvedDays of $totalDays days completed"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$solvedDays/$totalDays",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
