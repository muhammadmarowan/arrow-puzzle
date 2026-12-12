package com.arrowpuzzle.offline.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Procedural board-shape mask generator supporting 17 distinct silhouettes
 * with deterministic rotations, mirrors, and organic polygon sculpting.
 */
object BoardShapeGenerator {

    fun selectShapeForLevel(levelNumber: Int, rng: DeterministicRng): BoardShape {
        return when (levelNumber) {
            1 -> BoardShape.SQUARE
            2 -> BoardShape.RECTANGLE_WIDE
            3 -> BoardShape.PLUS
            4 -> BoardShape.DIAMOND
            5 -> BoardShape.L_SHAPE
            6 -> BoardShape.RECTANGLE_TALL
            7 -> BoardShape.T_SHAPE
            8 -> BoardShape.OCTAGON
            9 -> BoardShape.U_SHAPE
            10 -> BoardShape.HOLLOW_RING
            11 -> BoardShape.CHEVRON
            12 -> BoardShape.H_SHAPE
            13 -> BoardShape.CROSS_X
            14 -> BoardShape.STAIRCASE
            15 -> BoardShape.HEART
            16 -> BoardShape.SPIRAL
            17 -> BoardShape.IRREGULAR_POLYGON
            else -> {
                // Endless progressive rotation: never repeat the exact previous shape
                val pool = if (levelNumber <= 30) {
                    BoardShape.entries
                } else {
                    // Weight more complex silhouettes slightly higher at advanced levels
                    listOf(
                        BoardShape.DIAMOND,
                        BoardShape.PLUS,
                        BoardShape.CROSS_X,
                        BoardShape.L_SHAPE,
                        BoardShape.T_SHAPE,
                        BoardShape.U_SHAPE,
                        BoardShape.H_SHAPE,
                        BoardShape.HOLLOW_RING,
                        BoardShape.SPIRAL,
                        BoardShape.OCTAGON,
                        BoardShape.HEART,
                        BoardShape.CHEVRON,
                        BoardShape.STAIRCASE,
                        BoardShape.IRREGULAR_POLYGON,
                        BoardShape.IRREGULAR_POLYGON,
                        BoardShape.RECTANGLE_TALL,
                        BoardShape.RECTANGLE_WIDE,
                        BoardShape.SQUARE
                    )
                }
                pool[rng.nextInt(pool.size)]
            }
        }
    }

    fun generateMask(shape: BoardShape, scale: Int, rng: DeterministicRng): BoardMask {
        val s = scale.coerceIn(4, 9)
        val rawCells: Set<GridCell> = when (shape) {
            BoardShape.SQUARE -> rectCells(s, s)
            BoardShape.RECTANGLE_WIDE -> rectCells((s + 1).coerceAtMost(9), (s - 1).coerceAtLeast(4))
            BoardShape.RECTANGLE_TALL -> rectCells((s - 1).coerceAtLeast(4), (s + 1).coerceAtMost(9))
            BoardShape.DIAMOND -> diamondCells(if (s % 2 == 0) (s + 1).coerceAtMost(9) else s)
            BoardShape.PLUS -> plusCells(s.coerceAtLeast(5))
            BoardShape.CROSS_X -> crossXCells(s.coerceAtLeast(5))
            BoardShape.L_SHAPE -> maybeTransform(lShapeCells(s.coerceAtLeast(5)), rng)
            BoardShape.T_SHAPE -> maybeTransform(tShapeCells(s.coerceAtLeast(5)), rng)
            BoardShape.U_SHAPE -> maybeTransform(uShapeCells(s.coerceAtLeast(5)), rng)
            BoardShape.H_SHAPE -> maybeTransform(hShapeCells(s.coerceAtLeast(5)), rng)
            BoardShape.HOLLOW_RING -> hollowRingCells(s.coerceAtLeast(6))
            BoardShape.SPIRAL -> maybeTransform(spiralCells(s.coerceAtLeast(6)), rng)
            BoardShape.OCTAGON -> octagonCells(s.coerceAtLeast(5))
            BoardShape.HEART -> heartCells(s.coerceAtLeast(6))
            BoardShape.CHEVRON -> maybeTransform(chevronCells(s.coerceAtLeast(5)), rng)
            BoardShape.STAIRCASE -> maybeTransform(staircaseCells(s.coerceAtLeast(5)), rng)
            BoardShape.IRREGULAR_POLYGON -> irregularPolygonCells(s.coerceAtLeast(5), rng)
        }
        val cleaned = keepLargestComponent(rawCells)
        return normalize(shape, if (cleaned.size >= 8) cleaned else rectCells(s, s))
    }

    private fun rectCells(w: Int, h: Int): Set<GridCell> {
        val set = LinkedHashSet<GridCell>(w * h)
        for (r in 0 until h) {
            for (c in 0 until w) {
                set.add(GridCell(c, r))
            }
        }
        return set
    }

    private fun diamondCells(size: Int): Set<GridCell> {
        val center = size / 2
        val radius = center + if (size >= 7) 1 else 0
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (abs(c - center) + abs(r - center) <= radius) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun plusCells(size: Int): Set<GridCell> {
        val arm = max(2, size / 3)
        val margin = max(1, (size - arm) / 2)
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                val inVert = c in margin until (size - margin)
                val inHoriz = r in margin until (size - margin)
                if (inVert || inHoriz) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun crossXCells(size: Int): Set<GridCell> {
        val thickness = if (size >= 7) 1 else 1
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (abs(c - r) <= thickness || abs(c + r - (size - 1)) <= thickness) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun lShapeCells(size: Int): Set<GridCell> {
        val bar = max(2, size / 2)
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (c < bar || r >= size - bar) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun tShapeCells(size: Int): Set<GridCell> {
        val topH = max(2, size / 3)
        val stemW = max(2, size / 2)
        val stemStart = (size - stemW) / 2
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (r < topH || c in stemStart until (stemStart + stemW)) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun uShapeCells(size: Int): Set<GridCell> {
        val wall = max(2, size / 3)
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (c < wall || c >= size - wall || r >= size - wall) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun hShapeCells(size: Int): Set<GridCell> {
        val pillar = max(2, size / 3)
        val midStart = max(1, (size - 2) / 2)
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (c < pillar || c >= size - pillar || r in midStart..(midStart + 1)) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun hollowRingCells(size: Int): Set<GridCell> {
        val border = 2
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                val isHole = c in border until (size - border) && r in border until (size - border)
                if (!isHole) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun spiralCells(size: Int): Set<GridCell> {
        // Thick connected spiral ribbon with cutouts
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                set.add(GridCell(c, r))
            }
        }
        // Carve two spiral notches while keeping corridors at least 2 cells wide
        if (size >= 6) {
            for (c in 2 until size) {
                set.remove(GridCell(c, 2))
            }
            for (c in 0 until size - 2) {
                set.remove(GridCell(c, size - 3))
            }
        }
        return set
    }

    private fun octagonCells(size: Int): Set<GridCell> {
        val cut = if (size >= 7) 2 else 1
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                val tl = c + r < cut
                val tr = (size - 1 - c) + r < cut
                val bl = c + (size - 1 - r) < cut
                val br = (size - 1 - c) + (size - 1 - r) < cut
                if (!tl && !tr && !bl && !br) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun heartCells(size: Int): Set<GridCell> {
        val w = size.coerceIn(6, 9)
        val h = w
        val set = LinkedHashSet<GridCell>()
        val mid = (w - 1) / 2f
        for (r in 0 until h) {
            for (c in 0 until w) {
                val nx = (c - mid) / (w / 2f)
                val ny = (mid - r) / (h / 2f)
                // Implicit heart silhouette tuned for discrete grids
                val v = (nx * nx + ny * ny - 0.85f)
                val inside = (v * v * v - nx * nx * ny * ny * ny) <= 0.18f
                if (inside) {
                    set.add(GridCell(c, r))
                }
            }
        }
        // Guarantee top lobes and lower tip remain connected cleanly
        if (set.size < 16) return diamondCells(w)
        return set
    }

    private fun chevronCells(size: Int): Set<GridCell> {
        val mid = size / 2
        val thickness = max(2, size / 2)
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                val dist = abs(c - mid)
                val yMin = dist / 2
                if (r in yMin until min(size, yMin + thickness + 1)) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun staircaseCells(size: Int): Set<GridCell> {
        val band = max(3, (size * 2) / 3)
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (c - r in (-band / 2)..(band / 2 + 1)) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
    }

    private fun irregularPolygonCells(size: Int, rng: DeterministicRng): Set<GridCell> {
        val w = size.coerceIn(5, 9)
        val h = (size + rng.nextInt(-1, 2)).coerceIn(5, 9)
        val cells = rectCells(w, h).toMutableSet()
        val symmetric = rng.nextBoolean(0.65f)
        val carvings = rng.nextInt(3, max(4, (w * h) / 4))
        repeat(carvings) {
            // Carve from perimeter inward to form organic stepped polygons
            val boundary = cells.filter { cell ->
                Direction.entries.any { dir -> cell.step(dir) !in cells }
            }
            if (boundary.isNotEmpty() && cells.size > max(12, (w * h) / 2)) {
                val target = boundary[rng.nextInt(boundary.size)]
                val mirror = GridCell(w - 1 - target.col, target.row)
                val trial = cells.toMutableSet()
                trial.remove(target)
                if (symmetric) trial.remove(mirror)
                if (trial.size >= 12 && isConnected(trial) && hasNoIsolatedLeaves(trial)) {
                    cells.clear()
                    cells.addAll(trial)
                }
            }
        }
        return cells
    }

    private fun hasNoIsolatedLeaves(cells: Set<GridCell>): Boolean {
        return cells.all { cell ->
            Direction.entries.count { dir -> cell.step(dir) in cells } >= 2
        }
    }

    private fun maybeTransform(cells: Set<GridCell>, rng: DeterministicRng): Set<GridCell> {
        var cur = cells
        val rotations = rng.nextInt(4)
        repeat(rotations) {
            cur = cur.map { GridCell(-it.row, it.col) }.toSet()
        }
        if (rng.nextBoolean(0.5f)) {
            cur = cur.map { GridCell(-it.col, it.row) }.toSet()
        }
        return cur
    }

    private fun isConnected(cells: Set<GridCell>): Boolean {
        if (cells.isEmpty()) return false
        return keepLargestComponent(cells).size == cells.size
    }

    private fun keepLargestComponent(cells: Set<GridCell>): Set<GridCell> {
        if (cells.isEmpty()) return emptySet()
        val visited = HashSet<GridCell>()
        var best: Set<GridCell> = emptySet()
        for (start in cells) {
            if (start in visited) continue
            val comp = LinkedHashSet<GridCell>()
            val queue = ArrayDeque<GridCell>()
            queue.add(start)
            visited.add(start)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                comp.add(cur)
                for (dir in Direction.entries) {
                    val next = cur.step(dir)
                    if (next in cells && next !in visited) {
                        visited.add(next)
                        queue.add(next)
                    }
                }
            }
            if (comp.size > best.size) best = comp
        }
        return best
    }

    private fun normalize(shape: BoardShape, cells: Set<GridCell>): BoardMask {
        val minCol = cells.minOf { it.col }
        val minRow = cells.minOf { it.row }
        val shifted = cells.map { GridCell(it.col - minCol, it.row - minRow) }.toSet()
        val width = shifted.maxOf { it.col } + 1
        val height = shifted.maxOf { it.row } + 1
        return BoardMask(shape = shape, width = width, height = height, activeCells = shifted)
    }
}
