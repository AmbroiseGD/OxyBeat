package com.example.breathing.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs_v3")

class PreferenceManager(private val context: Context) {

    companion object {
        // v3 keys
        val INHALE = floatPreferencesKey("inhale_v3")
        val HOLD_IN = floatPreferencesKey("hold_in_v3")
        val EXHALE = floatPreferencesKey("exhale_v3")
        val HOLD_OUT = floatPreferencesKey("hold_out_v3")
        
        val TARGET_SECONDS = intPreferencesKey("target_seconds_v3")
        val SELECTED_SESSION_SECONDS = intPreferencesKey("selected_session_seconds_v3")
        
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled_v3")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour_v3")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute_v3")
        
        val PANIC_DETECTION_ENABLED = booleanPreferencesKey("panic_detection_enabled_v3")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled_v3")
        val AUDIO_CUES_ENABLED = booleanPreferencesKey("audio_cues_enabled_v3")
        val HAS_SEEN_DND_ONBOARDING = booleanPreferencesKey("has_seen_dnd_onboarding_v3")
        val HAS_SEEN_MAIN_ONBOARDING = booleanPreferencesKey("has_seen_main_onboarding_v1")
        
        val BREATHING_TRACKING_METHOD = intPreferencesKey("breathing_tracking_method_v3")
        val HEART_RATE_TRACKING_METHOD = intPreferencesKey("heart_rate_tracking_method_v3")
        
        // Phase 19
        val IS_ASYMMETRIC_MODE = booleanPreferencesKey("is_asymmetric_mode_v1")
        val START_DELAY_SECONDS = intPreferencesKey("start_delay_seconds_v1")
        
        // Audio Phase
        val BACKGROUND_SOUND_TYPE = intPreferencesKey("background_sound_type_v1")
        val VOICE_GUIDANCE_ENABLED = booleanPreferencesKey("voice_guidance_enabled_v1")

        // Biometrics
        val RESONANCE_BPM = floatPreferencesKey("resonance_bpm_v1")
        val BEAT_FOLLOWER_ENABLED = booleanPreferencesKey("beat_follower_enabled_v1")

        // Advanced Audio
        val PACER_STYLE = intPreferencesKey("pacer_style_v1")
        val PACER_VOLUME = floatPreferencesKey("pacer_volume_v1")
        val BACKGROUND_VOLUME = floatPreferencesKey("background_volume_v1")

        // Advanced Haptics
        val HAPTIC_INHALE_STYLE = intPreferencesKey("haptic_inhale_style_v1")
        val HAPTIC_HOLD_STYLE = intPreferencesKey("haptic_hold_style_v1")
        val HAPTIC_EXHALE_STYLE = intPreferencesKey("haptic_exhale_style_v1")
        val HAPTIC_INTENSITY = floatPreferencesKey("haptic_intensity_v1")

        // Apnea
        val MAX_APNEA_HOLD = intPreferencesKey("max_apnea_hold_v1")
        
        // Security
        val SHOW_PANIC_BUTTON = booleanPreferencesKey("show_panic_button_v1")

        // User
        val USER_NAME = stringPreferencesKey("user_name_v1")
        
        // Learning Intelligence
        val LEARNED_PANIC_HR = floatPreferencesKey("learned_panic_hr_v1")
        val PANIC_PRESS_COUNT = intPreferencesKey("panic_press_count_v1")
        val IS_WATCH_STILL = booleanPreferencesKey("is_watch_still_v1")
        val RESTING_HR = floatPreferencesKey("resting_hr_v1")

        val HIDE_PANIC_TIMER = booleanPreferencesKey("hide_panic_timer_v1")
    }

    val inhale: Flow<Float> = context.dataStore.data.map { it[INHALE] ?: 4.0f }
    val holdIn: Flow<Float> = context.dataStore.data.map { it[HOLD_IN] ?: 4.0f }
    val exhale: Flow<Float> = context.dataStore.data.map { it[EXHALE] ?: 4.0f }
    val holdOut: Flow<Float> = context.dataStore.data.map { it[HOLD_OUT] ?: 4.0f }
    
    val targetSeconds: Flow<Int> = context.dataStore.data.map { it[TARGET_SECONDS] ?: 60 }
    val selectedSessionSeconds: Flow<Int> = context.dataStore.data.map { it[SELECTED_SESSION_SECONDS] ?: 60 }
    
    val remindersEnabled: Flow<Boolean> = context.dataStore.data.map { it[REMINDERS_ENABLED] ?: false }
    val reminderHour: Flow<Int> = context.dataStore.data.map { it[REMINDER_HOUR] ?: 8 }
    val reminderMinute: Flow<Int> = context.dataStore.data.map { it[REMINDER_MINUTE] ?: 0 }
    
    val panicDetectionEnabled: Flow<Boolean> = context.dataStore.data.map { it[PANIC_DETECTION_ENABLED] ?: false }
    val vibrationEnabled: Flow<Boolean> = context.dataStore.data.map { it[VIBRATION_ENABLED] ?: false }
    val audioCuesEnabled: Flow<Boolean> = context.dataStore.data.map { it[AUDIO_CUES_ENABLED] ?: true }
    val hasSeenDndOnboarding: Flow<Boolean> = context.dataStore.data.map { it[HAS_SEEN_DND_ONBOARDING] ?: false }
    val hasSeenMainOnboarding: Flow<Boolean> = context.dataStore.data.map { it[HAS_SEEN_MAIN_ONBOARDING] ?: false }
    
    val breathingTrackingMethod: Flow<Int> = context.dataStore.data.map { it[BREATHING_TRACKING_METHOD] ?: 0 }
    val heartRateTrackingMethod: Flow<Int> = context.dataStore.data.map { it[HEART_RATE_TRACKING_METHOD] ?: 0 }
    
    val isAsymmetricMode: Flow<Boolean> = context.dataStore.data.map { it[IS_ASYMMETRIC_MODE] ?: false }
    val startDelaySeconds: Flow<Int> = context.dataStore.data.map { it[START_DELAY_SECONDS] ?: 0 }
    val backgroundSoundType: Flow<Int> = context.dataStore.data.map { it[BACKGROUND_SOUND_TYPE] ?: 0 }
    val voiceGuidanceEnabled: Flow<Boolean> = context.dataStore.data.map { it[VOICE_GUIDANCE_ENABLED] ?: false }
    val resonanceBpm: Flow<Float> = context.dataStore.data.map { it[RESONANCE_BPM] ?: 5.5f }
    val beatFollowerEnabled: Flow<Boolean> = context.dataStore.data.map { it[BEAT_FOLLOWER_ENABLED] ?: false }

    val pacerStyle: Flow<Int> = context.dataStore.data.map { it[PACER_STYLE] ?: 0 }
    val pacerVolume: Flow<Float> = context.dataStore.data.map { it[PACER_VOLUME] ?: 1.0f }
    val backgroundVolume: Flow<Float> = context.dataStore.data.map { it[BACKGROUND_VOLUME] ?: 0.5f }

    val hapticInhaleStyle: Flow<Int> = context.dataStore.data.map { it[HAPTIC_INHALE_STYLE] ?: 0 }
    val hapticHoldStyle: Flow<Int> = context.dataStore.data.map { it[HAPTIC_HOLD_STYLE] ?: 0 }
    val hapticExhaleStyle: Flow<Int> = context.dataStore.data.map { it[HAPTIC_EXHALE_STYLE] ?: 0 }
    val hapticIntensity: Flow<Float> = context.dataStore.data.map { it[HAPTIC_INTENSITY] ?: 1.0f }
    val maxApneaHold: Flow<Int> = context.dataStore.data.map { it[MAX_APNEA_HOLD] ?: 0 }
    val showPanicButton: Flow<Boolean> = context.dataStore.data.map { it[SHOW_PANIC_BUTTON] ?: true }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "" }
    val learnedPanicHr: Flow<Float> = context.dataStore.data.map { it[LEARNED_PANIC_HR] ?: 0f }
    val panicPressCount: Flow<Int> = context.dataStore.data.map { it[PANIC_PRESS_COUNT] ?: 0 }
    val isWatchStill: Flow<Boolean> = context.dataStore.data.map { it[IS_WATCH_STILL] ?: true }
    val restingHr: Flow<Float> = context.dataStore.data.map { it[RESTING_HR] ?: 70f }
    val hidePanicTimer: Flow<Boolean> = context.dataStore.data.map { it[HIDE_PANIC_TIMER] ?: false }

    suspend fun saveIntervals(inhale: Float, holdIn: Float, exhale: Float, holdOut: Float) {
        context.dataStore.edit { prefs ->
            prefs[INHALE] = inhale
            prefs[HOLD_IN] = holdIn
            prefs[EXHALE] = exhale
            prefs[HOLD_OUT] = holdOut
        }
    }

    suspend fun saveTargetSeconds(seconds: Int) {
        context.dataStore.edit { prefs ->
            prefs[TARGET_SECONDS] = seconds
            prefs[SELECTED_SESSION_SECONDS] = seconds
        }
    }

    suspend fun saveSelectedSessionSeconds(seconds: Int) {
        context.dataStore.edit { prefs ->
            prefs[SELECTED_SESSION_SECONDS] = seconds
        }
    }

    suspend fun saveReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[REMINDERS_ENABLED] = enabled
            prefs[REMINDER_HOUR] = hour
            prefs[REMINDER_MINUTE] = minute
        }
    }

    suspend fun savePanicDetectionEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PANIC_DETECTION_ENABLED] = enabled
        }
    }

    suspend fun saveAudioVibrationSettings(audio: Boolean, vibration: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[AUDIO_CUES_ENABLED] = audio
            prefs[VIBRATION_ENABLED] = vibration
        }
    }

    suspend fun saveDndOnboardingSeen(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[HAS_SEEN_DND_ONBOARDING] = seen
        }
    }

    suspend fun saveMainOnboardingSeen(seen: Boolean) {
        context.dataStore.edit { it[HAS_SEEN_MAIN_ONBOARDING] = seen }
    }

    suspend fun saveTrackingMethods(breathing: Int, heartRate: Int) {
        context.dataStore.edit { prefs ->
            prefs[BREATHING_TRACKING_METHOD] = breathing
            prefs[HEART_RATE_TRACKING_METHOD] = heartRate
        }
    }
    
    suspend fun saveAsymmetricMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_ASYMMETRIC_MODE] = enabled
        }
    }
    
    suspend fun saveStartDelay(seconds: Int) {
        context.dataStore.edit { prefs ->
            prefs[START_DELAY_SECONDS] = seconds
        }
    }

    suspend fun saveBackgroundSound(type: Int) {
        context.dataStore.edit { it[BACKGROUND_SOUND_TYPE] = type }
    }

    suspend fun saveVoiceGuidance(enabled: Boolean) {
        context.dataStore.edit { it[VOICE_GUIDANCE_ENABLED] = enabled }
    }

    suspend fun saveResonanceBpm(bpm: Float) {
        context.dataStore.edit { it[RESONANCE_BPM] = bpm }
    }

    suspend fun saveMaxApneaHold(seconds: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[MAX_APNEA_HOLD] ?: 0
            if (seconds > current) {
                prefs[MAX_APNEA_HOLD] = seconds
            }
        }
    }

    suspend fun saveBeatFollowerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[BEAT_FOLLOWER_ENABLED] = enabled }
    }

    suspend fun saveAudioEngineSettings(style: Int, volume: Float) {
        context.dataStore.edit { prefs ->
            prefs[PACER_STYLE] = style
            prefs[PACER_VOLUME] = volume
        }
    }

    suspend fun saveBackgroundVolume(volume: Float) {
        context.dataStore.edit { it[BACKGROUND_VOLUME] = volume }
    }

    suspend fun saveHapticProfile(inhale: Int, hold: Int, exhale: Int, intensity: Float) {
        context.dataStore.edit { prefs ->
            prefs[HAPTIC_INHALE_STYLE] = inhale
            prefs[HAPTIC_HOLD_STYLE] = hold
            prefs[HAPTIC_EXHALE_STYLE] = exhale
            prefs[HAPTIC_INTENSITY] = intensity
        }
    }

    suspend fun saveShowPanicButton(enabled: Boolean) {
        context.dataStore.edit { it[SHOW_PANIC_BUTTON] = enabled }
    }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun updateLearnedPanic(hr: Float) {
        context.dataStore.edit { prefs ->
            val currentCount = prefs[PANIC_PRESS_COUNT] ?: 0
            val currentHr = prefs[LEARNED_PANIC_HR] ?: hr
            
            // Weighted average: new value has weight 0.2 if count > 0
            val newHr = if (currentCount == 0) hr else (currentHr * 0.8f) + (hr * 0.2f)
            
            prefs[LEARNED_PANIC_HR] = newHr
            prefs[PANIC_PRESS_COUNT] = currentCount + 1
        }
    }

    suspend fun saveWatchStill(still: Boolean) {
        context.dataStore.edit { it[IS_WATCH_STILL] = still }
    }

    suspend fun saveRestingHr(hr: Float) {
        context.dataStore.edit { it[RESTING_HR] = hr }
    }

    suspend fun saveHidePanicTimer(hide: Boolean) {
        context.dataStore.edit { it[HIDE_PANIC_TIMER] = hide }
    }
}
