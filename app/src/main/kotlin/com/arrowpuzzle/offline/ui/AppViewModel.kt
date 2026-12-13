package com.arrowpuzzle.offline.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arrowpuzzle.offline.audio.SoundEngine
import com.arrowpuzzle.offline.data.AppLanguage
import com.arrowpuzzle.offline.data.AppThemeMode
import com.arrowpuzzle.offline.data.DailyRecord
import com.arrowpuzzle.offline.data.GameRepository
import com.arrowpuzzle.offline.data.LevelRecord
import com.arrowpuzzle.offline.data.OverallStats
import com.arrowpuzzle.offline.data.UserSettings
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.engine.GameStateMachine
import com.arrowpuzzle.offline.engine.GameStatus
import com.arrowpuzzle.offline.engine.PuzzleGenerator
import com.arrowpuzzle.offline.engine.TapOutcome
import com.arrowpuzzle.offline.ui.components.MainBottomTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

enum class AppRoute {
    SPLASH,
    HOME,
    DAILY_CHALLENGE,
    ME,
    GAMEPLAY,
    LEVEL_COMPLETE,
    GAME_OVER,
    LEVEL_SELECTION,
    STATISTICS,
    SETTINGS,
    HOW_TO_PLAY,
    HINT,
    THEME_SELECTION,
    ABOUT_GAME
}

data class AppUiState(
    val route: AppRoute = AppRoute.SPLASH,
    val backStack: List<AppRoute> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val levelRecords: Map<Int, LevelRecord> = emptyMap(),
    val dailyRecords: Map<Long, DailyRecord> = emptyMap(),
    val stats: OverallStats = OverallStats(),
    val session: GameSessionState? = null,
    val hasSavedSession: Boolean = false,
    val todayDailyProgress: Float = 0f,
    val showPauseOverlay: Boolean = false,
    val showExitDialog: Boolean = false,
    val isLoadingLevel: Boolean = false
)

class AppViewModel(
    private val repository: GameRepository,
    private val soundEngine: SoundEngine? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var completionTransitionJob: Job? = null
    private var clearCombo = 0

    init {
        viewModelScope.launch {
            repository.refreshFromStorage()
            val saved = repository.loadActiveSession()
            val todayEpoch = LocalDate.now().toEpochDay()
            val savedDaily = repository.loadActiveDailySession(todayEpoch)
            val dailyRatio = if (savedDaily != null) {
                withContext(Dispatchers.Default) {
                    GameSessionState.fromSnapshot(savedDaily).progressFraction.coerceIn(0f, 1f)
                }
            } else 0f
            _uiState.update {
                it.copy(
                    hasSavedSession = saved != null,
                    todayDailyProgress = dailyRatio
                )
            }
        }

        viewModelScope.launch {
            combine(
                repository.settings,
                repository.levelRecords,
                repository.dailyRecords,
                repository.puzzlesPlayed
            ) { settings, levels, dailies, played ->
                Quad(settings, levels, dailies, played)
            }.collect { (settings, levels, dailies, played) ->
                soundEngine?.soundEnabled = settings.soundEnabled
                soundEngine?.vibrationEnabled = settings.vibrationEnabled

                val stats = GameRepository.computeStats(
                    levelRecords = levels,
                    dailyRecords = dailies,
                    puzzlesPlayed = played
                )
                _uiState.update { cur ->
                    cur.copy(
                        settings = settings,
                        levelRecords = levels,
                        dailyRecords = dailies,
                        stats = stats
                    )
                }
            }
        }
    }

    fun onSplashFinished() {
        _uiState.update { it.copy(route = AppRoute.HOME, backStack = emptyList()) }
    }

    fun selectBottomTab(tab: MainBottomTab) {
        val target = when (tab) {
            MainBottomTab.MAIN -> AppRoute.HOME
            MainBottomTab.DAILY -> AppRoute.DAILY_CHALLENGE
            MainBottomTab.ME -> AppRoute.ME
        }
        if (_uiState.value.route == target) return
        soundEngine?.playButtonClick()
        _uiState.update {
            it.copy(
                route = target,
                backStack = emptyList(),
                showPauseOverlay = false,
                showExitDialog = false
            )
        }
    }

    fun navigateTo(route: AppRoute) {
        soundEngine?.playButtonClick()
        _uiState.update { cur ->
            if (cur.route == route) cur
            else cur.copy(
                backStack = cur.backStack + cur.route,
                route = route,
                showPauseOverlay = false,
                showExitDialog = false
            )
        }
    }

    fun navigateBack() {
        soundEngine?.playButtonClick()
        val cur = _uiState.value
        when {
            cur.showExitDialog -> {
                _uiState.update { it.copy(showExitDialog = false) }
            }
            cur.showPauseOverlay -> {
                resumeGame()
            }
            cur.route == AppRoute.GAMEPLAY -> {
                goHome()
            }
            cur.route == AppRoute.DAILY_CHALLENGE || cur.route == AppRoute.ME -> {
                _uiState.update { it.copy(route = AppRoute.HOME, backStack = emptyList()) }
            }
            cur.route == AppRoute.HOME -> {
                _uiState.update { it.copy(showExitDialog = true) }
            }
            cur.route == AppRoute.LEVEL_COMPLETE || cur.route == AppRoute.GAME_OVER -> {
                goHome()
            }
            cur.backStack.isNotEmpty() -> {
                val prev = cur.backStack.last()
                _uiState.update {
                    it.copy(
                        route = prev,
                        backStack = it.backStack.dropLast(1),
                        showPauseOverlay = prev == AppRoute.GAMEPLAY && it.session?.status == GameStatus.PAUSED
                    )
                }
            }
            else -> {
                goHome()
            }
        }
    }

    fun goHome() {
        soundEngine?.playButtonClick()
        completionTransitionJob?.cancel()
        completionTransitionJob = null
        stopTimer()
        persistCurrentSessionIfActive()
        _uiState.update {
            it.copy(
                route = AppRoute.HOME,
                backStack = emptyList(),
                showPauseOverlay = false,
                showExitDialog = false
            )
        }
    }

    fun dismissExitDialog() {
        soundEngine?.playButtonClick()
        _uiState.update { it.copy(showExitDialog = false) }
    }

    fun continuePlaying() {
        soundEngine?.playButtonClick()
        viewModelScope.launch {
            val saved = repository.loadActiveSession()
            if (saved != null) {
                val restored = withContext(Dispatchers.Default) {
                    GameSessionState.fromSnapshot(saved)
                }
                if (restored.status == GameStatus.PLAYING) {
                    clearCombo = 0
                    _uiState.update {
                        it.copy(
                            session = restored,
                            route = AppRoute.GAMEPLAY,
                            backStack = listOf(AppRoute.HOME),
                            showPauseOverlay = false,
                            hasSavedSession = true
                        )
                    }
                    startTimer()
                    return@launch
                }
            }
            startLevel(_uiState.value.settings.highestUnlockedLevel)
        }
    }

    fun startLevel(levelNumber: Int, playClickSound: Boolean = true) {
        if (playClickSound) soundEngine?.playButtonClick()
        completionTransitionJob?.cancel()
        completionTransitionJob = null
        stopTimer()
        clearCombo = 0
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLevel = true) }
            val level = withContext(Dispatchers.Default) {
                PuzzleGenerator.generateLevel(levelNumber.coerceAtLeast(1))
            }
            val session = GameStateMachine.startLevel(level)
            repository.setHintsAvailable(UserSettings.DEFAULT_HINTS_PER_LEVEL)
            repository.recordPuzzleStarted()
            repository.saveActiveSession(session.toSnapshot())
            _uiState.update {
                it.copy(
                    session = session,
                    settings = it.settings.copy(hintsAvailable = UserSettings.DEFAULT_HINTS_PER_LEVEL),
                    route = AppRoute.GAMEPLAY,
                    backStack = listOf(AppRoute.HOME),
                    showPauseOverlay = false,
                    hasSavedSession = true,
                    isLoadingLevel = false
                )
            }
            startTimer()
        }
    }

    fun restartWholeGameFromLevelOne() {
        soundEngine?.playButtonClick()
        completionTransitionJob?.cancel()
        completionTransitionJob = null
        stopTimer()
        clearCombo = 0
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLevel = true, hasSavedSession = false) }
            repository.resetRegularGameProgress()
            val level = withContext(Dispatchers.Default) {
                PuzzleGenerator.generateLevel(1)
            }
            val session = GameStateMachine.startLevel(level)
            repository.setHintsAvailable(UserSettings.DEFAULT_HINTS_PER_LEVEL)
            repository.recordPuzzleStarted()
            repository.saveActiveSession(session.toSnapshot())
            _uiState.update {
                it.copy(
                    session = session,
                    settings = it.settings.copy(hintsAvailable = UserSettings.DEFAULT_HINTS_PER_LEVEL),
                    route = AppRoute.GAMEPLAY,
                    backStack = listOf(AppRoute.HOME),
                    showPauseOverlay = false,
                    hasSavedSession = true,
                    isLoadingLevel = false
                )
            }
            startTimer()
        }
    }

    fun startDailyChallenge(epochDay: Long = LocalDate.now().toEpochDay()) {
        soundEngine?.playButtonClick()
        completionTransitionJob?.cancel()
        completionTransitionJob = null
        stopTimer()
        clearCombo = 0
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLevel = true) }
            val savedDaily = repository.loadActiveDailySession(epochDay)
            if (savedDaily != null) {
                val restored = withContext(Dispatchers.Default) {
                    GameSessionState.fromSnapshot(savedDaily)
                }
                if (restored.status == GameStatus.PLAYING || restored.status == GameStatus.PAUSED) {
                    val activeSession = if (restored.status == GameStatus.PAUSED) {
                        GameStateMachine.resume(restored)
                    } else restored
                    val ratio = (activeSession.clearedCount.toFloat() / activeSession.totalArrows.coerceAtLeast(1)).coerceIn(0f, 1f)
                    _uiState.update {
                        it.copy(
                            session = activeSession,
                            route = AppRoute.GAMEPLAY,
                            backStack = listOf(AppRoute.DAILY_CHALLENGE),
                            showPauseOverlay = false,
                            todayDailyProgress = if (epochDay == LocalDate.now().toEpochDay()) ratio else it.todayDailyProgress,
                            isLoadingLevel = false
                        )
                    }
                    startTimer()
                    return@launch
                }
            }

            val level = withContext(Dispatchers.Default) {
                PuzzleGenerator.generateDailyChallenge(epochDay)
            }
            val session = GameStateMachine.startLevel(level)
            repository.setHintsAvailable(UserSettings.DEFAULT_HINTS_PER_LEVEL)
            repository.recordPuzzleStarted()
            repository.saveActiveDailySession(session.toSnapshot())
            _uiState.update {
                it.copy(
                    session = session,
                    settings = it.settings.copy(hintsAvailable = UserSettings.DEFAULT_HINTS_PER_LEVEL),
                    route = AppRoute.GAMEPLAY,
                    backStack = listOf(AppRoute.DAILY_CHALLENGE),
                    showPauseOverlay = false,
                    todayDailyProgress = if (epochDay == LocalDate.now().toEpochDay()) 0f else it.todayDailyProgress,
                    isLoadingLevel = false
                )
            }
            startTimer()
        }
    }

    fun onArrowTapped(arrowId: Int) {
        val currentSession = _uiState.value.session ?: return
        val result = GameStateMachine.tapArrow(currentSession, arrowId)
        if (result.outcome == TapOutcome.IGNORED) return

        val updated = result.state
        when (result.outcome) {
            TapOutcome.CLEARED -> {
                if (updated.status != GameStatus.COMPLETED) {
                    soundEngine?.playArrowClear(clearCombo)
                }
                clearCombo++
            }
            TapOutcome.BLOCKED -> {
                clearCombo = 0
                soundEngine?.playBlockedError()
            }
            TapOutcome.IGNORED -> Unit
        }

        _uiState.update { it.copy(session = updated) }

        when (updated.status) {
            GameStatus.COMPLETED -> {
                stopTimer()
                handleLevelCompleted(updated)
            }
            GameStatus.GAME_OVER -> {
                stopTimer()
                handleGameOver()
            }
            else -> {
                val isTodayDaily = updated.level.isDailyChallenge &&
                    updated.level.dailyEpochDay == LocalDate.now().toEpochDay()
                val dailyRatio = if (isTodayDaily) {
                    (updated.clearedCount.toFloat() / updated.totalArrows.coerceAtLeast(1)).coerceIn(0f, 1f)
                } else null
                viewModelScope.launch {
                    repository.saveActiveSession(updated.toSnapshot())
                    _uiState.update {
                        it.copy(
                            hasSavedSession = if (updated.level.isDailyChallenge) it.hasSavedSession else true,
                            todayDailyProgress = dailyRatio ?: it.todayDailyProgress
                        )
                    }
                }
            }
        }
    }

    private fun handleLevelCompleted(completedSession: GameSessionState) {
        completionTransitionJob?.cancel()
        completionTransitionJob = viewModelScope.launch {
            soundEngine?.playLevelComplete()
            repository.setHintsAvailable(UserSettings.DEFAULT_HINTS_PER_LEVEL)
            _uiState.update {
                it.copy(settings = it.settings.copy(hintsAvailable = UserSettings.DEFAULT_HINTS_PER_LEVEL))
            }
            if (completedSession.level.isDailyChallenge && completedSession.level.dailyEpochDay != null) {
                repository.recordDailyCompleted(
                    epochDay = completedSession.level.dailyEpochDay,
                    stars = completedSession.stars,
                    score = completedSession.score,
                    timeSec = completedSession.elapsedSeconds
                )
                if (completedSession.level.dailyEpochDay == LocalDate.now().toEpochDay()) {
                    _uiState.update { it.copy(todayDailyProgress = 1f) }
                }
            } else {
                repository.recordLevelCompleted(
                    levelNumber = completedSession.level.levelNumber,
                    stars = completedSession.stars,
                    score = completedSession.score,
                    moves = completedSession.moves,
                    timeSec = completedSession.elapsedSeconds
                )
            }

            // Let the animated praise emoji celebration play smoothly, then auto-advance!
            delay(1250L)
            if (_uiState.value.route != AppRoute.GAMEPLAY) return@launch

            if (completedSession.level.isDailyChallenge) {
                _uiState.update {
                    it.copy(
                        route = AppRoute.DAILY_CHALLENGE,
                        backStack = emptyList(),
                        showPauseOverlay = false,
                        hasSavedSession = false
                    )
                }
            } else {
                startLevel(
                    levelNumber = completedSession.level.levelNumber + 1,
                    playClickSound = false
                )
            }
        }
    }

    private fun handleGameOver() {
        val isDaily = _uiState.value.session?.level?.isDailyChallenge == true
        viewModelScope.launch {
            delay(300L)
            soundEngine?.playGameOver()
            repository.setHintsAvailable(UserSettings.DEFAULT_HINTS_PER_LEVEL)
            if (isDaily) {
                repository.clearActiveDailySession()
            } else {
                repository.clearActiveSession()
            }
            _uiState.update {
                it.copy(
                    route = AppRoute.GAME_OVER,
                    settings = it.settings.copy(hintsAvailable = UserSettings.DEFAULT_HINTS_PER_LEVEL),
                    showPauseOverlay = false,
                    hasSavedSession = if (isDaily) it.hasSavedSession else false,
                    todayDailyProgress = if (isDaily) 0f else it.todayDailyProgress
                )
            }
        }
    }

    fun undoMove() {
        val current = _uiState.value.session ?: return
        if (!current.canUndo) return
        soundEngine?.playButtonClick()
        clearCombo = 0
        val next = GameStateMachine.undo(current)
        _uiState.update { it.copy(session = next) }
        viewModelScope.launch { repository.saveActiveSession(next.toSnapshot()) }
    }

    fun restartCurrentLevel() {
        val current = _uiState.value.session ?: return
        soundEngine?.playButtonClick()
        clearCombo = 0
        val fresh = GameStateMachine.restart(current)
        val isDaily = fresh.level.isDailyChallenge
        _uiState.update {
            it.copy(
                session = fresh,
                settings = it.settings.copy(hintsAvailable = UserSettings.DEFAULT_HINTS_PER_LEVEL),
                route = AppRoute.GAMEPLAY,
                showPauseOverlay = false,
                hasSavedSession = if (isDaily) it.hasSavedSession else true,
                todayDailyProgress = if (isDaily && fresh.level.dailyEpochDay == LocalDate.now().toEpochDay()) 0f else it.todayDailyProgress
            )
        }
        viewModelScope.launch {
            repository.setHintsAvailable(UserSettings.DEFAULT_HINTS_PER_LEVEL)
            repository.recordPuzzleStarted()
            repository.saveActiveSession(fresh.toSnapshot())
        }
        startTimer()
    }

    fun nextLevelAfterComplete() {
        val current = _uiState.value.session
        if (current == null || current.level.isDailyChallenge) {
            startLevel(_uiState.value.settings.highestUnlockedLevel)
        } else {
            startLevel(current.level.levelNumber + 1)
        }
    }

    fun pauseGame() {
        val current = _uiState.value.session ?: return
        if (current.status != GameStatus.PLAYING) return
        stopTimer()
        val paused = GameStateMachine.pause(current)
        _uiState.update { it.copy(session = paused, showPauseOverlay = true) }
        viewModelScope.launch { repository.saveActiveSession(paused.toSnapshot()) }
    }

    fun resumeGame() {
        soundEngine?.playButtonClick()
        val current = _uiState.value.session ?: return
        val resumed = GameStateMachine.resume(current)
        _uiState.update { it.copy(session = resumed, showPauseOverlay = false) }
        startTimer()
    }

    fun quickOrSheetHint() {
        val cur = _uiState.value
        val session = cur.session ?: return
        if (session.status != GameStatus.PLAYING) return

        if (cur.settings.hintsAvailable > 0 && session.hintedArrowId == null) {
            soundEngine?.playHint()
            val hinted = GameStateMachine.applyHint(session)
            _uiState.update { it.copy(session = hinted) }
            viewModelScope.launch {
                repository.setHintsAvailable(cur.settings.hintsAvailable - 1)
                repository.saveActiveSession(hinted.toSnapshot())
            }
        } else {
            openHintScreen()
        }
    }

    fun openHintScreen() {
        val current = _uiState.value.session ?: return
        if (current.status != GameStatus.PLAYING) return
        soundEngine?.playButtonClick()
        stopTimer()
        _uiState.update {
            it.copy(
                backStack = it.backStack + AppRoute.GAMEPLAY,
                route = AppRoute.HINT
            )
        }
    }

    fun closeHintScreen() {
        soundEngine?.playButtonClick()
        _uiState.update {
            it.copy(
                route = AppRoute.GAMEPLAY,
                backStack = it.backStack.dropLast(1)
            )
        }
        startTimer()
    }

    fun confirmUseHint() {
        val cur = _uiState.value
        val session = cur.session ?: return
        if (cur.settings.hintsAvailable <= 0) {
            closeHintScreen()
            return
        }
        soundEngine?.playHint()
        val hinted = GameStateMachine.applyHint(session)
        viewModelScope.launch {
            repository.setHintsAvailable(cur.settings.hintsAvailable - 1)
            repository.saveActiveSession(hinted.toSnapshot())
        }
        _uiState.update {
            it.copy(
                session = hinted,
                route = AppRoute.GAMEPLAY,
                backStack = it.backStack.dropLast(1)
            )
        }
        startTimer()
    }

    fun openSettingsFromPause() {
        soundEngine?.playButtonClick()
        _uiState.update {
            it.copy(
                backStack = it.backStack + AppRoute.GAMEPLAY,
                route = AppRoute.SETTINGS,
                showPauseOverlay = false
            )
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
        if (enabled) soundEngine?.playButtonClick()
    }

    fun toggleVibration(enabled: Boolean) {
        soundEngine?.vibrationEnabled = enabled
        viewModelScope.launch { repository.setVibrationEnabled(enabled) }
        soundEngine?.playButtonClick()
        if (enabled) {
            soundEngine?.playVibrationPreview()
        }
    }

    fun applyTheme(mode: AppThemeMode) {
        soundEngine?.playButtonClick()
        viewModelScope.launch { repository.setThemeMode(mode) }
        navigateBack()
    }

    fun selectLanguage(language: AppLanguage) {
        soundEngine?.playButtonClick()
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun completeHowToPlay() {
        soundEngine?.playButtonClick()
        viewModelScope.launch { repository.markTutorialSeen() }
        val back = _uiState.value.backStack
        if (back.isNotEmpty()) {
            navigateBack()
        } else {
            goHome()
        }
    }

    fun onAppBackgrounded() {
        val cur = _uiState.value
        if (cur.route == AppRoute.GAMEPLAY && cur.session?.status == GameStatus.PLAYING) {
            stopTimer()
            persistCurrentSessionIfActive()
        }
        soundEngine?.pauseAudio()
    }

    fun onAppForegrounded() {
        val cur = _uiState.value
        if (cur.route == AppRoute.GAMEPLAY && cur.session?.status == GameStatus.PLAYING && !cur.showPauseOverlay) {
            startTimer()
        }
    }

    private fun persistCurrentSessionIfActive() {
        val session = _uiState.value.session ?: return
        if (session.status == GameStatus.PLAYING || session.status == GameStatus.PAUSED) {
            val isDaily = session.level.isDailyChallenge
            val isTodayDaily = isDaily && session.level.dailyEpochDay == LocalDate.now().toEpochDay()
            val ratio = if (isTodayDaily) {
                (session.clearedCount.toFloat() / session.totalArrows.coerceAtLeast(1)).coerceIn(0f, 1f)
            } else null
            viewModelScope.launch {
                repository.saveActiveSession(session.toSnapshot())
                _uiState.update {
                    it.copy(
                        hasSavedSession = if (isDaily) it.hasSavedSession else true,
                        todayDailyProgress = ratio ?: it.todayDailyProgress
                    )
                }
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { cur ->
                    val s = cur.session ?: return@update cur
                    if (cur.route == AppRoute.GAMEPLAY && !cur.showPauseOverlay && s.status == GameStatus.PLAYING) {
                        cur.copy(session = GameStateMachine.tickSecond(s))
                    } else cur
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    class Factory(
        private val repository: GameRepository,
        private val soundEngine: SoundEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(repository, soundEngine) as T
        }
    }
}
