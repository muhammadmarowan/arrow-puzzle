package com.arrowpuzzle.offline.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.i18n.stringsFor
import com.arrowpuzzle.offline.ui.screens.AboutGameScreen
import com.arrowpuzzle.offline.ui.screens.AwardsScreen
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
import java.time.LocalDate

@Composable
fun ArrowPuzzleApp(
    viewModel: AppViewModel,
    onUpdateKeepScreenOn: (Boolean) -> Unit,
    onExitApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(state.settings.language)
    val todayEpoch = LocalDate.now().toEpochDay()

    LaunchedEffect(state.settings.autoLockDisabled) {
        onUpdateKeepScreenOn(state.settings.autoLockDisabled)
    }

    BackHandler(enabled = state.route != AppRoute.SPLASH) {
        viewModel.navigateBack()
    }

    ArrowPuzzleTheme(themeMode = state.settings.themeMode) {
        CompositionLocalProvider(LocalAppStrings provides strings) {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = state.route,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                    label = "routeTransition"
                ) { route ->
                    when (route) {
                        AppRoute.SPLASH -> SplashScreen(
                            onFinished = viewModel::onSplashFinished
                        )

                        AppRoute.HOME -> HomeScreen(
                            currentLevel = state.settings.highestUnlockedLevel,
                            hasSavedSession = state.hasSavedSession,
                            dailyCompletedToday = state.dailyRecords[todayEpoch]?.completed == true,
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
                            onOpenAwards = { viewModel.navigateTo(AppRoute.AWARDS) },
                            onOpenAchievements = { viewModel.navigateTo(AppRoute.STATISTICS) },
                            onOpenSettings = { viewModel.navigateTo(AppRoute.SETTINGS) },
                            onOpenLevels = { viewModel.navigateTo(AppRoute.LEVEL_SELECTION) },
                            onOpenHelp = { viewModel.navigateTo(AppRoute.HOW_TO_PLAY) },
                            onOpenAbout = { viewModel.navigateTo(AppRoute.ABOUT_GAME) },
                            onSelectBottomTab = viewModel::selectBottomTab
                        )

                        AppRoute.AWARDS -> AwardsScreen(
                            dailyRecords = state.dailyRecords,
                            onBack = viewModel::navigateBack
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
                            onToggleAutoLock = viewModel::toggleAutoLock,
                            onToggleMusic = viewModel::toggleMusic,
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

                // Pause / Quick Menu Modal Overlay
                if (state.showPauseOverlay && state.session != null && state.route == AppRoute.GAMEPLAY) {
                    PauseOverlay(
                        session = state.session!!,
                        onResume = viewModel::resumeGame,
                        onRestart = viewModel::restartCurrentLevel,
                        onSettings = viewModel::openSettingsFromPause,
                        onHome = viewModel::goHome
                    )
                }

                // Exit Confirmation Dialog on Main Home back press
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
