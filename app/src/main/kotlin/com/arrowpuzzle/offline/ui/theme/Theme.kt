package com.arrowpuzzle.offline.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.arrowpuzzle.offline.data.AppThemeMode

@Immutable
data class ArrowExtendedColors(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val groupedBackground: Color,
    val cardSurface: Color,
    val pillSurface: Color,
    val pillContent: Color,
    val boardFrameBg: Color,
    val boardCanvasBg: Color,
    val gridDotColor: Color,
    val gridCellFill: Color,
    val gridCellBorder: Color,
    val arrowPrimary: Color,
    val arrowSecondary: Color,
    val brightAccent: Color,
    val secondaryText: Color,
    val outlineVariant: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val error: Color,
    val errorText: Color,
    val errorContainer: Color,
    val onErrorContainer: Color
)

private val LightExtended = ArrowExtendedColors(
    isDark = false,
    backgroundTop = SurfaceWhite,
    backgroundBottom = Color(0xFFF2F7FF),
    groupedBackground = GroupedLightBg,
    cardSurface = SurfaceWhite,
    pillSurface = Color(0xFFF1F5FB),
    pillContent = Color(0xFF334155),
    boardFrameBg = Color(0x80EAF3FF),
    boardCanvasBg = SurfaceWhite,
    gridDotColor = Color(0xFFCBD5E4),
    gridCellFill = Color(0xB3EAF3FF),
    gridCellBorder = Color(0x80D3E4FE),
    arrowPrimary = PrimaryNavy,
    arrowSecondary = BrightBlue,
    brightAccent = BrightBlue,
    secondaryText = SecondaryText,
    outlineVariant = OutlineVariant,
    success = SuccessGreen,
    successContainer = SuccessContainer,
    onSuccessContainer = OnSuccessContainer,
    warning = WarningAmber,
    warningContainer = WarningContainer,
    onWarningContainer = OnWarningContainer,
    error = ErrorRed,
    errorText = ErrorText,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

private val DarkExtended = ArrowExtendedColors(
    isDark = true,
    backgroundTop = DarkBackground,
    backgroundBottom = Color(0xFF0C1424),
    groupedBackground = DarkGroupedBg,
    cardSurface = DarkCardSurface,
    pillSurface = DarkPillSurface,
    pillContent = Color(0xFFD8E6FA),
    boardFrameBg = DarkElevatedSurface,
    boardCanvasBg = DarkBackground,
    gridDotColor = DarkGridDot,
    gridCellFill = Color(0xFF17253D),
    gridCellBorder = DarkOutline,
    arrowPrimary = DarkArrowStationary,
    arrowSecondary = DarkArrowActive,
    brightAccent = DarkArrowActive,
    secondaryText = DarkSecondaryText,
    outlineVariant = DarkOutline,
    success = Color(0xFF22C55E),
    successContainer = Color(0xFF0F2E1D),
    onSuccessContainer = Color(0xFF86EFAC),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF332309),
    onWarningContainer = Color(0xFFFDE68A),
    error = Color(0xFFFF4D6A),
    errorText = Color(0xFFFDA4AF),
    errorContainer = Color(0xFF38121D),
    onErrorContainer = Color(0xFFFECDD3)
)

val LocalArrowColors = staticCompositionLocalOf { LightExtended }

private val LightScheme = lightColorScheme(
    primary = BrightBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = LightBlue,
    onPrimaryContainer = PrimaryNavy,
    secondary = SecondaryBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    background = SurfaceWhite,
    onBackground = PrimaryNavy,
    surface = SurfaceWhite,
    onSurface = Color(0xFF12203A),
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = ErrorRed,
    onError = SurfaceWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

private val DarkScheme = darkColorScheme(
    primary = DarkArrowActive,
    onPrimary = SurfaceWhite,
    primaryContainer = DarkElevatedSurface,
    onPrimaryContainer = DarkOnSurface,
    secondary = DarkArrowActive,
    onSecondary = Color(0xFF041326),
    secondaryContainer = DarkPillSurface,
    onSecondaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkCardSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkElevatedSurface,
    onSurfaceVariant = DarkSecondaryText,
    outline = Color(0xFF475E82),
    outlineVariant = DarkOutline,
    error = Color(0xFFFF4D6A),
    onError = SurfaceWhite,
    errorContainer = Color(0xFF38121D),
    onErrorContainer = Color(0xFFFECDD3)
)

@Composable
fun ArrowPuzzleTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val scheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightScheme
        AppThemeMode.DARK -> DarkScheme
    }
    val extended = when (themeMode) {
        AppThemeMode.LIGHT -> LightExtended
        AppThemeMode.DARK -> DarkExtended
    }

    CompositionLocalProvider(LocalArrowColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = ArrowPuzzleTypography,
            content = content
        )
    }
}
