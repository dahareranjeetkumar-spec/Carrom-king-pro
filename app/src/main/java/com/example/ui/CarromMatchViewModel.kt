package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.game.AiDifficulty
import com.example.game.BoardState
import com.example.game.CarromAiEngine
import com.example.game.CarromConstants
import com.example.game.CarromPhysicsEngine
import com.example.game.MatchMode
import com.example.game.PlayerSide
import com.example.game.PocketEvent
import com.example.game.QueenStatus
import com.example.game.SeatPosition
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class MatchConfig(
    val mode: MatchMode = MatchMode.VS_COMPUTER,
    val difficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val p1Name: String = "You",
    val p2Name: String = "Royal Bot",
    val seatNames: Map<SeatPosition, String> = mapOf(
        SeatPosition.BOTTOM to "You",
        SeatPosition.RIGHT to "East",
        SeatPosition.TOP to "Partner",
        SeatPosition.LEFT to "West"
    ),
    val roomCode: String? = null,
    val tournamentMatchId: String? = null,
    val rewardCoins: Int = 100
) {
    val isFourPlayer: Boolean
        get() = mode == MatchMode.FOUR_PLAYER_VS_AI || mode == MatchMode.FOUR_PLAYER_PASS_AND_PLAY
}

class CarromMatchViewModel(
    private val soundEffects: SoundEffectsManager
) : ViewModel() {

    private val _config = MutableStateFlow(MatchConfig())
    val config: StateFlow<MatchConfig> = _config.asStateFlow()

    private val _boardState = MutableStateFlow(CarromPhysicsEngine.createInitialBoard())
    val boardState: StateFlow<BoardState> = _boardState.asStateFlow()

    private var physicsJob: Job? = null
    private var aiJob: Job? = null
    private var outcomeReported = false
    private var onMatchFinishedCallback: ((BoardState, MatchConfig) -> Unit)? = null
    private var onScoreUpdatedCallback: ((Int, Int, Boolean) -> Unit)? = null

    fun startNewMatch(
        config: MatchConfig,
        onScoreUpdated: (p1Score: Int, p2Score: Int, finished: Boolean) -> Unit = { _, _, _ -> },
        onMatchFinished: (BoardState, MatchConfig) -> Unit = { _, _ -> }
    ) {
        physicsJob?.cancel()
        aiJob?.cancel()
        outcomeReported = false
        _config.value = config
        onScoreUpdatedCallback = onScoreUpdated
        onMatchFinishedCallback = onMatchFinished
        _boardState.value = CarromPhysicsEngine.createInitialBoard(
            p1Name = config.p1Name,
            p2Name = config.p2Name,
            isFourPlayer = config.isFourPlayer,
            seatNames = config.seatNames
        )
    }

    fun restartMatch() {
        val currentConfig = _config.value
        val cbFinish = onMatchFinishedCallback ?: { _, _ -> }
        val cbScore = onScoreUpdatedCallback ?: { _, _, _ -> }
        startNewMatch(currentConfig, cbScore, cbFinish)
    }

    fun isHumanTurn(): Boolean {
        val state = _boardState.value
        if (state.winner != null || state.isShotInProgress || state.isAiThinking) return false
        return isHumanSeat(state.currentSeat)
    }

    private fun isHumanSeat(seat: SeatPosition): Boolean {
        return when (_config.value.mode) {
            MatchMode.PASS_AND_PLAY, MatchMode.FOUR_PLAYER_PASS_AND_PLAY -> true
            MatchMode.FOUR_PLAYER_VS_AI -> seat == SeatPosition.BOTTOM
            else -> seat == SeatPosition.BOTTOM
        }
    }

    fun moveStrikerOnBaseline(targetPos: Float) {
        if (!isHumanTurn()) return
        val state = _boardState.value
        val clampedPos = targetPos.coerceIn(CarromConstants.BASELINE_MIN_X, CarromConstants.BASELINE_MAX_X)
        val (sx, sy) = CarromPhysicsEngine.strikerXYFor(state.currentSeat, clampedPos)
        val overlapping = CarromPhysicsEngine.isStrikerOverlapping(sx, sy, state.pieces)
        _boardState.value = state.copy(
            striker = state.striker.copy(
                x = sx,
                y = sy,
                sliderPos = clampedPos,
                overlapping = overlapping,
                isAiming = false,
                aimVectorX = 0f,
                aimVectorY = 0f
            )
        )
    }

    fun updateAim(pullDx: Float, pullDy: Float) {
        if (!isHumanTurn()) return
        val state = _boardState.value
        if (state.striker.overlapping) return
        val pullDist = hypot(pullDx, pullDy)
        val maxPull = 0.24f
        val clampedScale = if (pullDist > maxPull) maxPull / pullDist else 1f
        _boardState.value = state.copy(
            striker = state.striker.copy(
                isAiming = pullDist > 0.015f,
                aimVectorX = pullDx * clampedScale,
                aimVectorY = pullDy * clampedScale
            )
        )
    }

    fun cancelAim() {
        val state = _boardState.value
        if (!state.striker.isAiming) return
        _boardState.value = state.copy(
            striker = state.striker.copy(isAiming = false, aimVectorX = 0f, aimVectorY = 0f)
        )
    }

    fun releaseHumanShot() {
        if (!isHumanTurn()) return
        val state = _boardState.value
        if (state.striker.overlapping) return

        val pullX = state.striker.aimVectorX
        val pullY = state.striker.aimVectorY
        val pullMag = hypot(pullX, pullY)
        if (pullMag < 0.024f) {
            cancelAim()
            return
        }
        val powerRatio = (pullMag / 0.24f).coerceIn(0.12f, 1.0f)
        val speed = powerRatio * CarromConstants.MAX_SHOT_SPEED
        val shootVx = (-pullX / pullMag) * speed
        val shootVy = (-pullY / pullMag) * speed
        launchShot(shootVx, shootVy, powerRatio)
    }

    private fun launchShot(vx: Float, vy: Float, intensity: Float) {
        val state = _boardState.value
        val shooter = state.currentTurn
        val shooterSeat = state.currentSeat
        val preQueenStatus = state.queenStatus
        soundEffects.playStrikerHit(intensity)

        _boardState.value = state.copy(
            striker = state.striker.copy(
                vx = vx,
                vy = vy,
                isAiming = false,
                aimVectorX = 0f,
                aimVectorY = 0f
            ),
            isShotInProgress = true,
            isAiThinking = false,
            lastEventBanner = null
        )

        physicsJob?.cancel()
        physicsJob = viewModelScope.launch {
            val pocketedThisShot = mutableListOf<PocketEvent>()
            var strikerPocketed = false
            var lastCoinSoundMs = 0L
            var lastWallSoundMs = 0L

            while (isActive) {
                val cur = _boardState.value
                val feedback = CarromPhysicsEngine.stepPhysics(
                    pieces = cur.pieces,
                    striker = cur.striker,
                    frameDtSeconds = 1f / 60f
                )

                val nowMs = System.currentTimeMillis()
                if (feedback.maxCoinImpact > 0.14f && nowMs - lastCoinSoundMs > 45L) {
                    soundEffects.playCoinCollision((feedback.maxCoinImpact / 1.8f).coerceIn(0.2f, 1f))
                    lastCoinSoundMs = nowMs
                }
                if (feedback.maxWallImpact > 0.18f && nowMs - lastWallSoundMs > 55L) {
                    soundEffects.playWallBounce((feedback.maxWallImpact / 1.8f).coerceIn(0.2f, 1f))
                    lastWallSoundMs = nowMs
                }
                if (feedback.newlyPocketed.isNotEmpty()) {
                    pocketedThisShot.addAll(feedback.newlyPocketed)
                    soundEffects.playPocketDrop()
                }
                if (feedback.strikerJustPocketed) {
                    strikerPocketed = true
                    soundEffects.playFoul()
                }

                _boardState.value = cur.copy(
                    pieces = feedback.pieces,
                    striker = feedback.striker
                )

                if (!feedback.anyMoving) {
                    finishShot(
                        shooter = shooter,
                        shooterSeat = shooterSeat,
                        pocketedThisShot = pocketedThisShot,
                        strikerPocketed = strikerPocketed,
                        preQueenStatus = preQueenStatus
                    )
                    break
                }
                delay(16L)
            }
        }
    }

    private fun finishShot(
        shooter: PlayerSide,
        shooterSeat: SeatPosition,
        pocketedThisShot: List<PocketEvent>,
        strikerPocketed: Boolean,
        preQueenStatus: QueenStatus
    ) {
        val cur = _boardState.value
        val cfg = _config.value

        val eval = CarromPhysicsEngine.evaluateShotResult(
            shooter = shooter,
            shooterSeat = shooterSeat,
            isFourPlayer = cfg.isFourPlayer,
            p1Name = cfg.p1Name,
            p2Name = cfg.p2Name,
            seatNames = cfg.seatNames,
            currentPieces = cur.pieces,
            pocketedThisShot = pocketedThisShot,
            strikerPocketed = strikerPocketed,
            previousQueenStatus = preQueenStatus
        )

        if (eval.queenWasCovered) soundEffects.playQueenCover()
        if (eval.winner != null) soundEffects.playVictory()

        val nextPos = CarromPhysicsEngine.findNearestValidStrikerPos(eval.nextSeat, 0.5f, eval.nextPieces)
        val (nextX, nextY) = CarromPhysicsEngine.strikerXYFor(eval.nextSeat, nextPos)
        val nextPlayerName = if (cfg.isFourPlayer) {
            cfg.seatNames[eval.nextSeat] ?: eval.nextSeat.displayName
        } else {
            if (eval.nextTurn == PlayerSide.PLAYER_ONE) cfg.p1Name else cfg.p2Name
        }
        val turnBanner = when {
            eval.winner != null -> {
                val winName = if (cfg.isFourPlayer) {
                    if (eval.winner == PlayerSide.PLAYER_ONE) "Team White" else "Team Black"
                } else {
                    if (eval.winner == PlayerSide.PLAYER_ONE) cfg.p1Name else cfg.p2Name
                }
                "$winName Wins!"
            }
            eval.nextQueenStatus == QueenStatus.PENDING_COVER_P1 || eval.nextQueenStatus == QueenStatus.PENDING_COVER_P2 ->
                "$nextPlayerName's Bonus Shot • Cover the Queen!"
            else -> "$nextPlayerName's Turn (${eval.nextTurn.label})"
        }

        val updated = cur.copy(
            pieces = eval.nextPieces,
            striker = cur.striker.copy(
                x = nextX,
                y = nextY,
                sliderPos = nextPos,
                vx = 0f,
                vy = 0f,
                pocketed = false,
                overlapping = CarromPhysicsEngine.isStrikerOverlapping(nextX, nextY, eval.nextPieces),
                isAiming = false,
                aimVectorX = 0f,
                aimVectorY = 0f
            ),
            currentSeat = eval.nextSeat,
            currentTurn = eval.nextTurn,
            queenStatus = eval.nextQueenStatus,
            isShotInProgress = false,
            isAiThinking = false,
            turnBanner = turnBanner,
            lastEventBanner = eval.eventMessage,
            winner = eval.winner,
            winReason = eval.winReason,
            turnCount = cur.turnCount + 1,
            p1Fouls = cur.p1Fouls + if (eval.wasFoul && shooter == PlayerSide.PLAYER_ONE) 1 else 0,
            p2Fouls = cur.p2Fouls + if (eval.wasFoul && shooter == PlayerSide.PLAYER_TWO) 1 else 0
        )
        _boardState.value = updated

        onScoreUpdatedCallback?.invoke(updated.p1Score, updated.p2Score, updated.winner != null)

        if (updated.winner != null && !outcomeReported) {
            outcomeReported = true
            onMatchFinishedCallback?.invoke(updated, cfg)
            return
        }

        if (!isHumanSeat(updated.currentSeat)) {
            scheduleAiTurn()
        }
    }

    private fun scheduleAiTurn() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            val thinkingState = _boardState.value
            val cfg = _config.value
            val seat = thinkingState.currentSeat
            val aiName = thinkingState.activePlayerName()

            val seatSide = seat.sideFor(cfg.isFourPlayer)

            _boardState.value = thinkingState.copy(
                isAiThinking = true,
                turnBanner = "$aiName is aiming (${seatSide.label})..."
            )
            delay(600L)

            val aiDiff = when (cfg.mode) {
                MatchMode.VS_COMPUTER, MatchMode.FOUR_PLAYER_VS_AI -> cfg.difficulty
                MatchMode.TOURNAMENT_MATCH -> AiDifficulty.HARD
                else -> AiDifficulty.MEDIUM
            }

            val current = _boardState.value
            val plan = CarromAiEngine.planShot(
                pieces = current.pieces,
                aiSide = seatSide,
                queenStatus = current.queenStatus,
                difficulty = aiDiff,
                seat = seat
            )

            // Smoothly slide striker along active seat's baseline to chosen position
            val startPos = current.striker.sliderPos
            val steps = 12
            for (s in 1..steps) {
                val t = s / steps.toFloat()
                val nPos = startPos + (plan.sliderPos - startPos) * t
                val (nx, ny) = CarromPhysicsEngine.strikerXYFor(seat, nPos)
                _boardState.value = _boardState.value.copy(
                    striker = _boardState.value.striker.copy(
                        x = nx,
                        y = ny,
                        sliderPos = nPos,
                        overlapping = false
                    )
                )
                delay(22L)
            }

            val pullDist = (plan.speed / CarromConstants.MAX_SHOT_SPEED) * 0.22f
            val aimPullX = -cos(plan.aimAngleRad) * pullDist
            val aimPullY = -sin(plan.aimAngleRad) * pullDist
            _boardState.value = _boardState.value.copy(
                striker = _boardState.value.striker.copy(
                    isAiming = true,
                    aimVectorX = aimPullX,
                    aimVectorY = aimPullY
                )
            )
            delay(400L)

            val vx = cos(plan.aimAngleRad) * plan.speed
            val vy = sin(plan.aimAngleRad) * plan.speed
            launchShot(vx, vy, (plan.speed / CarromConstants.MAX_SHOT_SPEED).coerceIn(0.3f, 1f))
        }
    }

    override fun onCleared() {
        super.onCleared()
        physicsJob?.cancel()
        aiJob?.cancel()
    }
}
