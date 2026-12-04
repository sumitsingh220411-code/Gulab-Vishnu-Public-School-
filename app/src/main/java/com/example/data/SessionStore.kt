package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gvpsSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gvps_session_prefs"
)

class SessionStore(private val context: Context) {
    private val activeUserIdKey = stringPreferencesKey("active_user_id")

    val activeUserIdFlow: Flow<String?> = context.gvpsSessionDataStore.data.map { prefs ->
        prefs[activeUserIdKey]?.takeIf { it.isNotBlank() }
    }

    suspend fun saveSession(userId: String) {
        context.gvpsSessionDataStore.edit { prefs ->
            prefs[activeUserIdKey] = userId
        }
    }

    suspend fun clearSession() {
        context.gvpsSessionDataStore.edit { prefs ->
            prefs.remove(activeUserIdKey)
        }
    }
}
