package com.arrowpuzzle.offline.engine

import kotlinx.serialization.Serializable

enum class GameStatus {
    PLAYING,
    PAUSED,
    COMPLETED,
    GAME_OVER
}

enum class TapOutcome {
    CLEARED,
    BLOCKED,
    IGNORED
}

data class GameSessionState(
    val level: PuzzleLevel,
    val clearedArrowIds: Set<Int> = emptySet(),
    val undoStack: List<Int> = emptyList(),
    val livesRemaining: Int = MAX_LIVES,
    val mistakes: Int = 0,
    val moves: Int = 0,
    val hintsUsed: Int = 0,
    val hintedArrowId: Int? = null,
    val lastBlockedArrowId: Int? = null,
    /** Arrows the player tapped while blocked; they auto-exit as soon as their path clears. */
    val pendingArrowIds: Set<Int> = emptySet(),
    val blockedEventCounter: Int = 0,
    val elapsedSeconds: Int = 0,
    val status: GameStatus = GameStatus.PLAYING
) {
    val totalArrows: Int get() = level.arrows.size
    val clearedCount: Int get() = clearedArrowIds.size
    val remainingArrows: List<ArrowPiece> get() = level.arrows.filter { it.id !in clearedArrowIds }
    val progressFraction: Float get() = if (totalArrows == 0) 1f else clearedCount.toFloat() / totalArrows.toFloat()
    val canUndo: Boolean get() = undoStack.isNotEmpty() && status == GameStatus.PLAYING

    val score: Int
        get() = GameStateMachine.calculateScore(
            arrowCount = totalArrows,
            difficultyScore = level.metrics.score,
            mistakes = mistakes,
            hintsUsed = hintsUsed,
            elapsedSeconds = elapsedSeconds
        )

    val stars: Int
        get() = GameStateMachine.calculateStars(mistakes = mistakes, hintsUsed = hintsUsed)

    fun toSnapshot(): SavedGameSnapshot = SavedGameSnapshot(
        levelNumber = level.levelNumber,
        isDailyChallenge = level.isDailyChallenge,
        dailyEpochDay = level.dailyEpochDay,
        clearedArrowIds = clearedArrowIds.toList(),
        undoStack = undoStack,
        livesRemaining = livesRemaining,
        mistakes = mistakes,
        moves = moves,
        hintsUsed = hintsUsed,
        elapsedSeconds = elapsedSeconds
    )

    companion object {
        const val MAX_LIVES = 3

        fun fromSnapshot(snapshot: SavedGameSnapshot): GameSessionState {
            val level = if (snapshot.isDailyChallenge && snapshot.dailyEpochDay != null) {
                PuzzleGenerator.generateDailyChallenge(snapshot.dailyEpochDay)
            } else {
                PuzzleGenerator.generateLevel(snapshot.levelNumber.coerceAtLeast(1))
            }
            val validIds = level.arrows.map { it.id }.toSet()
            val cleared = snapshot.clearedArrowIds.filter { it in validIds }.toSet()
            val undo = snapshot.undoStack.filter { it in cleared }
            val lives = snapshot.livesRemaining.coerceIn(1, MAX_LIVES)
            val status = if (cleared.size >= level.arrows.size) GameStatus.COMPLETED else GameStatus.PLAYING
            return GameSessionState(
                level = level,
                clearedArrowIds = cleared,
                undoStack = undo,
                livesRemaining = lives,
                mistakes = snapshot.mistakes.coerceAtLeast(0),
                moves = snapshot.moves.coerceAtLeast(cleared.size),
                hintsUsed = snapshot.hintsUsed.coerceAtLeast(0),
                elapsedSeconds = snapshot.elapsedSeconds.coerceAtLeast(0),
                status = status
            )
        }
    }
}

@Serializable
data class SavedGameSnapshot(
    val levelNumber: Int,
    val isDailyChallenge: Boolean,
    val dailyEpochDay: Long?,
    val clearedArrowIds: List<Int>,
    val undoStack: List<Int>,
    val livesRemaining: Int,
    val mistakes: Int,
    val moves: Int,
    val hintsUsed: Int,
    val elapsedSeconds: Int
)

data class TapResult(
    val state: GameSessionState,
    val outcome: TapOutcome,
    val arrowId: Int
)

object GameStateMachine {

    fun startLevel(level: PuzzleLevel): GameSessionState = GameSessionState(level = level)

    fun tapArrow(state: GameSessionState, arrowId: Int): TapResult {
        if (state.status != GameStatus.PLAYING) {
            return TapResult(state, TapOutcome.IGNORED, arrowId)
        }
        val arrow = state.remainingArrows.firstOrNull { it.id == arrowId }
            ?: return TapResult(state, TapOutcome.IGNORED, arrowId)

        val clear = PuzzleSolver.isClear(
            arrow = arrow,
            remainingArrows = state.remainingArrows,
            width = state.level.mask.width,
            height = state.level.mask.height
        )

        return if (clear) {
            val newCleared = state.clearedArrowIds + arrowId
            val completed = newCleared.size >= state.level.arrows.size
            var nextState = state.copy(
                clearedArrowIds = newCleared,
                undoStack = state.undoStack + arrowId,
                moves = state.moves + 1,
                hintedArrowId = if (state.hintedArrowId == arrowId) null else state.hintedArrowId,
                lastBlockedArrowId = null,
                pendingArrowIds = state.pendingArrowIds - arrowId,
                status = if (completed) GameStatus.COMPLETED else GameStatus.PLAYING
            )
            nextState = autoReleasePending(nextState)
            TapResult(nextState, TapOutcome.CLEARED, arrowId)
        } else {
            val nextLives = (state.livesRemaining - 1).coerceAtLeast(0)
            val nextState = state.copy(
                livesRemaining = nextLives,
                mistakes = state.mistakes + 1,
                moves = state.moves + 1,
                lastBlockedArrowId = arrowId,
                pendingArrowIds = state.pendingArrowIds + arrowId,
                blockedEventCounter = state.blockedEventCounter + 1,
                status = if (nextLives == 0) GameStatus.GAME_OVER else GameStatus.PLAYING
            )
            TapResult(nextState, TapOutcome.BLOCKED, arrowId)
        }
    }

    /** Automatically exits every previously-blocked (tapped) arrow whose path has now become clear. */
    fun autoReleasePending(state: GameSessionState): GameSessionState {
        var cur = state
        while (cur.status == GameStatus.PLAYING && cur.pendingArrowIds.isNotEmpty()) {
            val remaining = cur.remainingArrows
            val ready = remaining.filter { a ->
                a.id in cur.pendingArrowIds &&
                    PuzzleSolver.isClear(a, remaining, cur.level.mask.width, cur.level.mask.height)
            }
            if (ready.isEmpty()) break
            val ids = ready.map { it.id }
            val newCleared = cur.clearedArrowIds + ids
            val completed = newCleared.size >= cur.level.arrows.size
            cur = cur.copy(
                clearedArrowIds = newCleared,
                undoStack = cur.undoStack + ids,
                pendingArrowIds = cur.pendingArrowIds - ids.toSet(),
                hintedArrowId = if (cur.hintedArrowId in ids) null else cur.hintedArrowId,
                status = if (completed) GameStatus.COMPLETED else GameStatus.PLAYING
            )
        }
        return cur
    }

    fun undo(state: GameSessionState): GameSessionState {
        if (!state.canUndo) return state
        val lastCleared = state.undoStack.last()
        return state.copy(
            clearedArrowIds = state.clearedArrowIds - lastCleared,
            undoStack = state.undoStack.dropLast(1),
            hintedArrowId = null,
            lastBlockedArrowId = null
        )
    }

    fun applyHint(state: GameSessionState): GameSessionState {
        if (state.status != GameStatus.PLAYING) return state
        val hintId = PuzzleSolver.bestHintArrow(
            remainingArrows = state.remainingArrows,
            width = state.level.mask.width,
            height = state.level.mask.height
        ) ?: return state
        return state.copy(
            hintsUsed = state.hintsUsed + 1,
            hintedArrowId = hintId
        )
    }

    fun restart(state: GameSessionState): GameSessionState = startLevel(state.level)

    fun pause(state: GameSessionState): GameSessionState =
        if (state.status == GameStatus.PLAYING) state.copy(status = GameStatus.PAUSED) else state

    fun resume(state: GameSessionState): GameSessionState =
        if (state.status == GameStatus.PAUSED) state.copy(status = GameStatus.PLAYING) else state

    fun tickSecond(state: GameSessionState): GameSessionState =
        if (state.status == GameStatus.PLAYING) state.copy(elapsedSeconds = state.elapsedSeconds + 1) else state

    fun calculateScore(
        arrowCount: Int,
        difficultyScore: Int,
        mistakes: Int,
        hintsUsed: Int,
        elapsedSeconds: Int
    ): Int {
        val base = arrowCount * 85 + difficultyScore * 12
        val speedBonus = (300 - elapsedSeconds * 3).coerceIn(0, 300)
        val perfectBonus = if (mistakes == 0 && hintsUsed == 0) 250 else 0
        val penalty = mistakes * 160 + hintsUsed * 90
        return (base + speedBonus + perfectBonus - penalty).coerceAtLeast(100)
    }

    fun calculateStars(mistakes: Int, hintsUsed: Int): Int = when {
        mistakes == 0 && hintsUsed <= 1 -> 3
        mistakes <= 1 -> 2
        else -> 1
    }
}
