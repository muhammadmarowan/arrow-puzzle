package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.ui.components.BottomTabNavigationBar
import com.arrowpuzzle.offline.ui.components.MainBottomTab
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

/**
 * Me Tab matching the reference video (grouped white rounded cards on soft #F2F4F8 surface):
 * - Awards
 * - Achievements (& Statistics)
 * - Settings
 * - Levels / Help / About Game / Privacy Rights & Offline Guarantees
 */
@Composable
fun MeScreen(
    onOpenAwards: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit,
    onSelectBottomTab: (MainBottomTab) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current
    val groupedBg = if (colors.isDark) MaterialTheme.colorScheme.background else Color(0xFFF2F4F8)

    var showPrivacyRights by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(groupedBg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // White Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.cardSurface,
            shadowElevation = 0.5.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Me",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Awards Hero Row
            LargeBadgeCard(
                circleBg = Color(0xFFE1EFFFE).let { Color(0xFFE3F0FF) },
                iconTint = Color(0xFFF59E0B),
                icon = Icons.Rounded.EmojiEvents,
                title = "Awards",
                onClick = onOpenAwards
            )

            // 2. Achievements Hero Row
            LargeBadgeCard(
                circleBg = Color(0xFFEEFBE6),
                iconTint = Color(0xFF84CC16),
                icon = Icons.Rounded.SportsEsports,
                title = "Achievements",
                onClick = onOpenAchievements
            )

            Spacer(Modifier.height(2.dp))

            // 3. Settings Single Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSurface
            ) {
                SquircleMenuRow(
                    iconBg = Color(0xFF2B82F6),
                    icon = Icons.Rounded.Settings,
                    title = strings.settingsTitle,
                    onClick = onOpenSettings
                )
            }

            // 4. Grouped Info & Navigation Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSurface
            ) {
                Column {
                    SquircleMenuRow(
                        iconBg = Color(0xFF6366F1),
                        icon = Icons.Rounded.GridView,
                        title = strings.levelSelection,
                        onClick = onOpenLevels
                    )
                    MenuDivider()
                    SquircleMenuRow(
                        iconBg = Color(0xFF22C55E),
                        icon = Icons.AutoMirrored.Rounded.Help,
                        title = "Help",
                        onClick = onOpenHelp
                    )
                    MenuDivider()
                    SquircleMenuRow(
                        iconBg = Color(0xFF2B82F6),
                        icon = Icons.Rounded.Info,
                        title = strings.aboutGameTitle,
                        onClick = onOpenAbout
                    )
                    MenuDivider()
                    SquircleMenuRow(
                        iconBg = Color(0xFF7C3AED),
                        icon = Icons.Rounded.PrivacyTip,
                        title = "Privacy Rights",
                        onClick = { showPrivacyRights = true }
                    )
                    MenuDivider()
                    SquircleMenuRow(
                        iconBg = Color(0xFF06B6D4),
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Offline & Ad-Free Guarantee",
                        showChevron = false,
                        trailingBadge = "Active",
                        onClick = { showPrivacyRights = true }
                    )
                }
            }
        }

        BottomTabNavigationBar(
            selectedTab = MainBottomTab.ME,
            onSelectTab = onSelectBottomTab
        )
    }

    if (showPrivacyRights) {
        AlertDialog(
            onDismissRequest = { showPrivacyRights = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = "100% Offline & Private",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Arrow Puzzle requests zero internet permissions and includes zero advertising, analytics, or tracking SDKs.\n\n" +
                        "All puzzle levels, daily challenges, awards, achievements, and settings live strictly on your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyRights = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun LargeBadgeCard(
    circleBg: Color,
    iconTint: Color,
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(circleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.secondaryText.copy(alpha = 0.6f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SquircleMenuRow(
    iconBg: Color,
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    showChevron: Boolean = true,
    trailingBadge: String? = null
) {
    val colors = LocalArrowColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (trailingBadge != null) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.successContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.onSuccessContainer,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSuccessContainer
                    )
                }
            }
        } else if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.secondaryText.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MenuDivider() {
    val colors = LocalArrowColors.current
    HorizontalDivider(
        modifier = Modifier.padding(start = 62.dp),
        thickness = 0.6.dp,
        color = colors.outlineVariant.copy(alpha = 0.55f)
    )
}
