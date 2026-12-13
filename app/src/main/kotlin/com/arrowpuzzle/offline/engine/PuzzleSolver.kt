package com.arrowpuzzle.offline.engine

import kotlin.math.roundToInt

data class SolveResult(
    val solvable: Boolean,
    val solutionOrder: List<Int>,
    val dependencyDepth: Int,
    val stuckArrowIds: List<Int>
)

/**
 * Exact dependency-graph solver, cycle detector, smart hint selector,
 * and internal difficulty scorer for Arrow Puzzle boards.
 */
object PuzzleSolver {

    /** Returns every grid cell strictly ahead of [arrow.head] along [arrow.direction] inside the bounding box. */
    fun forwardRay(arrow: ArrowPiece, width: Int, height: Int): List<GridCell> {
        val dir = arrow.direction
        val ray = ArrayList<GridCell>()
        var cur = arrow.head.step(dir)
        while (cur.col in 0 until width && cur.row in 0 until height) {
            ray.add(cur)
            cur = cur.step(dir)
        }
        return ray
    }

    /** True if any part of the arrow's own body lies on its exit ray (illegal self-blocking). */
    fun isSelfBlocking(arrow: ArrowPiece, width: Int, height: Int): Boolean {
        val bodySet = arrow.cells.toHashSet()
        val dir = arrow.direction
        var cur = arrow.head.step(dir)
        while (cur.col in 0 until width && cur.row in 0 until height) {
            if (cur in bodySet) return true
            cur = cur.step(dir)
        }
        return false
    }

    /** Returns IDs of remaining arrows blocking [arrow]'s exit path. */
    fun findBlockers(
        arrow: ArrowPiece,
        remainingArrows: List<ArrowPiece>,
        width: Int,
        height: Int
    ): List<Int> {
        val ownerByCell = HashMap<GridCell, Int>(remainingArrows.size * 4)
        for (piece in remainingArrows) {
            if (piece.id == arrow.id) continue
            for (cell in piece.cells) {
                ownerByCell[cell] = piece.id
            }
        }
        val blockers = LinkedHashSet<Int>()
        val dir = arrow.direction
        var cur = arrow.head.step(dir)
        while (cur.col in 0 until width && cur.row in 0 until height) {
            val owner = ownerByCell[cur]
            if (owner != null) blockers.add(owner)
            cur = cur.step(dir)
        }
        return blockers.toList()
    }

    fun isClear(
        arrow: ArrowPiece,
        remainingArrows: List<ArrowPiece>,
        width: Int,
        height: Int
    ): Boolean = findBlockers(arrow, remainingArrows, width, height).isEmpty()

    /**
     * Checks whether [arrows] form any cycle in the blocking dependency graph.
     * Edge A -> B means "A is blocked by B (B must be cleared before A)".
     */
    fun hasCycle(arrows: List<ArrowPiece>, width: Int, height: Int): Boolean {
        return !solveArrows(arrows, width, height).solvable
    }

    /**
     * Iteratively peels waves of unblocked arrows (Kahn's topological peel).
     * A puzzle is solvable if and only if every arrow is peeled.
     */
    fun solveArrows(arrows: List<ArrowPiece>, width: Int, height: Int): SolveResult {
        if (arrows.isEmpty()) {
            return SolveResult(solvable = true, solutionOrder = emptyList(), dependencyDepth = 0, stuckArrowIds = emptyList())
        }

        val cellOwner = HashMap<GridCell, Int>(arrows.size * 4)
        for (a in arrows) {
            for (c in a.cells) {
                cellOwner[c] = a.id
            }
        }

        // blockers[a] = set of arrows blocking a; dependents[b] = arrows blocked by b
        val blockers = HashMap<Int, MutableSet<Int>>(arrows.size)
        val dependents = HashMap<Int, MutableList<Int>>(arrows.size)
        for (a in arrows) {
            blockers[a.id] = HashSet()
            dependents[a.id] = ArrayList()
        }

        for (a in arrows) {
            val dir = a.direction
            var cur = a.head.step(dir)
            while (cur.col in 0 until width && cur.row in 0 until height) {
                val owner = cellOwner[cur]
                if (owner != null) {
                    if (owner == a.id) {
                        // Self-blocking arrow can never be cleared
                        return SolveResult(
                            solvable = false,
                            solutionOrder = emptyList(),
                            dependencyDepth = 0,
                            stuckArrowIds = arrows.map { it.id }
                        )
                    }
                    if (blockers[a.id]!!.add(owner)) {
                        dependents[owner]!!.add(a.id)
                    }
                }
                cur = cur.step(dir)
            }
        }

        val solutionOrder = ArrayList<Int>(arrows.size)
        var currentWave = arrows.filter { blockers[it.id]!!.isEmpty() }.map { it.id }.sorted()
        var depth = 0

        while (currentWave.isNotEmpty()) {
            depth++
            val nextWave = ArrayList<Int>()
            for (clearedId in currentWave) {
                solutionOrder.add(clearedId)
                for (depId in dependents[clearedId]!!) {
                    val depBlockers = blockers[depId]!!
                    depBlockers.remove(clearedId)
                    if (depBlockers.isEmpty()) {
                        nextWave.add(depId)
                    }
                }
            }
            nextWave.sort()
            currentWave = nextWave
        }

        val solvedSet = solutionOrder.toHashSet()
        val stuck = arrows.filter { it.id !in solvedSet }.map { it.id }
        return SolveResult(
            solvable = stuck.isEmpty(),
            solutionOrder = solutionOrder,
            dependencyDepth = depth,
            stuckArrowIds = stuck
        )
    }

    fun solve(level: PuzzleLevel): SolveResult =
        solveArrows(level.arrows, level.mask.width, level.mask.height)

    /**
     * Selects the highest-impact clearable arrow for the Smart Hint system:
     * prefers an unblocked arrow that unblocks the most other arrows.
     */
    fun bestHintArrow(
        remainingArrows: List<ArrowPiece>,
        width: Int,
        height: Int
    ): Int? {
        if (remainingArrows.isEmpty()) return null

        val cellOwner = HashMap<GridCell, Int>(remainingArrows.size * 4)
        for (a in remainingArrows) {
            for (c in a.cells) cellOwner[c] = a.id
        }

        val clearIds = ArrayList<Int>()
        val unlockedCount = HashMap<Int, Int>()

        for (a in remainingArrows) {
            val blockedBy = HashSet<Int>()
            val dir = a.direction
            var cur = a.head.step(dir)
            while (cur.col in 0 until width && cur.row in 0 until height) {
                val owner = cellOwner[cur]
                if (owner != null && owner != a.id) blockedBy.add(owner)
                cur = cur.step(dir)
            }
            if (blockedBy.isEmpty()) {
                clearIds.add(a.id)
            } else {
                for (b in blockedBy) {
                    unlockedCount[b] = (unlockedCount[b] ?: 0) + 1
                }
            }
        }

        return clearIds.maxWithOrNull(
            compareBy<Int> { unlockedCount[it] ?: 0 }.thenByDescending { -it }
        )
    }

    fun evaluateDifficulty(
        mask: BoardMask,
        arrows: List<ArrowPiece>,
        solveResult: SolveResult
    ): DifficultyMetrics {
        val arrowCount = arrows.size
        val activeCells = mask.activeCells.size.coerceAtLeast(1)
        val occupiedCells = arrows.sumOf { it.cells.size }
        val coverage = (occupiedCells.toFloat() / activeCells.toFloat()).coerceIn(0f, 1f)
        val bentCount = arrows.count { it.bendCount > 0 }
        val bendRatio = if (arrowCount > 0) bentCount.toFloat() / arrowCount.toFloat() else 0f
        val avgLength = if (arrowCount > 0) occupiedCells.toFloat() / arrowCount.toFloat() else 0f
        val depth = solveResult.dependencyDepth

        // Calibrated 5-tier workload difficulty scoring (Easy -> Normal -> Hard -> Expert -> Super Hard)
        // Scales honestly from 6-arrow compact boards up to 110+ arrow multi-chamber Expert & Super Hard labyrinths!
        val rawScore = (
            arrowCount * 0.78f +
                activeCells * 0.065f +
                depth * 0.95f +
                bendRatio * 5.0f
            ).roundToInt().coerceIn(5, 100)

        val tier = when {
            arrowCount <= 13 && rawScore < 24 -> DifficultyTier.EASY
            rawScore < 22 -> DifficultyTier.EASY
            rawScore < 42 -> DifficultyTier.MEDIUM
            rawScore < 64 -> DifficultyTier.HARD
            rawScore < 84 -> DifficultyTier.EXPERT
            else -> DifficultyTier.MASTER
        }

        return DifficultyMetrics(
            arrowCount = arrowCount,
            activeCellCount = activeCells,
            coverageRatio = coverage,
            dependencyDepth = depth,
            bendRatio = bendRatio,
            avgLength = avgLength,
            score = rawScore,
            tier = tier
        )
    }
}
