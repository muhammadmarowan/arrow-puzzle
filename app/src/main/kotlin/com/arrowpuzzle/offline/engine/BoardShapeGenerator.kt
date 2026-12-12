package com.arrowpuzzle.offline.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Procedural board-shape mask generator supporting 31 distinct silhouettes —
 * including recognizable organic/iconic shapes (Fish, Puppy/Dog, Butterfly, Cat,
 * Bird, Turtle, Flower, Round Circle, Anchor, Trophy, Star, Heart, Crown, Tree,
 * Dense Labyrinth) alongside classic geometric forms.
 */
object BoardShapeGenerator {

    private val EASY_SHAPES = listOf(
        BoardShape.CIRCLE,
        BoardShape.HEART,
        BoardShape.DIAMOND,
        BoardShape.PLUS,
        BoardShape.SQUARE,
        BoardShape.OCTAGON,
        BoardShape.CHEVRON,
        BoardShape.STAR,
        BoardShape.MOON,
        BoardShape.APPLE,
        BoardShape.MUSHROOM,
        BoardShape.BELL,
        BoardShape.L_SHAPE,
        BoardShape.T_SHAPE,
        BoardShape.RECTANGLE_WIDE,
        BoardShape.RECTANGLE_TALL
    )

    private val MEDIUM_SHAPES = listOf(
        BoardShape.FISH,
        BoardShape.FLOWER,
        BoardShape.CIRCLE,
        BoardShape.HEART,
        BoardShape.STAR,
        BoardShape.CROWN,
        BoardShape.TREE,
        BoardShape.APPLE,
        BoardShape.MUSHROOM,
        BoardShape.BELL,
        BoardShape.MOON,
        BoardShape.ROCKET,
        BoardShape.UMBRELLA,
        BoardShape.SAILBOAT,
        BoardShape.KEY_SHAPE,
        BoardShape.HOLLOW_RING,
        BoardShape.SPIRAL,
        BoardShape.CROSS_X,
        BoardShape.U_SHAPE,
        BoardShape.H_SHAPE,
        BoardShape.STAIRCASE,
        BoardShape.IRREGULAR_POLYGON,
        BoardShape.DIAMOND
    )

    private val HARD_SHAPES = listOf(
        BoardShape.FISH,
        BoardShape.BUTTERFLY,
        BoardShape.FLOWER,
        BoardShape.ANCHOR,
        BoardShape.TROPHY,
        BoardShape.CAT,
        BoardShape.BIRD,
        BoardShape.TURTLE,
        BoardShape.OWL,
        BoardShape.RABBIT,
        BoardShape.SWAN,
        BoardShape.DOLPHIN,
        BoardShape.PENGUIN,
        BoardShape.SNAIL,
        BoardShape.ROCKET,
        BoardShape.UMBRELLA,
        BoardShape.SAILBOAT,
        BoardShape.CASTLE,
        BoardShape.KEY_SHAPE,
        BoardShape.CIRCLE,
        BoardShape.STAR,
        BoardShape.CROWN,
        BoardShape.TREE,
        BoardShape.HEART,
        BoardShape.SPIRAL,
        BoardShape.LABYRINTH,
        BoardShape.IRREGULAR_POLYGON
    )

    private val EXPERT_SHAPES = listOf(
        BoardShape.DOG,
        BoardShape.ELEPHANT,
        BoardShape.BUTTERFLY,
        BoardShape.ANCHOR,
        BoardShape.TROPHY,
        BoardShape.FISH,
        BoardShape.FLOWER,
        BoardShape.TURTLE,
        BoardShape.OWL,
        BoardShape.RABBIT,
        BoardShape.SWAN,
        BoardShape.DOLPHIN,
        BoardShape.CRAB,
        BoardShape.PENGUIN,
        BoardShape.SNAIL,
        BoardShape.CASTLE,
        BoardShape.SAILBOAT,
        BoardShape.ROCKET,
        BoardShape.UMBRELLA,
        BoardShape.CAT,
        BoardShape.BIRD,
        BoardShape.CIRCLE,
        BoardShape.LABYRINTH,
        BoardShape.TREE,
        BoardShape.SPIRAL
    )

    fun selectShapeForTier(
        levelNumber: Int,
        targetTier: DifficultyTier,
        rng: DeterministicRng,
        avoidShape: BoardShape? = null
    ): BoardShape {
        // Curated first 10 levels so new players immediately experience varied shapes & difficulties
        when (levelNumber) {
            1 -> return BoardShape.CIRCLE
            2 -> return BoardShape.HEART
            3 -> return BoardShape.FISH
            4 -> return BoardShape.TROPHY
            5 -> return BoardShape.FLOWER
            6 -> return BoardShape.DIAMOND
            7 -> return BoardShape.BUTTERFLY
            8 -> return BoardShape.DOG
            9 -> return BoardShape.CIRCLE
            10 -> return BoardShape.ANCHOR
        }

        val pool = when (targetTier) {
            DifficultyTier.EASY -> EASY_SHAPES
            DifficultyTier.MEDIUM -> MEDIUM_SHAPES
            DifficultyTier.HARD -> HARD_SHAPES
            DifficultyTier.EXPERT, DifficultyTier.MASTER -> EXPERT_SHAPES
        }
        val filtered = if (avoidShape != null && pool.size > 1) {
            pool.filter { it != avoidShape }
        } else {
            pool
        }
        return filtered[rng.nextInt(filtered.size)]
    }

    fun selectShapeForLevel(levelNumber: Int, rng: DeterministicRng): BoardShape {
        return selectShapeForTier(levelNumber, DifficultyTier.HARD, rng)
    }

    fun generateMask(shape: BoardShape, scale: Int, rng: DeterministicRng): BoardMask {
        val s = scale.coerceIn(4, 18)
        val rawCells: Set<GridCell> = when (shape) {
            BoardShape.SQUARE -> rectCells(s.coerceAtMost(12), s.coerceAtMost(12))
            BoardShape.LABYRINTH -> rectCells(s.coerceIn(12, 16), s.coerceIn(12, 16))
            BoardShape.RECTANGLE_WIDE -> rectCells((s + 2).coerceIn(5, 14), (s - 1).coerceIn(4, 11))
            BoardShape.RECTANGLE_TALL -> rectCells((s - 1).coerceIn(4, 11), (s + 2).coerceIn(5, 14))
            BoardShape.CIRCLE -> circleCells(s.coerceIn(5, 16))
            BoardShape.DIAMOND -> diamondCells(if (s % 2 == 0) (s + 1).coerceAtMost(15) else s.coerceAtMost(15))
            BoardShape.PLUS -> plusCells(s.coerceIn(5, 14))
            BoardShape.CROSS_X -> crossXCells(s.coerceIn(5, 14))
            BoardShape.L_SHAPE -> maybeTransform(lShapeCells(s.coerceIn(5, 12)), rng)
            BoardShape.T_SHAPE -> maybeTransform(tShapeCells(s.coerceIn(5, 12)), rng)
            BoardShape.U_SHAPE -> maybeTransform(uShapeCells(s.coerceIn(5, 12)), rng)
            BoardShape.H_SHAPE -> maybeTransform(hShapeCells(s.coerceIn(5, 12)), rng)
            BoardShape.HOLLOW_RING -> hollowRingCells(s.coerceIn(6, 14))
            BoardShape.SPIRAL -> maybeTransform(spiralCells(s.coerceIn(6, 15)), rng)
            BoardShape.OCTAGON -> octagonCells(s.coerceIn(5, 14))
            BoardShape.HEART -> heartCells(s.coerceIn(6, 15))
            BoardShape.CHEVRON -> maybeTransform(chevronCells(s.coerceIn(5, 13)), rng)
            BoardShape.STAIRCASE -> maybeTransform(staircaseCells(s.coerceIn(5, 13)), rng)
            BoardShape.IRREGULAR_POLYGON -> irregularPolygonCells(s.coerceIn(5, 14), rng)
            BoardShape.FISH -> maybeMirrorHorizontally(templateCells(FISH_TEMPLATE, s.coerceIn(10, 17)), rng)
            BoardShape.DOG -> maybeMirrorHorizontally(templateCells(DOG_TEMPLATE, s.coerceIn(13, 18)), rng)
            BoardShape.BUTTERFLY -> templateCells(BUTTERFLY_TEMPLATE, s.coerceIn(12, 17))
            BoardShape.ANCHOR -> templateCells(ANCHOR_TEMPLATE, s.coerceIn(12, 17))
            BoardShape.TROPHY -> templateCells(TROPHY_TEMPLATE, s.coerceIn(12, 17))
            BoardShape.FLOWER -> flowerCells(s.coerceIn(9, 16), rng)
            BoardShape.CAT -> maybeMirrorHorizontally(templateCells(CAT_TEMPLATE, s.coerceIn(11, 16)), rng)
            BoardShape.BIRD -> maybeMirrorHorizontally(templateCells(BIRD_TEMPLATE, s.coerceIn(11, 16)), rng)
            BoardShape.TURTLE -> maybeRotate180(templateCells(TURTLE_TEMPLATE, s.coerceIn(11, 16)), rng)
            BoardShape.STAR -> templateCells(STAR_TEMPLATE, s.coerceIn(7, 15))
            BoardShape.CROWN -> templateCells(CROWN_TEMPLATE, s.coerceIn(8, 15))
            BoardShape.TREE -> templateCells(TREE_TEMPLATE, s.coerceIn(9, 16))
            BoardShape.OWL -> templateCells(OWL_TEMPLATE, s.coerceIn(11, 16))
            BoardShape.RABBIT -> maybeMirrorHorizontally(templateCells(RABBIT_TEMPLATE, s.coerceIn(11, 17)), rng)
            BoardShape.ELEPHANT -> maybeMirrorHorizontally(templateCells(ELEPHANT_TEMPLATE, s.coerceIn(13, 18)), rng)
            BoardShape.SWAN -> maybeMirrorHorizontally(templateCells(SWAN_TEMPLATE, s.coerceIn(12, 17)), rng)
            BoardShape.DOLPHIN -> maybeMirrorHorizontally(templateCells(DOLPHIN_TEMPLATE, s.coerceIn(12, 17)), rng)
            BoardShape.CRAB -> templateCells(CRAB_TEMPLATE, s.coerceIn(12, 17))
            BoardShape.PENGUIN -> maybeMirrorHorizontally(templateCells(PENGUIN_TEMPLATE, s.coerceIn(11, 16)), rng)
            BoardShape.SNAIL -> maybeMirrorHorizontally(templateCells(SNAIL_TEMPLATE, s.coerceIn(11, 16)), rng)
            BoardShape.ROCKET -> templateCells(ROCKET_TEMPLATE, s.coerceIn(10, 17))
            BoardShape.UMBRELLA -> maybeMirrorHorizontally(templateCells(UMBRELLA_TEMPLATE, s.coerceIn(10, 16)), rng)
            BoardShape.BELL -> templateCells(BELL_TEMPLATE, s.coerceIn(7, 15))
            BoardShape.MOON -> maybeMirrorHorizontally(templateCells(MOON_TEMPLATE, s.coerceIn(7, 15)), rng)
            BoardShape.APPLE -> templateCells(APPLE_TEMPLATE, s.coerceIn(7, 15))
            BoardShape.MUSHROOM -> templateCells(MUSHROOM_TEMPLATE, s.coerceIn(7, 15))
            BoardShape.SAILBOAT -> maybeMirrorHorizontally(templateCells(SAILBOAT_TEMPLATE, s.coerceIn(10, 16)), rng)
            BoardShape.CASTLE -> templateCells(CASTLE_TEMPLATE, s.coerceIn(11, 17))
            BoardShape.KEY_SHAPE -> maybeMirrorHorizontally(templateCells(KEY_TEMPLATE, s.coerceIn(10, 16)), rng)
        }
        val pruned = pruneDegreeOneCells(keepLargestComponent(rawCells))
        val cleaned = keepLargestComponent(pruned)
        return normalize(shape, if (cleaned.size >= 8) cleaned else circleCells(s.coerceAtLeast(5)))
    }

    private val FISH_TEMPLATE = listOf(
        ".......####.....",
        "......######....",
        "##....########..",
        "###..##########.",
        ".###############",
        "..##############",
        "..##############",
        ".###############",
        "###..##########.",
        "##....########..",
        "......######....",
        ".......###......"
    )

    private val DOG_TEMPLATE = listOf(
        "..........#####..",
        ".........#######.",
        ".........########",
        ".........########",
        "##.......########",
        "###......######..",
        "###.....#######..",
        "###############..",
        "###############..",
        "###############..",
        "##############...",
        "#####.....####...",
        "####......####...",
        "####......####...",
        "####......####...",
        "#####.....#####.."
    )

    private val BUTTERFLY_TEMPLATE = listOf(
        ".##...........##.",
        "#####.......#####",
        "######.....######",
        "#######...#######",
        "########.########",
        "#################",
        "..#############..",
        "...###########...",
        ".###############.",
        ".######...######.",
        ".######...######.",
        "..#####...#####..",
        "...###.....###..."
    )

    private val ANCHOR_TEMPLATE = listOf(
        ".....#####.....",
        "....#######....",
        "....##...##....",
        "....#######....",
        "......###......",
        "...#########...",
        "...#########...",
        "......###......",
        "......###......",
        ".##...###...##.",
        "###...###...###",
        "###...###...###",
        ".####.###.####.",
        "..###########..",
        "...#########...",
        ".....#####....."
    )

    private val TROPHY_TEMPLATE = listOf(
        "..############..",
        "################",
        "################",
        "##.##########.##",
        "###.########.###",
        ".##############.",
        "...##########...",
        "....########....",
        "......####......",
        "......####......",
        "......####......",
        ".....######.....",
        "....########....",
        "...##########...",
        "..############..",
        "..############.."
    )

    private val FLOWER_TEMPLATE = listOf(
        "..###.....###..",
        ".#####...#####.",
        "#######.#######",
        ".#############.",
        "..###########..",
        "###############",
        "###############",
        ".#############.",
        "###############",
        "###############",
        "..###########..",
        ".#############.",
        "#######.#######",
        ".#####...#####.",
        "..###.....###.."
    )

    private val CAT_TEMPLATE = listOf(
        ".##.......##...",
        "###.......###..",
        "####.....####..",
        "#############..",
        "#############..",
        ".###########...",
        "..#########....",
        "...#######.....",
        "..#########..##",
        ".##########.###",
        ".##########.###",
        ".##############",
        ".##############",
        "..############.",
        "...#########..."
    )

    private val BIRD_TEMPLATE = listOf(
        "...........###..",
        "..........#####.",
        "..........######",
        "..####....####..",
        ".######...####..",
        "########.#####..",
        "##############..",
        "##############..",
        ".#############..",
        "..###########...",
        "...#########....",
        "....#######....."
    )

    private val TURTLE_TEMPLATE = listOf(
        "......###......",
        ".....#####.....",
        ".....#####.....",
        ".##..#####..##.",
        "####.#####.####",
        "###############",
        ".#############.",
        "..###########..",
        "..###########..",
        ".#############.",
        "####.#####.####",
        ".##..#####..##.",
        ".....#####.....",
        "......###......"
    )

    private val STAR_TEMPLATE = listOf(
        "......###......",
        ".....#####.....",
        ".....#####.....",
        "###############",
        ".#############.",
        "..###########..",
        "...#########...",
        "..###########..",
        "..#####.#####..",
        ".#####...#####.",
        ".####.....####.",
        ".###.......###."
    )

    private val CROWN_TEMPLATE = listOf(
        ".##...###...##.",
        "###...###...###",
        "####.#####.####",
        "####.#####.####",
        "###############",
        "###############",
        ".#############.",
        ".#############.",
        "..###########..",
        "..###########.."
    )

    private val TREE_TEMPLATE = listOf(
        "......###......",
        ".....#####.....",
        "....#######....",
        "...#########...",
        "....#######....",
        "...#########...",
        "..###########..",
        ".#############.",
        "...#########...",
        "..###########..",
        ".#############.",
        "###############",
        ".....#####.....",
        ".....#####.....",
        ".....#####....."
    )

    private val OWL_TEMPLATE = listOf(
        ".##.........##.",
        "####.......####",
        "###############",
        "###############",
        "###############",
        ".#############.",
        "..###########..",
        ".#############.",
        "###############",
        "###############",
        "###############",
        ".#############.",
        "..###########..",
        "...###...###...",
        "...###...###..."
    )

    private val RABBIT_TEMPLATE = listOf(
        "..###...###....",
        "..###...###....",
        "..###...###....",
        "..####.####....",
        "..#########....",
        ".###########...",
        ".###########...",
        "..#########....",
        ".###########...",
        "#############.#",
        "###############",
        "###############",
        ".#############.",
        "..###########..",
        "..####...####.."
    )

    private val ELEPHANT_TEMPLATE = listOf(
        "...#########....",
        "..###########...",
        ".##############.",
        "################",
        "################",
        "###############.",
        "###############.",
        "############.##.",
        "###########..##.",
        "###########..##.",
        "####...####..###",
        "####...####...##",
        "####...####.....",
        "####...####....."
    )

    private val SWAN_TEMPLATE = listOf(
        "..........####..",
        ".........######.",
        ".........###.##.",
        ".........###....",
        ".........###....",
        "..#####..###....",
        ".########.###...",
        "#############...",
        "##############..",
        "##############..",
        ".#############..",
        "..###########...",
        "...#########...."
    )

    private val DOLPHIN_TEMPLATE = listOf(
        "......###.......",
        ".....#####......",
        "...#########....",
        "..###########...",
        ".##############.",
        "################",
        ".##############.",
        "..#########.....",
        ".#######........",
        ".#####..........",
        "######..........",
        "###.###.........",
        "##...##........."
    )

    private val CRAB_TEMPLATE = listOf(
        ".###.......###.",
        "####.......####",
        "###.........###",
        ".###.#####.###.",
        "..###########..",
        ".#############.",
        "###############",
        "###############",
        ".#############.",
        "###.#######.###",
        "##...#####...##",
        "##...........##"
    )

    private val PENGUIN_TEMPLATE = listOf(
        ".....#####.....",
        "....#######....",
        "....########...",
        "....#######....",
        "...#########...",
        "..###########..",
        ".#############.",
        "###############",
        "###############",
        ".#############.",
        "..###########..",
        "..###########..",
        "...#########...",
        "..####...####..",
        "..####...####.."
    )

    private val SNAIL_TEMPLATE = listOf(
        "............##..",
        "....######..##..",
        "..#########.##..",
        ".##########.###.",
        ".##########.###.",
        "###########.###.",
        "###############.",
        ".##############.",
        "..#############.",
        ".###############",
        "################"
    )

    private val ROCKET_TEMPLATE = listOf(
        "......###......",
        ".....#####.....",
        "....#######....",
        "...#########...",
        "...#########...",
        "...###...###...",
        "...#########...",
        "..###########..",
        ".#############.",
        "###############",
        "###.#######.###",
        "##...#####...##",
        ".....#####.....",
        "......###......"
    )

    private val UMBRELLA_TEMPLATE = listOf(
        ".....#####.....",
        "...#########...",
        "..###########..",
        ".#############.",
        "###############",
        "###############",
        "##..#######..##",
        "......###......",
        "......###......",
        "......###......",
        "......###..##..",
        "......#######..",
        ".......#####..."
    )

    private val BELL_TEMPLATE = listOf(
        ".....###.....",
        "....#####....",
        "...#######...",
        "..#########..",
        "..#########..",
        ".###########.",
        ".###########.",
        "#############",
        "#############",
        "....#####....",
        ".....###....."
    )

    private val MOON_TEMPLATE = listOf(
        "....#######..",
        "..##########.",
        ".#########...",
        "########.....",
        "#######......",
        "######.......",
        "######.......",
        "#######......",
        "########.....",
        ".#########...",
        "..##########.",
        "....#######.."
    )

    private val APPLE_TEMPLATE = listOf(
        "......####...",
        ".....#####...",
        "..####.####..",
        ".###########.",
        "#############",
        "#############",
        "#############",
        "#############",
        ".###########.",
        "..#########..",
        "...###.###..."
    )

    private val MUSHROOM_TEMPLATE = listOf(
        "....#######....",
        "..###########..",
        ".#############.",
        "###############",
        "###############",
        "###############",
        "....#######....",
        "....#######....",
        "....#######....",
        "....#######....",
        "...#########..."
    )

    private val SAILBOAT_TEMPLATE = listOf(
        ".......##......",
        "......####.....",
        ".....######....",
        "....########...",
        "...##########..",
        "..############.",
        ".#############.",
        "......###......",
        "###############",
        ".#############.",
        "..###########..",
        "...#########..."
    )

    private val CASTLE_TEMPLATE = listOf(
        "###...###...###",
        "###...###...###",
        "####.#####.####",
        "###############",
        "###############",
        ".#############.",
        ".#############.",
        ".#####...#####.",
        ".#####...#####.",
        "######...######",
        "###############",
        "###############"
    )

    private val KEY_TEMPLATE = listOf(
        "..######.......",
        ".########......",
        "###....###.....",
        "###....########",
        "###....########",
        "###....###.##.#",
        ".########..##.#",
        "..######...##.."
    )

    private fun templateCells(lines: List<String>, targetMaxDim: Int): Set<GridCell> {
        val srcH = lines.size
        val srcW = lines.maxOf { it.length }
        val srcMax = max(srcW, srcH)

        if (abs(targetMaxDim - srcMax) <= 1) {
            val direct = LinkedHashSet<GridCell>()
            for (r in 0 until srcH) {
                val rowStr = lines[r]
                for (c in rowStr.indices) {
                    if (rowStr[c] == '#') {
                        direct.add(GridCell(c, r))
                    }
                }
            }
            return direct
        }

        val factor = targetMaxDim.toFloat() / srcMax.toFloat()
        val dstW = max(5, (srcW * factor).roundToInt())
        val dstH = max(5, (srcH * factor).roundToInt())
        val scaled = LinkedHashSet<GridCell>(dstW * dstH)
        for (r in 0 until dstH) {
            val sr = ((r + 0.5f) * srcH / dstH).toInt().coerceIn(0, srcH - 1)
            val rowStr = lines[sr]
            for (c in 0 until dstW) {
                val sc = ((c + 0.5f) * srcW / dstW).toInt().coerceIn(0, rowStr.length - 1)
                if (rowStr[sc] == '#') {
                    scaled.add(GridCell(c, r))
                }
            }
        }
        return scaled
    }

    private fun flowerCells(size: Int, rng: DeterministicRng): Set<GridCell> {
        val base = templateCells(FLOWER_TEMPLATE, size).toMutableSet()
        // Optionally carve a clean blossom stamen center ring on larger flowers for extra variety
        if (size >= 13 && rng.nextBoolean(0.45f)) {
            val maxC = base.maxOfOrNull { it.col } ?: 0
            val maxR = base.maxOfOrNull { it.row } ?: 0
            val cx = maxC / 2
            val cy = maxR / 2
            for (r in (cy - 1)..(cy + 1)) {
                for (c in (cx - 1)..(cx + 1)) {
                    base.remove(GridCell(c, r))
                }
            }
        }
        return base
    }

    private fun circleCells(diameter: Int): Set<GridCell> {
        val d = diameter.coerceIn(5, 16)
        val center = (d - 1) / 2f
        val radius = d / 2f + 0.12f
        val rSq = radius * radius
        val set = LinkedHashSet<GridCell>(d * d)
        for (r in 0 until d) {
            for (c in 0 until d) {
                val dx = c - center
                val dy = r - center
                if (dx * dx + dy * dy <= rSq) {
                    set.add(GridCell(c, r))
                }
            }
        }
        return set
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
        val thickness = if (size >= 10) 2 else 1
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
        val border = max(2, size / 4)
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
        val set = LinkedHashSet<GridCell>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                set.add(GridCell(c, r))
            }
        }
        if (size >= 6) {
            val gap = max(2, size / 4)
            for (c in gap until size) {
                set.remove(GridCell(c, gap))
            }
            for (c in 0 until size - gap) {
                set.remove(GridCell(c, size - 1 - gap))
            }
        }
        return set
    }

    private fun octagonCells(size: Int): Set<GridCell> {
        val cut = when {
            size >= 11 -> 3
            size >= 7 -> 2
            else -> 1
        }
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
        val w = size.coerceIn(6, 15)
        val h = w
        val set = LinkedHashSet<GridCell>()
        val mid = (w - 1) / 2f
        for (r in 0 until h) {
            for (c in 0 until w) {
                val nx = (c - mid) / (w / 2f)
                val ny = (mid - r) / (h / 2f) + 0.08f
                val v = (nx * nx + ny * ny - 0.78f)
                val inside = (v * v * v - nx * nx * ny * ny * ny) <= 0.14f
                if (inside) {
                    set.add(GridCell(c, r))
                }
            }
        }
        if (set.size < 14) return diamondCells(w)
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
        val w = size.coerceIn(5, 14)
        val h = (size + rng.nextInt(-1, 2)).coerceIn(5, 14)
        val cells = rectCells(w, h).toMutableSet()
        val symmetric = rng.nextBoolean(0.70f)
        val carvings = rng.nextInt(3, max(5, (w * h) / 4))
        repeat(carvings) {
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

    private fun pruneDegreeOneCells(cells: Set<GridCell>): Set<GridCell> {
        val mutable = LinkedHashSet(cells)
        var changed = true
        while (changed && mutable.size > 8) {
            changed = false
            val toRemove = mutable.filter { cell ->
                Direction.entries.count { dir -> cell.step(dir) in mutable } < 2
            }
            if (toRemove.isNotEmpty()) {
                mutable.removeAll(toRemove.toSet())
                changed = true
            }
        }
        return mutable
    }

    private fun hasNoIsolatedLeaves(cells: Set<GridCell>): Boolean {
        return cells.all { cell ->
            Direction.entries.count { dir -> cell.step(dir) in cells } >= 2
        }
    }

    private fun maybeMirrorHorizontally(cells: Set<GridCell>, rng: DeterministicRng): Set<GridCell> {
        return if (rng.nextBoolean(0.5f)) {
            cells.map { GridCell(-it.col, it.row) }.toSet()
        } else {
            cells
        }
    }

    private fun maybeRotate180(cells: Set<GridCell>, rng: DeterministicRng): Set<GridCell> {
        return if (rng.nextBoolean(0.35f)) {
            cells.map { GridCell(-it.col, -it.row) }.toSet()
        } else {
            cells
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
