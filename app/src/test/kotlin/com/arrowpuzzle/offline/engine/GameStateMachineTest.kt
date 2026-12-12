package com.arrowpuzzle.offline.engine

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameStateMachineTest {

    @Test
    fun clearingAllArrowsInSolutionOrderCompletesLevel() {
        val level = PuzzleGenerator.generateLevel(14)
        val solution = PuzzleSolver.solve(level)
        assertTrue(solution.solvable)

        var state = GameStateMachine.startLevel(level)
        for ((index, arrowId) in solution.solutionOrder.withIndex()) {
            val tap = GameStateMachine.tapArrow(state, arrowId)
            assertEquals("Step $index arrow $arrowId should be clear", TapOutcome.CLEARED, tap.outcome)
            state = tap.state
        }

        assertEquals(GameStatus.COMPLETED, state.status)
        assertEquals(level.arrows.size, state.clearedCount)
        assertEquals(3, state.stars)
        assertTrue(state.score >= 100)
    }

    @Test
    fun threeBlockedTapsTriggerGameOver() {
        // Construct a small deterministic board with one definitely blocked arrow
        val mask = BoardMask(
            shape = BoardShape.SQUARE,
            width = 4,
            height = 4,
            activeCells = (0 until 4).flatMap { r -> (0 until 4).map { c -> GridCell(c, r) } }.toSet()
        )
        val blocker = ArrowPiece(1, listOf(GridCell(2, 1), GridCell(2, 0)), 0) // UP clear
        val blocked = ArrowPiece(2, listOf(GridCell(0, 1), GridCell(1, 1)), 1) // RIGHT blocked by #1 at (2,1)
        val solve = PuzzleSolver.solveArrows(listOf(blocker, blocked), 4, 4)
        val level = PuzzleLevel(
            levelNumber = 1,
            seed = 1L,
            mask = mask,
            arrows = listOf(blocker, blocked),
            metrics = PuzzleSolver.evaluateDifficulty(mask, listOf(blocker, blocked), solve)
        )

        var state = GameStateMachine.startLevel(level)
        repeat(2) { i ->
            val res = GameStateMachine.tapArrow(state, blocked.id)
            assertEquals(TapOutcome.BLOCKED, res.outcome)
            assertEquals(GameStatus.PLAYING, res.state.status)
            assertEquals(GameSessionState.MAX_LIVES - (i + 1), res.state.livesRemaining)
            state = res.state
        }

        val third = GameStateMachine.tapArrow(state, blocked.id)
        assertEquals(TapOutcome.BLOCKED, third.outcome)
        assertEquals(0, third.state.livesRemaining)
        assertEquals(GameStatus.GAME_OVER, third.state.status)
    }

    @Test
    fun undoRestoresLastClearedArrowAndHintSelectsClearableArrow() {
        val level = PuzzleGenerator.generateLevel(8)
        val start = GameStateMachine.startLevel(level)

        val hinted = GameStateMachine.applyHint(start)
        assertNotNull(hinted.hintedArrowId)
        val hintId = hinted.hintedArrowId!!
        assertEquals(1, hinted.hintsUsed)

        val cleared = GameStateMachine.tapArrow(hinted, hintId)
        assertEquals(TapOutcome.CLEARED, cleared.outcome)
        assertEquals(1, cleared.state.clearedCount)
        assertTrue(cleared.state.canUndo)

        val undone = GameStateMachine.undo(cleared.state)
        assertEquals(0, undone.clearedCount)
        assertTrue(hintId in undone.remainingArrows.map { it.id })
    }

    @Test
    fun pauseResumeTimerAndSnapshotRoundTripWorkCorrectly() {
        val level = PuzzleGenerator.generateLevel(12)
        val solution = PuzzleSolver.solve(level)
        var state = GameStateMachine.startLevel(level)
        state = GameStateMachine.tapArrow(state, solution.solutionOrder.first()).state
        state = GameStateMachine.tickSecond(state)
        state = GameStateMachine.tickSecond(state)
        assertEquals(2, state.elapsedSeconds)

        val paused = GameStateMachine.pause(state)
        assertEquals(GameStatus.PAUSED, paused.status)
        assertEquals(2, GameStateMachine.tickSecond(paused).elapsedSeconds) // Does not tick while paused

        val resumed = GameStateMachine.resume(paused)
        assertEquals(GameStatus.PLAYING, resumed.status)

        // Serialize snapshot & restore as if app restarted
        val json = Json.encodeToString(resumed.toSnapshot())
        val decoded = Json.decodeFromString<SavedGameSnapshot>(json)
        val restored = GameSessionState.fromSnapshot(decoded)
        assertEquals(resumed.level.levelNumber, restored.level.levelNumber)
        assertEquals(resumed.clearedArrowIds, restored.clearedArrowIds)
        assertEquals(resumed.livesRemaining, restored.livesRemaining)
        assertEquals(resumed.elapsedSeconds, restored.elapsedSeconds)
    }
}
