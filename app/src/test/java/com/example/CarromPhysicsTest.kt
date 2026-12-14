package com.example

import com.example.game.AiDifficulty
import com.example.game.CarromAiEngine
import com.example.game.CarromConstants
import com.example.game.CarromPhysicsEngine
import com.example.game.CarromPiece
import com.example.game.PieceType
import com.example.game.PlayerSide
import com.example.game.PocketEvent
import com.example.game.QueenStatus
import com.example.game.SeatPosition
import com.example.game.StrikerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CarromPhysicsTest {

    @Test
    fun initialRackHas19PiecesAndCorrectCounts() {
        val board = CarromPhysicsEngine.createInitialBoard()
        assertEquals(19, board.pieces.size)
        assertEquals(9, board.pieces.count { it.type == PieceType.WHITE })
        assertEquals(9, board.pieces.count { it.type == PieceType.BLACK })
        assertEquals(1, board.pieces.count { it.type == PieceType.QUEEN })
        assertFalse(board.striker.overlapping)
    }

    @Test
    fun elasticCollisionTransfersVelocityToCoin() {
        val target = CarromPiece(id = 1, type = PieceType.WHITE, x = 0.5f, y = 0.5f)
        val striker = StrikerState(x = 0.5f, y = 0.55f, vx = 0f, vy = -1.6f)
        var currentPieces = listOf(target)
        var currentStriker = striker
        repeat(15) {
            val step = CarromPhysicsEngine.stepPhysics(currentPieces, currentStriker, 1f / 60f)
            currentPieces = step.pieces
            currentStriker = step.striker
        }
        assertTrue("Target coin should move upward after impact", currentPieces.first().y < 0.49f)
    }

    @Test
    fun queenPendingAndCoverFlowWorks() {
        val initial = CarromPhysicsEngine.createStandardRack()
        val queen = initial.first { it.type == PieceType.QUEEN }
        val white1 = initial.first { it.type == PieceType.WHITE }

        // 1. Pocket Queen only -> PENDING_COVER_P1 and keep turn
        val piecesAfterQueen = initial.map { if (it.id == queen.id) it.copy(pocketed = true) else it }
        val res1 = CarromPhysicsEngine.evaluateShotResult(
            shooter = PlayerSide.PLAYER_ONE,
            p1Name = "You",
            p2Name = "Bot",
            currentPieces = piecesAfterQueen,
            pocketedThisShot = listOf(PocketEvent(queen.id, PieceType.QUEEN, 0)),
            strikerPocketed = false,
            previousQueenStatus = QueenStatus.ON_BOARD
        )
        assertEquals(QueenStatus.PENDING_COVER_P1, res1.nextQueenStatus)
        assertEquals(PlayerSide.PLAYER_ONE, res1.nextTurn)

        // 2. Pocket White coin on covering shot -> COVERED_P1
        val piecesAfterCover = res1.nextPieces.map { if (it.id == white1.id) it.copy(pocketed = true) else it }
        val res2 = CarromPhysicsEngine.evaluateShotResult(
            shooter = PlayerSide.PLAYER_ONE,
            p1Name = "You",
            p2Name = "Bot",
            currentPieces = piecesAfterCover,
            pocketedThisShot = listOf(PocketEvent(white1.id, PieceType.WHITE, 1)),
            strikerPocketed = false,
            previousQueenStatus = res1.nextQueenStatus
        )
        assertEquals(QueenStatus.COVERED_P1, res2.nextQueenStatus)
        assertTrue(res2.queenWasCovered)
        assertEquals(PlayerSide.PLAYER_ONE, res2.nextTurn)
    }

    @Test
    fun strikerFoulReturnsCoinAndPendingQueen() {
        val initial = CarromPhysicsEngine.createStandardRack()
        val queen = initial.first { it.type == PieceType.QUEEN }
        val white1 = initial.first { it.type == PieceType.WHITE }
        val pieces = initial.map {
            when (it.id) {
                queen.id, white1.id -> it.copy(pocketed = true)
                else -> it
            }
        }
        val res = CarromPhysicsEngine.evaluateShotResult(
            shooter = PlayerSide.PLAYER_ONE,
            p1Name = "You",
            p2Name = "Bot",
            currentPieces = pieces,
            pocketedThisShot = emptyList(),
            strikerPocketed = true,
            previousQueenStatus = QueenStatus.PENDING_COVER_P1
        )
        assertTrue(res.wasFoul)
        assertEquals(QueenStatus.ON_BOARD, res.nextQueenStatus)
        assertEquals(PlayerSide.PLAYER_TWO, res.nextTurn)
        assertFalse(res.nextPieces.first { it.id == queen.id }.pocketed)
        assertFalse(res.nextPieces.first { it.id == white1.id }.pocketed)
    }

    @Test
    fun aiPlannerProducesValidShotAcrossDifficulties() {
        val pieces = CarromPhysicsEngine.createStandardRack()
        AiDifficulty.entries.forEach { diff ->
            val plan = CarromAiEngine.planShot(pieces, PlayerSide.PLAYER_TWO, QueenStatus.ON_BOARD, diff)
            assertTrue(plan.sliderPos in CarromConstants.BASELINE_MIN_X..CarromConstants.BASELINE_MAX_X)
            assertFalse(plan.aimAngleRad.isNaN())
            assertTrue(plan.speed > 0f && plan.speed <= CarromConstants.MAX_SHOT_SPEED)
        }
    }

    @Test
    fun fourPlayerSeatRotationAndBaselinesWork() {
        assertEquals(SeatPosition.RIGHT, SeatPosition.BOTTOM.nextSeat(true))
        assertEquals(SeatPosition.TOP, SeatPosition.RIGHT.nextSeat(true))
        assertEquals(SeatPosition.LEFT, SeatPosition.TOP.nextSeat(true))
        assertEquals(SeatPosition.BOTTOM, SeatPosition.LEFT.nextSeat(true))

        assertEquals(PlayerSide.PLAYER_ONE, SeatPosition.BOTTOM.sideFor(true))
        assertEquals(PlayerSide.PLAYER_ONE, SeatPosition.TOP.sideFor(true))
        assertEquals(PlayerSide.PLAYER_TWO, SeatPosition.RIGHT.sideFor(true))
        assertEquals(PlayerSide.PLAYER_TWO, SeatPosition.LEFT.sideFor(true))

        assertEquals(PlayerSide.PLAYER_ONE, SeatPosition.BOTTOM.sideFor(false))
        assertEquals(PlayerSide.PLAYER_TWO, SeatPosition.TOP.sideFor(false))

        val (rx, ry) = CarromPhysicsEngine.strikerXYFor(SeatPosition.RIGHT, 0.5f)
        assertEquals(CarromConstants.RIGHT_BASELINE_X, rx, 0.0001f)
        assertEquals(0.5f, ry, 0.0001f)

        val (lx, ly) = CarromPhysicsEngine.strikerXYFor(SeatPosition.LEFT, 0.3f)
        assertEquals(CarromConstants.LEFT_BASELINE_X, lx, 0.0001f)
        assertEquals(0.3f, ly, 0.0001f)
    }

    @Test
    fun fourPlayerAiAndTeamEvaluationWorkAcrossAllSeats() {
        val pieces = CarromPhysicsEngine.createStandardRack()
        val seatNames = mapOf(
            SeatPosition.BOTTOM to "You",
            SeatPosition.RIGHT to "East Bot",
            SeatPosition.TOP to "Partner Bot",
            SeatPosition.LEFT to "West Bot"
        )

        listOf(SeatPosition.RIGHT, SeatPosition.TOP, SeatPosition.LEFT).forEach { seat ->
            val plan = CarromAiEngine.planShot(
                pieces = pieces,
                aiSide = seat.sideFor(true),
                queenStatus = QueenStatus.ON_BOARD,
                difficulty = AiDifficulty.MEDIUM,
                seat = seat
            )
            assertTrue(plan.sliderPos in CarromConstants.BASELINE_MIN_X..CarromConstants.BASELINE_MAX_X)
            assertTrue(plan.speed > 0f && plan.speed <= CarromConstants.MAX_SHOT_SPEED)
        }

        // Empty shot from BOTTOM passes counter-clockwise to RIGHT
        val missRes = CarromPhysicsEngine.evaluateShotResult(
            shooter = PlayerSide.PLAYER_ONE,
            shooterSeat = SeatPosition.BOTTOM,
            isFourPlayer = true,
            p1Name = "Team White",
            p2Name = "Team Black",
            seatNames = seatNames,
            currentPieces = pieces,
            pocketedThisShot = emptyList(),
            strikerPocketed = false,
            previousQueenStatus = QueenStatus.ON_BOARD
        )
        assertEquals(SeatPosition.RIGHT, missRes.nextSeat)
        assertEquals(PlayerSide.PLAYER_TWO, missRes.nextTurn)

        // Clearing last White coin from TOP (Partner) awards win to Team White
        val allWhiteGone = pieces.map {
            if (it.type == PieceType.WHITE) it.copy(pocketed = true) else it
        }
        val winRes = CarromPhysicsEngine.evaluateShotResult(
            shooter = PlayerSide.PLAYER_ONE,
            shooterSeat = SeatPosition.TOP,
            isFourPlayer = true,
            p1Name = "Team White",
            p2Name = "Team Black",
            seatNames = seatNames,
            currentPieces = allWhiteGone,
            pocketedThisShot = listOf(PocketEvent(2, PieceType.WHITE, 0)),
            strikerPocketed = false,
            previousQueenStatus = QueenStatus.ON_BOARD
        )
        assertEquals(PlayerSide.PLAYER_ONE, winRes.winner)
        assertTrue(winRes.winReason?.contains("Team White") == true)
    }
}
