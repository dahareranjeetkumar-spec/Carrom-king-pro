package com.example.game

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class AiShotPlan(
    val sliderPos: Float,
    val strikerX: Float,
    val strikerY: Float,
    val aimAngleRad: Float,
    val speed: Float
)

object CarromAiEngine {

    fun planShot(
        pieces: List<CarromPiece>,
        aiSide: PlayerSide,
        queenStatus: QueenStatus,
        difficulty: AiDifficulty,
        seat: SeatPosition = if (aiSide == PlayerSide.PLAYER_ONE) SeatPosition.BOTTOM else SeatPosition.TOP
    ): AiShotPlan {
        val aiColor = if (aiSide == PlayerSide.PLAYER_ONE) PieceType.WHITE else PieceType.BLACK
        val pendingQueenCover = (aiSide == PlayerSide.PLAYER_ONE && queenStatus == QueenStatus.PENDING_COVER_P1) ||
            (aiSide == PlayerSide.PLAYER_TWO && queenStatus == QueenStatus.PENDING_COVER_P2)

        val ownCoins = pieces.filter { !it.pocketed && it.type == aiColor }
        val queen = pieces.firstOrNull { !it.pocketed && it.type == PieceType.QUEEN }

        val targets = buildList {
            if (!pendingQueenCover && queen != null && ownCoins.size <= 7) {
                add(queen to 1.25f)
            }
            ownCoins.forEach { add(it to 1.0f) }
            if (isEmpty() && queen != null) {
                add(queen to 1.0f)
            }
        }

        if (targets.isEmpty()) {
            val safePos = CarromPhysicsEngine.findNearestValidStrikerPos(seat, 0.5f, pieces)
            val (sx, sy) = CarromPhysicsEngine.strikerXYFor(seat, safePos)
            val centerAngle = atan2(0.5f - sy, 0.5f - sx)
            return AiShotPlan(safePos, sx, sy, centerAngle, 1.4f)
        }

        val candidateSliderPositions = buildList {
            var pos = CarromConstants.BASELINE_MIN_X
            while (pos <= CarromConstants.BASELINE_MAX_X + 0.001f) {
                val (sx, sy) = CarromPhysicsEngine.strikerXYFor(seat, pos)
                if (!CarromPhysicsEngine.isStrikerOverlapping(sx, sy, pieces)) {
                    add(pos)
                }
                pos += if (difficulty == AiDifficulty.HARD) 0.032f else 0.055f
            }
            if (isEmpty()) {
                add(CarromPhysicsEngine.findNearestValidStrikerPos(seat, 0.5f, pieces))
            }
        }

        var bestScore = Float.NEGATIVE_INFINITY
        var bestPlan: AiShotPlan? = null

        val activePieces = pieces.filter { !it.pocketed }
        val ghostOffset = CarromConstants.COIN_RADIUS + CarromConstants.STRIKER_RADIUS

        for ((target, priorityWeight) in targets) {
            for ((px, py) in CarromConstants.POCKETS) {
                val tpDx = px - target.x
                val tpDy = py - target.y
                val tpDist = hypot(tpDx, tpDy)
                if (tpDist < 0.005f) continue

                val dirTpX = tpDx / tpDist
                val dirTpY = tpDy / tpDist

                val ghostX = target.x - dirTpX * ghostOffset
                val ghostY = target.y - dirTpY * ghostOffset

                if (ghostX < CarromConstants.STRIKER_RADIUS || ghostX > 1f - CarromConstants.STRIKER_RADIUS ||
                    ghostY < CarromConstants.STRIKER_RADIUS || ghostY > 1f - CarromConstants.STRIKER_RADIUS
                ) {
                    continue
                }

                val tpClear = isPathClear(
                    target.x, target.y, px, py,
                    ignoreId = target.id,
                    pieces = activePieces,
                    clearance = CarromConstants.COIN_RADIUS * 1.95f
                )

                for (pos in candidateSliderPositions) {
                    val (sx, sy) = CarromPhysicsEngine.strikerXYFor(seat, pos)
                    val sgDx = ghostX - sx
                    val sgDy = ghostY - sy
                    val sgDist = hypot(sgDx, sgDy)
                    if (sgDist < 0.02f) continue

                    val dirSgX = sgDx / sgDist
                    val dirSgY = sgDy / sgDist

                    val alignment = dirSgX * dirTpX + dirSgY * dirTpY
                    if (alignment < 0.25f) continue

                    val sgClear = isPathClear(
                        sx, sy, ghostX, ghostY,
                        ignoreId = target.id,
                        pieces = activePieces,
                        clearance = CarromConstants.STRIKER_RADIUS + CarromConstants.COIN_RADIUS * 0.9f
                    )

                    var score = alignment * 120f * priorityWeight
                    score -= tpDist * 45f
                    score -= sgDist * 28f
                    if (tpClear) score += 90f else score -= 60f
                    if (sgClear) score += 110f else score -= 85f
                    if (target.type == PieceType.QUEEN) score += 15f

                    if (score > bestScore) {
                        bestScore = score
                        val angle = atan2(sgDy, sgDx)
                        val idealSpeed = (1.35f + (sgDist + tpDist) * 0.85f + (1f - alignment) * 0.45f)
                            .coerceIn(1.25f, CarromConstants.MAX_SHOT_SPEED * 0.92f)
                        bestPlan = AiShotPlan(pos, sx, sy, angle, idealSpeed)
                    }
                }
            }
        }

        val fallback = bestPlan ?: run {
            val t = targets.first().first
            val pos = CarromPhysicsEngine.findNearestValidStrikerPos(seat, 0.5f, pieces)
            val (sx, sy) = CarromPhysicsEngine.strikerXYFor(seat, pos)
            val angle = atan2(t.y - sy, t.x - sx)
            AiShotPlan(pos, sx, sy, angle, 1.95f)
        }

        val maxAngleJitterRad = when (difficulty) {
            AiDifficulty.EASY -> (9.5 * PI / 180.0).toFloat()
            AiDifficulty.MEDIUM -> (2.4 * PI / 180.0).toFloat()
            AiDifficulty.HARD -> (0.45 * PI / 180.0).toFloat()
        }
        val powerJitter = when (difficulty) {
            AiDifficulty.EASY -> 0.22f
            AiDifficulty.MEDIUM -> 0.08f
            AiDifficulty.HARD -> 0.02f
        }

        val jitteredAngle = fallback.aimAngleRad + (Random.nextFloat() * 2f - 1f) * maxAngleJitterRad
        val jitteredSpeed = (fallback.speed * (1f + (Random.nextFloat() * 2f - 1f) * powerJitter))
            .coerceIn(0.95f, CarromConstants.MAX_SHOT_SPEED)

        return fallback.copy(aimAngleRad = jitteredAngle, speed = jitteredSpeed)
    }

    private fun isPathClear(
        x1: Float, y1: Float, x2: Float, y2: Float,
        ignoreId: Int,
        pieces: List<CarromPiece>,
        clearance: Float
    ): Boolean {
        val dx = x2 - x1
        val dy = y2 - y1
        val lenSq = dx * dx + dy * dy
        if (lenSq < 1e-6f) return true

        for (p in pieces) {
            if (p.id == ignoreId) continue
            val t = (((p.x - x1) * dx + (p.y - y1) * dy) / lenSq).coerceIn(0f, 1f)
            if (t <= 0.05f || t >= 0.96f) continue
            val projX = x1 + t * dx
            val projY = y1 + t * dy
            if (hypot(p.x - projX, p.y - projY) < clearance) {
                return false
            }
        }
        return true
    }
}
