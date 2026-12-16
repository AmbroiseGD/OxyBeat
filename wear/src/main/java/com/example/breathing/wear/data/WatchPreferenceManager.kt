package com.example.breathing.wear.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "watch_prefs")

class WatchPreferenceManager(private val context: Context) {

    companion object {
        val VAGAL_TONE = floatPreferencesKey("vagal_tone")
        val OXY_SCORE = floatPreferencesKey("oxy_score")
        
        val INHALE = floatPreferencesKey("inhale")
        val HOLD_IN = floatPreferencesKey("hold_in")
        val EXHALE = floatPreferencesKey("exhale")
        val HOLD_OUT = floatPreferencesKey("hold_out")
    }

    val vagalTone: Flow<Float> = context.dataStore.data.map { it[VAGAL_TONE] ?: 0f }
    val oxyScore: Flow<Float> = context.dataStore.data.map { it[OXY_SCORE] ?: 0f }

    val pattern: Flow<FloatArray> = context.dataStore.data.map {
        floatArrayOf(
            it[INHALE] ?: 4f,
            it[HOLD_IN] ?: 4f,
            it[EXHALE] ?: 4f,
            it[HOLD_OUT] ?: 4f
        )
    }

    suspend fun saveMetrics(vagal: Float?, oxy: Float?) {
        context.dataStore.edit { prefs ->
            vagal?.let { prefs[VAGAL_TONE] = it }
            oxy?.let { prefs[OXY_SCORE] = it }
        }
    }

    suspend fun savePattern(inhale: Float, holdIn: Float, exhale: Float, holdOut: Float) {
        context.dataStore.edit { prefs ->
            prefs[INHALE] = inhale
            prefs[HOLD_IN] = holdIn
            prefs[EXHALE] = exhale
            prefs[HOLD_OUT] = holdOut
        }
    }
}
