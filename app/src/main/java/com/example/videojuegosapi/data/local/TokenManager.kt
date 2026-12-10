package com.example.videojuegosapi.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class TokenManager (private val context: Context) {
    private companion object {
        val TOKEN_KEY = stringPreferencesKey("access_token")
        val USER_ID_KEY = intPreferencesKey("user_id")
    }

    val token: Flow<String?> = context.dataStore.data.map {
        prefs -> prefs[TOKEN_KEY]
    }

    val userId : Flow<Int?> = context.dataStore.data.map {
        prefs -> prefs[USER_ID_KEY]
    }

    suspend fun save(token : String, userId: Int) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USER_ID_KEY] = userId
        }
    }

    suspend fun clear() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}