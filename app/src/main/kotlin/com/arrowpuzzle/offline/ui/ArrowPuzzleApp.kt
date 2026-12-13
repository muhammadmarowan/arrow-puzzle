package com.arrowpuzzle.offline.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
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

@Composable
fun ArrowPuzzleApp(
    viewModel: AppViewModel,
    onExitApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(state.settings.language)
    val isDarkTheme = state.settings.themeMode == AppThemeMode.DARK
    val isBlueTopBannerRoute = state.route == AppRoute.DAILY_CHALLENGE

    // Sync Window DecorView background & status/navigation bar contrast (zero dark-mode flash)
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
                // Instantaneous, crisp route switching with zero full-screen sliding animations
                when (state.route) {
                    AppRoute.SPLASH -> SplashScreen(
                        onFinished = viewModel::onSplashFinished
                    )

                    AppRoute.HOME -> {
                        val todayEpoch = java.time.LocalDate.now().toEpochDay()
                        val todayCompleted = state.dailyRecords[todayEpoch]?.completed == true
                        HomeScreen(
                            currentLevel = state.settings.highestUnlockedLevel,
                            hasSavedSession = state.hasSavedSession,
                            todayDailyProgress = if (todayCompleted) 1f else state.todayDailyProgress,
                            todayDailyCompleted = todayCompleted,
                            onContinuePlaying = viewModel::continuePlaying,
                            onPlayFresh = { viewModel.startLevel(state.settings.highestUnlockedLevel) },
                            onRestartWholeGame = viewModel::restartWholeGameFromLevelOne,
                            onPlayTodayDaily = viewModel::startDailyChallenge,
                            onSelectBottomTab = viewModel::selectBottomTab
                        )
                    }

                    AppRoute.DAILY_CHALLENGE -> DailyChallengeScreen(
                        dailyRecords = state.dailyRecords,
                        todayDailyProgress = state.todayDailyProgress,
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
