package com.example.game

enum class PieceType {
    WHITE,
    BLACK,
    QUEEN,
    STRIKER
}

enum class PlayerSide(val label: String) {
    PLAYER_ONE("White"),
    PLAYER_TWO("Black");

    fun opponent(): PlayerSide = if (this == PLAYER_ONE) PLAYER_TWO else PLAYER_ONE
}

enum class SeatPosition(val displayName: String) {
    BOTTOM("South"),
    RIGHT("East"),
    TOP("North"),
    LEFT("West");

    val isHorizontal: Boolean
        get() = this == BOTTOM || this == TOP

    fun sideFor(isFourPlayer: Boolean): PlayerSide = if (isFourPlayer) {
        if (this == BOTTOM || this == TOP) PlayerSide.PLAYER_ONE else PlayerSide.PLAYER_TWO
    } else {
        if (this == BOTTOM) PlayerSide.PLAYER_ONE else PlayerSide.PLAYER_TWO
    }

    fun nextSeat(isFourPlayer: Boolean): SeatPosition {
        if (!isFourPlayer) {
            return if (this == BOTTOM) TOP else BOTTOM
        }
        return when (this) {
            BOTTOM -> RIGHT
            RIGHT -> TOP
            TOP -> LEFT
            LEFT -> BOTTOM
        }
    }
}

enum class AiDifficulty(val label: String, val rewardCoins: Int) {
    EASY("Easy", 50),
    MEDIUM("Medium", 100),
    HARD("Hard", 200)
}

enum class MatchMode(val title: String) {
    VS_COMPUTER("Vs Computer"),
    PASS_AND_PLAY("2 Players (Same Device)"),
    FOUR_PLAYER_VS_AI("4 Players (With Bots)"),
    FOUR_PLAYER_PASS_AND_PLAY("4 Players (Same Device)"),
    ONLINE_FRIEND("Play with Friends"),
    ONLINE_RANDOM("Random Matchmaking"),
    TOURNAMENT_MATCH("Tournament Match")
}

enum class QueenStatus {
    ON_BOARD,
    PENDING_COVER_P1,
    PENDING_COVER_P2,
    COVERED_P1,
    COVERED_P2
}

data class CarromPiece(
    val id: Int,
    val type: PieceType,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val pocketed: Boolean = false
)

data class StrikerState(
    val x: Float = 0.5f,
    val y: Float = CarromConstants.P1_BASELINE_Y,
    val sliderPos: Float = 0.5f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val pocketed: Boolean = false,
    val overlapping: Boolean = false,
    val isAiming: Boolean = false,
    val aimVectorX: Float = 0f,
    val aimVectorY: Float = 0f
)

data class PocketEvent(
    val pieceId: Int,
    val type: PieceType,
    val pocketIndex: Int
)

data class BoardState(
    val pieces: List<CarromPiece> = emptyList(),
    val striker: StrikerState = StrikerState(),
    val isFourPlayer: Boolean = false,
    val currentSeat: SeatPosition = SeatPosition.BOTTOM,
    val currentTurn: PlayerSide = PlayerSide.PLAYER_ONE,
    val queenStatus: QueenStatus = QueenStatus.ON_BOARD,
    val isShotInProgress: Boolean = false,
    val isAiThinking: Boolean = false,
    val p1Name: String = "You",
    val p2Name: String = "Opponent",
    val seatNames: Map<SeatPosition, String> = mapOf(
        SeatPosition.BOTTOM to "You",
        SeatPosition.RIGHT to "East",
        SeatPosition.TOP to "Partner",
        SeatPosition.LEFT to "West"
    ),
    val turnBanner: String = "Your Turn • Drag Striker & Pull to Shoot",
    val lastEventBanner: String? = null,
    val winner: PlayerSide? = null,
    val winReason: String? = null,
    val turnCount: Int = 1,
    val p1Fouls: Int = 0,
    val p2Fouls: Int = 0
) {
    val whitePocketed: Int
        get() = pieces.count { it.type == PieceType.WHITE && it.pocketed }

    val blackPocketed: Int
        get() = pieces.count { it.type == PieceType.BLACK && it.pocketed }

    val p1Score: Int
        get() = whitePocketed + if (queenStatus == QueenStatus.COVERED_P1) 3 else 0

    val p2Score: Int
        get() = blackPocketed + if (queenStatus == QueenStatus.COVERED_P2) 3 else 0

    fun activePlayerName(): String =
        if (isFourPlayer) seatNames[currentSeat] ?: currentSeat.displayName
        else if (currentTurn == PlayerSide.PLAYER_ONE) p1Name else p2Name
}

object CarromConstants {
    const val COIN_RADIUS = 0.025f
    const val STRIKER_RADIUS = 0.0325f
    const val POCKET_RADIUS = 0.0435f
    const val POCKET_OFFSET = 0.056f

    const val P1_BASELINE_Y = 0.835f
    const val P2_BASELINE_Y = 0.165f
    const val RIGHT_BASELINE_X = 0.835f
    const val LEFT_BASELINE_X = 0.165f
    const val BASELINE_MIN_X = 0.185f
    const val BASELINE_MAX_X = 0.815f

    const val COIN_MASS = 1.0f
    const val STRIKER_MASS = 2.4f
    const val RESTITUTION_COIN = 0.87f
    const val RESTITUTION_WALL = 0.78f

    const val LINEAR_FRICTION = 0.62f
    const val VISCOUS_DAMPING = 1.45f
    const val STOP_SPEED_THRESHOLD = 0.015f
    const val MAX_SHOT_SPEED = 2.55f

    val POCKETS = listOf(
        POCKET_OFFSET to POCKET_OFFSET,
        (1f - POCKET_OFFSET) to POCKET_OFFSET,
        POCKET_OFFSET to (1f - POCKET_OFFSET),
        (1f - POCKET_OFFSET) to (1f - POCKET_OFFSET)
    )
}
