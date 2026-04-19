package com.ahmadbilad.fleetvision.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Creates a single instance of DataStore for the app
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class OnboardingPreferences(private val context: Context) {

    companion object {
        val ONBOARDING_KEY = booleanPreferencesKey("has_seen_onboarding")
    }

    // Read the boolean from disk (defaults to false if it doesn't exist yet)
    val hasSeenOnboarding: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_KEY] ?: false
        }

    // Write 'true' to disk when the user finishes the tutorial
    suspend fun saveOnboardingState(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_KEY] = completed
        }
    }
}