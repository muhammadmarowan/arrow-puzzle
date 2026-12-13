package com.arrowpuzzle.offline.ui

import com.arrowpuzzle.offline.data.AppLanguage
import com.arrowpuzzle.offline.data.AppThemeMode
import com.arrowpuzzle.offline.data.DailyRecord
import com.arrowpuzzle.offline.data.GameRepository
import com.arrowpuzzle.offline.data.GitHubService
import com.arrowpuzzle.offline.data.LevelRecord
import com.arrowpuzzle.offline.data.OverallStats
import com.arrowpuzzle.offline.data.UserSettings
import com.arrowpuzzle.offline.engine.GameStatus
import com.arrowpuzzle.offline.engine.PuzzleSolver
import com.arrowpuzzle.offline.engine.SavedGameSnapshot
import com.arrowpuzzle.offline.ui.screens.buildAchievementsCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fullLevelPlaythroughUnlocksNextLevelAndUpdatesStats() = runTest {
        val repo = FakeGameRepository()
        val vm = AppViewModel(repo, soundEngine = null)
        runCurrent()

        vm.onSplashFinished()
        assertEquals(AppRoute.HOME, vm.uiState.value.route)

        vm.startLevel(1)
        waitUntil { vm.uiState.value.session != null && vm.uiState.value.route == AppRoute.GAMEPLAY }

        val session = vm.uiState.value.session
        assertNotNull(session)

        val solve = PuzzleSolver.solve(session!!.level)
        assertTrue(solve.solvable)
        for (id in solve.solutionOrder) {
            vm.onArrowTapped(id)
        }
        advanceTimeBy(1500L)
        runCurrent()
        waitUntil { vm.uiState.value.session?.level?.levelNumber == 2 }

        // Auto-advances straight to Level 2 in GAMEPLAY without stopping on a Next Level screen!
        assertEquals(AppRoute.GAMEPLAY, vm.uiState.value.route)
        assertEquals(2, vm.uiState.value.session?.level?.levelNumber)
        assertEquals(2, vm.uiState.value.settings.highestUnlockedLevel)
        assertEquals(1, vm.uiState.value.stats.levelsCompleted)
        assertTrue(vm.uiState.value.stats.bestScore >= 100)
        vm.goHome()
        runCurrent()
    }

    @Test
    fun appRestartRecoversInProgressSessionFromStorage() = runTest {
        val repo = FakeGameRepository()
        val vm1 = AppViewModel(repo, soundEngine = null)
        runCurrent()

        vm1.startLevel(3)
        waitUntil { vm1.uiState.value.session != null }
        val level = vm1.uiState.value.session!!.level
        val firstSafe = PuzzleSolver.solve(level).solutionOrder.first()
        vm1.onArrowTapped(firstSafe)
        runCurrent()
        vm1.onAppBackgrounded()
        runCurrent()

        val vm2 = AppViewModel(repo, soundEngine = null)
        runCurrent()
        assertTrue(vm2.uiState.value.hasSavedSession)

        vm2.continuePlaying()
        waitUntil { vm2.uiState.value.session != null }
        val restored = vm2.uiState.value.session
        assertNotNull(restored)
        assertEquals(3, restored!!.level.levelNumber)
        assertTrue(firstSafe in restored.clearedArrowIds)
        assertEquals(GameStatus.PLAYING, restored.status)
        vm2.goHome()
        runCurrent()
    }

    @Test
    fun settingsAndThemePersistenceUpdateState() = runTest {
        val repo = FakeGameRepository()
        val vm = AppViewModel(repo, soundEngine = null)
        runCurrent()

        vm.toggleSound(false)
        vm.toggleVibration(false)
        vm.selectLanguage(AppLanguage.BENGALI)
        vm.navigateTo(AppRoute.THEME_SELECTION)
        vm.applyTheme(AppThemeMode.DARK)
        runCurrent()

        val s = vm.uiState.value.settings
        assertFalse(s.soundEnabled)
        assertFalse(s.vibrationEnabled)
        assertEquals(AppLanguage.BENGALI, s.language)
        assertEquals(AppThemeMode.DARK, s.themeMode)
        assertEquals(2, AppThemeMode.entries.size)
    }

    @Test
    fun dailyChallengeCompletionRecordsStreakAndSemverParserWorks() = runTest {
        val repo = FakeGameRepository()
        val vm = AppViewModel(repo, soundEngine = null)
        runCurrent()

        val epochDay = 20_800L
        vm.startDailyChallenge(epochDay)
        waitUntil { vm.uiState.value.session != null }

        val session = vm.uiState.value.session!!
        val solve = PuzzleSolver.solve(session.level)
        for (id in solve.solutionOrder) {
            vm.onArrowTapped(id)
        }
        advanceTimeBy(1500L)
        runCurrent()

        assertEquals(AppRoute.DAILY_CHALLENGE, vm.uiState.value.route)
        assertTrue(vm.uiState.value.dailyRecords[epochDay]?.completed == true)

        assertTrue(
            GitHubService.compareVersions(
                GitHubService.parseVersion("v1.0.1"),
                GitHubService.parseVersion("1.0.0")
            ) > 0
        )
        assertEquals(
            0,
            GitHubService.compareVersions(
                GitHubService.parseVersion("v1.0.0"),
                GitHubService.parseVersion("1.0.0")
            )
        )
    }

    @Test
    fun fiveHintsResetOnNextLevelAndOnGameOverAndAchievementsAutoExpand() = runTest {
        val repo = FakeGameRepository()
        val vm = AppViewModel(repo, soundEngine = null)
        runCurrent()

        assertEquals(5, vm.uiState.value.settings.hintsAvailable)

        // Start a mid-game level guaranteed to have blocked arrows
        vm.startLevel(12)
        waitUntil { vm.uiState.value.session != null && vm.uiState.value.route == AppRoute.GAMEPLAY }
        assertEquals(5, vm.uiState.value.settings.hintsAvailable)

        // Use a hint -> drops to 4
        vm.quickOrSheetHint()
        runCurrent()
        assertEquals(4, vm.uiState.value.settings.hintsAvailable)

        // Move to another level -> hints reset back to 5!
        vm.startLevel(15)
        waitUntil { vm.uiState.value.session?.level?.levelNumber == 15 }
        assertEquals(5, vm.uiState.value.settings.hintsAvailable)

        // Use a hint on level 15 -> drops to 4, then trigger Game Over (3 blocked taps)
        vm.quickOrSheetHint()
        runCurrent()
        assertEquals(4, vm.uiState.value.settings.hintsAvailable)

        val lvl15 = vm.uiState.value.session!!.level
        val blockedArrow = lvl15.arrows.first { a ->
            !PuzzleSolver.isClear(a, lvl15.arrows, lvl15.mask.width, lvl15.mask.height)
        }
        repeat(3) {
            vm.onArrowTapped(blockedArrow.id)
        }
        advanceTimeBy(400L)
        runCurrent()

        assertEquals(AppRoute.GAME_OVER, vm.uiState.value.route)
        assertEquals(5, vm.uiState.value.settings.hintsAvailable)

        // Retry from Game Over -> back in GAMEPLAY with 3 lives and 5 hints
        vm.restartCurrentLevel()
        runCurrent()
        assertEquals(AppRoute.GAMEPLAY, vm.uiState.value.route)
        assertEquals(3, vm.uiState.value.session?.livesRemaining)
        assertEquals(5, vm.uiState.value.settings.hintsAvailable)
        vm.goHome()
        runCurrent()

        // Verify achievements automatically expand as levelsCompleted increases
        val ach0 = buildAchievementsCatalog(OverallStats(levelsCompleted = 0))
        val ach25 = buildAchievementsCatalog(OverallStats(levelsCompleted = 25))
        val ach650 = buildAchievementsCatalog(OverallStats(levelsCompleted = 650))
        assertTrue(ach25.size > ach0.size)
        assertTrue(ach650.size > ach25.size)
        assertTrue(ach650.any { it.target > 650 && !it.unlocked })
    }

    private fun kotlinx.coroutines.test.TestScope.waitUntil(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000L
        while (!condition() && System.currentTimeMillis() < deadline) {
            runCurrent()
            Thread.sleep(10L)
        }
        runCurrent()
    }
}

private class FakeGameRepository : GameRepository {
    private val _settings = MutableStateFlow(UserSettings())
    override val settings: Flow<UserSettings> = _settings.asStateFlow()

    private val _levels = MutableStateFlow<Map<Int, LevelRecord>>(emptyMap())
    override val levelRecords: Flow<Map<Int, LevelRecord>> = _levels.asStateFlow()

    private val _dailies = MutableStateFlow<Map<Long, DailyRecord>>(emptyMap())
    override val dailyRecords: Flow<Map<Long, DailyRecord>> = _dailies.asStateFlow()

    private val _played = MutableStateFlow(0)
    override val puzzlesPlayed: Flow<Int> = _played.asStateFlow()

    private var savedSnapshot: SavedGameSnapshot? = null
    private var savedDailySnapshot: SavedGameSnapshot? = null

    override suspend fun refreshFromStorage() = Unit
    override suspend fun setSoundEnabled(enabled: Boolean) { _settings.update { it.copy(soundEnabled = enabled) } }
    override suspend fun setVibrationEnabled(enabled: Boolean) { _settings.update { it.copy(vibrationEnabled = enabled) } }
    override suspend fun setThemeMode(mode: AppThemeMode) { _settings.update { it.copy(themeMode = mode) } }
    override suspend fun setLanguage(language: AppLanguage) { _settings.update { it.copy(language = language) } }
    override suspend fun setHintsAvailable(count: Int) { _settings.update { it.copy(hintsAvailable = count) } }
    override suspend fun markTutorialSeen() { _settings.update { it.copy(hasSeenTutorial = true) } }
    override suspend fun recordPuzzleStarted() { _played.update { it + 1 } }

    override suspend fun recordLevelCompleted(levelNumber: Int, stars: Int, score: Int, moves: Int, timeSec: Int) {
        _levels.update {
            it + (levelNumber to LevelRecord(levelNumber, stars, score, moves, timeSec, System.currentTimeMillis()))
        }
        savedSnapshot = null
        _settings.update { it.copy(highestUnlockedLevel = maxOf(it.highestUnlockedLevel, levelNumber + 1)) }
    }

    override suspend fun recordDailyCompleted(epochDay: Long, stars: Int, score: Int, timeSec: Int) {
        _dailies.update {
            it + (epochDay to DailyRecord(epochDay, true, score, stars, timeSec))
        }
        savedDailySnapshot = null
    }

    override suspend fun resetRegularGameProgress() {
        _levels.value = emptyMap()
        savedSnapshot = null
        _settings.update { it.copy(highestUnlockedLevel = 1) }
    }

    override suspend fun saveActiveSession(snapshot: SavedGameSnapshot) {
        if (snapshot.isDailyChallenge) savedDailySnapshot = snapshot else savedSnapshot = snapshot
    }
    override suspend fun loadActiveSession(): SavedGameSnapshot? = savedSnapshot
    override suspend fun clearActiveSession() { savedSnapshot = null }

    override suspend fun saveActiveDailySession(snapshot: SavedGameSnapshot) { savedDailySnapshot = snapshot }
    override suspend fun loadActiveDailySession(epochDay: Long): SavedGameSnapshot? =
        savedDailySnapshot?.takeIf { it.dailyEpochDay == epochDay }
    override suspend fun clearActiveDailySession() { savedDailySnapshot = null }
}
