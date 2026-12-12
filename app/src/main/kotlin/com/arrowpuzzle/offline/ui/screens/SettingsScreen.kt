package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.BuildConfig
import com.arrowpuzzle.offline.data.AppLanguage
import com.arrowpuzzle.offline.data.UserSettings
import com.arrowpuzzle.offline.ui.components.SettingToggleRow
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

/** Screen 10: Settings Screen matching Stitch design with live Language & Privacy dialogs. */
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onOpenThemeSelection: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenHowToPlay: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        StitchTopBar(
            title = strings.settingsTitle,
            onBack = onBack
        )

        // Audio & Feedback
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader("AUDIO & FEEDBACK")
            SettingToggleRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                label = strings.sound,
                checked = settings.soundEnabled,
                onCheckedChange = onToggleSound
            )
            SettingToggleRow(
                icon = Icons.Rounded.Vibration,
                label = strings.vibration,
                checked = settings.vibrationEnabled,
                onCheckedChange = onToggleVibration
            )
            SettingToggleRow(
                icon = Icons.Rounded.MusicNote,
                label = strings.music,
                checked = settings.musicEnabled,
                onCheckedChange = onToggleMusic
            )
        }

        // Preferences
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader("PREFERENCES")
            SettingsLinkRow(
                icon = Icons.Rounded.Palette,
                label = strings.theme,
                trailingText = settings.themeMode.title.removeSuffix(" Theme"),
                onClick = onOpenThemeSelection
            )
            SettingsLinkRow(
                icon = Icons.Rounded.Language,
                label = strings.language,
                trailingText = settings.language.displayName,
                onClick = { showLanguageDialog = true }
            )
            SettingsLinkRow(
                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                label = strings.howToPlayTitle,
                trailingText = null,
                onClick = onOpenHowToPlay
            )
        }

        // Information
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader("INFORMATION")
            SettingsLinkRow(
                icon = Icons.Rounded.Shield,
                label = strings.privacyPolicy,
                trailingText = null,
                onClick = { showPrivacyDialog = true }
            )
            SettingsLinkRow(
                icon = Icons.Rounded.Info,
                label = strings.aboutGameTitle,
                trailingText = "v${BuildConfig.VERSION_NAME}",
                onClick = onOpenAbout
            )
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = strings.language,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == settings.language
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else colors.cardSurface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) colors.brightAccent else colors.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lang.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (selected) colors.brightAccent else colors.secondaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = strings.privacyPolicy,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Arrow Puzzle operates 100% offline.\n\n" +
                        "• Zero internet permission requested.\n" +
                        "• Zero advertisements, trackers, or analytics SDKs.\n" +
                        "• Zero account login or cloud telemetry.\n\n" +
                        "All game progress, scores, statistics, and preferences are stored strictly on your device in local storage.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsLinkRow(
    icon: ImageVector,
    label: String,
    trailingText: String?,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.secondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
