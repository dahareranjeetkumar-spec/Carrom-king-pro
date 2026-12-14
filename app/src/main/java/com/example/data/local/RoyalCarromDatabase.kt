package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        LeaderboardPlayerEntity::class,
        TournamentEntity::class,
        TournamentMatchEntity::class,
        MatchHistoryEntity::class,
        MultiplayerRoomEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RoyalCarromDatabase : RoomDatabase() {
    abstract fun carromDao(): CarromDao

    companion object {
        @Volatile
        private var INSTANCE: RoyalCarromDatabase? = null

        fun getInstance(context: Context): RoyalCarromDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoyalCarromDatabase::class.java,
                    "royal_carrom_pro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
