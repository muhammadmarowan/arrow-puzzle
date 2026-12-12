package com.arrowpuzzle.offline.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arrowpuzzle.offline.data.AppThemeMode
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.i18n.stringsFor
import com.arrowpuzzle.offline.ui.screens.AboutGameScreen
import com.arrowpuzzle.offline.ui.screens.DailyChallengeScreen
import com.arrowpuzzle.offline.ui.screens.ExitConfirmationDialog
import com.arrowpuzzle.offline.ui.screens.GameOverScreen
import com.arrowpuzzle.offline.ui.screens.GameplayScreen
import com.arrowpuzzle.offline.ui.screens.HintScreen
import com.arrowpuzzle.offline.ui.screens.HomeScreen
import com.arrowpuzzle.offline.ui.screens.HowToPlayScreen
import com.arrowpuzzle.offline.ui.screens.LevelCompleteScreen
import com.arrowpuzzle.offline.ui.screens.LevelSelectionScreen
import com.arrowpuzzle.offline.ui.screens.MeScreen
import com.arrowpuzzle.offline.ui.screens.PauseOverlay
import com.arrowpuzzle.offline.ui.screens.SettingsScreen
import com.arrowpuzzle.offline.ui.screens.SplashScreen
import com.arrowpuzzle.offline.ui.screens.StatisticsScreen
import com.arrowpuzzle.offline.ui.screens.ThemeSelectionScreen
import com.arrowpuzzle.offline.ui.theme.ArrowPuzzleTheme

private fun routeDepthOrder(route: AppRoute): Int = when (route) {
    AppRoute.SPLASH -> 0
    AppRoute.HOME -> 1
    AppRoute.DAILY_CHALLENGE -> 2
    AppRoute.ME -> 3
    AppRoute.LEVEL_SELECTION,
    AppRoute.STATISTICS,
    AppRoute.SETTINGS,
    AppRoute.HOW_TO_PLAY,
    AppRoute.ABOUT_GAME,
    AppRoute.GAMEPLAY -> 10
    AppRoute.THEME_SELECTION,
    AppRoute.HINT,
    AppRoute.LEVEL_COMPLETE,
    AppRoute.GAME_OVER -> 20
}

@Composable
fun ArrowPuzzleApp(
    viewModel: AppViewModel,
    onExitApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(state.settings.language)
    val isDarkTheme = state.settings.themeMode == AppThemeMode.DARK
    val isBlueTopBannerRoute = state.route == AppRoute.DAILY_CHALLENGE

    // Keep Window DecorView background & status/navigation bar contrast synced to eliminate any dark-mode white flash
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.decorView.setBackgroundColor(
                if (isDarkTheme) android.graphics.Color.parseColor("#080D18")
                else android.graphics.Color.WHITE
            )
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDarkTheme && !isBlueTopBannerRoute
            insetsController.isAppearanceLightNavigationBars = !isDarkTheme
        }
    }

    BackHandler(enabled = state.route != AppRoute.SPLASH) {
        viewModel.navigateBack()
    }

    ArrowPuzzleTheme(themeMode = state.settings.themeMode) {
        CompositionLocalProvider(LocalAppStrings provides strings) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AnimatedContent(
                    targetState = state.route,
                    transitionSpec = {
                        val fromDepth = routeDepthOrder(initialState)
                        val toDepth = routeDepthOrder(targetState)
                        when {
                            initialState == AppRoute.SPLASH -> {
                                fadeIn(tween(240, easing = FastOutSlowInEasing)) togetherWith
                                    fadeOut(tween(180))
                            }
                            fromDepth in 1..3 && toDepth in 1..3 -> {
                                // Smooth lateral tab glide between Main, Daily, and Me
                                val dir = if (toDepth >= fromDepth) 1 else -1
                                (slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { (it / 12) * dir } +
                                    fadeIn(tween(200))) togetherWith
                                    (slideOutHorizontally(tween(190, easing = FastOutSlowInEasing)) { (-it / 14) * dir } +
                                        fadeOut(tween(150)))
                            }
                            toDepth > fromDepth -> {
                                // Forward push into section / gameplay
                                (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 9 } +
                                    scaleIn(initialScale = 0.965f, animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                                    fadeIn(tween(200))) togetherWith
                                    (slideOutHorizontally(tween(210, easing = FastOutSlowInEasing)) { -it / 18 } +
                                        fadeOut(tween(170)))
                            }
                            else -> {
                                // Pop back to parent screen
                                (slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 16 } +
                                    fadeIn(tween(190))) togetherWith
                                    (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 9 } +
                                        scaleOut(targetScale = 0.97f, animationSpec = tween(210)) +
                                        fadeOut(tween(160)))
                            }
                        }
                    },
                    label = "routeTransition"
                ) { route ->
                    when (route) {
                        AppRoute.SPLASH -> SplashScreen(
                            onFinished = viewModel::onSplashFinished
                        )

                        AppRoute.HOME -> HomeScreen(
                            currentLevel = state.settings.highestUnlockedLevel,
                            solvedCount = state.levelRecords.size,
                            hasSavedSession = state.hasSavedSession,
                            onContinuePlaying = viewModel::continuePlaying,
                            onPlayFresh = { viewModel.startLevel(state.settings.highestUnlockedLevel) },
                            onPlayTodayDaily = viewModel::startDailyChallenge,
                            onOpenLevelSelection = { viewModel.navigateTo(AppRoute.LEVEL_SELECTION) },
                            onSelectBottomTab = viewModel::selectBottomTab
                        )

                        AppRoute.DAILY_CHALLENGE -> DailyChallengeScreen(
                            dailyRecords = state.dailyRecords,
                            onPlayDate = viewModel::startDailyChallenge,
                            onSelectBottomTab = viewModel::selectBottomTab
                        )

                        AppRoute.ME -> MeScreen(
                            stats = state.stats,
                            onOpenAchievements = { viewModel.navigateTo(AppRoute.STATISTICS) },
                            onOpenSettings = { viewModel.navigateTo(AppRoute.SETTINGS) },
                            onOpenLevels = { viewModel.navigateTo(AppRoute.LEVEL_SELECTION) },
                            onOpenHelp = { viewModel.navigateTo(AppRoute.HOW_TO_PLAY) },
                            onOpenAbout = { viewModel.navigateTo(AppRoute.ABOUT_GAME) },
                            onSelectBottomTab = viewModel::selectBottomTab
                        )

                        AppRoute.GAMEPLAY -> {
                            val session = state.session
                            if (session != null) {
                                GameplayScreen(
                                    session = session,
                                    hintsAvailable = state.settings.hintsAvailable,
                                    onBack = viewModel::goHome,
                                    onPause = viewModel::pauseGame,
                                    onArrowTapped = viewModel::onArrowTapped,
                                    onQuickUseHint = viewModel::quickOrSheetHint,
                                    onUndo = viewModel::undoMove,
                                    onRestart = viewModel::restartCurrentLevel
                                )
                            }
                        }

                        AppRoute.LEVEL_COMPLETE -> {
                            val session = state.session
                            if (session != null) {
                                LevelCompleteScreen(
                                    session = session,
                                    onNextLevel = viewModel::nextLevelAfterComplete,
                                    onHome = viewModel::goHome
                                )
                            }
                        }

                        AppRoute.GAME_OVER -> {
                            val session = state.session
                            if (session != null) {
                                GameOverScreen(
                                    session = session,
                                    onRetry = viewModel::restartCurrentLevel,
                                    onRestartLevel = viewModel::restartCurrentLevel,
                                    onHome = viewModel::goHome
                                )
                            }
                        }

                        AppRoute.LEVEL_SELECTION -> LevelSelectionScreen(
                            highestUnlockedLevel = state.settings.highestUnlockedLevel,
                            levelRecords = state.levelRecords,
                            onBack = viewModel::navigateBack,
                            onSelectLevel = viewModel::startLevel
                        )

                        AppRoute.STATISTICS -> StatisticsScreen(
                            stats = state.stats,
                            levelRecords = state.levelRecords,
                            onBack = viewModel::navigateBack
                        )

                        AppRoute.SETTINGS -> SettingsScreen(
                            settings = state.settings,
                            onBack = viewModel::navigateBack,
                            onToggleSound = viewModel::toggleSound,
                            onToggleVibration = viewModel::toggleVibration,
                            onOpenThemeSelection = { viewModel.navigateTo(AppRoute.THEME_SELECTION) },
                            onSelectLanguage = viewModel::selectLanguage
                        )

                        AppRoute.HOW_TO_PLAY -> HowToPlayScreen(
                            onBack = viewModel::navigateBack,
                            onGotIt = viewModel::completeHowToPlay
                        )

                        AppRoute.HINT -> {
                            val session = state.session
                            if (session != null) {
                                HintScreen(
                                    session = session,
                                    hintsAvailable = state.settings.hintsAvailable,
                                    onClose = viewModel::closeHintScreen,
                                    onConfirmUseHint = viewModel::confirmUseHint
                                )
                            }
                        }

                        AppRoute.THEME_SELECTION -> ThemeSelectionScreen(
                            currentTheme = state.settings.themeMode,
                            onBack = viewModel::navigateBack,
                            onApplyTheme = viewModel::applyTheme
                        )

                        AppRoute.ABOUT_GAME -> AboutGameScreen(
                            onBack = viewModel::navigateBack
                        )
                    }
                }

                if (state.showPauseOverlay && state.session != null && state.route == AppRoute.GAMEPLAY) {
                    PauseOverlay(
                        session = state.session!!,
                        onResume = viewModel::resumeGame,
                        onRestart = viewModel::restartCurrentLevel,
                        onSettings = viewModel::openSettingsFromPause,
                        onHome = viewModel::goHome
                    )
                }

                if (state.showExitDialog && state.route == AppRoute.HOME) {
                    ExitConfirmationDialog(
                        onStay = viewModel::dismissExitDialog,
                        onConfirmExit = onExitApp
                    )
                }
            }
        }
    }
}
