package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "royal_carrom_prefs")

class SettingsPreferences(context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val SOUND_MUTED = booleanPreferencesKey("sound_muted")
    }

    val activeUserIdFlow: Flow<String?> = appContext.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_USER_ID]
    }

    val soundMutedFlow: Flow<Boolean> = appContext.dataStore.data.map { prefs ->
        prefs[Keys.SOUND_MUTED] ?: false
    }

    suspend fun setActiveUserId(userId: String?) {
        appContext.dataStore.edit { prefs ->
            if (userId == null) prefs.remove(Keys.ACTIVE_USER_ID)
            else prefs[Keys.ACTIVE_USER_ID] = userId
        }
    }

    suspend fun setSoundMuted(muted: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[Keys.SOUND_MUTED] = muted
        }
    }
}
