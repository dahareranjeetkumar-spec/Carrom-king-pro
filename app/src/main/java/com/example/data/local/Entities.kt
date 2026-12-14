package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val username: String,
    val handle: String,
    val avatarIndex: Int = 0,
    val coins: Int = 1500,
    val eloRating: Int = 1200,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val queenCovers: Int = 0,
    val trophiesWon: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimEpochDay: Long = 0L,
    val isAdmin: Boolean = true
) {
    val winRatePercent: Int
        get() = if (matchesPlayed == 0) 0 else (matchesWon * 100) / matchesPlayed

    val rankTitle: String
        get() = when {
            eloRating >= 1800 -> "Royal Sovereign"
            eloRating >= 1550 -> "Grandmaster"
            eloRating >= 1350 -> "Duke of Striker"
            eloRating >= 1220 -> "Royal Baron"
            else -> "Knight Challenger"
        }
}

@Entity(tableName = "leaderboard_players")
data class LeaderboardPlayerEntity(
    @PrimaryKey val id: String,
    val username: String,
    val avatarIndex: Int,
    val eloRating: Int,
    val wins: Int,
    val coins: Int,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val entryFeeCoins: Int = 0,
    val prizePoolCoins: Int,
    val maxPlayers: Int,
    val registeredCount: Int,
    val isUserRegistered: Boolean = false,
    val status: String, // REGISTRATION, LIVE, COMPLETED
    val currentRound: String,
    val winnerName: String? = null,
    val fairPlayVerified: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournament_matches")
data class TournamentMatchEntity(
    @PrimaryKey val id: String,
    val tournamentId: String,
    val roundLabel: String,
    val player1Name: String,
    val player2Name: String,
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val scheduledTimeLabel: String,
    val status: String, // UPCOMING, LIVE, COMPLETED
    val winnerName: String? = null,
    val involvesUser: Boolean = false
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val mode: String,
    val opponentName: String,
    val userScore: Int,
    val opponentScore: Int,
    val won: Boolean,
    val coinsEarned: Int,
    val queenCovered: Boolean,
    val playedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "multiplayer_rooms")
data class MultiplayerRoomEntity(
    @PrimaryKey val roomCode: String,
    val hostName: String,
    val guestName: String?,
    val modeLabel: String,
    val status: String, // WAITING, READY, IN_MATCH, FINISHED
    val hostScore: Int = 0,
    val guestScore: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomCode: String,
    val senderName: String,
    val isFromSelf: Boolean,
    val text: String,
    val sentAtMillis: Long = System.currentTimeMillis()
)
