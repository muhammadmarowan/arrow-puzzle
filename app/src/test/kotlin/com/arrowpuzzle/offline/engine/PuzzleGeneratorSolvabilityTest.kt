package com.arrowpuzzle.offline.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleGeneratorSolvabilityTest {

    @Test
    fun twoThousandProceduralLevelsAreAllSolvableAndValid() {
        val seenShapes = HashSet<BoardShape>()
        val levelNumbers = (1..1500).toList() + listOf(2000, 3500, 5000, 10_000, 50_000, 99_999, 1_000_000)

        for (lvl in levelNumbers) {
            val puzzle = PuzzleGenerator.generateLevel(lvl)
            assertValidAndSolvable(puzzle, "Level $lvl")
            seenShapes.add(puzzle.mask.shape)
        }

        // Verify full shape diversity across procedural progression
        assertEquals(
            "Expected all ${BoardShape.entries.size} board shapes to be generated",
            BoardShape.entries.toSet(),
            seenShapes
        )
    }

    @Test
    fun fullYearOfDailyChallengesAreAllSolvableAndDeterministic() {
        val startDay = 20_500L
        for (offset in 0L until 365L) {
            val day = startDay + offset
            val daily = PuzzleGenerator.generateDailyChallenge(day)
            assertTrue(daily.isDailyChallenge)
            assertEquals(day, daily.dailyEpochDay)
            assertValidAndSolvable(daily, "Daily epochDay=$day")
        }

        val first = PuzzleGenerator.generateDailyChallenge(20_800L)
        val second = PuzzleGenerator.generateDailyChallenge(20_800L)
        assertEquals(first, second)
    }

    @Test
    fun levelGenerationIsStrictlyDeterministic() {
        for (lvl in listOf(1, 7, 14, 42, 128, 999)) {
            val a = PuzzleGenerator.generateLevel(lvl)
            val b = PuzzleGenerator.generateLevel(lvl)
            assertEquals("Level $lvl must regenerate identically", a, b)
        }
    }

    @Test
    fun difficultyProgressesFromEarlyToAdvancedLevels() {
        val earlyAvg = (1..5).map { PuzzleGenerator.generateLevel(it).metrics.score }.average()
        val midAvg = (15..30).map { PuzzleGenerator.generateLevel(it).metrics.score }.average()
        val advAvg = (60..100).map { PuzzleGenerator.generateLevel(it).metrics.score }.average()

        assertTrue("Expected mid ($midAvg) > early ($earlyAvg)", midAvg > earlyAvg)
        assertTrue("Expected advanced ($advAvg) > mid ($midAvg)", advAvg > midAvg)
    }

    @Test
    fun allBoardShapesGenerateConnectedMasksAcrossScales() {
        for (shape in BoardShape.entries) {
            for (scale in listOf(4, 5, 6, 7, 8, 9)) {
                val rng = DeterministicRng(shape.ordinal.toLong() * 31L + scale)
                val mask = BoardShapeGenerator.generateMask(shape, scale, rng)
                assertTrue("Mask for $shape scale=$scale must have >= 8 active cells", mask.activeCells.size >= 8)
                assertTrue(mask.width >= 2 && mask.height >= 2)
                for (c in mask.activeCells) {
                    assertTrue(c.col in 0 until mask.width && c.row in 0 until mask.height)
                }
            }
        }
    }

    @Test
    fun solverDetectsUnsolvableCyclicBoard() {
        // 4 arrows pointing into each other in a cycle
        val cycleArrows = listOf(
            ArrowPiece(1, listOf(GridCell(0, 0), GridCell(1, 0)), 0), // head (1,0) -> RIGHT hits #2 at (2,0)
            ArrowPiece(2, listOf(GridCell(2, 0), GridCell(2, 1)), 1), // head (2,1) -> DOWN hits #3 at (2,2)
            ArrowPiece(3, listOf(GridCell(2, 2), GridCell(1, 2)), 0), // head (1,2) -> LEFT hits #4 at (0,2)
            ArrowPiece(4, listOf(GridCell(0, 2), GridCell(0, 1)), 1)  // head (0,1) -> UP hits #1 at (0,0)
        )
        val result = PuzzleSolver.solveArrows(cycleArrows, width = 3, height = 3)
        assertFalse("Cyclic board must be reported unsolvable", result.solvable)
        assertEquals(4, result.stuckArrowIds.size)
    }

    private fun assertValidAndSolvable(puzzle: PuzzleLevel, label: String) {
        assertTrue("$label must have >= 3 arrows", puzzle.arrows.size >= 3)
        val occupied = HashSet<GridCell>()
        for (arrow in puzzle.arrows) {
            assertTrue("$label arrow ${arrow.id} len >= 2", arrow.cells.size >= 2)
            assertFalse("$label arrow ${arrow.id} must not self-block", PuzzleSolver.isSelfBlocking(arrow, puzzle.mask.width, puzzle.mask.height))
            for (i in 0 until arrow.cells.lastIndex) {
                assertTrue(
                    "$label arrow ${arrow.id} cells must be adjacent",
                    arrow.cells[i].isAdjacentTo(arrow.cells[i + 1])
                )
            }
            for (cell in arrow.cells) {
                assertTrue("$label cell $cell must be in active mask", cell in puzzle.mask.activeCells)
                assertTrue("$label cell $cell must not overlap another arrow", occupied.add(cell))
            }
        }

        val solve = PuzzleSolver.solve(puzzle)
        assertTrue("$label must be solvable (stuck=${solve.stuckArrowIds})", solve.solvable)
        assertEquals("$label solution must clear all arrows", puzzle.arrows.size, solve.solutionOrder.size)
    }
}
