package com.example.breathing.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.example.breathing.BreathPhase
import com.example.breathing.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class BreathAudioManager(private val context: Context) : TextToSpeech.OnInitListener {
    private var mediaPlayer: MediaPlayer? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val audioScope = CoroutineScope(Dispatchers.Main + Job())
    private var fadeJob: Job? = null

    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 50)
    
    // Volume state tracking
    private var baseVolume = 1.0f
    private var isDucked = false
    private var currentDynamicFactor = 1.0f

    init {
        tts = TextToSpeech(context, this)
        setupTtsProgressListener()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Match app language
            val appLocale = try {
                val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (tags.isNotEmpty()) Locale.forLanguageTag(tags) else Locale.getDefault()
            } catch (e: Exception) {
                Locale.getDefault()
            }
            
            val result = tts?.setLanguage(appLocale)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                ttsReady = true
                Log.d("BreathAudioManager", "TTS Initialized for locale: $appLocale")
            } else {
                // Fallback to English
                tts?.setLanguage(Locale.US)
                ttsReady = true
                Log.w("BreathAudioManager", "TTS fallback to English. Requested: $appLocale")
            }
        }
    }

    private fun setupTtsProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.d("BreathAudioManager", "TTS Start: Ducking background")
                isDucked = true
                applyFinalVolume()
            }

            override fun onDone(utteranceId: String?) {
                Log.d("BreathAudioManager", "TTS Done: Restoring background")
                isDucked = false
                applyFinalVolume()
                abandonFocus()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isDucked = false
                applyFinalVolume()
            }
        })
    }

    fun announcePhase(phase: BreathPhase) {
        if (!ttsReady) return
        
        // Localized phase name
        val text = when(phase) {
            BreathPhase.INHALE -> context.getString(R.string.presets_inhale)
            BreathPhase.HOLD_IN -> context.getString(R.string.presets_hold_in)
            BreathPhase.EXHALE -> context.getString(R.string.presets_exhale)
            BreathPhase.HOLD_OUT -> context.getString(R.string.presets_hold_out)
        }

        requestDucking()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "phase_cue")
    }

    private fun requestDucking() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()
            audioManager.requestAudioFocus(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        }
    }

    private fun abandonFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Note: In a full production app, we'd store the request object to abandon it properly
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(null)
        }
    }

    fun playPhaseCue(phase: BreathPhase, style: Int = 0, volume: Float = 1.0f) {
        val tone = getToneForStyle(phase, style)
        toneGenerator.startTone(tone, 150)
        Log.d("BreathAudioManager", "Playing Phase Cue (Style $style) for ${phase.label}")
    }

    private fun getToneForStyle(phase: BreathPhase, style: Int): Int {
        return when (style) {
            1 -> { // Soft Synth
                when (phase) {
                    BreathPhase.INHALE -> ToneGenerator.TONE_DTMF_1
                    BreathPhase.HOLD_IN -> ToneGenerator.TONE_DTMF_2
                    BreathPhase.EXHALE -> ToneGenerator.TONE_DTMF_3
                    BreathPhase.HOLD_OUT -> ToneGenerator.TONE_DTMF_4
                }
            }
            2 -> { // Wave
                when (phase) {
                    BreathPhase.INHALE -> ToneGenerator.TONE_SUP_PIP
                    else -> ToneGenerator.TONE_SUP_RADIO_ACK
                }
            }
            else -> { // Woodblock (Default)
                when (phase) {
                    BreathPhase.INHALE -> ToneGenerator.TONE_PROP_BEEP
                    BreathPhase.HOLD_IN -> ToneGenerator.TONE_PROP_ACK
                    BreathPhase.EXHALE -> ToneGenerator.TONE_PROP_BEEP2
                    BreathPhase.HOLD_OUT -> ToneGenerator.TONE_PROP_PROMPT
                }
            }
        }
    }

    private var currentBackgroundType: Int = 0

    fun startBackgroundAmbience(type: Int) {
        if (type == 0) {
            stopBackgroundMusic()
            return
        }
        
        if (type == currentBackgroundType && mediaPlayer?.isPlaying == true) {
            return
        }

        stopBackgroundMusic()
        currentBackgroundType = type

        try {
            val resId = when (type) {
                1 -> R.raw.white_noise
                2 -> R.raw.ocean_waves
                3 -> R.raw.gentle_rain
                4 -> R.raw.birds
                5 -> R.raw.fire_wind
                6 -> R.raw.clair_de_lune
                else -> null
            }

            if (resId != null) {
                mediaPlayer = MediaPlayer.create(context, resId)
                mediaPlayer?.apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    isLooping = true
                    start()
                }
                applyFinalVolume()
                Log.d("BreathAudioManager", "Starting Background Ambience Resource: $resId")
            }
        } catch (e: Exception) {
            Log.e("BreathAudioManager", "Error playing background music: ${e.message}")
        }
    }

    /**
     * Updates the base user volume (e.g. from a slider).
     */
    fun setBaseVolume(volume: Float) {
        baseVolume = volume.coerceIn(0f, 1f)
        applyFinalVolume()
    }

    /**
     * Dynamic Audio 2.0: Follows the breathing phase (Inhale = swell up, Exhale = fade down).
     */
    fun updateDynamicVolume(factor: Float) {
        currentDynamicFactor = factor.coerceIn(0.1f, 1.0f)
        applyFinalVolume()
    }

    /**
     * Fusion logic: Combines User Volume * Dynamic Breath Factor * Ducking State.
     */
    private fun applyFinalVolume() {
        val duckMultiplier = if (isDucked) 0.2f else 1.0f
        val finalVol = baseVolume * currentDynamicFactor * duckMultiplier
        mediaPlayer?.setVolume(finalVol, finalVol)
    }

    fun fadeVolume(target: Float, durationMs: Long, onComplete: () -> Unit = {}) {
        fadeJob?.cancel()
        val startVolume = baseVolume 
        
        fadeJob = audioScope.launch {
            val steps = 20
            val stepTime = durationMs / steps
            val volumeDelta = (target - startVolume) / steps
            
            var currentVol = startVolume
            for (i in 0 until steps) {
                currentVol += volumeDelta
                mediaPlayer?.setVolume(currentVol, currentVol)
                delay(stepTime)
            }
            mediaPlayer?.setVolume(target, target)
            if (target <= 0.05f) {
                stopBackgroundMusic()
            }
            onComplete()
        }
    }

    fun triggerEmergencyAlarm() {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)
        am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        
        audioScope.launch {
            while (true) {
                toneGenerator.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1000)
                delay(1200L)
            }
        }
    }

    fun pauseBackgroundMusic() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    fun resumeBackgroundMusic() {
        if (currentBackgroundType != 0 && mediaPlayer != null && !mediaPlayer!!.isPlaying) {
            mediaPlayer?.start()
        }
    }

    fun stopBackgroundMusic() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        currentBackgroundType = 0
        currentDynamicFactor = 1.0f
        isDucked = false
    }

    fun release() {
        stopBackgroundMusic()
        toneGenerator.release()
        tts?.shutdown()
    }
}
