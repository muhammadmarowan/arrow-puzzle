package com.arrowpuzzle.offline.data

enum class AppThemeMode(val id: String, val title: String, val subtitle: String) {
    LIGHT("light", "Light Theme", "Clean white & deep navy"),
    DARK("dark", "Dark Theme", "Obsidian midnight & luminous blue");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    BENGALI("bn", "বাংলা"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class UserSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val hintsAvailable: Int = DEFAULT_HINTS_PER_LEVEL,
    val highestUnlockedLevel: Int = 1,
    val hasSeenTutorial: Boolean = false
) {
    companion object {
        const val DEFAULT_HINTS_PER_LEVEL = 5
    }
}

data class LevelRecord(
    val levelNumber: Int,
    val stars: Int,
    val bestScore: Int,
    val bestMoves: Int,
    val bestTimeSeconds: Int,
    val completedAtMillis: Long
)

data class DailyRecord(
    val epochDay: Long,
    val completed: Boolean,
    val score: Int,
    val stars: Int,
    val timeSeconds: Int
)

data class OverallStats(
    val levelsCompleted: Int = 0,
    val puzzlesPlayed: Int = 0,
    val bestScore: Int = 0,
    val bestScoreLevel: Int = 0,
    val totalStars: Int = 0,
    val dailyStreak: Int = 0
)
