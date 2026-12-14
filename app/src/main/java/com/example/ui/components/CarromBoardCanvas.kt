package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.game.BoardState
import com.example.game.CarromConstants
import com.example.game.CarromPiece
import com.example.game.PieceType
import com.example.game.SeatPosition
import com.example.game.StrikerState
import com.example.ui.theme.BlackCoinRim
import com.example.ui.theme.BlackCoinTop
import com.example.ui.theme.BoardBrassTrim
import com.example.ui.theme.BoardLineInk
import com.example.ui.theme.BoardPocketVoid
import com.example.ui.theme.BoardRosewoodInner
import com.example.ui.theme.BoardRosewoodOuter
import com.example.ui.theme.BoardSurfaceEdge
import com.example.ui.theme.BoardSurfaceLight
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonQueen
import com.example.ui.theme.CrimsonQueenDark
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.StrikerPearl
import com.example.ui.theme.StrikerRingGold
import com.example.ui.theme.WhiteCoinRim
import com.example.ui.theme.WhiteCoinTop
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun CarromBoardCanvas(
    boardState: BoardState,
    isHumanTurn: Boolean,
    onMoveStriker: (Float) -> Unit,
    onAimUpdate: (Float, Float) -> Unit,
    onAimCancel: () -> Unit,
    onReleaseShot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestBoard by rememberUpdatedState(boardState)
    val latestIsHumanTurn by rememberUpdatedState(isHumanTurn)

    BoxWithConstraints(
        modifier = modifier.testTag("carrom_board_canvas"),
        contentAlignment = Alignment.Center
    ) {
        val boardSize = min(maxWidth, maxHeight)
        var dragOriginNorm by remember { mutableStateOf<Offset?>(null) }
        var draggingBaseline by remember { mutableStateOf(false) }

        Canvas(
            modifier = Modifier
                .size(boardSize)
                .aspectRatio(1f)
                .padding(4.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (!latestIsHumanTurn) return@detectDragGestures
                            val framePx = size.width * 0.068f
                            val playPx = size.width - framePx * 2f
                            if (playPx <= 1f) return@detectDragGestures

                            val nx = ((offset.x - framePx) / playPx)
                            val ny = ((offset.y - framePx) / playPx)
                            val s = latestBoard.striker
                            val seat = latestBoard.currentSeat

                            val distToStriker = hypot(nx - s.x, ny - s.y)
                            val onBaselineBand = if (seat.isHorizontal) {
                                abs(ny - s.y) < 0.08f && distToStriker > 0.065f
                            } else {
                                abs(nx - s.x) < 0.08f && distToStriker > 0.065f
                            }

                            if (onBaselineBand) {
                                draggingBaseline = true
                                dragOriginNorm = null
                                onMoveStriker(if (seat.isHorizontal) nx else ny)
                            } else if (!s.overlapping) {
                                draggingBaseline = false
                                dragOriginNorm = Offset(nx, ny)
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (!latestIsHumanTurn) return@detectDragGestures
                            val framePx = size.width * 0.068f
                            val playPx = size.width - framePx * 2f
                            if (playPx <= 1f) return@detectDragGestures

                            val nx = (change.position.x - framePx) / playPx
                            val ny = (change.position.y - framePx) / playPx
                            val seat = latestBoard.currentSeat

                            if (draggingBaseline) {
                                onMoveStriker(if (seat.isHorizontal) nx else ny)
                            } else {
                                val origin = dragOriginNorm ?: Offset(latestBoard.striker.x, latestBoard.striker.y)
                                val dx = nx - origin.x
                                val dy = ny - origin.y
                                onAimUpdate(dx, dy)
                            }
                        },
                        onDragEnd = {
                            if (draggingBaseline) {
                                draggingBaseline = false
                            } else if (latestIsHumanTurn) {
                                onReleaseShot()
                            }
                            dragOriginNorm = null
                        },
                        onDragCancel = {
                            draggingBaseline = false
                            dragOriginNorm = null
                            onAimCancel()
                        }
                    )
                }
        ) {
            val totalSize = size.minDimension
            val frameWidth = totalSize * 0.068f
            val playSize = totalSize - frameWidth * 2f
            val playOrigin = Offset(frameWidth, frameWidth)

            drawCarromFrame(totalSize, frameWidth)
            drawPlayingSurface(playOrigin, playSize, boardState.currentSeat, boardState.winner == null)
            drawPockets(playOrigin, playSize)

            if (boardState.striker.isAiming && !boardState.striker.pocketed) {
                drawAimingGuide(playOrigin, playSize, boardState.striker)
            }

            boardState.pieces.filter { !it.pocketed }.forEach { piece ->
                drawCarromPiece(playOrigin, playSize, piece)
            }

            if (!boardState.striker.pocketed) {
                drawStriker(playOrigin, playSize, boardState.striker, isHumanTurn)
            }
        }
    }
}

private fun DrawScope.drawCarromFrame(totalSize: Float, frameWidth: Float) {
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.65f),
        topLeft = Offset(3f, 6f),
        size = Size(totalSize, totalSize),
        cornerRadius = CornerRadius(totalSize * 0.055f)
    )

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(BoardRosewoodInner, BoardRosewoodOuter, Color(0xFF1A0A04)),
            start = Offset(0f, 0f),
            end = Offset(totalSize, totalSize)
        ),
        topLeft = Offset.Zero,
        size = Size(totalSize, totalSize),
        cornerRadius = CornerRadius(totalSize * 0.05f)
    )

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(ChampagneGold, BoardBrassTrim, Color(0xFF6B4F10), BoardBrassTrim),
            start = Offset(0f, 0f),
            end = Offset(totalSize, totalSize)
        ),
        topLeft = Offset(3f, 3f),
        size = Size(totalSize - 6f, totalSize - 6f),
        cornerRadius = CornerRadius(totalSize * 0.048f),
        style = Stroke(width = 2.6f)
    )

    val innerStart = frameWidth - 4f
    val innerSize = totalSize - (frameWidth - 4f) * 2f
    drawRoundRect(
        color = Color(0xFF140703),
        topLeft = Offset(innerStart, innerStart),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(totalSize * 0.025f)
    )
}

private fun DrawScope.drawPlayingSurface(
    origin: Offset,
    playSize: Float,
    activeSeat: SeatPosition,
    highlightActive: Boolean
) {
    val cornerR = CornerRadius(playSize * 0.024f)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(BoardSurfaceLight, BoardSurfaceEdge),
            center = Offset(origin.x + playSize * 0.5f, origin.y + playSize * 0.45f),
            radius = playSize * 0.78f
        ),
        topLeft = origin,
        size = Size(playSize, playSize),
        cornerRadius = cornerR
    )

    drawRoundRect(
        color = BoardBrassTrim.copy(alpha = 0.55f),
        topLeft = origin,
        size = Size(playSize, playSize),
        cornerRadius = cornerR,
        style = Stroke(width = 2f)
    )

    val cx = origin.x + playSize * 0.5f
    val cy = origin.y + playSize * 0.5f

    val outerCircleR = playSize * 0.142f
    val queenCircleR = playSize * 0.029f
    drawCircle(
        color = BoardLineInk.copy(alpha = 0.85f),
        radius = outerCircleR,
        center = Offset(cx, cy),
        style = Stroke(width = 2.2f)
    )
    drawCircle(
        color = RoyalGold.copy(alpha = 0.75f),
        radius = outerCircleR * 0.94f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.2f)
    )

    val starPath = Path()
    val starOuter = outerCircleR * 0.88f
    val starInner = outerCircleR * 0.34f
    for (i in 0 until 16) {
        val r = if (i % 2 == 0) starOuter else starInner
        val angle = (i * 22.5 - 90.0) * PI / 180.0
        val px = cx + (r * cos(angle)).toFloat()
        val py = cy + (r * sin(angle)).toFloat()
        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
    }
    starPath.close()
    drawPath(path = starPath, color = CrimsonQueen.copy(alpha = 0.18f))
    drawPath(path = starPath, color = BoardLineInk.copy(alpha = 0.65f), style = Stroke(width = 1.5f))

    drawCircle(color = CrimsonQueen.copy(alpha = 0.85f), radius = queenCircleR, center = Offset(cx, cy))
    drawCircle(color = BoardBrassTrim, radius = queenCircleR, center = Offset(cx, cy), style = Stroke(width = 1.5f))

    val baseMin = CarromConstants.BASELINE_MIN_X
    val baseMax = CarromConstants.BASELINE_MAX_X
    val halfBand = 0.024f

    drawHorizontalBaseline(
        origin, playSize, baseMin, baseMax,
        CarromConstants.P1_BASELINE_Y, halfBand,
        isActive = highlightActive && activeSeat == SeatPosition.BOTTOM
    )
    drawHorizontalBaseline(
        origin, playSize, baseMin, baseMax,
        CarromConstants.P2_BASELINE_Y, halfBand,
        isActive = highlightActive && activeSeat == SeatPosition.TOP
    )
    drawVerticalBaseline(
        origin, playSize, baseMin, baseMax,
        CarromConstants.LEFT_BASELINE_X, halfBand,
        isActive = highlightActive && activeSeat == SeatPosition.LEFT
    )
    drawVerticalBaseline(
        origin, playSize, baseMin, baseMax,
        CarromConstants.RIGHT_BASELINE_X, halfBand,
        isActive = highlightActive && activeSeat == SeatPosition.RIGHT
    )

    val arrowStart = 0.19f
    val arrowEnd = 0.34f
    val corners = listOf(Pair(1f, 1f), Pair(-1f, 1f), Pair(1f, -1f), Pair(-1f, -1f))
    corners.forEach { (sx, sy) ->
        val x1 = cx + sx * playSize * (0.5f - arrowEnd)
        val y1 = cy + sy * playSize * (0.5f - arrowEnd)
        val x2 = cx + sx * playSize * (0.5f - arrowStart)
        val y2 = cy + sy * playSize * (0.5f - arrowStart)
        drawLine(
            color = BoardLineInk.copy(alpha = 0.7f),
            start = Offset(x1, y1),
            end = Offset(x2, y2),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = BoardLineInk.copy(alpha = 0.55f),
            radius = playSize * 0.038f,
            center = Offset(x1, y1),
            style = Stroke(width = 1.4f)
        )
    }
}

private fun DrawScope.drawHorizontalBaseline(
    origin: Offset,
    playSize: Float,
    minX: Float,
    maxX: Float,
    yNorm: Float,
    halfBand: Float,
    isActive: Boolean
) {
    val x1 = origin.x + minX * playSize
    val x2 = origin.x + maxX * playSize
    val yTop = origin.y + (yNorm - halfBand) * playSize
    val yBot = origin.y + (yNorm + halfBand) * playSize
    val yMid = origin.y + yNorm * playSize
    val endR = halfBand * playSize

    if (isActive) {
        drawRoundRect(
            color = RoyalGold.copy(alpha = 0.22f),
            topLeft = Offset(x1 - endR, yTop - 3f),
            size = Size((x2 - x1) + endR * 2f, (yBot - yTop) + 6f),
            cornerRadius = CornerRadius(endR)
        )
    }

    val lineColor = if (isActive) BoardLineInk else BoardLineInk.copy(alpha = 0.75f)
    drawLine(lineColor, Offset(x1, yTop), Offset(x2, yTop), strokeWidth = if (isActive) 2.2f else 1.7f)
    drawLine(lineColor, Offset(x1, yBot), Offset(x2, yBot), strokeWidth = if (isActive) 1.6f else 1.2f)

    listOf(x1, x2).forEach { ex ->
        drawCircle(color = CrimsonQueen, radius = endR * 0.88f, center = Offset(ex, yMid))
        drawCircle(color = lineColor, radius = endR, center = Offset(ex, yMid), style = Stroke(width = 1.8f))
        drawCircle(color = RoyalGold, radius = endR * 0.35f, center = Offset(ex, yMid))
    }
}

private fun DrawScope.drawVerticalBaseline(
    origin: Offset,
    playSize: Float,
    minY: Float,
    maxY: Float,
    xNorm: Float,
    halfBand: Float,
    isActive: Boolean
) {
    val y1 = origin.y + minY * playSize
    val y2 = origin.y + maxY * playSize
    val xLeft = origin.x + (xNorm - halfBand) * playSize
    val xRight = origin.x + (xNorm + halfBand) * playSize
    val xMid = origin.x + xNorm * playSize
    val endR = halfBand * playSize

    if (isActive) {
        drawRoundRect(
            color = RoyalGold.copy(alpha = 0.22f),
            topLeft = Offset(xLeft - 3f, y1 - endR),
            size = Size((xRight - xLeft) + 6f, (y2 - y1) + endR * 2f),
            cornerRadius = CornerRadius(endR)
        )
    }

    val lineColor = if (isActive) BoardLineInk else BoardLineInk.copy(alpha = 0.72f)
    drawLine(lineColor, Offset(xLeft, y1), Offset(xLeft, y2), strokeWidth = if (isActive) 2.2f else 1.5f)
    drawLine(lineColor, Offset(xRight, y1), Offset(xRight, y2), strokeWidth = if (isActive) 1.6f else 1.1f)

    listOf(y1, y2).forEach { ey ->
        drawCircle(color = CrimsonQueen.copy(alpha = 0.88f), radius = endR * 0.85f, center = Offset(xMid, ey))
        drawCircle(color = lineColor, radius = endR, center = Offset(xMid, ey), style = Stroke(width = 1.6f))
        drawCircle(color = RoyalGold, radius = endR * 0.35f, center = Offset(xMid, ey))
    }
}

private fun DrawScope.drawPockets(origin: Offset, playSize: Float) {
    val r = CarromConstants.POCKET_RADIUS * playSize
    CarromConstants.POCKETS.forEach { (px, py) ->
        val center = Offset(origin.x + px * playSize, origin.y + py * playSize)
        drawCircle(color = BoardBrassTrim.copy(alpha = 0.75f), radius = r + 2.5f, center = center)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BoardPocketVoid, Color(0xFF1F1612)),
                center = Offset(center.x + r * 0.15f, center.y + r * 0.15f),
                radius = r
            ),
            radius = r,
            center = center
        )
    }
}

private fun DrawScope.drawCarromPiece(origin: Offset, playSize: Float, piece: CarromPiece) {
    val r = CarromConstants.COIN_RADIUS * playSize
    val center = Offset(origin.x + piece.x * playSize, origin.y + piece.y * playSize)

    drawCircle(
        color = Color.Black.copy(alpha = 0.34f),
        radius = r * 1.04f,
        center = Offset(center.x + 2.5f, center.y + 3.5f)
    )

    val (topColor, rimColor, innerRing) = when (piece.type) {
        PieceType.WHITE -> Triple(WhiteCoinTop, WhiteCoinRim, Color(0xFFB59F76))
        PieceType.BLACK -> Triple(BlackCoinTop, BlackCoinRim, Color(0xFF4B4B58))
        PieceType.QUEEN -> Triple(CrimsonQueen, CrimsonQueenDark, RoyalGold)
        PieceType.STRIKER -> Triple(StrikerPearl, StrikerRingGold, RoyalGold)
    }

    drawCircle(color = rimColor, radius = r, center = center)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(topColor, rimColor),
            center = Offset(center.x - r * 0.25f, center.y - r * 0.25f),
            radius = r * 1.2f
        ),
        radius = r * 0.88f,
        center = center
    )
    drawCircle(color = innerRing.copy(alpha = 0.8f), radius = r * 0.62f, center = center, style = Stroke(width = 1.4f))
    drawCircle(color = innerRing.copy(alpha = 0.65f), radius = r * 0.32f, center = center, style = Stroke(width = 1.2f))
    if (piece.type == PieceType.QUEEN) {
        drawCircle(color = ChampagneGold, radius = r * 0.17f, center = center)
    }
}

private fun DrawScope.drawStriker(
    origin: Offset,
    playSize: Float,
    striker: StrikerState,
    isHumanTurn: Boolean
) {
    val r = CarromConstants.STRIKER_RADIUS * playSize
    val center = Offset(origin.x + striker.x * playSize, origin.y + striker.y * playSize)

    if (striker.overlapping) {
        drawCircle(color = CrimsonQueen.copy(alpha = 0.45f), radius = r * 1.38f, center = center)
        drawCircle(color = CrimsonQueen, radius = r * 1.38f, center = center, style = Stroke(width = 2.5f))
    } else if (isHumanTurn && !striker.isAiming) {
        drawCircle(color = RoyalGold.copy(alpha = 0.25f), radius = r * 1.28f, center = center, style = Stroke(width = 2f))
    }

    drawCircle(
        color = Color.Black.copy(alpha = 0.42f),
        radius = r * 1.05f,
        center = Offset(center.x + 3f, center.y + 4.5f)
    )

    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(ChampagneGold, StrikerRingGold, Color(0xFF7D5F15)),
            start = Offset(center.x - r, center.y - r),
            end = Offset(center.x + r, center.y + r)
        ),
        radius = r,
        center = center
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, StrikerPearl, Color(0xFFD7C08E)),
            center = Offset(center.x - r * 0.25f, center.y - r * 0.25f),
            radius = r
        ),
        radius = r * 0.80f,
        center = center
    )

    drawCircle(color = Color(0xFF231808), radius = r * 0.48f, center = center, style = Stroke(width = 1.8f))
    drawCircle(color = RoyalGold, radius = r * 0.22f, center = center)
}

private fun DrawScope.drawAimingGuide(
    origin: Offset,
    playSize: Float,
    striker: StrikerState
) {
    val center = Offset(origin.x + striker.x * playSize, origin.y + striker.y * playSize)
    val pullDx = striker.aimVectorX
    val pullDy = striker.aimVectorY
    val pullMag = hypot(pullDx, pullDy)
    if (pullMag < 0.015f) return

    val powerRatio = (pullMag / 0.24f).coerceIn(0f, 1f)
    val ringColor = when {
        powerRatio > 0.78f -> CrimsonQueen
        powerRatio > 0.45f -> RoyalGold
        else -> ChampagneGold
    }

    val powerRadius = (CarromConstants.STRIKER_RADIUS + pullMag * 0.82f) * playSize
    drawCircle(color = ringColor.copy(alpha = 0.16f), radius = powerRadius, center = center)
    drawCircle(color = ringColor.copy(alpha = 0.72f), radius = powerRadius, center = center, style = Stroke(width = 2.4f))

    val pullEnd = Offset(center.x + pullDx * playSize, center.y + pullDy * playSize)
    drawLine(color = ringColor.copy(alpha = 0.65f), start = center, end = pullEnd, strokeWidth = 3f, cap = StrokeCap.Round)
    drawCircle(color = ringColor, radius = 7f, center = pullEnd)

    val dirX = -pullDx / pullMag
    val dirY = -pullDy / pullMag
    val rayLength = (0.28f + powerRatio * 0.50f) * playSize
    val rayEnd = Offset(
        (center.x + dirX * rayLength).coerceIn(origin.x, origin.x + playSize),
        (center.y + dirY * rayLength).coerceIn(origin.y, origin.y + playSize)
    )
    drawLine(
        color = ChampagneGold.copy(alpha = 0.92f),
        start = center,
        end = rayEnd,
        strokeWidth = 3.2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
        cap = StrokeCap.Round
    )

    val angle = atan2(rayEnd.y - center.y, rayEnd.x - center.x)
    val headLen = 12f
    val leftAngle = angle + 2.55f
    val rightAngle = angle - 2.55f
    drawLine(
        color = ChampagneGold,
        start = rayEnd,
        end = Offset(rayEnd.x + headLen * cos(leftAngle), rayEnd.y + headLen * sin(leftAngle)),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = ChampagneGold,
        start = rayEnd,
        end = Offset(rayEnd.x + headLen * cos(rightAngle), rayEnd.y + headLen * sin(rightAngle)),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
}
