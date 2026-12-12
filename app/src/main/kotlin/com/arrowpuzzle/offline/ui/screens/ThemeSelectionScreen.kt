package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.data.AppThemeMode
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.components.TactilePrimaryButton
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.BrightBlue
import com.arrowpuzzle.offline.ui.theme.DarkOnSurface
import com.arrowpuzzle.offline.ui.theme.DarkSurface
import com.arrowpuzzle.offline.ui.theme.DarkSurfaceContainer
import com.arrowpuzzle.offline.ui.theme.LightBlue
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import com.arrowpuzzle.offline.ui.theme.OutlineVariant
import com.arrowpuzzle.offline.ui.theme.PrimaryNavy
import com.arrowpuzzle.offline.ui.theme.SecondaryBlue
import com.arrowpuzzle.offline.ui.theme.SurfaceWhite

/** Screen 13: Theme Selection Screen matching Stitch live-preview card design. */
@Composable
fun ThemeSelectionScreen(
    currentTheme: AppThemeMode,
    onBack: () -> Unit,
    onApplyTheme: (AppThemeMode) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current
    var selected by remember(currentTheme) { mutableStateOf(currentTheme) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        StitchTopBar(
            title = strings.boardThemeTitle,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppThemeMode.entries.forEach { mode ->
                val isSelected = mode == selected
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { selected = mode },
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) colors.brightAccent else colors.outlineVariant
                    ),
                    shadowElevation = if (isSelected) 4.dp else 0.dp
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
                            ThemePreviewSwatch(mode)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryText
                                )
                            }
                        }
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) colors.brightAccent else colors.secondaryText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        TactilePrimaryButton(
            onClick = { onApplyTheme(selected) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.applyTheme, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun ThemePreviewSwatch(mode: AppThemeMode) {
    val bg: Color
    val border: Color
    val bar1: Color
    val bar2: Color
    val bar3: Color
    when (mode) {
        AppThemeMode.LIGHT -> {
            bg = SurfaceWhite
            border = OutlineVariant
            bar1 = PrimaryNavy
            bar2 = BrightBlue
            bar3 = PrimaryNavy
        }
        AppThemeMode.DARK -> {
            bg = DarkSurface
            border = DarkSurfaceContainer
            bar1 = BrightBlue
            bar2 = DarkOnSurface
            bar3 = BrightBlue
        }
        AppThemeMode.BLUE -> {
            bg = LightBlue
            border = OutlineVariant
            bar1 = PrimaryNavy
            bar2 = SecondaryBlue
            bar3 = BrightBlue
        }
    }

    Surface(
        modifier = Modifier.size(64.dp),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(bar1)
            )
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(9.dp)
                    .align(Alignment.End)
                    .clip(RoundedCornerShape(999.dp))
                    .background(bar2)
            )
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(bar3)
            )
        }
    }
}
