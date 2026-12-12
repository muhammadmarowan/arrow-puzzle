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
    val cardSurface: Color,
    val boardFrameBg: Color,
    val boardCanvasBg: Color,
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
    backgroundBottom = LightBlue,
    cardSurface = SurfaceWhite,
    boardFrameBg = Color(0x80EAF3FF),
    boardCanvasBg = SurfaceWhite,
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
    backgroundTop = DarkSurface,
    backgroundBottom = Color(0xFF0E233B),
    cardSurface = DarkSurfaceLow,
    boardFrameBg = DarkSurfaceContainer,
    boardCanvasBg = Color(0xFF102238),
    gridCellFill = Color(0xFF1C3554),
    gridCellBorder = Color(0xFF2B486B),
    arrowPrimary = DarkOnSurface,
    arrowSecondary = BrightBlue,
    brightAccent = Color(0xFF389BFF),
    secondaryText = DarkOnSurfaceVariant,
    outlineVariant = DarkOutlineVariant,
    success = SuccessGreen,
    successContainer = Color(0xFF133A22),
    onSuccessContainer = Color(0xFFA7F3C0),
    warning = WarningAmber,
    warningContainer = Color(0xFF3E2908),
    onWarningContainer = Color(0xFFFDE6B8),
    error = ErrorRed,
    errorText = Color(0xFFFCA5A5),
    errorContainer = Color(0xFF42171B),
    onErrorContainer = Color(0xFFFECACA)
)

private val BlueExtended = ArrowExtendedColors(
    isDark = false,
    backgroundTop = BlueCanvasSurface,
    backgroundBottom = Color(0xFFD4E7FF),
    cardSurface = BlueCanvasCard,
    boardFrameBg = Color(0xCCDCEBFF),
    boardCanvasBg = Color(0xFFF4F9FF),
    gridCellFill = Color(0xFFD7E8FF),
    gridCellBorder = Color(0xFFBDD8FC),
    arrowPrimary = PrimaryNavy,
    arrowSecondary = SecondaryBlue,
    brightAccent = BrightBlue,
    secondaryText = OnSurfaceVariant,
    outlineVariant = BlueCanvasOutline,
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

val LocalArrowColors = staticCompositionLocalOf { LightExtended }

private val LightScheme = lightColorScheme(
    primary = PrimaryNavy,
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
    onSurface = PrimaryNavy,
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
    primary = BrightBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = DarkSurfaceContainer,
    onPrimaryContainer = DarkOnSurface,
    secondary = Color(0xFF389BFF),
    onSecondary = Color(0xFF001A40),
    secondaryContainer = DarkSurfaceContainerHigh,
    onSecondaryContainer = DarkOnSurface,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceLow,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = Color(0xFF567396),
    outlineVariant = DarkOutlineVariant,
    error = ErrorRed,
    onError = SurfaceWhite,
    errorContainer = Color(0xFF42171B),
    onErrorContainer = Color(0xFFFECACA)
)

private val BlueScheme = lightColorScheme(
    primary = PrimaryNavy,
    onPrimary = SurfaceWhite,
    primaryContainer = BlueCanvasContainer,
    onPrimaryContainer = PrimaryNavy,
    secondary = SecondaryBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = Color(0xFFC5DEFF),
    onSecondaryContainer = OnSecondaryContainer,
    background = BlueCanvasSurface,
    onBackground = PrimaryNavy,
    surface = BlueCanvasCard,
    onSurface = PrimaryNavy,
    surfaceVariant = BlueCanvasContainer,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = BlueCanvasOutline,
    error = ErrorRed,
    onError = SurfaceWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

@Composable
fun ArrowPuzzleTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val scheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightScheme
        AppThemeMode.DARK -> DarkScheme
        AppThemeMode.BLUE -> BlueScheme
    }
    val extended = when (themeMode) {
        AppThemeMode.LIGHT -> LightExtended
        AppThemeMode.DARK -> DarkExtended
        AppThemeMode.BLUE -> BlueExtended
    }

    CompositionLocalProvider(LocalArrowColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = ArrowPuzzleTypography,
            content = content
        )
    }
}
