package com.example.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

data class PhysicsStepFeedback(
    val pieces: List<CarromPiece>,
    val striker: StrikerState,
    val anyMoving: Boolean,
    val newlyPocketed: List<PocketEvent>,
    val strikerJustPocketed: Boolean,
    val maxCoinImpact: Float,
    val maxWallImpact: Float
)

data class ShotEvaluationResult(
    val nextPieces: List<CarromPiece>,
    val nextTurn: PlayerSide,
    val nextSeat: SeatPosition,
    val nextQueenStatus: QueenStatus,
    val eventMessage: String,
    val winner: PlayerSide? = null,
    val winReason: String? = null,
    val wasFoul: Boolean = false,
    val queenWasCovered: Boolean = false
)

object CarromPhysicsEngine {

    fun createInitialBoard(
        p1Name: String = "You",
        p2Name: String = "Royal Bot",
        isFourPlayer: Boolean = false,
        seatNames: Map<SeatPosition, String> = mapOf(
            SeatPosition.BOTTOM to p1Name,
            SeatPosition.RIGHT to "East",
            SeatPosition.TOP to "Partner",
            SeatPosition.LEFT to "West"
        )
    ): BoardState {
        val pieces = createStandardRack()
        val startPos = findNearestValidStrikerPos(SeatPosition.BOTTOM, 0.5f, pieces)
        val (sx, sy) = strikerXYFor(SeatPosition.BOTTOM, startPos)
        val starterName = if (isFourPlayer) seatNames[SeatPosition.BOTTOM] ?: p1Name else p1Name
        return BoardState(
            pieces = pieces,
            striker = StrikerState(
                x = sx,
                y = sy,
                sliderPos = startPos,
                overlapping = isStrikerOverlapping(sx, sy, pieces)
            ),
            isFourPlayer = isFourPlayer,
            currentSeat = SeatPosition.BOTTOM,
            currentTurn = PlayerSide.PLAYER_ONE,
            queenStatus = QueenStatus.ON_BOARD,
            p1Name = p1Name,
            p2Name = p2Name,
            seatNames = seatNames,
            turnBanner = "$starterName's Turn • Slide & Pull Striker"
        )
    }

    fun createStandardRack(): List<CarromPiece> {
        val list = mutableListOf<CarromPiece>()
        var nextId = 1
        val cx = 0.5f
        val cy = 0.5f
        val spacing = CarromConstants.COIN_RADIUS * 2.08f

        // 1. Center Queen
        list.add(CarromPiece(id = nextId++, type = PieceType.QUEEN, x = cx, y = cy))

        // 2. Inner ring (6 pieces alternating WHITE & BLACK)
        for (i in 0 until 6) {
            val angle = (i * 60.0 - 90.0) * PI / 180.0
            val type = if (i % 2 == 0) PieceType.WHITE else PieceType.BLACK
            list.add(
                CarromPiece(
                    id = nextId++,
                    type = type,
                    x = cx + (spacing * cos(angle)).toFloat(),
                    y = cy + (spacing * sin(angle)).toFloat()
                )
            )
        }

        // 3. Outer ring (12 pieces in authentic Y-formation)
        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val dist = if (i % 2 == 0) spacing * 2.0f else spacing * sqrt(3.0f)
            val type = if (i % 2 == 0) PieceType.WHITE else PieceType.BLACK
            list.add(
                CarromPiece(
                    id = nextId++,
                    type = type,
                    x = cx + (dist * cos(angle)).toFloat(),
                    y = cy + (dist * sin(angle)).toFloat()
                )
            )
        }

        return list
    }

    fun baselineYFor(side: PlayerSide): Float =
        if (side == PlayerSide.PLAYER_ONE) CarromConstants.P1_BASELINE_Y else CarromConstants.P2_BASELINE_Y

    fun strikerXYFor(seat: SeatPosition, sliderPos: Float): Pair<Float, Float> {
        val clamped = sliderPos.coerceIn(CarromConstants.BASELINE_MIN_X, CarromConstants.BASELINE_MAX_X)
        return when (seat) {
            SeatPosition.BOTTOM -> clamped to CarromConstants.P1_BASELINE_Y
            SeatPosition.TOP -> clamped to CarromConstants.P2_BASELINE_Y
            SeatPosition.RIGHT -> CarromConstants.RIGHT_BASELINE_X to clamped
            SeatPosition.LEFT -> CarromConstants.LEFT_BASELINE_X to clamped
        }
    }

    fun isStrikerOverlapping(sx: Float, sy: Float, pieces: List<CarromPiece>): Boolean {
        val minDist = CarromConstants.STRIKER_RADIUS + CarromConstants.COIN_RADIUS + 0.003f
        return pieces.any { !it.pocketed && hypot(it.x - sx, it.y - sy) < minDist }
    }

    fun findNearestValidStrikerX(desiredX: Float, sy: Float, pieces: List<CarromPiece>): Float {
        val clamped = desiredX.coerceIn(CarromConstants.BASELINE_MIN_X, CarromConstants.BASELINE_MAX_X)
        if (!isStrikerOverlapping(clamped, sy, pieces)) return clamped
        val step = 0.012f
        for (i in 1..60) {
            val right = (clamped + i * step).coerceAtMost(CarromConstants.BASELINE_MAX_X)
            if (!isStrikerOverlapping(right, sy, pieces)) return right
            val left = (clamped - i * step).coerceAtLeast(CarromConstants.BASELINE_MIN_X)
            if (!isStrikerOverlapping(left, sy, pieces)) return left
        }
        return clamped
    }

    fun findNearestValidStrikerPos(
        seat: SeatPosition,
        desiredPos: Float,
        pieces: List<CarromPiece>
    ): Float {
        val clamped = desiredPos.coerceIn(CarromConstants.BASELINE_MIN_X, CarromConstants.BASELINE_MAX_X)
        val (cx, cy) = strikerXYFor(seat, clamped)
        if (!isStrikerOverlapping(cx, cy, pieces)) return clamped
        val step = 0.012f
        for (i in 1..60) {
            val up = (clamped + i * step).coerceAtMost(CarromConstants.BASELINE_MAX_X)
            val (ux, uy) = strikerXYFor(seat, up)
            if (!isStrikerOverlapping(ux, uy, pieces)) return up
            val down = (clamped - i * step).coerceAtLeast(CarromConstants.BASELINE_MIN_X)
            val (dx, dy) = strikerXYFor(seat, down)
            if (!isStrikerOverlapping(dx, dy, pieces)) return down
        }
        return clamped
    }

    fun stepPhysics(
        pieces: List<CarromPiece>,
        striker: StrikerState,
        frameDtSeconds: Float
    ): PhysicsStepFeedback {
        val dtTotal = frameDtSeconds.coerceIn(0.001f, 0.035f)
        val subSteps = 4
        val dt = dtTotal / subSteps

        val mutablePieces = pieces.map { it.copy() }.toMutableList()
        var sx = striker.x
        var sy = striker.y
        var svx = striker.vx
        var svy = striker.vy
        var sPocketed = striker.pocketed

        val newlyPocketed = mutableListOf<PocketEvent>()
        var strikerJustPocketed = false
        var maxCoinImpact = 0f
        var maxWallImpact = 0f

        repeat(subSteps) {
            if (!sPocketed) {
                sx += svx * dt
                sy += svy * dt
                val damped = applyFriction(svx, svy, dt)
                svx = damped.first
                svy = damped.second

                val pIdx = findPocketIndex(sx, sy)
                if (pIdx >= 0) {
                    sPocketed = true
                    svx = 0f
                    svy = 0f
                    strikerJustPocketed = true
                } else {
                    val wall = collideWithWalls(sx, sy, svx, svy, CarromConstants.STRIKER_RADIUS)
                    sx = wall.x
                    sy = wall.y
                    svx = wall.vx
                    svy = wall.vy
                    maxWallImpact = max(maxWallImpact, wall.impact)
                }
            }

            for (i in mutablePieces.indices) {
                val p = mutablePieces[i]
                if (p.pocketed) continue
                var nx = p.x + p.vx * dt
                var ny = p.y + p.vy * dt
                val damped = applyFriction(p.vx, p.vy, dt)
                var nvx = damped.first
                var nvy = damped.second

                val pIdx = findPocketIndex(nx, ny)
                if (pIdx >= 0) {
                    mutablePieces[i] = p.copy(x = nx, y = ny, vx = 0f, vy = 0f, pocketed = true)
                    newlyPocketed.add(PocketEvent(p.id, p.type, pIdx))
                    continue
                }

                val wall = collideWithWalls(nx, ny, nvx, nvy, CarromConstants.COIN_RADIUS)
                nx = wall.x
                ny = wall.y
                nvx = wall.vx
                nvy = wall.vy
                maxWallImpact = max(maxWallImpact, wall.impact)

                mutablePieces[i] = p.copy(x = nx, y = ny, vx = nvx, vy = nvy)
            }

            if (!sPocketed) {
                for (i in mutablePieces.indices) {
                    val p = mutablePieces[i]
                    if (p.pocketed) continue
                    val res = resolveCircleCollision(
                        ax = sx, ay = sy, avx = svx, avy = svy,
                        ar = CarromConstants.STRIKER_RADIUS, am = CarromConstants.STRIKER_MASS,
                        bx = p.x, by = p.y, bvx = p.vx, bvy = p.vy,
                        br = CarromConstants.COIN_RADIUS, bm = CarromConstants.COIN_MASS
                    )
                    if (res != null) {
                        sx = res.ax
                        sy = res.ay
                        svx = res.avx
                        svy = res.avy
                        mutablePieces[i] = p.copy(x = res.bx, y = res.by, vx = res.bvx, vy = res.bvy)
                        maxCoinImpact = max(maxCoinImpact, res.impact)
                    }
                }
            }

            for (i in 0 until mutablePieces.size) {
                val a = mutablePieces[i]
                if (a.pocketed) continue
                for (j in i + 1 until mutablePieces.size) {
                    val b = mutablePieces[j]
                    if (b.pocketed) continue
                    val res = resolveCircleCollision(
                        ax = a.x, ay = a.y, avx = a.vx, avy = a.vy,
                        ar = CarromConstants.COIN_RADIUS, am = CarromConstants.COIN_MASS,
                        bx = b.x, by = b.y, bvx = b.vx, bvy = b.vy,
                        br = CarromConstants.COIN_RADIUS, bm = CarromConstants.COIN_MASS
                    )
                    if (res != null) {
                        mutablePieces[i] = mutablePieces[i].copy(
                            x = res.ax, y = res.ay, vx = res.avx, vy = res.avy
                        )
                        mutablePieces[j] = mutablePieces[j].copy(
                            x = res.bx, y = res.by, vx = res.bvx, vy = res.bvy
                        )
                        maxCoinImpact = max(maxCoinImpact, res.impact)
                    }
                }
            }
        }

        val strikerMoving = !sPocketed && hypot(svx, svy) > CarromConstants.STOP_SPEED_THRESHOLD
        val coinsMoving = mutablePieces.any { !it.pocketed && hypot(it.vx, it.vy) > CarromConstants.STOP_SPEED_THRESHOLD }

        val updatedStriker = striker.copy(
            x = sx,
            y = sy,
            vx = if (strikerMoving) svx else 0f,
            vy = if (strikerMoving) svy else 0f,
            pocketed = sPocketed
        )

        val finalPieces = if (!strikerMoving && !coinsMoving) {
            mutablePieces.map { it.copy(vx = 0f, vy = 0f) }
        } else {
            mutablePieces
        }

        return PhysicsStepFeedback(
            pieces = finalPieces,
            striker = updatedStriker,
            anyMoving = strikerMoving || coinsMoving,
            newlyPocketed = newlyPocketed,
            strikerJustPocketed = strikerJustPocketed,
            maxCoinImpact = maxCoinImpact,
            maxWallImpact = maxWallImpact
        )
    }

    private fun applyFriction(vx: Float, vy: Float, dt: Float): Pair<Float, Float> {
        val speed = hypot(vx, vy)
        if (speed <= CarromConstants.STOP_SPEED_THRESHOLD) return 0f to 0f
        val dampFactor = (1f - CarromConstants.VISCOUS_DAMPING * dt).coerceAtLeast(0f)
        val newSpeed = (speed * dampFactor - CarromConstants.LINEAR_FRICTION * dt).coerceAtLeast(0f)
        if (newSpeed <= CarromConstants.STOP_SPEED_THRESHOLD) return 0f to 0f
        val scale = newSpeed / speed
        return (vx * scale) to (vy * scale)
    }

    private fun findPocketIndex(x: Float, y: Float): Int {
        val captureRadius = CarromConstants.POCKET_RADIUS * 0.88f
        CarromConstants.POCKETS.forEachIndexed { index, (px, py) ->
            if (hypot(x - px, y - py) <= captureRadius) return index
        }
        return -1
    }

    private data class WallResult(val x: Float, val y: Float, val vx: Float, val vy: Float, val impact: Float)

    private fun collideWithWalls(x: Float, y: Float, vx: Float, vy: Float, radius: Float): WallResult {
        var nx = x
        var ny = y
        var nvx = vx
        var nvy = vy
        var impact = 0f
        val minBound = radius
        val maxBound = 1f - radius

        if (nx < minBound) {
            nx = minBound
            if (nvx < 0f) {
                impact = max(impact, -nvx)
                nvx = -nvx * CarromConstants.RESTITUTION_WALL
            }
        } else if (nx > maxBound) {
            nx = maxBound
            if (nvx > 0f) {
                impact = max(impact, nvx)
                nvx = -nvx * CarromConstants.RESTITUTION_WALL
            }
        }

        if (ny < minBound) {
            ny = minBound
            if (nvy < 0f) {
                impact = max(impact, -nvy)
                nvy = -nvy * CarromConstants.RESTITUTION_WALL
            }
        } else if (ny > maxBound) {
            ny = maxBound
            if (nvy > 0f) {
                impact = max(impact, nvy)
                nvy = -nvy * CarromConstants.RESTITUTION_WALL
            }
        }
        return WallResult(nx, ny, nvx, nvy, impact)
    }

    private data class CollisionResult(
        val ax: Float, val ay: Float, val avx: Float, val avy: Float,
        val bx: Float, val by: Float, val bvx: Float, val bvy: Float,
        val impact: Float
    )

    private fun resolveCircleCollision(
        ax: Float, ay: Float, avx: Float, avy: Float, ar: Float, am: Float,
        bx: Float, by: Float, bvx: Float, bvy: Float, br: Float, bm: Float
    ): CollisionResult? {
        val dx = bx - ax
        val dy = by - ay
        val minDist = ar + br
        val distSq = dx * dx + dy * dy
        if (distSq >= minDist * minDist) return null

        val dist = sqrt(distSq).coerceAtLeast(0.0001f)
        val nx = dx / dist
        val ny = dy / dist

        val invMassA = 1f / am
        val invMassB = 1f / bm
        val totalInvMass = invMassA + invMassB
        val overlap = minDist - dist
        val corr = overlap / totalInvMass
        val nax = ax - nx * corr * invMassA
        val nay = ay - ny * corr * invMassA
        val nbx = bx + nx * corr * invMassB
        val nby = by + ny * corr * invMassB

        val rvx = bvx - avx
        val rvy = bvy - avy
        val velAlongNormal = rvx * nx + rvy * ny
        if (velAlongNormal > 0f) {
            return CollisionResult(nax, nay, avx, avy, nbx, nby, bvx, bvy, 0f)
        }

        val j = -(1f + CarromConstants.RESTITUTION_COIN) * velAlongNormal / totalInvMass
        val ix = j * nx
        val iy = j * ny

        return CollisionResult(
            ax = nax,
            ay = nay,
            avx = avx - ix * invMassA,
            avy = avy - iy * invMassA,
            bx = nbx,
            by = nby,
            bvx = bvx + ix * invMassB,
            bvy = bvy + iy * invMassB,
            impact = -velAlongNormal
        )
    }

    fun evaluateShotResult(
        shooter: PlayerSide,
        shooterSeat: SeatPosition = if (shooter == PlayerSide.PLAYER_ONE) SeatPosition.BOTTOM else SeatPosition.TOP,
        isFourPlayer: Boolean = false,
        p1Name: String,
        p2Name: String,
        seatNames: Map<SeatPosition, String> = emptyMap(),
        currentPieces: List<CarromPiece>,
        pocketedThisShot: List<PocketEvent>,
        strikerPocketed: Boolean,
        previousQueenStatus: QueenStatus
    ): ShotEvaluationResult {
        val updatedPieces = currentPieces.toMutableList()
        val shooterColor = if (shooter == PlayerSide.PLAYER_ONE) PieceType.WHITE else PieceType.BLACK
        val shooterName = if (isFourPlayer) {
            seatNames[shooterSeat] ?: shooterSeat.displayName
        } else {
            if (shooter == PlayerSide.PLAYER_ONE) p1Name else p2Name
        }

        val pocketedOwnCount = pocketedThisShot.count { it.type == shooterColor }
        val pocketedQueen = pocketedThisShot.any { it.type == PieceType.QUEEN }

        var nextQueenStatus = previousQueenStatus
        var nextSeat = shooterSeat
        var eventMsg: String
        var wasFoul = false
        var queenCovered = false

        val pendingForShooter = (shooter == PlayerSide.PLAYER_ONE && previousQueenStatus == QueenStatus.PENDING_COVER_P1) ||
            (shooter == PlayerSide.PLAYER_TWO && previousQueenStatus == QueenStatus.PENDING_COVER_P2)

        if (strikerPocketed) {
            wasFoul = true
            val returnIndex = updatedPieces.indexOfFirst { it.type == shooterColor && it.pocketed }
            if (returnIndex >= 0) {
                val spot = findCenterReturnSpot(updatedPieces)
                updatedPieces[returnIndex] = updatedPieces[returnIndex].copy(
                    x = spot.first, y = spot.second, vx = 0f, vy = 0f, pocketed = false
                )
            }
            if (pocketedQueen || pendingForShooter) {
                val queenIdx = updatedPieces.indexOfFirst { it.type == PieceType.QUEEN }
                if (queenIdx >= 0) {
                    val spot = findCenterReturnSpot(updatedPieces)
                    updatedPieces[queenIdx] = updatedPieces[queenIdx].copy(
                        x = spot.first, y = spot.second, vx = 0f, vy = 0f, pocketed = false
                    )
                }
                nextQueenStatus = QueenStatus.ON_BOARD
                eventMsg = "$shooterName fouled (Striker pocketed)! Queen & penalty coin returned."
            } else {
                eventMsg = "$shooterName fouled (Striker pocketed)! Penalty coin returned."
            }
            nextSeat = shooterSeat.nextSeat(isFourPlayer)
        } else {
            if (pendingForShooter) {
                if (pocketedOwnCount > 0) {
                    nextQueenStatus = if (shooter == PlayerSide.PLAYER_ONE) QueenStatus.COVERED_P1 else QueenStatus.COVERED_P2
                    queenCovered = true
                    nextSeat = shooterSeat
                    eventMsg = "$shooterName COVERED THE QUEEN (+3 pts)!"
                } else {
                    val queenIdx = updatedPieces.indexOfFirst { it.type == PieceType.QUEEN }
                    if (queenIdx >= 0) {
                        val spot = findCenterReturnSpot(updatedPieces)
                        updatedPieces[queenIdx] = updatedPieces[queenIdx].copy(
                            x = spot.first, y = spot.second, vx = 0f, vy = 0f, pocketed = false
                        )
                    }
                    nextQueenStatus = QueenStatus.ON_BOARD
                    nextSeat = shooterSeat.nextSeat(isFourPlayer)
                    eventMsg = "$shooterName missed Queen cover — Queen returned to center!"
                }
            } else if (pocketedQueen) {
                if (pocketedOwnCount > 0) {
                    nextQueenStatus = if (shooter == PlayerSide.PLAYER_ONE) QueenStatus.COVERED_P1 else QueenStatus.COVERED_P2
                    queenCovered = true
                    nextSeat = shooterSeat
                    eventMsg = "Brilliant! $shooterName pocketed & covered the Queen (+3 pts)!"
                } else {
                    nextQueenStatus = if (shooter == PlayerSide.PLAYER_ONE) QueenStatus.PENDING_COVER_P1 else QueenStatus.PENDING_COVER_P2
                    nextSeat = shooterSeat
                    eventMsg = "$shooterName pocketed the Queen! Sink a ${shooter.label} coin to cover!"
                }
            } else if (pocketedOwnCount > 0) {
                nextSeat = shooterSeat
                eventMsg = "$shooterName pocketed $pocketedOwnCount ${shooter.label} coin${if (pocketedOwnCount > 1) "s" else ""}! Bonus turn."
            } else {
                nextSeat = shooterSeat.nextSeat(isFourPlayer)
                eventMsg = if (pocketedThisShot.isNotEmpty()) {
                    "Opponent's coin pocketed. Turn passes."
                } else {
                    "No coin pocketed. Turn passes."
                }
            }
        }

        val nextTurn = nextSeat.sideFor(isFourPlayer)
        val whiteRemaining = updatedPieces.count { it.type == PieceType.WHITE && !it.pocketed }
        val blackRemaining = updatedPieces.count { it.type == PieceType.BLACK && !it.pocketed }
        val queenPending = nextQueenStatus == QueenStatus.PENDING_COVER_P1 || nextQueenStatus == QueenStatus.PENDING_COVER_P2

        var winner: PlayerSide? = null
        var winReason: String? = null

        val team1Label = if (isFourPlayer) "Team White" else p1Name
        val team2Label = if (isFourPlayer) "Team Black" else p2Name

        if (!queenPending) {
            if (whiteRemaining == 0 && blackRemaining == 0) {
                val p1Pts = 9 + if (nextQueenStatus == QueenStatus.COVERED_P1) 3 else 0
                val p2Pts = 9 + if (nextQueenStatus == QueenStatus.COVERED_P2) 3 else 0
                winner = if (p1Pts >= p2Pts) PlayerSide.PLAYER_ONE else PlayerSide.PLAYER_TWO
                winReason = "Board cleared ($p1Pts - $p2Pts)"
            } else if (whiteRemaining == 0) {
                winner = PlayerSide.PLAYER_ONE
                winReason = if (nextQueenStatus == QueenStatus.COVERED_P1) {
                    "$team1Label cleared all White coins + Queen!"
                } else {
                    "$team1Label cleared all 9 White coins!"
                }
            } else if (blackRemaining == 0) {
                winner = PlayerSide.PLAYER_TWO
                winReason = if (nextQueenStatus == QueenStatus.COVERED_P2) {
                    "$team2Label cleared all Black coins + Queen!"
                } else {
                    "$team2Label cleared all 9 Black coins!"
                }
            }
        }

        return ShotEvaluationResult(
            nextPieces = updatedPieces,
            nextTurn = nextTurn,
            nextSeat = nextSeat,
            nextQueenStatus = nextQueenStatus,
            eventMessage = eventMsg,
            winner = winner,
            winReason = winReason,
            wasFoul = wasFoul,
            queenWasCovered = queenCovered
        )
    }

    fun findCenterReturnSpot(pieces: List<CarromPiece>): Pair<Float, Float> {
        val minDist = CarromConstants.COIN_RADIUS * 2.08f
        val active = pieces.filter { !it.pocketed }
        if (active.none { hypot(it.x - 0.5f, it.y - 0.5f) < minDist }) {
            return 0.5f to 0.5f
        }
        for (ring in 1..8) {
            val r = ring * minDist * 0.6f
            for (step in 0 until 16) {
                val angle = step * (2.0 * PI / 16.0)
                val cx = (0.5f + r * cos(angle).toFloat()).coerceIn(0.15f, 0.85f)
                val cy = (0.5f + r * sin(angle).toFloat()).coerceIn(0.15f, 0.85f)
                if (active.none { hypot(it.x - cx, it.y - cy) < minDist }) {
                    return cx to cy
                }
            }
        }
        return 0.5f to 0.5f
    }
}
