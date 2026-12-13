package com.arrowpuzzle.offline.data

import com.arrowpuzzle.offline.engine.SavedGameSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

interface GameRepository {
    val settings: Flow<UserSettings>
    val levelRecords: Flow<Map<Int, LevelRecord>>
    val dailyRecords: Flow<Map<Long, DailyRecord>>
    val puzzlesPlayed: Flow<Int>

    suspend fun refreshFromStorage()
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setVibrationEnabled(enabled: Boolean)
    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setHintsAvailable(count: Int)
    suspend fun markTutorialSeen()

    suspend fun recordPuzzleStarted()
    suspend fun recordLevelCompleted(levelNumber: Int, stars: Int, score: Int, moves: Int, timeSec: Int)
    suspend fun recordDailyCompleted(epochDay: Long, stars: Int, score: Int, timeSec: Int)
    suspend fun resetRegularGameProgress()

    suspend fun saveActiveSession(snapshot: SavedGameSnapshot)
    suspend fun loadActiveSession(): SavedGameSnapshot?
    suspend fun clearActiveSession()

    suspend fun saveActiveDailySession(snapshot: SavedGameSnapshot)
    suspend fun loadActiveDailySession(epochDay: Long): SavedGameSnapshot?
    suspend fun clearActiveDailySession()

    companion object {
        fun computeDailyStreak(records: Map<Long, DailyRecord>, todayEpochDay: Long = LocalDate.now().toEpochDay()): Int {
            var streak = 0
            var day = if (records[todayEpochDay]?.completed == true) todayEpochDay else todayEpochDay - 1
            while (records[day]?.completed == true) {
                streak++
                day--
            }
            return streak
        }

        fun computeStats(
            levelRecords: Map<Int, LevelRecord>,
            dailyRecords: Map<Long, DailyRecord>,
            puzzlesPlayed: Int,
            todayEpochDay: Long = LocalDate.now().toEpochDay()
        ): OverallStats {
            val best = levelRecords.values.maxByOrNull { it.bestScore }
            return OverallStats(
                levelsCompleted = levelRecords.size,
                puzzlesPlayed = maxOf(puzzlesPlayed, levelRecords.size),
                bestScore = best?.bestScore ?: 0,
                bestScoreLevel = best?.levelNumber ?: 0,
                totalStars = levelRecords.values.sumOf { it.stars },
                dailyStreak = computeDailyStreak(dailyRecords, todayEpochDay)
            )
        }
    }
}

class OfflineGameRepository(
    private val settingsStore: SettingsStore,
    private val database: GameDatabase
) : GameRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override val settings: Flow<UserSettings> = settingsStore.settingsFlow

    private val _levelRecords = MutableStateFlow<Map<Int, LevelRecord>>(emptyMap())
    override val levelRecords: Flow<Map<Int, LevelRecord>> = _levelRecords.asStateFlow()

    private val _dailyRecords = MutableStateFlow<Map<Long, DailyRecord>>(emptyMap())
    override val dailyRecords: Flow<Map<Long, DailyRecord>> = _dailyRecords.asStateFlow()

    private val _puzzlesPlayed = MutableStateFlow(0)
    override val puzzlesPlayed: Flow<Int> = _puzzlesPlayed.asStateFlow()

    override suspend fun refreshFromStorage() = withContext(Dispatchers.IO) {
        _levelRecords.value = database.getAllLevelRecords()
        _dailyRecords.value = database.getDailyRecords()
        _puzzlesPlayed.value = database.getPuzzlesPlayed()
    }

    override suspend fun setSoundEnabled(enabled: Boolean) = settingsStore.setSoundEnabled(enabled)
    override suspend fun setVibrationEnabled(enabled: Boolean) = settingsStore.setVibrationEnabled(enabled)
    override suspend fun setThemeMode(mode: AppThemeMode) = settingsStore.setThemeMode(mode)
    override suspend fun setLanguage(language: AppLanguage) = settingsStore.setLanguage(language)
    override suspend fun setHintsAvailable(count: Int) = settingsStore.setHintsAvailable(count)
    override suspend fun markTutorialSeen() = settingsStore.markTutorialSeen()

    override suspend fun recordPuzzleStarted() = withContext(Dispatchers.IO) {
        _puzzlesPlayed.value = database.incrementPuzzlesPlayed()
    }

    override suspend fun recordLevelCompleted(
        levelNumber: Int,
        stars: Int,
        score: Int,
        moves: Int,
        timeSec: Int
    ) = withContext(Dispatchers.IO) {
        database.upsertLevelRecord(
            LevelRecord(
                levelNumber = levelNumber,
                stars = stars,
                bestScore = score,
                bestMoves = moves,
                bestTimeSeconds = timeSec,
                completedAtMillis = System.currentTimeMillis()
            )
        )
        database.clearActiveSession()
        settingsStore.unlockUpTo(levelNumber + 1)
        _levelRecords.value = database.getAllLevelRecords()
    }

    override suspend fun recordDailyCompleted(
        epochDay: Long,
        stars: Int,
        score: Int,
        timeSec: Int
    ) = withContext(Dispatchers.IO) {
        database.upsertDailyRecord(
            DailyRecord(
                epochDay = epochDay,
                completed = true,
                score = score,
                stars = stars,
                timeSeconds = timeSec
            )
        )
        settingsStore.clearDailySessionJson()
        _dailyRecords.value = database.getDailyRecords()
    }

    override suspend fun resetRegularGameProgress() = withContext(Dispatchers.IO) {
        database.clearAllLevelRecords()
        settingsStore.resetLevelProgressionToStart()
        _levelRecords.value = emptyMap()
    }

    override suspend fun saveActiveSession(snapshot: SavedGameSnapshot) = withContext(Dispatchers.IO) {
        if (snapshot.isDailyChallenge) {
            saveActiveDailySession(snapshot)
        } else {
            database.saveActiveSession(snapshot)
        }
    }

    override suspend fun loadActiveSession(): SavedGameSnapshot? = withContext(Dispatchers.IO) {
        database.loadActiveSession()?.takeIf { !it.isDailyChallenge }
    }

    override suspend fun clearActiveSession() = withContext(Dispatchers.IO) {
        database.clearActiveSession()
    }

    override suspend fun saveActiveDailySession(snapshot: SavedGameSnapshot) = withContext(Dispatchers.IO) {
        settingsStore.saveDailySessionJson(json.encodeToString(snapshot))
    }

    override suspend fun loadActiveDailySession(epochDay: Long): SavedGameSnapshot? = withContext(Dispatchers.IO) {
        val raw = settingsStore.dailySessionJsonFlow.firstOrNull() ?: return@withContext null
        val snap = runCatching { json.decodeFromString<SavedGameSnapshot>(raw) }.getOrNull()
        if (snap != null && snap.isDailyChallenge && snap.dailyEpochDay == epochDay) {
            snap
        } else {
            null
        }
    }

    override suspend fun clearActiveDailySession() = withContext(Dispatchers.IO) {
        settingsStore.clearDailySessionJson()
    }
}
