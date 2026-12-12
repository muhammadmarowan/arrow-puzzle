package com.arrowpuzzle.offline.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import com.arrowpuzzle.offline.engine.ArrowPiece
import com.arrowpuzzle.offline.engine.Direction
import com.arrowpuzzle.offline.engine.GridCell
import com.arrowpuzzle.offline.engine.PuzzleLevel
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

private val ArrowClearEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

@Composable
fun PuzzleBoardCanvas(
    level: PuzzleLevel,
    clearedArrowIds: Set<Int>,
    hintedArrowId: Int?,
    lastBlockedArrowId: Int?,
    blockedEventCounter: Int,
    onArrowTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalArrowColors.current
    val currentCleared by rememberUpdatedState(clearedArrowIds)
    val currentOnTap by rememberUpdatedState(onArrowTapped)

    // Track arrows currently animating out so they glide smoothly off-board after removal
    val exitingProgress = remember(level.seed) { mutableStateMapOf<Int, Float>() }
    var previousCleared by remember(level.seed) { mutableStateOf(clearedArrowIds) }

    LaunchedEffect(clearedArrowIds, level.seed) {
        val newlyCleared = clearedArrowIds - previousCleared
        val undone = previousCleared - clearedArrowIds
        for (id in undone) {
            exitingProgress.remove(id)
        }
        for (id in newlyCleared) {
            exitingProgress[id] = 0f
            launch {
                val anim = Animatable(0f)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 280, easing = ArrowClearEasing)
                ) {
                    exitingProgress[id] = value
                }
                exitingProgress.remove(id)
            }
        }
        previousCleared = clearedArrowIds
    }

    // Blocked shake animation
    val blockedShake = remember { Animatable(0f) }
    LaunchedEffect(blockedEventCounter) {
        if (blockedEventCounter > 0 && lastBlockedArrowId != null) {
            blockedShake.snapTo(0f)
            blockedShake.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
            blockedShake.snapTo(0f)
        }
    }

    // Pulsing halo animation for hinted arrow
    val pulseTransition = rememberInfiniteTransition(label = "hintPulse")
    val hintPulse by pulseTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hintAlpha"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(level.seed, level.arrows) {
                detectTapGestures { tapOffset ->
                    val layout = computeBoardLayout(
                        canvasW = size.width.toFloat(),
                        canvasH = size.height.toFloat(),
                        cols = level.mask.width,
                        rows = level.mask.height
                    )
                    val remaining = level.arrows.filter { it.id !in currentCleared }
                    val hitId = findHitArrowId(tapOffset, remaining, layout)
                    if (hitId != null) {
                        currentOnTap(hitId)
                    }
                }
            }
    ) {
        val layout = computeBoardLayout(
            canvasW = size.width,
            canvasH = size.height,
            cols = level.mask.width,
            rows = level.mask.height
        )

        // 1. Draw sculpted board silhouette (active grid cells only)
        val cellGap = (layout.cellSize * 0.11f).coerceAtLeast(2.5f)
        val cellRectSize = (layout.cellSize - cellGap).coerceAtLeast(6f)
        val cellRadius = (cellRectSize * 0.22f).coerceAtLeast(4f)

        for (cell in level.mask.activeCells) {
            val left = layout.originX + cell.col * layout.cellSize + cellGap / 2f
            val top = layout.originY + cell.row * layout.cellSize + cellGap / 2f
            drawRoundRect(
                color = colors.gridCellFill,
                topLeft = Offset(left, top),
                size = Size(cellRectSize, cellRectSize),
                cornerRadius = CornerRadius(cellRadius, cellRadius)
            )
            drawRoundRect(
                color = colors.gridCellBorder,
                topLeft = Offset(left, top),
                size = Size(cellRectSize, cellRectSize),
                cornerRadius = CornerRadius(cellRadius, cellRadius),
                style = Stroke(width = 1.2f)
            )
        }

        // 2. Draw remaining arrows
        val remainingArrows = level.arrows.filter { it.id !in clearedArrowIds }
        for (arrow in remainingArrows) {
            val baseColor = if (arrow.colorSlot % 2 == 0) colors.arrowPrimary else colors.arrowSecondary
            val isHinted = arrow.id == hintedArrowId
            val isBlocked = arrow.id == lastBlockedArrowId && blockedShake.value > 0f && blockedShake.value < 1f

            val shakePhase = if (isBlocked) blockedShake.value else 0f
            val shakeAmt = if (isBlocked) {
                sin(shakePhase * Math.PI * 4.0).toFloat() * (1f - shakePhase) * layout.cellSize * 0.16f
            } else 0f

            val dx = arrow.direction.dx * shakeAmt
            val dy = arrow.direction.dy * shakeAmt
            val drawColor = if (isBlocked) colors.error else baseColor

            translate(left = dx, top = dy) {
                if (isHinted) {
                    drawArrowPiece(
                        arrow = arrow,
                        layout = layout,
                        color = colors.warning.copy(alpha = hintPulse),
                        strokeScale = 1.65f,
                        headScale = 1.32f
                    )
                }
                drawArrowPiece(
                    arrow = arrow,
                    layout = layout,
                    color = drawColor
                )
            }
        }

        // 3. Draw exiting arrows gliding smoothly along their exit vector
        for ((arrowId, progress) in exitingProgress) {
            val arrow = level.arrows.firstOrNull { it.id == arrowId } ?: continue
            val baseColor = if (arrow.colorSlot % 2 == 0) colors.arrowPrimary else colors.arrowSecondary
            val travelDist = (maxOf(level.mask.width, level.mask.height) + 1.5f) * layout.cellSize * progress
            val dx = arrow.direction.dx * travelDist
            val dy = arrow.direction.dy * travelDist
            val alpha = (1f - progress * 0.85f).coerceIn(0f, 1f)
            translate(left = dx, top = dy) {
                drawArrowPiece(
                    arrow = arrow,
                    layout = layout,
                    color = baseColor.copy(alpha = alpha)
                )
            }
        }
    }
}

@Composable
fun MiniBoardPreview(
    level: PuzzleLevel,
    highlightedArrowId: Int? = null,
    muteOtherArrows: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalArrowColors.current
    Canvas(modifier = modifier) {
        val layout = computeBoardLayout(
            canvasW = size.width,
            canvasH = size.height,
            cols = level.mask.width,
            rows = level.mask.height,
            paddingFraction = 0.06f
        )

        val cellGap = (layout.cellSize * 0.12f).coerceAtLeast(1.5f)
        val cellRectSize = (layout.cellSize - cellGap).coerceAtLeast(3f)
        val cellRadius = (cellRectSize * 0.22f).coerceAtLeast(2f)

        for (cell in level.mask.activeCells) {
            val left = layout.originX + cell.col * layout.cellSize + cellGap / 2f
            val top = layout.originY + cell.row * layout.cellSize + cellGap / 2f
            drawRoundRect(
                color = colors.gridCellFill,
                topLeft = Offset(left, top),
                size = Size(cellRectSize, cellRectSize),
                cornerRadius = CornerRadius(cellRadius, cellRadius)
            )
        }

        for (arrow in level.arrows) {
            val isHighlighted = arrow.id == highlightedArrowId
            val base = if (arrow.colorSlot % 2 == 0) colors.arrowPrimary else colors.arrowSecondary
            val alpha = when {
                isHighlighted -> 1f
                muteOtherArrows -> 0.30f
                else -> 1f
            }
            if (isHighlighted) {
                drawArrowPiece(
                    arrow = arrow,
                    layout = layout,
                    color = colors.warning.copy(alpha = 0.45f),
                    strokeScale = 1.7f,
                    headScale = 1.32f
                )
            }
            drawArrowPiece(
                arrow = arrow,
                layout = layout,
                color = base.copy(alpha = alpha)
            )
        }
    }
}

private data class BoardLayout(
    val originX: Float,
    val originY: Float,
    val cellSize: Float
) {
    fun centerOf(cell: GridCell): Offset = Offset(
        x = originX + (cell.col + 0.5f) * cellSize,
        y = originY + (cell.row + 0.5f) * cellSize
    )
}

private fun computeBoardLayout(
    canvasW: Float,
    canvasH: Float,
    cols: Int,
    rows: Int,
    paddingFraction: Float = 0.04f
): BoardLayout {
    val padX = canvasW * paddingFraction
    val padY = canvasH * paddingFraction
    val availW = (canvasW - padX * 2f).coerceAtLeast(1f)
    val availH = (canvasH - padY * 2f).coerceAtLeast(1f)
    val cellSize = min(availW / cols.coerceAtLeast(1), availH / rows.coerceAtLeast(1))
    val boardW = cellSize * cols
    val boardH = cellSize * rows
    return BoardLayout(
        originX = (canvasW - boardW) / 2f,
        originY = (canvasH - boardH) / 2f,
        cellSize = cellSize
    )
}

private fun findHitArrowId(
    tap: Offset,
    arrows: List<ArrowPiece>,
    layout: BoardLayout
): Int? {
    // 1. Exact grid cell match first
    val col = ((tap.x - layout.originX) / layout.cellSize).toInt()
    val row = ((tap.y - layout.originY) / layout.cellSize).toInt()
    if (tap.x >= layout.originX && tap.y >= layout.originY) {
        val exactCell = GridCell(col, row)
        val exactMatch = arrows.firstOrNull { exactCell in it.cells }
        if (exactMatch != null) return exactMatch.id
    }

    // 2. Forgiving proximity fallback for comfortable thumb taps
    val threshold = layout.cellSize * 0.62f
    var bestId: Int? = null
    var bestDist = threshold
    for (arrow in arrows) {
        for (cell in arrow.cells) {
            val c = layout.centerOf(cell)
            val d = hypot(tap.x - c.x, tap.y - c.y)
            if (d < bestDist) {
                bestDist = d
                bestId = arrow.id
            }
        }
    }
    return bestId
}

private fun DrawScope.drawArrowPiece(
    arrow: ArrowPiece,
    layout: BoardLayout,
    color: Color,
    strokeScale: Float = 1f,
    headScale: Float = 1f
) {
    val points = arrow.cells.map { layout.centerOf(it) }
    val strokeW = (layout.cellSize * 0.34f * strokeScale).coerceAtLeast(3.5f)
    val cornerRadius = (layout.cellSize * 0.28f)
    val dir = arrow.direction

    // Shorten the body slightly before the arrowhead tip so the triangle sits crisp and clean
    val headCenter = points.last()
    val headTipOffset = layout.cellSize * 0.34f * headScale
    val headBaseBack = layout.cellSize * 0.16f * headScale
    val headHalfWidth = layout.cellSize * 0.31f * headScale

    val bodyEnd = Offset(
        x = headCenter.x - dir.dx * (headBaseBack * 0.65f),
        y = headCenter.y - dir.dy * (headBaseBack * 0.65f)
    )

    val path = Path()
    if (points.size == 2) {
        path.moveTo(points[0].x, points[0].y)
        path.lineTo(bodyEnd.x, bodyEnd.y)
    } else {
        path.moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size - 1) {
            val prev = points[i - 1]
            val curr = points[i]
            val next = if (i == points.size - 2) bodyEnd else points[i + 1]

            val v1 = Offset(curr.x - prev.x, curr.y - prev.y)
            val v2 = Offset(next.x - curr.x, next.y - curr.y)
            val len1 = hypot(v1.x, v1.y).coerceAtLeast(0.001f)
            val len2 = hypot(v2.x, v2.y).coerceAtLeast(0.001f)

            val isStraight = abs(v1.x * v2.y - v1.y * v2.x) < 1f
            if (isStraight) {
                path.lineTo(curr.x, curr.y)
            } else {
                val r = min(cornerRadius, min(len1, len2) * 0.45f)
                val pBefore = Offset(curr.x - (v1.x / len1) * r, curr.y - (v1.y / len1) * r)
                val pAfter = Offset(curr.x + (v2.x / len2) * r, curr.y + (v2.y / len2) * r)
                path.lineTo(pBefore.x, pBefore.y)
                path.quadraticTo(curr.x, curr.y, pAfter.x, pAfter.y)
            }
        }
        path.lineTo(bodyEnd.x, bodyEnd.y)
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeW,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    // Crisp geometric arrowhead triangle
    val tip = Offset(headCenter.x + dir.dx * headTipOffset, headCenter.y + dir.dy * headTipOffset)
    val baseCenter = Offset(headCenter.x - dir.dx * headBaseBack, headCenter.y - dir.dy * headBaseBack)
    val perpX = -dir.dy.toFloat()
    val perpY = dir.dx.toFloat()

    val wing1 = Offset(baseCenter.x + perpX * headHalfWidth, baseCenter.y + perpY * headHalfWidth)
    val wing2 = Offset(baseCenter.x - perpX * headHalfWidth, baseCenter.y - perpY * headHalfWidth)

    val headPath = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(wing1.x, wing1.y)
        lineTo(wing2.x, wing2.y)
        close()
    }
    drawPath(path = headPath, color = color)
}
