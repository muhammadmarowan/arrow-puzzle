package com.arrowpuzzle.offline.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import com.arrowpuzzle.offline.engine.ArrowPiece
import com.arrowpuzzle.offline.engine.Direction
import com.arrowpuzzle.offline.engine.GridCell
import com.arrowpuzzle.offline.engine.PuzzleLevel
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Hardware-VSync 60/120Hz Puzzle Board Renderer matched 1:1 to the reference gameplay video:
 * - True constant-velocity VSync snake-on-tracks glide (`withFrameNanos`): every cleared arrow
 *   instantly turns crisp sky-blue (#2484FF), uncoils smoothly around every 90-degree bend at a
 *   uniform physical speed (cells/second) all the way past the exact screen edge — zero warp blur,
 *   zero sudden speed jumps between short edge arrows and 35-cell winding labyrinth serpents!
 * - Scales cleanly from compact 5x5 Easy boards up to 30x32 110+ arrow Expert/Super-Hard silhouettes
 *   with pinch-to-zoom up to 3.5x.
 */
@Composable
fun PuzzleBoardCanvas(
    level: PuzzleLevel,
    clearedArrowIds: Set<Int>,
    hintedArrowId: Int?,
    lastBlockedArrowId: Int?,
    blockedEventCounter: Int,
    onArrowTapped: (Int) -> Unit,
    onZoomChanged: ((Float) -> Unit)? = null,
    resetZoomNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    val colors = LocalArrowColors.current
    val currentCleared by rememberUpdatedState(clearedArrowIds)
    val currentOnTap by rememberUpdatedState(onArrowTapped)

    var zoom by remember(level.seed) { mutableFloatStateOf(1f) }
    var pan by remember(level.seed) { mutableStateOf(Offset.Zero) }

    LaunchedEffect(resetZoomNonce) {
        if (resetZoomNonce > 0) {
            zoom = 1f
            pan = Offset.Zero
            onZoomChanged?.invoke(1f)
        }
    }

    // Maps exiting arrowId -> elapsed seconds driven directly by hardware VSync frame clock!
    val exitingElapsedSec = remember(level.seed) { mutableStateMapOf<Int, Float>() }
    // Maps exiting arrowId -> max cells required to completely exit screen (computed inside DrawScope)
    val exitingMaxCells = remember(level.seed) { HashMap<Int, Float>() }
    var previousCleared by remember(level.seed) { mutableStateOf(clearedArrowIds) }

    LaunchedEffect(clearedArrowIds, level.seed) {
        val newlyCleared = clearedArrowIds - previousCleared
        val undone = previousCleared - clearedArrowIds
        for (id in undone) {
            exitingElapsedSec.remove(id)
            exitingMaxCells.remove(id)
        }
        for (id in newlyCleared) {
            if (!exitingElapsedSec.containsKey(id)) {
                exitingElapsedSec[id] = 0f
            }
        }
        previousCleared = clearedArrowIds
    }

    // Continuous 60/120Hz VSync loop active ONLY while one or more arrows are gliding off-screen
    val hasExitingArrows = exitingElapsedSec.isNotEmpty()
    LaunchedEffect(hasExitingArrows, level.seed) {
        if (!hasExitingArrows) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isActive && exitingElapsedSec.isNotEmpty()) {
            val nowNanos = withFrameNanos { it }
            val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = nowNanos

            val maxDim = max(level.mask.width, level.mask.height)
            // Silky uniform velocity matched to the reference video (~28-34 cells/sec depending on grid density)
            val speedCellsPerSec = when {
                maxDim >= 22 -> 34f
                maxDim >= 15 -> 29f
                else -> 23f
            }

            val ids = exitingElapsedSec.keys.toList()
            for (id in ids) {
                val curSec = (exitingElapsedSec[id] ?: 0f) + dt
                val traveledCells = smoothVelocityCells(curSec, speedCellsPerSec)
                val neededCells = exitingMaxCells[id] ?: 80f
                if (traveledCells >= neededCells) {
                    exitingElapsedSec.remove(id)
                    exitingMaxCells.remove(id)
                } else {
                    exitingElapsedSec[id] = curSec
                }
            }
        }
    }

    // Blocked collision lunge & blocker highlight
    val blockedPhase = remember { Animatable(0f) }
    LaunchedEffect(blockedEventCounter) {
        if (blockedEventCounter > 0 && lastBlockedArrowId != null) {
            blockedPhase.snapTo(0f)
            blockedPhase.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
            blockedPhase.snapTo(0f)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "hintPulse")
    val hintPulse by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hintAlpha"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(level.seed, level.arrows) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val downPos = firstDown.position
                    var movedTooFar = false
                    var multiTouch = false

                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2) {
                            multiTouch = true
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)
                            val newZoom = (zoom * zoomChange).coerceIn(1f, 3.5f)
                            val maxPanX = size.width * (newZoom - 1f) * 0.55f
                            val maxPanY = size.height * (newZoom - 1f) * 0.55f
                            val rawPan = if (newZoom <= 1.01f) {
                                Offset.Zero
                            } else {
                                val cx = centroid.x - size.width * 0.5f
                                val cy = centroid.y - size.height * 0.5f
                                val scaleRatio = newZoom / zoom
                                Offset(
                                    x = ((pan.x - cx) * scaleRatio + cx + panChange.x).coerceIn(-maxPanX, maxPanX),
                                    y = ((pan.y - cy) * scaleRatio + cy + panChange.y).coerceIn(-maxPanY, maxPanY)
                                )
                            }
                            zoom = newZoom
                            pan = rawPan
                            onZoomChanged?.invoke(newZoom)
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else if (pressedCount == 1 && !multiTouch) {
                            val curPos = event.changes.first().position
                            val dist = hypot(curPos.x - downPos.x, curPos.y - downPos.y)
                            if (dist > viewConfiguration.touchSlop) {
                                movedTooFar = true
                                if (zoom > 1.02f) {
                                    val delta = event.calculatePan()
                                    val maxPanX = size.width * (zoom - 1f) * 0.55f
                                    val maxPanY = size.height * (zoom - 1f) * 0.55f
                                    pan = Offset(
                                        (pan.x + delta.x).coerceIn(-maxPanX, maxPanX),
                                        (pan.y + delta.y).coerceIn(-maxPanY, maxPanY)
                                    )
                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    if (!multiTouch && !movedTooFar) {
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        val boardTap = Offset(
                            x = (downPos.x - center.x - pan.x) / zoom + center.x,
                            y = (downPos.y - center.y - pan.y) / zoom + center.y
                        )
                        val layout = computeBoardLayout(
                            canvasW = size.width.toFloat(),
                            canvasH = size.height.toFloat(),
                            cols = level.mask.width,
                            rows = level.mask.height
                        )
                        val remaining = level.arrows.filter { it.id !in currentCleared }
                        val hitId = findHitArrowId(boardTap, remaining, layout)
                        if (hitId != null) {
                            currentOnTap(hitId)
                        }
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
        val canvasCenter = Offset(size.width * 0.5f, size.height * 0.5f)
        val maxDim = max(level.mask.width, level.mask.height)
        val bodyStrokeScale = when {
            maxDim >= 22 -> 0.78f
            maxDim >= 14 -> 0.85f
            else -> 0.96f
        }
        val speedCellsPerSec = when {
            maxDim >= 22 -> 34f
            maxDim >= 15 -> 29f
            else -> 23f
        }

        val remainingArrows = level.arrows.filter { it.id !in clearedArrowIds }

        // Blocker collision target lookup
        var activeBlockerId: Int? = null
        var impactCellCenter: Offset? = null
        var maxLungeCells = 0.28f
        val isCollisionAnimating = blockedPhase.value > 0f && blockedPhase.value < 1f && lastBlockedArrowId != null
        if (isCollisionAnimating) {
            val blockedArrow = remainingArrows.firstOrNull { it.id == lastBlockedArrowId }
            if (blockedArrow != null) {
                val cellOwner = HashMap<GridCell, Int>()
                for (a in remainingArrows) {
                    if (a.id != blockedArrow.id) {
                        for (c in a.cells) cellOwner[c] = a.id
                    }
                }
                var step = 1
                var cur = blockedArrow.head.step(blockedArrow.direction)
                while (cur.col in 0 until level.mask.width && cur.row in 0 until level.mask.height) {
                    val owner = cellOwner[cur]
                    if (owner != null) {
                        activeBlockerId = owner
                        impactCellCenter = layout.centerOf(cur)
                        maxLungeCells = ((step - 1) + 0.36f).coerceIn(0.24f, 0.85f)
                        break
                    }
                    step++
                    cur = cur.step(blockedArrow.direction)
                }
            }
        }

        withTransform({
            translate(left = pan.x, top = pan.y)
            scale(scaleX = zoom, scaleY = zoom, pivot = canvasCenter)
        }) {
            // 1. Subtle background grid dots across active cells
            val dotRadius = (layout.cellSize * 0.044f).coerceIn(0.95f, 3.8f)
            for (cell in level.mask.activeCells) {
                drawCircle(
                    color = colors.gridDotColor,
                    radius = dotRadius,
                    center = layout.centerOf(cell)
                )
            }

            // 2. Stationary remaining arrows
            val stationaryColor = colors.arrowPrimary
            val activeBlueColor = Color(0xFF2584FF)

            for (arrow in remainingArrows) {
                val isHinted = arrow.id == hintedArrowId
                val isBlockedTarget = isCollisionAnimating && arrow.id == lastBlockedArrowId
                val isBlockerObstacle = isCollisionAnimating && arrow.id == activeBlockerId

                if (isBlockedTarget) {
                    val p = blockedPhase.value
                    val lungeCurve = sin(p * Math.PI).toFloat().pow(0.75f)
                    val offsetPx = lungeCurve * maxLungeCells * layout.cellSize
                    val trackPts = buildExtendedTrack(arrow, layout, extraDistance = layout.cellSize * 2f)
                    val bodyLen = polylineLength(trackPts, arrow.cells.size)
                    val sliced = slicePolyline(trackPts, offsetPx, offsetPx + bodyLen)

                    drawSleekArrowPolyline(
                        points = sliced,
                        headDirection = arrow.direction,
                        cellSize = layout.cellSize,
                        color = colors.error,
                        strokeScale = bodyStrokeScale,
                        headScale = bodyStrokeScale
                    )
                } else {
                    val pts = arrow.cells.map { layout.centerOf(it) }
                    if (isBlockerObstacle) {
                        val pulseAlpha = sin(blockedPhase.value * Math.PI).toFloat() * 0.42f
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = colors.error.copy(alpha = pulseAlpha),
                            strokeScale = 1.75f * bodyStrokeScale,
                            headScale = 1.15f * bodyStrokeScale
                        )
                    }
                    if (isHinted) {
                        // Exact reference Hint highlight: soft pulsing sky-blue aura + crisp bright-blue shaft
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = activeBlueColor.copy(alpha = hintPulse * 0.30f),
                            strokeScale = 2.05f * bodyStrokeScale,
                            headScale = 1.22f * bodyStrokeScale
                        )
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = activeBlueColor,
                            strokeScale = bodyStrokeScale,
                            headScale = bodyStrokeScale
                        )
                    } else {
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = stationaryColor,
                            strokeScale = bodyStrokeScale,
                            headScale = bodyStrokeScale
                        )
                    }
                }
            }

            if (isCollisionAnimating && impactCellCenter != null) {
                val p = blockedPhase.value
                drawCircle(
                    color = colors.error.copy(alpha = (1f - p) * 0.45f),
                    radius = layout.cellSize * (0.20f + p * 0.44f),
                    center = impactCellCenter,
                    style = Stroke(width = (layout.cellSize * 0.055f).coerceAtLeast(1.6f))
                )
            }

            // 3. Buttery-Smooth Constant-Velocity VSync Exiting Arrows (1:1 Reference Glide!)
            for ((arrowId, elapsedSec) in exitingElapsedSec) {
                val arrow = level.arrows.firstOrNull { it.id == arrowId } ?: continue
                val headPt = layout.centerOf(arrow.head)
                val exitDistPx = exactExitDistanceToEdge(
                    headPt = headPt,
                    dir = arrow.direction,
                    canvasW = size.width,
                    canvasH = size.height,
                    cellSize = layout.cellSize
                )
                val trackPts = buildExtendedTrack(arrow, layout, extraDistance = exitDistPx + layout.cellSize * 2f)
                val bodyLenPx = polylineLength(trackPts, arrow.cells.size)
                val totalNeededPx = bodyLenPx + exitDistPx
                exitingMaxCells[arrowId] = (totalNeededPx / layout.cellSize.coerceAtLeast(1f)) + 0.5f

                val traveledPx = smoothVelocityCells(elapsedSec, speedCellsPerSec) * layout.cellSize
                val sliced = slicePolyline(trackPts, traveledPx, traveledPx + bodyLenPx)
                if (sliced.size >= 2) {
                    // Pure, razor-sharp sky-blue arrow gliding smoothly around every bend (zero blurry smear!)
                    drawSleekArrowPolyline(
                        points = sliced,
                        headDirection = arrow.direction,
                        cellSize = layout.cellSize,
                        color = activeBlueColor,
                        strokeScale = bodyStrokeScale,
                        headScale = bodyStrokeScale
                    )
                }
            }
        }
    }
}

/**
 * Integrates velocity with a tiny 35ms soft ease-in ramp into pure constant linear velocity,
 * giving instant tactile response on frame 1 and effortless uniform gliding across the entire path.
 */
private fun smoothVelocityCells(elapsedSec: Float, speedCellsPerSec: Float): Float {
    val ramp = 0.035f
    return if (elapsedSec <= ramp) {
        // Quadratic soft-start over the first 35ms (v goes smoothly from 0.45*V to V)
        val u = elapsedSec / ramp
        speedCellsPerSec * elapsedSec * (0.45f + 0.55f * 0.5f * u)
    } else {
        val rampCells = speedCellsPerSec * ramp * (0.45f + 0.275f)
        rampCells + speedCellsPerSec * (elapsedSec - ramp)
    }
}

private fun exactExitDistanceToEdge(
    headPt: Offset,
    dir: Direction,
    canvasW: Float,
    canvasH: Float,
    cellSize: Float
): Float {
    val margin = cellSize * 1.6f
    val raw = when (dir) {
        Direction.UP -> headPt.y + margin
        Direction.DOWN -> (canvasH - headPt.y) + margin
        Direction.LEFT -> headPt.x + margin
        Direction.RIGHT -> (canvasW - headPt.x) + margin
    }
    return raw.coerceAtLeast(cellSize * 2.5f)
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

        val maxDim = max(level.mask.width, level.mask.height)
        val strokeScale = if (maxDim >= 20) 0.78f else 0.92f
        val dotRadius = (layout.cellSize * 0.044f).coerceIn(1.0f, 3.0f)
        for (cell in level.mask.activeCells) {
            drawCircle(colors.gridDotColor, dotRadius, layout.centerOf(cell))
        }

        for (arrow in level.arrows) {
            val isHighlighted = arrow.id == highlightedArrowId
            val baseColor = if (isHighlighted) colors.brightAccent else colors.arrowPrimary
            val alpha = when {
                isHighlighted -> 1f
                muteOtherArrows -> 0.28f
                else -> 1f
            }
            val pts = arrow.cells.map { layout.centerOf(it) }
            if (isHighlighted) {
                drawSleekArrowPolyline(
                    points = pts,
                    headDirection = arrow.direction,
                    cellSize = layout.cellSize,
                    color = colors.brightAccent.copy(alpha = 0.32f),
                    strokeScale = 1.85f * strokeScale,
                    headScale = 1.20f * strokeScale
                )
            }
            drawSleekArrowPolyline(
                points = pts,
                headDirection = arrow.direction,
                cellSize = layout.cellSize,
                color = baseColor.copy(alpha = alpha),
                strokeScale = strokeScale,
                headScale = strokeScale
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
    paddingFraction: Float? = null
): BoardLayout {
    val maxDim = max(cols, rows)
    val resolvedPad = paddingFraction ?: when {
        maxDim >= 22 -> 0.032f
        maxDim >= 15 -> 0.045f
        maxDim >= 10 -> 0.072f
        else -> 0.125f
    }
    val padX = canvasW * resolvedPad
    val padY = canvasH * (resolvedPad * 0.75f)
    val availW = (canvasW - padX * 2f).coerceAtLeast(1f)
    val availH = (canvasH - padY * 2f).coerceAtLeast(1f)
    val maxComfortableCell = min(canvasW, canvasH) / 7.5f
    val rawCell = min(availW / cols.coerceAtLeast(1), availH / rows.coerceAtLeast(1))
    val cellSize = min(rawCell, maxComfortableCell)
    val boardW = cellSize * cols
    val boardH = cellSize * rows
    return BoardLayout(
        originX = (canvasW - boardW) / 2f,
        originY = (canvasH - boardH) / 2f,
        cellSize = cellSize
    )
}

private fun buildExtendedTrack(
    arrow: ArrowPiece,
    layout: BoardLayout,
    extraDistance: Float
): List<Offset> {
    val pts = ArrayList<Offset>(arrow.cells.size + 1)
    for (c in arrow.cells) {
        pts.add(layout.centerOf(c))
    }
    val headPt = pts.last()
    val dir = arrow.direction
    pts.add(Offset(headPt.x + dir.dx * extraDistance, headPt.y + dir.dy * extraDistance))
    return pts
}

private fun polylineLength(pts: List<Offset>, count: Int): Float {
    var sum = 0f
    val limit = min(count, pts.size)
    for (i in 0 until limit - 1) {
        sum += hypot(pts[i + 1].x - pts[i].x, pts[i + 1].y - pts[i].y)
    }
    return sum
}

private fun slicePolyline(pts: List<Offset>, startS: Float, endS: Float): List<Offset> {
    if (pts.size < 2 || endS <= startS) return emptyList()
    val out = ArrayList<Offset>(pts.size)
    var acc = 0f

    for (i in 0 until pts.lastIndex) {
        val a = pts[i]
        val b = pts[i + 1]
        val segLen = hypot(b.x - a.x, b.y - a.y)
        if (segLen < 1e-3f) continue
        val nextAcc = acc + segLen

        if (nextAcc >= startS && acc <= endS) {
            val t0 = ((startS - acc) / segLen).coerceIn(0f, 1f)
            val t1 = ((endS - acc) / segLen).coerceIn(0f, 1f)
            val p0 = Offset(a.x + (b.x - a.x) * t0, a.y + (b.y - a.y) * t0)
            val p1 = Offset(a.x + (b.x - a.x) * t1, a.y + (b.y - a.y) * t1)
            if (out.isEmpty() || hypot(out.last().x - p0.x, out.last().y - p0.y) > 0.25f) {
                out.add(p0)
            }
            if (hypot(out.last().x - p1.x, out.last().y - p1.y) > 0.25f) {
                out.add(p1)
            }
        }
        acc = nextAcc
        if (acc > endS) break
    }
    return out
}

private fun findHitArrowId(
    tap: Offset,
    arrows: List<ArrowPiece>,
    layout: BoardLayout
): Int? {
    val col = kotlin.math.floor((tap.x - layout.originX) / layout.cellSize).toInt()
    val row = kotlin.math.floor((tap.y - layout.originY) / layout.cellSize).toInt()
    val exactCell = GridCell(col, row)
    val exactMatch = arrows.firstOrNull { exactCell in it.cells }
    if (exactMatch != null) return exactMatch.id

    val threshold = layout.cellSize * 0.65f
    var bestId: Int? = null
    var bestDist = threshold
    for (arrow in arrows) {
        val pts = arrow.cells.map { layout.centerOf(it) }
        for (i in 0 until pts.lastIndex) {
            val d = pointToSegmentDistance(tap, pts[i], pts[i + 1])
            if (d < bestDist) {
                bestDist = d
                bestId = arrow.id
            }
        }
    }
    return bestId
}

private fun pointToSegmentDistance(p: Offset, a: Offset, b: Offset): Float {
    val vx = b.x - a.x
    val vy = b.y - a.y
    val l2 = vx * vx + vy * vy
    if (l2 < 1e-4f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * vx + (p.y - a.y) * vy) / l2).coerceIn(0f, 1f)
    return hypot(p.x - (a.x + t * vx), p.y - (a.y + t * vy))
}

private fun DrawScope.drawSleekArrowPolyline(
    points: List<Offset>,
    headDirection: Direction,
    cellSize: Float,
    color: Color,
    strokeScale: Float = 1f,
    headScale: Float = 1f
) {
    if (points.size < 2) return
    val strokeW = (cellSize * 0.165f * strokeScale).coerceAtLeast(1.35f)
    val cornerRadius = cellSize * 0.19f
    val headCenter = points.last()

    val headTipForward = cellSize * 0.245f * headScale
    val headBaseBack = cellSize * 0.14f * headScale
    val headHalfW = cellSize * 0.205f * headScale

    val prevToHead = points[points.size - 2]
    val lastSegLen = hypot(headCenter.x - prevToHead.x, headCenter.y - prevToHead.y)
    val trimDist = min(headBaseBack * 0.5f, lastSegLen * 0.45f)
    val bodyEnd = Offset(
        x = headCenter.x - headDirection.dx * trimDist,
        y = headCenter.y - headDirection.dy * trimDist
    )

    val path = Path()
    path.moveTo(points[0].x, points[0].y)
    if (points.size == 2) {
        path.lineTo(bodyEnd.x, bodyEnd.y)
    } else {
        for (i in 1 until points.size - 1) {
            val prev = points[i - 1]
            val curr = points[i]
            val next = if (i == points.size - 2) bodyEnd else points[i + 1]

            val v1x = curr.x - prev.x
            val v1y = curr.y - prev.y
            val v2x = next.x - curr.x
            val v2y = next.y - curr.y
            val len1 = hypot(v1x, v1y)
            val len2 = hypot(v2x, v2y)

            if (len1 < 0.5f || len2 < 0.5f || abs(v1x * v2y - v1y * v2x) < 1f) {
                path.lineTo(curr.x, curr.y)
            } else {
                val r = min(cornerRadius, min(len1, len2) * 0.46f)
                val pBefore = Offset(curr.x - (v1x / len1) * r, curr.y - (v1y / len1) * r)
                val pAfter = Offset(curr.x + (v2x / len2) * r, curr.y + (v2y / len2) * r)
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

    val tip = Offset(
        headCenter.x + headDirection.dx * headTipForward,
        headCenter.y + headDirection.dy * headTipForward
    )
    val base = Offset(
        headCenter.x - headDirection.dx * headBaseBack,
        headCenter.y - headDirection.dy * headBaseBack
    )
    val px = -headDirection.dy.toFloat()
    val py = headDirection.dx.toFloat()
    val w1 = Offset(base.x + px * headHalfW, base.y + py * headHalfW)
    val w2 = Offset(base.x - px * headHalfW, base.y - py * headHalfW)

    val headPath = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(w1.x, w1.y)
        lineTo(w2.x, w2.y)
        close()
    }
    drawPath(path = headPath, color = color)
    drawPath(
        path = headPath,
        color = color,
        style = Stroke(
            width = (cellSize * 0.042f * headScale).coerceAtLeast(0.9f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
