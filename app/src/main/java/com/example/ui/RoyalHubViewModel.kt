package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.data.RoyalCarromRepository
import com.example.data.local.ChatMessageEntity
import com.example.data.local.LeaderboardPlayerEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.MultiplayerRoomEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RoyalHubViewModel(
    private val repository: RoyalCarromRepository,
    val soundEffects: SoundEffectsManager
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureInitialDataSeeded()
        }
        viewModelScope.launch {
            repository.soundMutedFlow.collect { muted ->
                soundEffects.isMuted = muted
            }
        }
    }

    val activeUserId: StateFlow<String?> = repository.activeUserIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allProfiles: StateFlow<List<UserProfileEntity>> = repository.observeAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<UserProfileEntity?> = repository.activeUserIdFlow
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(null) else repository.observeProfile(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val soundMuted: StateFlow<Boolean> = repository.soundMutedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val leaderboard: StateFlow<List<LeaderboardPlayerEntity>> = repository.observeLeaderboard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournaments: StateFlow<List<TournamentEntity>> = repository.observeTournaments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournamentMatches: StateFlow<List<TournamentMatchEntity>> = repository.observeAllTournamentMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchHistory: StateFlow<List<MatchHistoryEntity>> = repository.activeUserIdFlow
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeMatchHistory(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rooms: StateFlow<List<MultiplayerRoomEntity>> = repository.observeRooms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedRoomCode = MutableStateFlow<String?>(null)
    val selectedRoomCode: StateFlow<String?> = _selectedRoomCode.asStateFlow()

    val activeRoom: StateFlow<MultiplayerRoomEntity?> = _selectedRoomCode
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) flowOf(null) else repository.observeRoom(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeRoomChat: StateFlow<List<ChatMessageEntity>> = _selectedRoomCode
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) flowOf(emptyList()) else repository.observeChatMessages(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isMatchmaking = MutableStateFlow(false)
    val isMatchmaking: StateFlow<Boolean> = _isMatchmaking.asStateFlow()

    private val _snackMessage = MutableStateFlow<String?>(null)
    val snackMessage: StateFlow<String?> = _snackMessage.asStateFlow()

    fun clearSnackMessage() {
        _snackMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackMessage.value = msg
    }

    fun loginOrCreateProfile(username: String, avatarIndex: Int) {
        viewModelScope.launch {
            val created = repository.loginOrCreateProfile(username, avatarIndex)
            soundEffects.playCoinReward()
            _snackMessage.value = "Welcome to Royal Carrom Pro, ${created.username}!"
        }
    }

    fun signInExisting(userId: String) {
        viewModelScope.launch {
            repository.signInExistingProfile(userId)
            soundEffects.playCoinReward()
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _selectedRoomCode.value = null
            repository.signOut()
        }
    }

    fun updateProfile(newName: String, newAvatar: Int) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.updateProfileDetails(uid, newName, newAvatar)
            _snackMessage.value = "Royal profile updated"
        }
    }

    fun toggleAdminRole() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.toggleAdminRole(uid)
        }
    }

    fun toggleSoundMuted() {
        viewModelScope.launch {
            repository.setSoundMuted(!soundMuted.value)
        }
    }

    fun claimDailyReward() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            val coins = repository.claimDailyReward(uid)
            if (coins > 0) {
                soundEffects.playCoinReward()
                _snackMessage.value = "Claimed +$coins Royal Coins!"
            } else {
                _snackMessage.value = "Today's Royal Reward already claimed."
            }
        }
    }

    fun canClaimDailyToday(profile: UserProfileEntity?): Boolean {
        if (profile == null) return false
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        return profile.lastDailyClaimEpochDay < todayEpochDay
    }

    fun toggleTournamentRegistration(tournamentId: String) {
        val username = activeProfile.value?.username ?: "Royal Striker"
        viewModelScope.launch {
            repository.toggleTournamentRegistration(tournamentId, username)
            soundEffects.playCoinReward()
        }
    }

    fun adminCreateTournament(title: String, prizePoolCoins: Int, maxPlayers: Int) {
        viewModelScope.launch {
            repository.adminCreateTournament(title, prizePoolCoins, maxPlayers)
            _snackMessage.value = "Tournament created (Free Entry • Fair-Play Verified)"
        }
    }

    fun adminAdvanceTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            val (nextStatus, nextRound, winner) = when (tournament.status) {
                "REGISTRATION" -> Triple("LIVE", "Quarterfinals", null)
                "LIVE" -> when (tournament.currentRound) {
                    "Quarterfinals" -> Triple("LIVE", "Semifinals", null)
                    "Semifinals" -> Triple("LIVE", "Grand Final", null)
                    else -> Triple("COMPLETED", "Crowned", activeProfile.value?.username ?: "Aria Vance")
                }
                else -> Triple("COMPLETED", "Crowned", tournament.winnerName ?: "Aria Vance")
            }
            repository.adminUpdateTournamentStatus(tournament.id, nextStatus, nextRound, winner)
            _snackMessage.value = "Tournament updated to $nextRound ($nextStatus)"
        }
    }

    fun adminToggleFairPlay(tournamentId: String) {
        viewModelScope.launch {
            repository.adminToggleFairPlay(tournamentId)
        }
    }

    fun adminDeclareMatchWinner(matchId: String, winnerIsP1: Boolean) {
        viewModelScope.launch {
            repository.adminDeclareMatchWinner(matchId, winnerIsP1)
            _snackMessage.value = "Official match result recorded"
        }
    }

    fun adminDeleteTournament(tournamentId: String) {
        viewModelScope.launch {
            repository.adminDeleteTournament(tournamentId)
            _snackMessage.value = "Tournament removed"
        }
    }

    fun createPrivateRoom(modeLabel: String) {
        val host = activeProfile.value?.username ?: "You"
        viewModelScope.launch {
            val room = repository.createMultiplayerRoom(host, modeLabel)
            _selectedRoomCode.value = room.roomCode
            _snackMessage.value = "Room ${room.roomCode} created"
        }
    }

    fun joinRoomByCode(code: String) {
        val player = activeProfile.value?.username ?: "You"
        viewModelScope.launch {
            val room = repository.joinRoomByCode(code, player)
            _selectedRoomCode.value = room.roomCode
            _snackMessage.value = "Joined room ${room.roomCode}"
        }
    }

    fun selectRoom(code: String?) {
        _selectedRoomCode.value = code
    }

    fun simulateFriendJoin(roomCode: String) {
        viewModelScope.launch {
            val friend = listOf("Zara Al-Mansoor", "Vikram Rathore", "Aria Vance", "Kabir Sen").random()
            repository.simulateFriendJoin(roomCode, friend)
            soundEffects.playCoinReward()
        }
    }

    fun startRandomMatchmaking(onMatched: (MultiplayerRoomEntity) -> Unit) {
        val host = activeProfile.value?.username ?: "You"
        viewModelScope.launch {
            _isMatchmaking.value = true
            delay(1100)
            val opponent = listOf("Aria Vance (1845)", "Vikram Rathore (1760)", "Kabir Sen (1590)", "Elena Rostova (1495)").random()
            val room = repository.createMultiplayerRoom(
                hostName = host,
                modeLabel = "Random Matchmaking",
                autoJoinGuest = opponent
            )
            _selectedRoomCode.value = room.roomCode
            _isMatchmaking.value = false
            soundEffects.playCoinReward()
            onMatched(room)
        }
    }

    fun sendChatMessage(roomCode: String, text: String, opponentName: String) {
        val sender = activeProfile.value?.username ?: "You"
        viewModelScope.launch {
            repository.sendChatMessage(roomCode, sender, text, opponentName)
        }
    }

    fun syncRoomMatchScore(roomCode: String, hostScore: Int, guestScore: Int, finished: Boolean) {
        viewModelScope.launch {
            repository.updateRoomScores(
                roomCode = roomCode,
                hostScore = hostScore,
                guestScore = guestScore,
                status = if (finished) "FINISHED" else "IN_MATCH"
            )
        }
    }

    fun recordMatchOutcome(
        modeTitle: String,
        opponentName: String,
        userScore: Int,
        opponentScore: Int,
        won: Boolean,
        queenCoveredByUser: Boolean,
        baseRewardCoins: Int,
        tournamentMatchId: String? = null,
        onRecorded: (Int) -> Unit = {}
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            val earned = repository.recordMatchOutcome(
                userId = uid,
                modeTitle = modeTitle,
                opponentName = opponentName,
                userScore = userScore,
                opponentScore = opponentScore,
                won = won,
                queenCoveredByUser = queenCoveredByUser,
                baseRewardCoins = baseRewardCoins,
                tournamentMatchId = tournamentMatchId
            )
            onRecorded(earned)
        }
    }
}
