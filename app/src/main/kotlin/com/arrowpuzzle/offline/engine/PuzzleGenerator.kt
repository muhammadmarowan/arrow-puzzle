package com.arrowpuzzle.offline.engine

import kotlin.math.min

/**
 * Deterministic, unlimited procedural level generator.
 *
 * Guarantees:
 * - Every level number (1..Int.MAX_VALUE) regenerates identically offline.
 * - Board shape, size, arrow count, bend complexity, and dependency depth evolve smoothly.
 * - Every generated puzzle is mathematically verified solvable by [PuzzleSolver].
 */
object PuzzleGenerator {

    private data class LevelSpec(
        val boardScale: Int,
        val targetArrows: Int,
        val maxArrowLength: Int,
        val bendProbability: Float,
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
        // Daily challenges feature varied sculpted shapes at medium-hard difficulty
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
            boardScale = 6 + rng.nextInt(2), // 6 or 7
            targetArrows = 14,
            maxArrowLength = 5,
            bendProbability = 0.55f,
            targetMinDepth = 4,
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
        levelNumber <= 3 -> LevelSpec(
            boardScale = 4,
            targetArrows = 4 + levelNumber, // 5, 6, 7
            maxArrowLength = 3,
            bendProbability = if (levelNumber == 1) 0.15f else 0.30f,
            targetMinDepth = 2,
            candidateAttempts = 3
        )
        levelNumber <= 10 -> LevelSpec(
            boardScale = 5,
            targetArrows = 7 + (levelNumber - 3) / 2, // 7..10
            maxArrowLength = 4,
            bendProbability = 0.38f,
            targetMinDepth = 3,
            candidateAttempts = 4
        )
        levelNumber <= 25 -> LevelSpec(
            boardScale = 6,
            targetArrows = 10 + (levelNumber - 10) / 3, // 10..15
            maxArrowLength = 4,
            bendProbability = 0.48f,
            targetMinDepth = 4,
            candidateAttempts = 4
        )
        levelNumber <= 50 -> LevelSpec(
            boardScale = 7,
            targetArrows = 14 + (levelNumber - 25) / 5, // 14..19
            maxArrowLength = 5,
            bendProbability = 0.56f,
            targetMinDepth = 5,
            candidateAttempts = 4
        )
        levelNumber <= 100 -> LevelSpec(
            boardScale = 8,
            targetArrows = 18 + (levelNumber - 50) / 10, // 18..23
            maxArrowLength = 6,
            bendProbability = 0.62f,
            targetMinDepth = 6,
            candidateAttempts = 4
        )
        else -> {
            // Endless wave: oscillate gently between 7..9 scale so difficulty stays fresh and fair
            val wave = ((levelNumber - 1) % 6)
            val scale = when (wave) {
                0, 3 -> 7
                1, 4 -> 8
                else -> 9
            }
            LevelSpec(
                boardScale = scale,
                targetArrows = 20 + (wave * 2).coerceAtMost(10),
                maxArrowLength = 6,
                bendProbability = 0.65f,
                targetMinDepth = 6,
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
            val arrows = packArrowsAcyclic(mask, spec, attemptRng)
            if (arrows.size < 3) continue

            val solveResult = PuzzleSolver.solveArrows(arrows, mask.width, mask.height)
            if (!solveResult.solvable) continue

            val metrics = PuzzleSolver.evaluateDifficulty(mask, arrows, solveResult)
            val fitness = computeCandidateFitness(metrics, spec)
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

    private fun computeCandidateFitness(metrics: DifficultyMetrics, spec: LevelSpec): Float {
        val countDiff = kotlin.math.abs(metrics.arrowCount - spec.targetArrows).toFloat()
        val depthBonus = min(metrics.dependencyDepth, spec.targetMinDepth + 3) * 4.5f
        val coverageBonus = metrics.coverageRatio * 22f
        val bendBonus = metrics.bendRatio * 10f
        return depthBonus + coverageBonus + bendBonus - countDiff * 2.2f
    }

    /**
     * Incrementally places multi-segment arrows into [mask] while maintaining an exact
     * cycle-free dependency graph after every single insertion.
     */
    private fun packArrowsAcyclic(
        mask: BoardMask,
        spec: LevelSpec,
        rng: DeterministicRng
    ): List<ArrowPiece> {
        val occupied = HashSet<GridCell>(mask.activeCells.size)
        val cellOwner = HashMap<GridCell, Int>(mask.activeCells.size)
        val arrows = ArrayList<ArrowPiece>(spec.targetArrows + 4)

        // Incremental dependency graph: outEdges[a] = arrows that block a
        val outEdges = HashMap<Int, MutableSet<Int>>()
        val inEdges = HashMap<Int, MutableSet<Int>>()

        val allCells = mask.activeCells.toList()
        var nextId = 1

        fun canReach(start: Int, target: Int): Boolean {
            if (start == target) return true
            val visited = HashSet<Int>()
            val queue = ArrayDeque<Int>()
            queue.add(start)
            visited.add(start)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                for (nxt in outEdges[cur].orEmpty()) {
                    if (nxt == target) return true
                    if (visited.add(nxt)) queue.add(nxt)
                }
            }
            return false
        }

        /**
         * Returns the (outgoingBlockers, incomingDependents) pair if inserting [candidate]
         * preserves acyclicity, or null if it would create a dependency cycle or self-block.
         */
        fun validateAcyclicInsertion(candidate: ArrowPiece): Pair<Set<Int>, Set<Int>>? {
            val candCellSet = candidate.cells.toHashSet()
            // Outgoing: existing arrows lying on candidate's forward ray
            val outgoing = HashSet<Int>()
            val dir = candidate.direction
            var cur = candidate.head.step(dir)
            while (cur.col in 0 until mask.width && cur.row in 0 until mask.height) {
                if (cur in candCellSet) return null // self-blocking
                val owner = cellOwner[cur]
                if (owner != null) outgoing.add(owner)
                cur = cur.step(dir)
            }

            // Incoming: existing arrows whose forward ray hits any cell of candidate
            val incoming = HashSet<Int>()
            for (existing in arrows) {
                val eDir = existing.direction
                var ray = existing.head.step(eDir)
                while (ray.col in 0 until mask.width && ray.row in 0 until mask.height) {
                    if (ray in candCellSet) {
                        incoming.add(existing.id)
                        break
                    }
                    ray = ray.step(eDir)
                }
            }

            // Adding edges incoming -> candidate -> outgoing creates a cycle iff
            // any node in outgoing can already reach any node in incoming!
            for (outId in outgoing) {
                for (inId in incoming) {
                    if (canReach(outId, inId)) return null
                }
            }
            return outgoing to incoming
        }

        fun commitArrow(piece: ArrowPiece, outgoing: Set<Int>, incoming: Set<Int>) {
            arrows.add(piece)
            outEdges[piece.id] = outgoing.toMutableSet()
            inEdges[piece.id] = incoming.toMutableSet()
            for (o in outgoing) inEdges[o]!!.add(piece.id)
            for (i in incoming) outEdges[i]!!.add(piece.id)
            for (c in piece.cells) {
                occupied.add(c)
                cellOwner[c] = piece.id
            }
        }

        // Phase 1: Guided packing with candidate scoring
        val maxIterations = mask.activeCells.size * 3
        val dirs = Direction.entries.toMutableList()
        var consecutiveMisses = 0

        for (iter in 0 until maxIterations) {
            if (arrows.size >= spec.targetArrows + 6 || consecutiveMisses > 28) break
            val freeCells = allCells.filter { it !in occupied }
            if (freeCells.size < 2) break

            var bestPiece: ArrowPiece? = null
            var bestEdges: Pair<Set<Int>, Set<Int>>? = null
            var bestScore = Float.NEGATIVE_INFINITY

            val samples = min(10, freeCells.size)
            for (s in 0 until samples) {
                val head = freeCells[rng.nextInt(freeCells.size)]
                rng.shuffle(dirs)
                for (dir in dirs) {
                    val neck = head.step(dir.opposite)
                    if (neck !in mask.activeCells || neck in occupied) continue

                    val targetLen = rng.nextInt(2, spec.maxArrowLength + 1)
                    val cells = growBodyBackwards(
                        head = head,
                        neck = neck,
                        targetLen = targetLen,
                        headDir = dir,
                        bendProbability = spec.bendProbability,
                        mask = mask,
                        occupied = occupied,
                        rng = rng
                    )
                    val piece = ArrowPiece(
                        id = nextId,
                        cells = cells,
                        colorSlot = assignColorSlot(cells, cellOwner, nextId)
                    )
                    val edges = validateAcyclicInsertion(piece) ?: continue
                    val (outgoing, incoming) = edges

                    // Prefer arrows that create genuine puzzle dependencies & bends
                    val dependencyScore = (outgoing.size + incoming.size).coerceAtMost(4) * 3.5f
                    val lengthScore = cells.size * 1.3f
                    val bendScore = piece.bendCount * 2.2f
                    // Slight preference for starting with at least one unblocked outer arrow early on
                    val earlyFreeBonus = if (arrows.size < 2 && outgoing.isEmpty()) 4f else 0f
                    val jitter = rng.nextFloat() * 1.5f
                    val totalScore = dependencyScore + lengthScore + bendScore + earlyFreeBonus + jitter

                    if (totalScore > bestScore) {
                        bestScore = totalScore
                        bestPiece = piece
                        bestEdges = edges
                    }
                    break // Found a valid direction for this sampled head
                }
            }

            if (bestPiece != null && bestEdges != null) {
                commitArrow(bestPiece, bestEdges.first, bestEdges.second)
                nextId++
                consecutiveMisses = 0
            } else {
                consecutiveMisses++
            }
        }

        // Phase 2: Clean fill pass for remaining adjacent free cells to keep the silhouette dense
        val remainingFree = allCells.filter { it !in occupied }.toMutableList()
        rng.shuffle(remainingFree)
        for (head in remainingFree) {
            if (head in occupied) continue
            rng.shuffle(dirs)
            for (dir in dirs) {
                val neck = head.step(dir.opposite)
                if (neck !in mask.activeCells || neck in occupied) continue
                val cells = growBodyBackwards(
                    head = head,
                    neck = neck,
                    targetLen = min(3, spec.maxArrowLength),
                    headDir = dir,
                    bendProbability = spec.bendProbability * 0.8f,
                    mask = mask,
                    occupied = occupied,
                    rng = rng
                )
                val piece = ArrowPiece(
                    id = nextId,
                    cells = cells,
                    colorSlot = assignColorSlot(cells, cellOwner, nextId)
                )
                val edges = validateAcyclicInsertion(piece) ?: continue
                commitArrow(piece, edges.first, edges.second)
                nextId++
                break
            }
        }

        return arrows
    }

    /**
     * Grows an arrow body backwards from [head] -> [neck] -> ... -> tail,
     * returning cells ordered [tail, ..., neck, head].
     */
    private fun growBodyBackwards(
        head: GridCell,
        neck: GridCell,
        targetLen: Int,
        headDir: Direction,
        bendProbability: Float,
        mask: BoardMask,
        occupied: Set<GridCell>,
        rng: DeterministicRng
    ): List<GridCell> {
        val reversed = ArrayList<GridCell>(targetLen)
        reversed.add(head)
        reversed.add(neck)

        // Precompute forbidden forward-ray cells so the growing tail never self-blocks
        val rayForbidden = HashSet<GridCell>()
        var ray = head.step(headDir)
        while (ray.col in 0 until mask.width && ray.row in 0 until mask.height) {
            rayForbidden.add(ray)
            ray = ray.step(headDir)
        }

        var current = neck
        var prevStepDir = headDir.opposite // direction we moved from head to neck

        while (reversed.size < targetLen) {
            val candidates = Direction.entries.filter { d ->
                val nxt = current.step(d)
                nxt in mask.activeCells &&
                    nxt !in occupied &&
                    nxt !in reversed &&
                    nxt !in rayForbidden
            }
            if (candidates.isEmpty()) break

            val straight = candidates.firstOrNull { it == prevStepDir }
            val turns = candidates.filter { it != prevStepDir }
            val chosenDir = when {
                straight != null && turns.isNotEmpty() -> {
                    if (rng.nextBoolean(bendProbability)) turns[rng.nextInt(turns.size)] else straight
                }
                straight != null -> straight
                else -> turns[rng.nextInt(turns.size)]
            }

            val nextCell = current.step(chosenDir)
            reversed.add(nextCell)
            prevStepDir = chosenDir
            current = nextCell
        }

        reversed.reverse()
        return reversed
    }

    /** Assigns alternating 0 (Navy) / 1 (Bright Blue) minimizing adjacent same-color contact. */
    private fun assignColorSlot(
        cells: List<GridCell>,
        cellOwner: Map<GridCell, Int>,
        fallbackId: Int
    ): Int {
        val neighborSlots = intArrayOf(0, 0)
        for (cell in cells) {
            for (dir in Direction.entries) {
                val neighborId = cellOwner[cell.step(dir)]
                if (neighborId != null) {
                    neighborSlots[neighborId % 2]++
                }
            }
        }
        return when {
            neighborSlots[0] < neighborSlots[1] -> 0
            neighborSlots[1] < neighborSlots[0] -> 1
            else -> fallbackId % 2
        }
    }

    /** Mathematically guaranteed fallback in case of extreme edge conditions. */
    private fun buildGuaranteedFallback(
        levelNumber: Int,
        seed: Long,
        isDailyChallenge: Boolean,
        dailyEpochDay: Long?
    ): PuzzleLevel {
        val mask = BoardShapeGenerator.generateMask(BoardShape.SQUARE, 4, DeterministicRng(seed))
        val arrows = listOf(
            ArrowPiece(1, listOf(GridCell(0, 0), GridCell(1, 0), GridCell(2, 0)), 0),
            ArrowPiece(2, listOf(GridCell(3, 1), GridCell(3, 0)), 1),
            ArrowPiece(3, listOf(GridCell(0, 1), GridCell(0, 2), GridCell(0, 3)), 1),
            ArrowPiece(4, listOf(GridCell(1, 2), GridCell(1, 1), GridCell(2, 1)), 0),
            ArrowPiece(5, listOf(GridCell(3, 3), GridCell(2, 3), GridCell(1, 3)), 0),
            ArrowPiece(6, listOf(GridCell(2, 2), GridCell(3, 2)), 1)
        )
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
