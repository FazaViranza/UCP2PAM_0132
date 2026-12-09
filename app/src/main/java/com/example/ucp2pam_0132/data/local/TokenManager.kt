package com.example.ucp2pam_0132.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

class TokenManager(context: Context) {

    private val appContext = context.applicationContext

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    // Menyimpan JWT
    suspend fun saveToken(token: String) {
        appContext.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    // Mengambil JWT sebagai Flow
    val token: Flow<String?> = appContext.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    // Mengambil JWT satu kali
    suspend fun getToken(): String? {
        return token.first()
    }

    // Menghapus JWT saat logout
    suspend fun clearToken() {
        appContext.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
    }
}
