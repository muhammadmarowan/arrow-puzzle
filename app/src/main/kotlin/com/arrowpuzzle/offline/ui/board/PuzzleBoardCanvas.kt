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
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val SnakeSlitherEasing = CubicBezierEasing(0.22f, 0.85f, 0.32f, 1f)

private data class TapRipple(
    val center: Offset,
    val progress: Float
)

/**
 * Interactive puzzle canvas matching the reference Arrow Puzzle gameplay:
 * - Pure open canvas with subtle grid dots at active silhouette nodes (revealed as arrows clear).
 * - Sleek razor-sharp midnight-navy arrows with smooth rounded 90-degree bends.
 * - True **Snake-on-Tracks Uncoiling Animation**: tapped clear arrows turn vibrant Electric Blue
 *   and slither along their own path segments around every corner before flying off-screen.
 * - Blocked arrows flash red, lunge slightly along their track, and recoil smoothly.
 * - Pinch-to-zoom & pan supported seamlessly alongside crisp single-tap detection.
 */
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

    // Zoom & pan state (resets on new level)
    var zoom by remember(level.seed) { mutableFloatStateOf(1f) }
    var pan by remember(level.seed) { mutableStateOf(Offset.Zero) }

    // Track arrows slithering out: arrowId -> progress 0f..1f
    val exitingProgress = remember(level.seed) { mutableStateMapOf<Int, Float>() }
    var previousCleared by remember(level.seed) { mutableStateOf(clearedArrowIds) }
    var activeRipple by remember(level.seed) { mutableStateOf<TapRipple?>(null) }

    // Gentle board entrance scale animation
    val entranceScale = remember(level.seed) { Animatable(0.88f) }
    LaunchedEffect(level.seed) {
        entranceScale.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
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
            // Longer winding arrows get slightly more travel time so every corner uncoils visibly
            val durationMs = (320 + cellCount * 22).coerceIn(340, 620)
            launch {
                val anim = Animatable(0f)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = durationMs, easing = SnakeSlitherEasing)
                ) {
                    exitingProgress[id] = value
                }
                exitingProgress.remove(id)
            }
        }
        previousCleared = clearedArrowIds
    }

    // Blocked lunge & recoil animation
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

    // Subtle touch ripple animation
    var rippleTrigger by remember { mutableStateOf<Offset?>(null) }
    LaunchedEffect(rippleTrigger) {
        val center = rippleTrigger ?: return@LaunchedEffect
        val anim = Animatable(0f)
        anim.animateTo(1f, tween(280, easing = FastOutSlowInEasing)) {
            activeRipple = TapRipple(center, value)
        }
        activeRipple = null
    }

    // Pulsing highlight for Smart Hint
    val pulseTransition = rememberInfiniteTransition(label = "hintPulse")
    val hintPulse by pulseTransition.animateFloat(
        initialValue = 0.30f,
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
                            val newZoom = (zoom * zoomChange).coerceIn(1f, 2.75f)
                            val maxPanX = size.width * (newZoom - 1f) * 0.5f
                            val maxPanY = size.height * (newZoom - 1f) * 0.5f
                            val rawPan = if (newZoom <= 1.01f) {
                                Offset.Zero
                            } else {
                                // Anchor zoom subtly around centroid + pan delta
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
                        // Transform screen tap back into board coordinates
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
                            rippleTrigger = boardTap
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

        withTransform({
            translate(left = pan.x, top = pan.y)
            scale(scaleX = effectiveScale, scaleY = effectiveScale, pivot = canvasCenter)
        }) {
            // 1. Subtle grid dots at every active cell of the board's silhouette
            val dotRadius = (layout.cellSize * 0.058f).coerceIn(2.2f, 4.8f)
            val dotColor = if (colors.isDark) {
                Color(0xFF355075)
            } else {
                Color(0xFFCBD5E4)
            }
            for (cell in level.mask.activeCells) {
                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = layout.centerOf(cell)
                )
            }

            // 2. Stationary remaining arrows (crisp deep midnight navy in light/blue mode, ice-white in dark mode)
            val stationaryColor = colors.arrowPrimary
            val activeBlueColor = colors.brightAccent
            val remainingArrows = level.arrows.filter { it.id !in clearedArrowIds }

            for (arrow in remainingArrows) {
                val isHinted = arrow.id == hintedArrowId
                val isBlocked = arrow.id == lastBlockedArrowId && blockedPhase.value > 0f && blockedPhase.value < 1f

                if (isBlocked) {
                    // Lunge slightly forward along its own track & recoil smoothly
                    val p = blockedPhase.value
                    val lungeCells = sin(p * Math.PI).toFloat() * 0.24f
                    val trackPts = buildExtendedTrack(arrow, layout, extraDistance = layout.cellSize * 2f)
                    val bodyLen = polylineLength(trackPts, arrow.cells.size)
                    val offsetPx = lungeCells * layout.cellSize
                    val sliced = slicePolyline(trackPts, offsetPx, offsetPx + bodyLen)
                    drawSleekArrowPolyline(
                        points = sliced,
                        headDirection = arrow.direction,
                        cellSize = layout.cellSize,
                        color = colors.error
                    )
                } else {
                    val pts = arrow.cells.map { layout.centerOf(it) }
                    if (isHinted) {
                        // Pulsing electric-blue halo + highlighted blue body
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = activeBlueColor.copy(alpha = hintPulse * 0.35f),
                            strokeScale = 2.1f,
                            headScale = 1.28f
                        )
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = activeBlueColor
                        )
                    } else {
                        drawSleekArrowPolyline(
                            points = pts,
                            headDirection = arrow.direction,
                            cellSize = layout.cellSize,
                            color = stationaryColor
                        )
                    }
                }
            }

            // 3. Exiting arrows: turn Electric Blue & slither along their own track off-screen!
            val offscreenSpan = max(size.width, size.height) * 1.15f
            for ((arrowId, progress) in exitingProgress) {
                val arrow = level.arrows.firstOrNull { it.id == arrowId } ?: continue
                val trackPts = buildExtendedTrack(arrow, layout, extraDistance = offscreenSpan)
                val bodyLen = polylineLength(trackPts, arrow.cells.size)
                val totalTravel = bodyLen + offscreenSpan * 0.92f
                val s = progress * totalTravel
                val sliced = slicePolyline(trackPts, s, s + bodyLen)
                if (sliced.size >= 2) {
                    drawSleekArrowPolyline(
                        points = sliced,
                        headDirection = arrow.direction,
                        cellSize = layout.cellSize,
                        color = activeBlueColor
                    )
                }
            }

            // 4. Soft touch ripple ring (matches the soft gray-blue tap halo in the video)
            activeRipple?.let { rip ->
                val r = layout.cellSize * (0.35f + rip.progress * 0.65f)
                val a = (1f - rip.progress) * 0.22f
                drawCircle(
                    color = activeBlueColor.copy(alpha = a),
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
        val dotColor = if (colors.isDark) Color(0xFF355075) else Color(0xFFCBD5E4)
        for (cell in level.mask.activeCells) {
            drawCircle(dotColor, dotRadius, layout.centerOf(cell))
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
    paddingFraction: Float = 0.14f
): BoardLayout {
    val padX = canvasW * paddingFraction
    val padY = canvasH * paddingFraction
    val availW = (canvasW - padX * 2f).coerceAtLeast(1f)
    val availH = (canvasH - padY * 2f).coerceAtLeast(1f)
    // Cap maximum cell size so compact 4x4 / 5x5 early levels sit proportionally centered just like the video
    val maxComfortableCell = min(canvasW, canvasH) / 8.2f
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

/**
 * Extracts the exact sub-polyline between arc-lengths [startS] and [endS]
 * along [pts], preserving intermediate corner vertices so the arrow uncoils smoothly!
 */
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
    // 1. Exact cell hit
    val col = kotlin.math.floor((tap.x - layout.originX) / layout.cellSize).toInt()
    val row = kotlin.math.floor((tap.y - layout.originY) / layout.cellSize).toInt()
    val exactCell = GridCell(col, row)
    val exactMatch = arrows.firstOrNull { exactCell in it.cells }
    if (exactMatch != null) return exactMatch.id

    // 2. Distance-to-segment hit test for super responsive one-handed play
    val threshold = layout.cellSize * 0.58f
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
    val projX = a.x + t * vx
    val projY = a.y + t * vy
    return hypot(p.x - projX, p.y - projY)
}

/**
 * Draws a sleek, razor-sharp multi-segment arrow matching the video's exact proportions:
 * refined line thickness (~0.165 * cellSize), smooth tight rounded 90-degree bends,
 * and a crisp rounded-corner triangular arrowhead.
 */
private fun DrawScope.drawSleekArrowPolyline(
    points: List<Offset>,
    headDirection: Direction,
    cellSize: Float,
    color: Color,
    strokeScale: Float = 1f,
    headScale: Float = 1f
) {
    if (points.size < 2) return
    val strokeW = (cellSize * 0.165f * strokeScale).coerceAtLeast(2.4f)
    val cornerRadius = cellSize * 0.19f
    val headCenter = points.last()

    val headTipForward = cellSize * 0.24f * headScale
    val headBaseBack = cellSize * 0.14f * headScale
    val headHalfW = cellSize * 0.21f * headScale

    // Trim last segment slightly behind the arrowhead base so line cap never pokes through the tip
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

    // Sleek filled + soft-joined triangular arrowhead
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
            width = (cellSize * 0.045f * headScale).coerceAtLeast(1.2f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
