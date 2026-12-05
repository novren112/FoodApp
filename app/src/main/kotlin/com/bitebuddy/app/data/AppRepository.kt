package com.bitebuddy.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "bitebuddy_state")

class AppRepository(private val context: Context) {

    private val stateKey = stringPreferencesKey("state_json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val state: Flow<AppState> = context.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            preferences[stateKey]?.let(::decode) ?: AppState()
        }
        .distinctUntilChanged()

    suspend fun update(transform: (AppState) -> AppState) {
        context.dataStore.edit { preferences ->
            val current = preferences[stateKey]?.let(::decode) ?: AppState()
            preferences[stateKey] = json.encodeToString(AppState.serializer(), transform(current))
        }
    }

    private fun decode(raw: String): AppState? =
        runCatching { json.decodeFromString(AppState.serializer(), raw) }.getOrNull()
}
