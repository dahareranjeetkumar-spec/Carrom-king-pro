package com.example.data

import com.example.data.local.CarromDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.LeaderboardPlayerEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.MultiplayerRoomEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.local.UserProfileEntity
import com.example.data.preferences.SettingsPreferences
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.math.max
import kotlin.random.Random

class RoyalCarromRepository(
    private val dao: CarromDao,
    private val prefs: SettingsPreferences
) {
    val activeUserIdFlow: Flow<String?> = prefs.activeUserIdFlow
    val soundMutedFlow: Flow<Boolean> = prefs.soundMutedFlow

    fun observeAllProfiles(): Flow<List<UserProfileEntity>> = dao.observeAllProfiles()
    fun observeProfile(userId: String): Flow<UserProfileEntity?> = dao.observeProfile(userId)
    fun observeLeaderboard(): Flow<List<LeaderboardPlayerEntity>> = dao.observeLeaderboard()
    fun observeTournaments(): Flow<List<TournamentEntity>> = dao.observeTournaments()
    fun observeTournamentMatches(tournamentId: String): Flow<List<TournamentMatchEntity>> =
        dao.observeTournamentMatches(tournamentId)
    fun observeAllTournamentMatches(): Flow<List<TournamentMatchEntity>> =
        dao.observeAllTournamentMatches()
    fun observeMatchHistory(userId: String): Flow<List<MatchHistoryEntity>> =
        dao.observeMatchHistory(userId)
    fun observeRooms(): Flow<List<MultiplayerRoomEntity>> = dao.observeRooms()
    fun observeRoom(roomCode: String): Flow<MultiplayerRoomEntity?> = dao.observeRoom(roomCode)
    fun observeChatMessages(roomCode: String): Flow<List<ChatMessageEntity>> =
        dao.observeChatMessages(roomCode)

    suspend fun ensureInitialDataSeeded() {
        if (dao.countLeaderboard() == 0) {
            dao.upsertLeaderboardPlayers(
                listOf(
                    LeaderboardPlayerEntity("gm_aria", "Aria Vance", 1, 1845, 94, 18400),
                    LeaderboardPlayerEntity("gm_vikram", "Vikram Rathore", 2, 1760, 81, 14200),
                    LeaderboardPlayerEntity("gm_zara", "Zara Al-Mansoor", 3, 1685, 69, 11900),
                    LeaderboardPlayerEntity("gm_kabir", "Kabir Sen", 4, 1590, 58, 9350),
                    LeaderboardPlayerEntity("gm_elena", "Elena Rostova", 5, 1495, 44, 7100),
                    LeaderboardPlayerEntity("gm_rohan", "Rohan Kapoor", 0, 1380, 31, 5200),
                    LeaderboardPlayerEntity("gm_maya", "Maya Lin", 4, 1290, 22, 3400),
                    LeaderboardPlayerEntity("gm_dev", "Devansh Roy", 5, 1185, 14, 2100)
                )
            )
        }
        if (dao.countTournaments() == 0) {
            val t1 = TournamentEntity(
                id = "tour_royal_cup",
                title = "Royal Gold Grand Cup",
                subtitle = "Free Entry • Standard Queen Rules • 8 Players",
                entryFeeCoins = 0,
                prizePoolCoins = 2500,
                maxPlayers = 8,
                registeredCount = 7,
                isUserRegistered = false,
                status = "REGISTRATION",
                currentRound = "Quarterfinals",
                fairPlayVerified = true
            )
            val t2 = TournamentEntity(
                id = "tour_obsidian_open",
                title = "Obsidian Masters Open",
                subtitle = "Free Entry • Fast Striker Format • Live Bracket",
                entryFeeCoins = 0,
                prizePoolCoins = 5000,
                maxPlayers = 8,
                registeredCount = 8,
                isUserRegistered = true,
                status = "LIVE",
                currentRound = "Semifinals",
                fairPlayVerified = true
            )
            val t3 = TournamentEntity(
                id = "tour_crown_classic",
                title = "Crown Jewel Invitational",
                subtitle = "Free Entry • Completed Championship",
                entryFeeCoins = 0,
                prizePoolCoins = 3000,
                maxPlayers = 8,
                registeredCount = 8,
                isUserRegistered = false,
                status = "COMPLETED",
                currentRound = "Crowned",
                winnerName = "Aria Vance",
                fairPlayVerified = true
            )
            dao.upsertTournaments(listOf(t1, t2, t3))

            dao.upsertTournamentMatches(
                listOf(
                    // Royal Gold Grand Cup (upcoming registration)
                    TournamentMatchEntity(
                        id = "m_rc_qf1",
                        tournamentId = t1.id,
                        roundLabel = "Quarterfinal 1",
                        player1Name = "Vikram Rathore",
                        player2Name = "Rohan Kapoor",
                        scheduledTimeLabel = "Today • 18:00",
                        status = "UPCOMING"
                    ),
                    TournamentMatchEntity(
                        id = "m_rc_qf2",
                        tournamentId = t1.id,
                        roundLabel = "Quarterfinal 2",
                        player1Name = "Zara Al-Mansoor",
                        player2Name = "Maya Lin",
                        scheduledTimeLabel = "Today • 18:30",
                        status = "UPCOMING"
                    ),
                    // Obsidian Masters Open (LIVE)
                    TournamentMatchEntity(
                        id = "m_ob_qf1",
                        tournamentId = t2.id,
                        roundLabel = "Quarterfinal 1",
                        player1Name = "You",
                        player2Name = "Devansh Roy",
                        player1Score = 12,
                        player2Score = 5,
                        scheduledTimeLabel = "Completed",
                        status = "COMPLETED",
                        winnerName = "You",
                        involvesUser = true
                    ),
                    TournamentMatchEntity(
                        id = "m_ob_sf1",
                        tournamentId = t2.id,
                        roundLabel = "Semifinal 1",
                        player1Name = "You",
                        player2Name = "Kabir Sen",
                        scheduledTimeLabel = "Live Now • Tap Play",
                        status = "LIVE",
                        involvesUser = true
                    ),
                    TournamentMatchEntity(
                        id = "m_ob_sf2",
                        tournamentId = t2.id,
                        roundLabel = "Semifinal 2",
                        player1Name = "Aria Vance",
                        player2Name = "Elena Rostova",
                        player1Score = 11,
                        player2Score = 8,
                        scheduledTimeLabel = "Completed",
                        status = "COMPLETED",
                        winnerName = "Aria Vance"
                    ),
                    // Crown Jewel Invitational (COMPLETED)
                    TournamentMatchEntity(
                        id = "m_cj_f1",
                        tournamentId = t3.id,
                        roundLabel = "Grand Final",
                        player1Name = "Aria Vance",
                        player2Name = "Vikram Rathore",
                        player1Score = 12,
                        player2Score = 9,
                        scheduledTimeLabel = "Final Result",
                        status = "COMPLETED",
                        winnerName = "Aria Vance"
                    )
                )
            )
        }
    }

    suspend fun loginOrCreateProfile(
        username: String,
        avatarIndex: Int
    ): UserProfileEntity {
        val cleanName = username.trim().take(20).ifBlank { "Royal Striker" }
        val handle = "@" + cleanName.lowercase().replace(Regex("[^a-z0-9]"), "_").take(14)
        val newId = "user_${UUID.randomUUID().toString().take(8)}"
        val profile = UserProfileEntity(
            id = newId,
            username = cleanName,
            handle = handle,
            avatarIndex = avatarIndex.coerceIn(0, 5),
            coins = 1500,
            eloRating = 1200,
            isAdmin = true
        )
        dao.upsertProfile(profile)
        syncUserToLeaderboard(profile)
        prefs.setActiveUserId(profile.id)
        return profile
    }

    suspend fun signInExistingProfile(userId: String) {
        val profile = dao.getProfile(userId) ?: return
        syncUserToLeaderboard(profile)
        prefs.setActiveUserId(profile.id)
    }

    suspend fun signOut() {
        prefs.setActiveUserId(null)
    }

    suspend fun setSoundMuted(muted: Boolean) {
        prefs.setSoundMuted(muted)
    }

    suspend fun updateProfileDetails(userId: String, newName: String, newAvatar: Int) {
        val current = dao.getProfile(userId) ?: return
        val cleanName = newName.trim().take(20).ifBlank { current.username }
        val updated = current.copy(
            username = cleanName,
            avatarIndex = newAvatar.coerceIn(0, 5)
        )
        dao.upsertProfile(updated)
        syncUserToLeaderboard(updated)
    }

    suspend fun toggleAdminRole(userId: String) {
        val current = dao.getProfile(userId) ?: return
        dao.upsertProfile(current.copy(isAdmin = !current.isAdmin))
    }

    suspend fun claimDailyReward(userId: String): Int {
        val profile = dao.getProfile(userId) ?: return 0
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        if (profile.lastDailyClaimEpochDay >= todayEpochDay) return 0

        val isConsecutive = profile.lastDailyClaimEpochDay == todayEpochDay - 1L
        val nextStreak = if (isConsecutive) (profile.dailyStreak % 7) + 1 else 1
        val rewardCoins = DAILY_REWARD_SCHEDULE[nextStreak - 1]
        val updated = profile.copy(
            coins = profile.coins + rewardCoins,
            dailyStreak = nextStreak,
            lastDailyClaimEpochDay = todayEpochDay
        )
        dao.upsertProfile(updated)
        syncUserToLeaderboard(updated)
        return rewardCoins
    }

    suspend fun recordMatchOutcome(
        userId: String,
        modeTitle: String,
        opponentName: String,
        userScore: Int,
        opponentScore: Int,
        won: Boolean,
        queenCoveredByUser: Boolean,
        baseRewardCoins: Int,
        tournamentMatchId: String? = null
    ): Int {
        val profile = dao.getProfile(userId) ?: return 0
        val coinsEarned = if (won) {
            baseRewardCoins + if (queenCoveredByUser) 40 else 0
        } else {
            15 // Fair-play participation bonus
        }
        val eloDelta = if (won) 24 else -10
        val nextElo = max(900, profile.eloRating + eloDelta)

        var trophiesDelta = 0
        if (tournamentMatchId != null) {
            trophiesDelta = advanceTournamentAfterMatch(
                matchId = tournamentMatchId,
                userWon = won,
                userName = profile.username,
                opponentName = opponentName,
                userScore = userScore,
                opponentScore = opponentScore
            )
        }

        val updated = profile.copy(
            coins = profile.coins + coinsEarned,
            eloRating = nextElo,
            matchesPlayed = profile.matchesPlayed + 1,
            matchesWon = profile.matchesWon + if (won) 1 else 0,
            queenCovers = profile.queenCovers + if (queenCoveredByUser) 1 else 0,
            trophiesWon = profile.trophiesWon + trophiesDelta
        )
        dao.upsertProfile(updated)
        syncUserToLeaderboard(updated)

        dao.insertMatchHistory(
            MatchHistoryEntity(
                userId = userId,
                mode = modeTitle,
                opponentName = opponentName,
                userScore = userScore,
                opponentScore = opponentScore,
                won = won,
                coinsEarned = coinsEarned,
                queenCovered = queenCoveredByUser
            )
        )
        return coinsEarned
    }

    private suspend fun advanceTournamentAfterMatch(
        matchId: String,
        userWon: Boolean,
        userName: String,
        opponentName: String,
        userScore: Int,
        opponentScore: Int
    ): Int {
        val match = dao.getTournamentMatch(matchId) ?: return 0
        val winner = if (userWon) userName else opponentName
        dao.upsertTournamentMatch(
            match.copy(
                player1Score = userScore,
                player2Score = opponentScore,
                status = "COMPLETED",
                winnerName = winner
            )
        )

        val tournament = dao.getTournament(match.tournamentId) ?: return 0
        if (match.roundLabel.contains("Grand Final", ignoreCase = true)) {
            dao.upsertTournament(
                tournament.copy(
                    status = "COMPLETED",
                    currentRound = "Crowned",
                    winnerName = winner
                )
            )
            return if (userWon) 1 else 0
        } else if (userWon && match.roundLabel.contains("Semifinal", ignoreCase = true)) {
            // Schedule Grand Final for user!
            val finalId = "${tournament.id}_final"
            if (dao.getTournamentMatch(finalId) == null) {
                dao.upsertTournamentMatch(
                    TournamentMatchEntity(
                        id = finalId,
                        tournamentId = tournament.id,
                        roundLabel = "Grand Final",
                        player1Name = userName,
                        player2Name = "Aria Vance",
                        scheduledTimeLabel = "Live Now • Championship",
                        status = "LIVE",
                        involvesUser = true
                    )
                )
                dao.upsertTournament(tournament.copy(currentRound = "Grand Final", status = "LIVE"))
            }
        } else if (userWon && match.roundLabel.contains("Quarterfinal", ignoreCase = true)) {
            val sfId = "${tournament.id}_sf_user"
            if (dao.getTournamentMatch(sfId) == null) {
                dao.upsertTournamentMatch(
                    TournamentMatchEntity(
                        id = sfId,
                        tournamentId = tournament.id,
                        roundLabel = "Semifinal",
                        player1Name = userName,
                        player2Name = "Vikram Rathore",
                        scheduledTimeLabel = "Live Now • Tap Play",
                        status = "LIVE",
                        involvesUser = true
                    )
                )
                dao.upsertTournament(tournament.copy(currentRound = "Semifinals", status = "LIVE"))
            }
        }
        return 0
    }

    suspend fun toggleTournamentRegistration(tournamentId: String, username: String) {
        val t = dao.getTournament(tournamentId) ?: return
        if (t.status == "COMPLETED") return
        val nextRegistered = !t.isUserRegistered
        val nextCount = if (nextRegistered) {
            (t.registeredCount + 1).coerceAtMost(t.maxPlayers)
        } else {
            (t.registeredCount - 1).coerceAtLeast(0)
        }
        dao.upsertTournament(
            t.copy(isUserRegistered = nextRegistered, registeredCount = nextCount)
        )

        if (nextRegistered) {
            val matchId = "${t.id}_user_entry"
            if (dao.getTournamentMatch(matchId) == null) {
                dao.upsertTournamentMatch(
                    TournamentMatchEntity(
                        id = matchId,
                        tournamentId = t.id,
                        roundLabel = "Quarterfinal (Your Bracket)",
                        player1Name = username,
                        player2Name = "Rohan Kapoor",
                        scheduledTimeLabel = "Ready to Play",
                        status = "LIVE",
                        involvesUser = true
                    )
                )
            }
        }
    }

    // Admin Dashboard Operations
    suspend fun adminCreateTournament(
        title: String,
        prizePoolCoins: Int,
        maxPlayers: Int
    ) {
        val cleanTitle = title.trim().ifBlank { "Royal Invitational" }
        val id = "tour_${UUID.randomUUID().toString().take(8)}"
        val tour = TournamentEntity(
            id = id,
            title = cleanTitle,
            subtitle = "Free Entry • Fair-Play Verified • $maxPlayers Players",
            entryFeeCoins = 0,
            prizePoolCoins = prizePoolCoins.coerceIn(500, 25000),
            maxPlayers = maxPlayers.coerceIn(4, 32),
            registeredCount = 2,
            isUserRegistered = false,
            status = "REGISTRATION",
            currentRound = "Quarterfinals",
            fairPlayVerified = true
        )
        dao.upsertTournament(tour)
        dao.upsertTournamentMatches(
            listOf(
                TournamentMatchEntity(
                    id = "${id}_m1",
                    tournamentId = id,
                    roundLabel = "Opening Match",
                    player1Name = "Aria Vance",
                    player2Name = "Kabir Sen",
                    scheduledTimeLabel = "Scheduled • Round 1",
                    status = "UPCOMING"
                )
            )
        )
    }

    suspend fun adminUpdateTournamentStatus(
        tournamentId: String,
        newStatus: String,
        newRound: String,
        winnerName: String? = null
    ) {
        val t = dao.getTournament(tournamentId) ?: return
        dao.upsertTournament(
            t.copy(
                status = newStatus,
                currentRound = newRound,
                winnerName = winnerName ?: t.winnerName
            )
        )
    }

    suspend fun adminToggleFairPlay(tournamentId: String) {
        val t = dao.getTournament(tournamentId) ?: return
        dao.upsertTournament(t.copy(fairPlayVerified = !t.fairPlayVerified))
    }

    suspend fun adminDeclareMatchWinner(matchId: String, winnerIsP1: Boolean) {
        val m = dao.getTournamentMatch(matchId) ?: return
        val winner = if (winnerIsP1) m.player1Name else m.player2Name
        dao.upsertTournamentMatch(
            m.copy(
                player1Score = if (winnerIsP1) 12 else 6,
                player2Score = if (winnerIsP1) 6 else 12,
                status = "COMPLETED",
                winnerName = winner
            )
        )
    }

    suspend fun adminDeleteTournament(tournamentId: String) {
        dao.deleteMatchesForTournament(tournamentId)
        dao.deleteTournament(tournamentId)
    }

    // Multiplayer Room & Chat Operations
    suspend fun createMultiplayerRoom(
        hostName: String,
        modeLabel: String,
        autoJoinGuest: String? = null
    ): MultiplayerRoomEntity {
        val code = generateRoomCode()
        val room = MultiplayerRoomEntity(
            roomCode = code,
            hostName = hostName,
            guestName = autoJoinGuest,
            modeLabel = modeLabel,
            status = if (autoJoinGuest != null) "READY" else "WAITING"
        )
        dao.upsertRoom(room)
        dao.insertChatMessage(
            ChatMessageEntity(
                roomCode = code,
                senderName = "Royal Arbiter",
                isFromSelf = false,
                text = if (autoJoinGuest != null) {
                    "$autoJoinGuest joined room $code! Fair-play rules active."
                } else {
                    "Room $code created. Share this code with a friend or tap Simulate Friend Join."
                }
            )
        )
        return room
    }

    suspend fun joinRoomByCode(roomCode: String, playerName: String): MultiplayerRoomEntity {
        val normalized = roomCode.trim().uppercase().take(8).ifBlank { generateRoomCode() }
        val existing = dao.getRoom(normalized)
        return if (existing != null) {
            val updated = existing.copy(
                guestName = existing.guestName ?: "Aria Vance",
                status = "READY"
            )
            dao.upsertRoom(updated)
            updated
        } else {
            val room = MultiplayerRoomEntity(
                roomCode = normalized,
                hostName = "Vikram Rathore",
                guestName = playerName,
                modeLabel = "Private Room",
                status = "READY"
            )
            dao.upsertRoom(room)
            dao.insertChatMessage(
                ChatMessageEntity(
                    roomCode = normalized,
                    senderName = "Vikram Rathore",
                    isFromSelf = false,
                    text = "Welcome to room $normalized! Good luck and fair play!"
                )
            )
            room
        }
    }

    suspend fun simulateFriendJoin(roomCode: String, friendName: String) {
        val room = dao.getRoom(roomCode) ?: return
        dao.upsertRoom(room.copy(guestName = friendName, status = "READY"))
        dao.insertChatMessage(
            ChatMessageEntity(
                roomCode = roomCode,
                senderName = friendName,
                isFromSelf = false,
                text = "Joined room $roomCode! Ready to break?"
            )
        )
    }

    suspend fun updateRoomScores(roomCode: String, hostScore: Int, guestScore: Int, status: String) {
        val room = dao.getRoom(roomCode) ?: return
        dao.upsertRoom(room.copy(hostScore = hostScore, guestScore = guestScore, status = status))
    }

    suspend fun sendChatMessage(roomCode: String, senderName: String, text: String, opponentName: String) {
        val clean = text.trim().take(160)
        if (clean.isBlank()) return
        dao.insertChatMessage(
            ChatMessageEntity(
                roomCode = roomCode,
                senderName = senderName,
                isFromSelf = true,
                text = clean
            )
        )
        // Contextual opponent reply for lively multiplayer feel
        val reply = when {
            clean.contains("luck", ignoreCase = true) || clean.contains("hi", ignoreCase = true) ->
                "Good luck! May the sharpest striker win!"
            clean.contains("nice", ignoreCase = true) || clean.contains("shot", ignoreCase = true) ->
                "Thanks! Watching that Queen angle closely."
            clean.contains("queen", ignoreCase = true) ->
                "Going for the Royal Queen cover soon!"
            else -> listOf(
                "Great move!",
                "Sharp cut shot!",
                "Let's keep it clean and fair!",
                "What a board!"
            ).random()
        }
        dao.insertChatMessage(
            ChatMessageEntity(
                roomCode = roomCode,
                senderName = opponentName,
                isFromSelf = false,
                text = reply
            )
        )
    }

    private suspend fun syncUserToLeaderboard(profile: UserProfileEntity) {
        dao.upsertLeaderboardPlayer(
            LeaderboardPlayerEntity(
                id = profile.id,
                username = profile.username,
                avatarIndex = profile.avatarIndex,
                eloRating = profile.eloRating,
                wins = profile.matchesWon,
                coins = profile.coins,
                isCurrentUser = true
            )
        )
    }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            append("RC")
            repeat(4) { append(chars[Random.nextInt(chars.length)]) }
        }
    }

    companion object {
        val DAILY_REWARD_SCHEDULE = listOf(100, 150, 250, 350, 500, 750, 1200)
    }
}
