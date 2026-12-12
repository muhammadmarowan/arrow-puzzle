package com.arrowpuzzle.offline.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

// Brisk magnetic launch that accelerates smoothly off-screen (never decelerates mid-flight!)
private val MagneticAccelerateEasing = CubicBezierEasing(0.32f, 0.04f, 0.72f, 0.98f)

private data class TapRipple(
    val center: Offset,
    val progress: Float,
    val isError: Boolean
)

/**
 * High-precision 60/120Hz puzzle board renderer:
 * - Crisp open canvas with subtle silhouette grid dots.
 * - Physics-accelerated **Snake-on-Tracks Uncoiling Glide**: tapped clear arrows snap immediately
 *   to luminous Electric Blue with a subtle comet trail & soft glow, uncoil around every 90-degree
 *   bend at high velocity, and zip cleanly off-screen without slowing down before exit.
 * - Smart Blocker Collision: blocked arrows lunge right up toward the first obstacle cell, spark an
 *   impact pulse on the blocking arrow so the blocker is obvious, and spring back smoothly.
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

    val exitingProgress = remember(level.seed) { mutableStateMapOf<Int, Float>() }
    var previousCleared by remember(level.seed) { mutableStateOf(clearedArrowIds) }
    var activeRipple by remember(level.seed) { mutableStateOf<TapRipple?>(null) }

    val entranceScale = remember(level.seed) { Animatable(0.92f) }
    LaunchedEffect(level.seed) {
        entranceScale.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(clearedArrowIds, level.seed) {
        val newlyCleared = clearedArrowIds - previousCleared
        val undone = previousCleared - clearedArrowIds
        for (id in undone) {
            exitingProgress.remove(id)
        }
        for (id in newlyCleared) {
            exitingProgress[id] = 0f
            val arrow = level.arrows.firstOrNull { it.id == id }
            val cellCount = arrow?.cells?.size ?: 4
            // Brisk, snappy magnetic flight proportional to arrow spine length
            val durationMs = (240 + cellCount * 16).coerceIn(260, 460)
            launch {
                val anim = Animatable(0f)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
                ) {
                    exitingProgress[id] = value
                }
                exitingProgress.remove(id)
            }
        }
        previousCleared = clearedArrowIds
    }

    // Blocked collision lunge & blocker highlight
    val blockedPhase = remember { Animatable(0f) }
    LaunchedEffect(blockedEventCounter) {
        if (blockedEventCounter > 0 && lastBlockedArrowId != null) {
            blockedPhase.snapTo(0f)
            blockedPhase.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)
            )
            blockedPhase.snapTo(0f)
        }
    }

    var rippleTrigger by remember { mutableStateOf<Pair<Offset, Boolean>?>(null) }
    LaunchedEffect(rippleTrigger) {
        val (center, isErr) = rippleTrigger ?: return@LaunchedEffect
        val anim = Animatable(0f)
        anim.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) {
            activeRipple = TapRipple(center, value, isErr)
        }
        activeRipple = null
    }

    val pulseTransition = rememberInfiniteTransition(label = "hintPulse")
    val hintPulse by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(640, easing = FastOutSlowInEasing),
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
                            val newZoom = (zoom * zoomChange).coerceIn(1f, 2.75f)
                            val maxPanX = size.width * (newZoom - 1f) * 0.5f
                            val maxPanY = size.height * (newZoom - 1f) * 0.5f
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
                                    val maxPanX = size.width * (zoom - 1f) * 0.5f
                                    val maxPanY = size.height * (zoom - 1f) * 0.5f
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
                            rippleTrigger = boardTap to false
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
        val effectiveScale = zoom * entranceScale.value

        val remainingArrows = level.arrows.filter { it.id !in clearedArrowIds }

        // Identify nearest blocking cell & blocking arrow ID if a blocked collision is animating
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

        val isDenseBoard = max(level.mask.width, level.mask.height) >= 13
        val bodyStrokeScale = if (isDenseBoard) 0.84f else 1.0f

        withTransform({
            translate(left = pan.x, top = pan.y)
            scale(scaleX = effectiveScale, scaleY = effectiveScale, pivot = canvasCenter)
        }) {
            // 1. Crisp Grid Dots at every active silhouette node
            val dotRadius = (layout.cellSize * 0.050f).coerceIn(1.35f, 4.6f)
            for (cell in level.mask.activeCells) {
                drawCircle(
                    color = colors.gridDotColor,
                    radius = dotRadius,
                    center = layout.centerOf(cell)
                )
            }

            // 2. Stationary remaining arrows
            val stationaryColor = colors.arrowPrimary
            val activeBlueColor = colors.brightAccent

            for (arrow in remainingArrows) {
                val isHinted = arrow.id == hintedArrowId
                val isBlockedTarget = isCollisionAnimating && arrow.id == lastBlockedArrowId
                val isBlockerObstacle = isCollisionAnimating && arrow.id == activeBlockerId

                if (isBlockedTarget) {
                    val p = blockedPhase.value
                    // Fast lunge forward then elastic recoil
                    val lungeCurve = sin(p * Math.PI).toFloat().pow(0.75f)
                    val offsetPx = lungeCurve * maxLungeCells * layout.cellSize
                    val trackPts = buildExtendedTrack(arrow, layout, extraDistance = layout.cellSize * 2f)
                    val bodyLen = polylineLength(trackPts, arrow.cells.size)
                    val sliced = slicePolyline(trackPts, offsetPx, offsetPx + bodyLen)

                    drawSleekArrowPolyline(
                        points = sliced,
                        headDirection = arrow.direction,
                        cellSize = layout.cellSize,
                        color = colors.error.copy(alpha = 0.25f),
                        strokeScale = 1.75f * bodyStrokeScale,
                        headScale = 1.16f * bodyStrokeScale
                    )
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
                        // Pulse the obstacle arrow so the player immediately sees what blocked the path
                        val pulseAlpha = sin(blockedPhase.value * Math.PI).toFloat() * 0.45f
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = colors.error.copy(alpha = pulseAlpha),
                            strokeScale = 1.85f * bodyStrokeScale,
                            headScale = 1.16f * bodyStrokeScale
                        )
                    }
                    if (isHinted) {
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = activeBlueColor.copy(alpha = hintPulse * 0.36f),
                            strokeScale = 2.15f * bodyStrokeScale,
                            headScale = 1.24f * bodyStrokeScale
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

            // Impact ring at blocker collision point
            if (isCollisionAnimating && impactCellCenter != null) {
                val p = blockedPhase.value
                drawCircle(
                    color = colors.error.copy(alpha = (1f - p) * 0.48f),
                    radius = layout.cellSize * (0.22f + p * 0.48f),
                    center = impactCellCenter,
                    style = Stroke(width = (layout.cellSize * 0.06f).coerceAtLeast(2f))
                )
            }

            // 3. Physics-Accelerated Snake-on-Tracks Exiting Arrows with Luminous Comet Trail
            val offscreenSpan = (max(size.width, size.height) / zoom.coerceAtLeast(1f)) * 1.12f
            for ((arrowId, rawProgress) in exitingProgress) {
                val arrow = level.arrows.firstOrNull { it.id == arrowId } ?: continue
                // Smooth acceleration curve: immediate responsiveness + supersonic exit speed!
                val accelP = (0.24f * rawProgress + 0.76f * MagneticAccelerateEasing.transform(rawProgress))
                    .coerceIn(0f, 1f)

                val trackPts = buildExtendedTrack(arrow, layout, extraDistance = offscreenSpan)
                val bodyLen = polylineLength(trackPts, arrow.cells.size)
                val totalTravel = bodyLen + offscreenSpan * 0.96f
                val s = accelP * totalTravel

                // Subtle trailing comet streak behind the moving tail
                val trailLen = min(layout.cellSize * 1.35f, s)
                if (trailLen > 2f) {
                    val trailSlice = slicePolyline(trackPts, (s - trailLen).coerceAtLeast(0f), s)
                    if (trailSlice.size >= 2) {
                        drawCometTrail(
                            points = trailSlice,
                            cellSize = layout.cellSize,
                            color = activeBlueColor.copy(alpha = 0.26f)
                        )
                    }
                }

                val sliced = slicePolyline(trackPts, s, s + bodyLen)
                if (sliced.size >= 2) {
                    // Brief initial thickness pop right on tap (0..0.18)
                    val tapPop = if (rawProgress < 0.18f) {
                        1f + sin((rawProgress / 0.18f) * Math.PI).toFloat() * 0.12f
                    } else 1f

                    // Luminous outer glow halo
                    drawSleekArrowPolyline(
                        points = sliced,
                        headDirection = arrow.direction,
                        cellSize = layout.cellSize,
                        color = activeBlueColor.copy(alpha = if (colors.isDark) 0.30f else 0.18f),
                        strokeScale = 1.85f * tapPop,
                        headScale = 1.18f * tapPop
                    )
                    // Core crisp Electric Blue dart
                    drawSleekArrowPolyline(
                        points = sliced,
                        headDirection = arrow.direction,
                        cellSize = layout.cellSize,
                        color = activeBlueColor,
                        strokeScale = tapPop,
                        headScale = tapPop
                    )
                }

                // Subtle launch micro-sparks at the arrow's tail launch node (0..0.48)
                if (rawProgress < 0.48f) {
                    val sp = rawProgress / 0.48f
                    val launchOrigin = layout.centerOf(arrow.tail)
                    val sparkAlpha = (1f - sp) * 0.65f
                    for (k in 0 until 5) {
                        val ang = Math.toRadians(k * 72.0 + arrowId * 23.0)
                        val dist = layout.cellSize * (0.14f + sp * 0.46f)
                        val sx = launchOrigin.x + (dist * cos(ang)).toFloat()
                        val sy = launchOrigin.y + (dist * sin(ang)).toFloat()
                        drawCircle(
                            color = activeBlueColor.copy(alpha = sparkAlpha),
                            radius = (layout.cellSize * 0.055f * (1f - sp * 0.5f)).coerceIn(1.2f, 3.6f),
                            center = Offset(sx, sy)
                        )
                    }
                }
            }

            // 4. Touch Ripple Halo
            activeRipple?.let { rip ->
                val r = layout.cellSize * (0.28f + rip.progress * 0.62f)
                val a = (1f - rip.progress) * 0.24f
                val col = if (rip.isError) colors.error else activeBlueColor
                drawCircle(
                    color = col.copy(alpha = a),
                    radius = r,
                    center = rip.center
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
            paddingFraction = 0.08f
        )

        val dotRadius = (layout.cellSize * 0.055f).coerceIn(1.5f, 3.5f)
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
                    color = colors.brightAccent.copy(alpha = 0.34f),
                    strokeScale = 1.9f,
                    headScale = 1.22f
                )
            }
            drawSleekArrowPolyline(
                points = pts,
                headDirection = arrow.direction,
                cellSize = layout.cellSize,
                color = baseColor.copy(alpha = alpha)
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
        maxDim >= 14 -> 0.048f
        maxDim >= 10 -> 0.075f
        else -> 0.125f
    }
    val padX = canvasW * resolvedPad
    val padY = canvasH * resolvedPad
    val availW = (canvasW - padX * 2f).coerceAtLeast(1f)
    val availH = (canvasH - padY * 2f).coerceAtLeast(1f)
    val maxComfortableCell = min(canvasW, canvasH) / 7.6f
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

    val threshold = layout.cellSize * 0.60f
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

private fun DrawScope.drawCometTrail(
    points: List<Offset>,
    cellSize: Float,
    color: Color
) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1..points.lastIndex) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = (cellSize * 0.095f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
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
    val strokeW = (cellSize * 0.168f * strokeScale).coerceAtLeast(1.85f)
    val cornerRadius = cellSize * 0.20f
    val headCenter = points.last()

    val headTipForward = cellSize * 0.25f * headScale
    val headBaseBack = cellSize * 0.145f * headScale
    val headHalfW = cellSize * 0.215f * headScale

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
            width = (cellSize * 0.048f * headScale).coerceAtLeast(1.2f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
