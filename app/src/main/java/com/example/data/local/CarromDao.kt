package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CarromDao {
    // Profiles
    @Query("SELECT * FROM user_profiles ORDER BY eloRating DESC")
    fun observeAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun observeProfile(id: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfile(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Leaderboard
    @Query("SELECT * FROM leaderboard_players ORDER BY eloRating DESC, wins DESC")
    fun observeLeaderboard(): Flow<List<LeaderboardPlayerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardPlayer(player: LeaderboardPlayerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardPlayers(players: List<LeaderboardPlayerEntity>)

    @Query("SELECT COUNT(*) FROM leaderboard_players")
    suspend fun countLeaderboard(): Int

    // Tournaments
    @Query("SELECT * FROM tournaments ORDER BY createdAtMillis DESC")
    fun observeTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournament(id: String): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournament(tournament: TournamentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournaments(tournaments: List<TournamentEntity>)

    @Query("DELETE FROM tournaments WHERE id = :id")
    suspend fun deleteTournament(id: String)

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun countTournaments(): Int

    // Tournament Matches
    @Query("SELECT * FROM tournament_matches WHERE tournamentId = :tournamentId ORDER BY id ASC")
    fun observeTournamentMatches(tournamentId: String): Flow<List<TournamentMatchEntity>>

    @Query("SELECT * FROM tournament_matches ORDER BY tournamentId ASC, id ASC")
    fun observeAllTournamentMatches(): Flow<List<TournamentMatchEntity>>

    @Query("SELECT * FROM tournament_matches WHERE id = :matchId LIMIT 1")
    suspend fun getTournamentMatch(matchId: String): TournamentMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournamentMatches(matches: List<TournamentMatchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournamentMatch(match: TournamentMatchEntity)

    @Query("DELETE FROM tournament_matches WHERE tournamentId = :tournamentId")
    suspend fun deleteMatchesForTournament(tournamentId: String)

    // Match History
    @Query("SELECT * FROM match_history WHERE userId = :userId ORDER BY playedAtMillis DESC LIMIT 30")
    fun observeMatchHistory(userId: String): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchHistory(item: MatchHistoryEntity)

    // Multiplayer Rooms & Chat
    @Query("SELECT * FROM multiplayer_rooms ORDER BY createdAtMillis DESC")
    fun observeRooms(): Flow<List<MultiplayerRoomEntity>>

    @Query("SELECT * FROM multiplayer_rooms WHERE roomCode = :code LIMIT 1")
    fun observeRoom(code: String): Flow<MultiplayerRoomEntity?>

    @Query("SELECT * FROM multiplayer_rooms WHERE roomCode = :code LIMIT 1")
    suspend fun getRoom(code: String): MultiplayerRoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: MultiplayerRoomEntity)

    @Query("SELECT * FROM chat_messages WHERE roomCode = :roomCode ORDER BY sentAtMillis ASC")
    fun observeChatMessages(roomCode: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)
}
