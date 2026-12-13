package com.arrowpuzzle.offline.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.arrowpuzzle.offline.engine.SavedGameSnapshot
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Local offline SQLite database storing completed levels, daily challenge history,
 * lifetime counters, and active in-progress puzzle snapshots for seamless recovery.
 */
class GameDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    private val json = Json { ignoreUnknownKeys = true }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE level_progress (
                level_number INTEGER PRIMARY KEY,
                stars INTEGER NOT NULL,
                best_score INTEGER NOT NULL,
                best_moves INTEGER NOT NULL,
                best_time_sec INTEGER NOT NULL,
                completed_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE daily_challenge (
                epoch_day INTEGER PRIMARY KEY,
                completed INTEGER NOT NULL,
                score INTEGER NOT NULL,
                stars INTEGER NOT NULL,
                time_sec INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE counters (
                key TEXT PRIMARY KEY,
                value INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE saved_session (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                snapshot_json TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Initial schema version 1
    }

    fun getAllLevelRecords(): Map<Int, LevelRecord> {
        val result = LinkedHashMap<Int, LevelRecord>()
        readableDatabase.rawQuery(
            "SELECT level_number, stars, best_score, best_moves, best_time_sec, completed_at FROM level_progress ORDER BY level_number ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val rec = LevelRecord(
                    levelNumber = cursor.getInt(0),
                    stars = cursor.getInt(1),
                    bestScore = cursor.getInt(2),
                    bestMoves = cursor.getInt(3),
                    bestTimeSeconds = cursor.getInt(4),
                    completedAtMillis = cursor.getLong(5)
                )
                result[rec.levelNumber] = rec
            }
        }
        return result
    }

    fun upsertLevelRecord(record: LevelRecord) {
        val db = writableDatabase
        val existing = readableDatabase.rawQuery(
            "SELECT stars, best_score, best_moves, best_time_sec FROM level_progress WHERE level_number = ?",
            arrayOf(record.levelNumber.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                LevelRecord(
                    levelNumber = record.levelNumber,
                    stars = c.getInt(0),
                    bestScore = c.getInt(1),
                    bestMoves = c.getInt(2),
                    bestTimeSeconds = c.getInt(3),
                    completedAtMillis = record.completedAtMillis
                )
            } else null
        }

        val merged = if (existing == null) {
            record
        } else {
            LevelRecord(
                levelNumber = record.levelNumber,
                stars = maxOf(existing.stars, record.stars),
                bestScore = maxOf(existing.bestScore, record.bestScore),
                bestMoves = minOf(existing.bestMoves, record.bestMoves),
                bestTimeSeconds = minOf(existing.bestTimeSeconds, record.bestTimeSeconds),
                completedAtMillis = record.completedAtMillis
            )
        }

        val cv = ContentValues().apply {
            put("level_number", merged.levelNumber)
            put("stars", merged.stars)
            put("best_score", merged.bestScore)
            put("best_moves", merged.bestMoves)
            put("best_time_sec", merged.bestTimeSeconds)
            put("completed_at", merged.completedAtMillis)
        }
        db.insertWithOnConflict("level_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getDailyRecords(): Map<Long, DailyRecord> {
        val result = LinkedHashMap<Long, DailyRecord>()
        readableDatabase.rawQuery(
            "SELECT epoch_day, completed, score, stars, time_sec FROM daily_challenge ORDER BY epoch_day ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val rec = DailyRecord(
                    epochDay = c.getLong(0),
                    completed = c.getInt(1) != 0,
                    score = c.getInt(2),
                    stars = c.getInt(3),
                    timeSeconds = c.getInt(4)
                )
                result[rec.epochDay] = rec
            }
        }
        return result
    }

    fun upsertDailyRecord(record: DailyRecord) {
        val cv = ContentValues().apply {
            put("epoch_day", record.epochDay)
            put("completed", if (record.completed) 1 else 0)
            put("score", record.score)
            put("stars", record.stars)
            put("time_sec", record.timeSeconds)
        }
        writableDatabase.insertWithOnConflict("daily_challenge", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun incrementPuzzlesPlayed(): Int {
        val next = getPuzzlesPlayed() + 1
        val cv = ContentValues().apply {
            put("key", KEY_PUZZLES_PLAYED)
            put("value", next)
        }
        writableDatabase.insertWithOnConflict("counters", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        return next
    }

    fun getPuzzlesPlayed(): Int {
        readableDatabase.rawQuery(
            "SELECT value FROM counters WHERE key = ?",
            arrayOf(KEY_PUZZLES_PLAYED)
        ).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    fun saveActiveSession(snapshot: SavedGameSnapshot) {
        val cv = ContentValues().apply {
            put("id", 1)
            put("snapshot_json", json.encodeToString(snapshot))
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("saved_session", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun loadActiveSession(): SavedGameSnapshot? {
        readableDatabase.rawQuery(
            "SELECT snapshot_json FROM saved_session WHERE id = 1",
            null
        ).use { c ->
            if (!c.moveToFirst()) return null
            val raw = c.getString(0)
            return runCatching { json.decodeFromString<SavedGameSnapshot>(raw) }.getOrNull()
        }
    }

    fun clearActiveSession() {
        writableDatabase.delete("saved_session", "id = 1", null)
    }

    fun clearAllLevelRecords() {
        writableDatabase.delete("level_progress", null, null)
        writableDatabase.delete("saved_session", "id = 1", null)
    }

    companion object {
        private const val DB_NAME = "arrow_puzzle_offline.db"
        private const val DB_VERSION = 1
        private const val KEY_PUZZLES_PLAYED = "puzzles_played"
    }
}
