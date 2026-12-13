package com.arrowpuzzle.offline.engine

import kotlinx.serialization.Serializable

@Serializable
data class GridCell(val col: Int, val row: Int) {
    fun step(direction: Direction, distance: Int = 1): GridCell =
        GridCell(col + direction.dx * distance, row + direction.dy * distance)

    fun isAdjacentTo(other: GridCell): Boolean =
        kotlin.math.abs(col - other.col) + kotlin.math.abs(row - other.row) == 1
}

@Serializable
enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    val opposite: Direction
        get() = when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }

    companion object {
        fun between(from: GridCell, to: GridCell): Direction = when {
            to.col > from.col && to.row == from.row -> RIGHT
            to.col < from.col && to.row == from.row -> LEFT
            to.row > from.row && to.col == from.col -> DOWN
            to.row < from.row && to.col == from.col -> UP
            else -> error("Cells $from and $to are not orthogonally adjacent")
        }
    }
}

@Serializable
data class ArrowPiece(
    val id: Int,
    /** Ordered cells from tail (index 0) to head (last index). Size is always >= 2. */
    val cells: List<GridCell>,
    /** 0 = Primary Navy, 1 = Bright Blue (alternating visual clarity). */
    val colorSlot: Int
) {
    init {
        require(cells.size >= 2) { "Arrow must span at least 2 cells" }
    }

    val tail: GridCell get() = cells.first()
    val head: GridCell get() = cells.last()
    val direction: Direction get() = Direction.between(cells[cells.size - 2], cells.last())

    val bendCount: Int
        get() {
            if (cells.size < 3) return 0
            var bends = 0
            var prevDir = Direction.between(cells[0], cells[1])
            for (i in 1 until cells.size - 1) {
                val curDir = Direction.between(cells[i], cells[i + 1])
                if (curDir != prevDir) bends++
                prevDir = curDir
            }
            return bends
        }
}

@Serializable
enum class BoardShape(val displayName: String) {
    SQUARE("Square"),
    RECTANGLE_WIDE("Wide"),
    RECTANGLE_TALL("Tall"),
    DIAMOND("Diamond"),
    PLUS("Plus"),
    CROSS_X("Cross"),
    L_SHAPE("L-Shape"),
    T_SHAPE("T-Shape"),
    U_SHAPE("Arch"),
    H_SHAPE("Bridge"),
    HOLLOW_RING("Ring"),
    SPIRAL("Spiral"),
    OCTAGON("Octagon"),
    HEART("Heart"),
    CHEVRON("Chevron"),
    STAIRCASE("Staircase"),
    IRREGULAR_POLYGON("Polygon"),
    CIRCLE("Circle"),
    FISH("Fish"),
    BUTTERFLY("Butterfly"),
    DOG("Puppy"),
    CAT("Cat"),
    BIRD("Bird"),
    TURTLE("Turtle"),
    FLOWER("Flower"),
    STAR("Star"),
    ANCHOR("Anchor"),
    TROPHY("Trophy"),
    CROWN("Crown"),
    TREE("Tree"),
    LABYRINTH("Labyrinth"),
    OWL("Owl"),
    RABBIT("Rabbit"),
    ELEPHANT("Elephant"),
    SWAN("Swan"),
    DOLPHIN("Dolphin"),
    CRAB("Crab"),
    PENGUIN("Penguin"),
    SNAIL("Snail"),
    ROCKET("Rocket"),
    UMBRELLA("Umbrella"),
    BELL("Bell"),
    MOON("Crescent"),
    APPLE("Apple"),
    MUSHROOM("Mushroom"),
    SAILBOAT("Sailboat"),
    CASTLE("Castle"),
    KEY_SHAPE("Key"),
    GIFT_BOX("Gift Box"),
    MEGA_LABYRINTH("Quad Maze"),
    PAW_PRINT("Paw Print"),
    HOUSE("Cottage"),
    PALACE("Palace"),
    LOCOMOTIVE("Train"),
    GUITAR("Guitar"),
    OCTOPUS("Octopus"),
    LION("Lion"),
    DRAGONFLY("Dragonfly"),
    TEAPOT("Teapot"),
    BIRTHDAY_CAKE("Cake"),
    HOT_AIR_BALLOON("Balloon"),
    SNOWFLAKE("Snowflake"),
    HOURGLASS("Hourglass"),
    SHIELD_CREST("Crest")
}

@Serializable
data class BoardMask(
    val shape: BoardShape,
    val width: Int,
    val height: Int,
    val activeCells: Set<GridCell>
) {
    fun contains(cell: GridCell): Boolean = cell in activeCells
}

@Serializable
enum class DifficultyTier(val label: String) {
    EASY("Easy"),
    MEDIUM("Normal"),
    HARD("Hard"),
    EXPERT("Expert"),
    MASTER("Super Hard")
}

@Serializable
data class DifficultyMetrics(
    val arrowCount: Int,
    val activeCellCount: Int,
    val coverageRatio: Float,
    val dependencyDepth: Int,
    val bendRatio: Float,
    val avgLength: Float,
    val score: Int,
    val tier: DifficultyTier
)

@Serializable
data class PuzzleLevel(
    val levelNumber: Int,
    val seed: Long,
    val isDailyChallenge: Boolean = false,
    val dailyEpochDay: Long? = null,
    val mask: BoardMask,
    val arrows: List<ArrowPiece>,
    val metrics: DifficultyMetrics
)
