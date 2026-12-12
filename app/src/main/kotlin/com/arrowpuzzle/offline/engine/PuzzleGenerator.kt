package com.arrowpuzzle.offline.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic, unlimited procedural labyrinth-arrow generator.
 *
 * Uses **Onion-Peeling Constructive Packing**:
 * Arrows are peeled layer-by-layer from the active board silhouette in exact valid
 * solution order. Every outer arrow naturally wraps around and blocks inner arrows
 * (forming interlocking L-bends, C-wraps, U-hooks, and straight darts covering ~95-100%
 * of the board's grid dots), while guaranteeing 100% mathematical solvability.
 */
object PuzzleGenerator {

    private data class LevelSpec(
        val boardScale: Int,
        val minArrowLen: Int,
        val maxArrowLen: Int,
        val bendPreference: Float,
        val targetMinDepth: Int,
        val candidateAttempts: Int
    )

    fun generateLevel(levelNumber: Int): PuzzleLevel {
        require(levelNumber >= 1) { "Level number must be >= 1" }
        val seed = DeterministicRng.seedForLevel(levelNumber)
        val rng = DeterministicRng(seed)
        val shape = BoardShapeGenerator.selectShapeForLevel(levelNumber, rng)
        val spec = specForLevel(levelNumber)
        return generateInternal(
            levelNumber = levelNumber,
            seed = seed,
            shape = shape,
            spec = spec,
            isDailyChallenge = false,
            dailyEpochDay = null
        )
    }

    fun generateDailyChallenge(epochDay: Long): PuzzleLevel {
        val seed = DeterministicRng.seedForDaily(epochDay)
        val rng = DeterministicRng(seed)
        val dailyShapes = listOf(
            BoardShape.DIAMOND,
            BoardShape.PLUS,
            BoardShape.CROSS_X,
            BoardShape.HOLLOW_RING,
            BoardShape.SPIRAL,
            BoardShape.OCTAGON,
            BoardShape.HEART,
            BoardShape.CHEVRON,
            BoardShape.U_SHAPE,
            BoardShape.H_SHAPE,
            BoardShape.T_SHAPE,
            BoardShape.IRREGULAR_POLYGON
        )
        val shape = dailyShapes[rng.nextInt(dailyShapes.size)]
        val spec = LevelSpec(
            boardScale = 7 + rng.nextInt(2), // 7 or 8
            minArrowLen = 3,
            maxArrowLen = 10,
            bendPreference = 0.65f,
            targetMinDepth = 5,
            candidateAttempts = 5
        )
        return generateInternal(
            levelNumber = 0,
            seed = seed,
            shape = shape,
            spec = spec,
            isDailyChallenge = true,
            dailyEpochDay = epochDay
        )
    }

    private fun specForLevel(levelNumber: Int): LevelSpec = when {
        levelNumber == 1 -> LevelSpec(
            boardScale = 4,
            minArrowLen = 3,
            maxArrowLen = 6,
            bendPreference = 0.50f,
            targetMinDepth = 2,
            candidateAttempts = 4
        )
        levelNumber <= 4 -> LevelSpec(
            boardScale = 5,
            minArrowLen = 3,
            maxArrowLen = 9,
            bendPreference = 0.60f,
            targetMinDepth = 3,
            candidateAttempts = 4
        )
        levelNumber <= 12 -> LevelSpec(
            boardScale = 6,
            minArrowLen = 3,
            maxArrowLen = 10,
            bendPreference = 0.65f,
            targetMinDepth = 4,
            candidateAttempts = 4
        )
        levelNumber <= 28 -> LevelSpec(
            boardScale = 7,
            minArrowLen = 3,
            maxArrowLen = 11,
            bendPreference = 0.68f,
            targetMinDepth = 5,
            candidateAttempts = 4
        )
        levelNumber <= 60 -> LevelSpec(
            boardScale = 8,
            minArrowLen = 3,
            maxArrowLen = 12,
            bendPreference = 0.72f,
            targetMinDepth = 6,
            candidateAttempts = 4
        )
        else -> {
            val wave = (levelNumber - 1) % 6
            val scale = when (wave) {
                0, 3 -> 8
                else -> 9
            }
            LevelSpec(
                boardScale = scale,
                minArrowLen = 3,
                maxArrowLen = 12,
                bendPreference = 0.74f,
                targetMinDepth = 7,
                candidateAttempts = 4
            )
        }
    }

    private fun generateInternal(
        levelNumber: Int,
        seed: Long,
        shape: BoardShape,
        spec: LevelSpec,
        isDailyChallenge: Boolean,
        dailyEpochDay: Long?
    ): PuzzleLevel {
        var bestLevel: PuzzleLevel? = null
        var bestFitness = Float.NEGATIVE_INFINITY

        for (attempt in 0 until spec.candidateAttempts) {
            val attemptRng = DeterministicRng(seed xor ((attempt.toLong() + 1L) * 0x517CC1B727220A95L))
            val mask = BoardShapeGenerator.generateMask(shape, spec.boardScale, attemptRng)
            val arrows = peelLabyrinthArrows(mask, spec, attemptRng)
            if (arrows.size < 3) continue

            val solveResult = PuzzleSolver.solveArrows(arrows, mask.width, mask.height)
            if (!solveResult.solvable) continue

            val metrics = PuzzleSolver.evaluateDifficulty(mask, arrows, solveResult)
            val fitness = computeFitness(metrics, spec)
            if (fitness > bestFitness) {
                bestFitness = fitness
                bestLevel = PuzzleLevel(
                    levelNumber = levelNumber,
                    seed = seed,
                    isDailyChallenge = isDailyChallenge,
                    dailyEpochDay = dailyEpochDay,
                    mask = mask,
                    arrows = arrows,
                    metrics = metrics
                )
            }
        }

        return bestLevel ?: buildGuaranteedFallback(levelNumber, seed, isDailyChallenge, dailyEpochDay)
    }

    private fun computeFitness(metrics: DifficultyMetrics, spec: LevelSpec): Float {
        val coverageScore = metrics.coverageRatio * 45f
        val depthScore = min(metrics.dependencyDepth, spec.targetMinDepth + 4) * 5.5f
        val bendScore = metrics.bendRatio * 18f
        return coverageScore + depthScore + bendScore
    }

    private data class ExitCandidate(
        val head: GridCell,
        val neck: GridCell,
        val dir: Direction,
        val boundaryScore: Float
    )

    /**
     * Peels interlocking multi-bend arrows from the outside inward.
     * At every step, any arrow chosen has a 100% clear forward ray with respect to
     * ALL remaining cells (its own body + all inner arrows), guaranteeing acyclicity!
     */
    private fun peelLabyrinthArrows(
        mask: BoardMask,
        spec: LevelSpec,
        rng: DeterministicRng
    ): List<ArrowPiece> {
        val remaining = LinkedHashSet<GridCell>(mask.activeCells)
        val peeled = ArrayList<ArrowPiece>()
        var nextId = 1

        fun degreeInRemaining(cell: GridCell): Int =
            Direction.entries.count { cell.step(it) in remaining }

        fun pruneIsolatedSingles() {
            val singles = remaining.filter { c ->
                Direction.entries.none { d -> c.step(d) in remaining }
            }
            remaining.removeAll(singles.toSet())
        }

        fun isRayClearOfRemaining(head: GridCell, dir: Direction): Boolean {
            var cur = head.step(dir)
            while (cur.col in 0 until mask.width && cur.row in 0 until mask.height) {
                if (cur in remaining) return false
                cur = cur.step(dir)
            }
            return true
        }

        pruneIsolatedSingles()

        while (remaining.size >= 2) {
            // Collect valid (head, dir) candidates whose forward ray hits ZERO remaining cells
            val candidates = ArrayList<ExitCandidate>()
            for (head in remaining) {
                val headDeg = degreeInRemaining(head)
                for (dir in Direction.entries) {
                    val neck = head.step(dir.opposite)
                    if (neck !in remaining) continue
                    if (!isRayClearOfRemaining(head, dir)) continue

                    // Prefer boundary/corner heads (lower degree) so outer layers wrap cleanly around the core
                    val degBonus = (4 - headDeg) * 2.2f
                    val jitter = rng.nextFloat() * 2.5f
                    candidates.add(ExitCandidate(head, neck, dir, degBonus + jitter))
                }
            }

            if (candidates.isEmpty()) break

            // Pick among top boundary candidates
            candidates.sortByDescending { it.boundaryScore }
            val pickIdx = rng.nextInt(min(6, candidates.size))
            val chosen = candidates[pickIdx]

            val targetLen = if (remaining.size <= 4) {
                remaining.size
            } else {
                rng.nextInt(spec.minArrowLen, min(spec.maxArrowLen, max(spec.minArrowLen + 1, remaining.size)) + 1)
            }

            val bodyTailToHead = traceBoundaryHuggingPath(
                head = chosen.head,
                neck = chosen.neck,
                targetLen = targetLen,
                bendPreference = spec.bendPreference,
                remaining = remaining,
                rng = rng
            )

            val arrow = ArrowPiece(
                id = nextId++,
                cells = bodyTailToHead,
                colorSlot = 0
            )
            peeled.add(arrow)
            remaining.removeAll(bodyTailToHead.toSet())
            pruneIsolatedSingles()
        }

        // Shuffle IDs/order deterministically so internal array order doesn't trivially reveal solution order
        val shuffled = peeled.toMutableList()
        rng.shuffle(shuffled)
        return shuffled.mapIndexed { idx, piece ->
            piece.copy(id = idx + 1, colorSlot = idx % 2)
        }
    }

    /**
     * Walks backwards from [head] -> [neck] -> ... -> tail inside [remaining],
     * hugging the perimeter so outer arrows form sleek L / C / U wraps around inner arrows
     * without fragmenting the remaining core into 1-cell islands.
     */
    private fun traceBoundaryHuggingPath(
        head: GridCell,
        neck: GridCell,
        targetLen: Int,
        bendPreference: Float,
        remaining: Set<GridCell>,
        rng: DeterministicRng
    ): List<GridCell> {
        val visited = LinkedHashSet<GridCell>(targetLen + 2)
        visited.add(head)
        visited.add(neck)

        var current = neck
        var prevDir = Direction.between(head, neck)

        while (visited.size < targetLen) {
            val validMoves = ArrayList<Pair<Direction, Float>>()
            for (d in Direction.entries) {
                val nxt = current.step(d)
                if (nxt !in remaining || nxt in visited) continue

                // Check if stepping to nxt would strand any neighbor of current as an isolated 1-cell orphan
                var createsOrphan = false
                for (checkDir in Direction.entries) {
                    val adj = current.step(checkDir)
                    if (adj == nxt || adj !in remaining || adj in visited) continue
                    val adjRemainingNeighbors = Direction.entries.count { nd ->
                        val nn = adj.step(nd)
                        nn in remaining && nn !in visited && nn != nxt
                    }
                    if (adjRemainingNeighbors == 0) {
                        createsOrphan = true
                        break
                    }
                }

                // Count how many free neighbors nxt itself has (lower = hugs boundary & rescues leaves!)
                val nxtFreeDeg = Direction.entries.count { nd ->
                    val nn = nxt.step(nd)
                    nn in remaining && nn !in visited
                }

                var score = (4 - nxtFreeDeg) * 3.0f + rng.nextFloat() * 1.4f
                if (nxtFreeDeg == 0) score += 6.0f // Immediately absorb dead-end leaf!
                if (createsOrphan) score -= 12.0f
                val isTurn = d != prevDir
                if (isTurn && rng.nextBoolean(bendPreference)) {
                    score += 2.4f
                } else if (!isTurn && !rng.nextBoolean(bendPreference)) {
                    score += 1.8f
                }

                validMoves.add(d to score)
            }

            if (validMoves.isEmpty()) break
            val bestDir = validMoves.maxBy { it.second }.first
            val nextCell = current.step(bestDir)
            visited.add(nextCell)
            prevDir = bestDir
            current = nextCell
        }

        // visited is [head, neck, ..., tail]; reverse so it's [tail, ..., neck, head]
        val list = visited.toMutableList()
        list.reverse()
        return list
    }

    private fun buildGuaranteedFallback(
        levelNumber: Int,
        seed: Long,
        isDailyChallenge: Boolean,
        dailyEpochDay: Long?
    ): PuzzleLevel {
        val mask = BoardShapeGenerator.generateMask(BoardShape.SQUARE, 5, DeterministicRng(seed))
        // Clean interlocking labyrinth matching the video's Level 2 structure
        val arrows = listOf(
            ArrowPiece(1, listOf(GridCell(3, 0), GridCell(4, 0), GridCell(4, 1), GridCell(4, 2), GridCell(4, 3), GridCell(4, 4)), 0),
            ArrowPiece(2, listOf(GridCell(2, 3), GridCell(3, 3)), 1),
            ArrowPiece(3, listOf(GridCell(3, 4), GridCell(2, 4), GridCell(1, 4), GridCell(0, 4), GridCell(0, 3), GridCell(0, 2), GridCell(0, 1), GridCell(0, 0), GridCell(1, 0), GridCell(2, 0)), 0),
            ArrowPiece(4, listOf(GridCell(3, 2), GridCell(3, 1), GridCell(2, 1), GridCell(1, 1)), 1),
            ArrowPiece(5, listOf(GridCell(1, 3), GridCell(1, 2)), 0),
            ArrowPiece(6, listOf(GridCell(2, 2), GridCell(2, 3)).let { listOf(GridCell(2, 1), GridCell(2, 2)) }, 1)
        ).let {
            // Strictly non-overlapping 5x5 interlocking spiral
            listOf(
                ArrowPiece(1, listOf(GridCell(3, 0), GridCell(4, 0), GridCell(4, 1), GridCell(4, 2), GridCell(4, 3), GridCell(4, 4)), 0),
                ArrowPiece(2, listOf(GridCell(3, 4), GridCell(2, 4), GridCell(1, 4), GridCell(0, 4), GridCell(0, 3), GridCell(0, 2), GridCell(0, 1), GridCell(0, 0), GridCell(1, 0), GridCell(2, 0)), 1),
                ArrowPiece(3, listOf(GridCell(2, 3), GridCell(3, 3)), 0),
                ArrowPiece(4, listOf(GridCell(3, 2), GridCell(3, 1), GridCell(2, 1), GridCell(1, 1)), 1),
                ArrowPiece(5, listOf(GridCell(2, 2), GridCell(1, 2), GridCell(1, 3)), 0)
            )
        }
        val solve = PuzzleSolver.solveArrows(arrows, mask.width, mask.height)
        val metrics = PuzzleSolver.evaluateDifficulty(mask, arrows, solve)
        return PuzzleLevel(
            levelNumber = levelNumber,
            seed = seed,
            isDailyChallenge = isDailyChallenge,
            dailyEpochDay = dailyEpochDay,
            mask = mask,
            arrows = arrows,
            metrics = metrics
        )
    }
}
