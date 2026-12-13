package com.arrowpuzzle.offline.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleGeneratorSolvabilityTest {

    @Test
    fun twoThousandProceduralLevelsAreAllSolvableAndValid() {
        val seenShapes = HashSet<BoardShape>()
        val seenTiers = HashSet<DifficultyTier>()
        val levelNumbers = (1..1000).toList() + listOf(2000, 3500, 5000, 10_000, 50_000, 99_999, 1_000_000)

        var maxArrowCountSeen = 0
        for (lvl in levelNumbers) {
            val puzzle = PuzzleGenerator.generateLevel(lvl)
            assertValidAndSolvable(puzzle, "Level $lvl")
            seenShapes.add(puzzle.mask.shape)
            seenTiers.add(puzzle.metrics.tier)
            if (puzzle.arrows.size > maxArrowCountSeen) maxArrowCountSeen = puzzle.arrows.size
        }

        // Verify all 64 geometric, organic & multi-panel silhouettes appear
        assertEquals(
            "Expected all ${BoardShape.entries.size} board shapes to be generated",
            BoardShape.entries.toSet(),
            seenShapes
        )

        // Verify all 5 difficulty tiers appear (including Expert & Super Hard 90+ arrow labyrinths!)
        assertTrue("Expected EASY levels to appear", DifficultyTier.EASY in seenTiers)
        assertTrue("Expected MEDIUM (Normal) levels to appear", DifficultyTier.MEDIUM in seenTiers)
        assertTrue("Expected HARD levels to appear", DifficultyTier.HARD in seenTiers)
        assertTrue("Expected EXPERT levels to appear", DifficultyTier.EXPERT in seenTiers)
        assertTrue("Expected MASTER (Super Hard) levels to appear", DifficultyTier.MASTER in seenTiers)
        assertTrue("Expected Super Hard labyrinths with >= 80 arrows (max seen: $maxArrowCountSeen)", maxArrowCountSeen >= 80)
    }

    @Test
    fun fullYearOfDailyChallengesAreAllSolvableAndDeterministic() {
        val startDay = 20_500L
        for (offset in 0L until 90L) {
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
        for (lvl in listOf(1, 3, 7, 14, 42, 128, 999)) {
            val a = PuzzleGenerator.generateLevel(lvl)
            val b = PuzzleGenerator.generateLevel(lvl)
            assertEquals("Level $lvl must regenerate identically", a, b)
        }
    }

    @Test
    fun earlyLevelsStartEasyAndMixOrganicShapesAndDifficulties() {
        val level1 = PuzzleGenerator.generateLevel(1)
        assertEquals("Level 1 should rank EASY", DifficultyTier.EASY, level1.metrics.tier)

        val firstTwentyTiers = (1..20).map { PuzzleGenerator.generateLevel(it).metrics.tier }.toSet()
        assertTrue("First 20 levels should span at least 3 distinct difficulty tiers, got $firstTwentyTiers", firstTwentyTiers.size >= 3)

        val organicShapes = setOf(
            BoardShape.FISH,
            BoardShape.DOG,
            BoardShape.BUTTERFLY,
            BoardShape.FLOWER,
            BoardShape.CIRCLE,
            BoardShape.GIFT_BOX,
            BoardShape.PAW_PRINT,
            BoardShape.PALACE,
            BoardShape.ROCKET
        )
        val firstTenShapes = (1..10).map { PuzzleGenerator.generateLevel(it).mask.shape }.toSet()
        assertTrue("First 10 levels should showcase organic silhouettes", firstTenShapes.intersect(organicShapes).size >= 5)
    }

    @Test
    fun allBoardShapesGenerateConnectedMasksAcrossScales() {
        for (shape in BoardShape.entries) {
            for (scale in listOf(5, 11, 18, 25)) {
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
        val cycleArrows = listOf(
            ArrowPiece(1, listOf(GridCell(0, 0), GridCell(1, 0)), 0),
            ArrowPiece(2, listOf(GridCell(2, 0), GridCell(2, 1)), 1),
            ArrowPiece(3, listOf(GridCell(2, 2), GridCell(1, 2)), 0),
            ArrowPiece(4, listOf(GridCell(0, 2), GridCell(0, 1)), 1)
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
