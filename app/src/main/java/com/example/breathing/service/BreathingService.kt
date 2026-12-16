package com.example.breathing.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.breathing.BreathPhase
import com.example.breathing.DndManager
import com.example.breathing.MainActivity
import com.example.breathing.R
import com.example.breathing.audio.BreathAudioManager
import com.example.breathing.data.HealthConnectManager
import com.example.breathing.data.PreferenceManager
import com.example.breathing.data.SessionDao
import com.example.breathing.data.SessionEntity
import com.example.breathing.logic.*
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.Instant
import org.json.JSONObject
import com.example.breathing.data.AppDatabase
import com.example.breathing.sensors.BleHeartRateManager
import androidx.health.connect.client.feature.ExperimentalMindfulnessSessionApi
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class BreathingService : Service(), MessageClient.OnMessageReceivedListener {

    @Inject lateinit var questManager: QuestManager
    
    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var timerJob: Job? = null

    private lateinit var audioManager: BreathAudioManager
    private lateinit var hapticManager: HapticManager
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var healthConnectManager: HealthConnectManager
    private lateinit var sleepDetectionManager: SleepDetectionManager
    private lateinit var bleHeartRateManager: BleHeartRateManager
    private lateinit var sessionDao: SessionDao
    private var chestTracker: ChestTracker? = null

    private var lastWatchMessageTime = 0L

    enum class SessionType { NORMAL, APNEA, RF_SCANNER, DIAGNOSTIC }
    private var currentSessionType = SessionType.NORMAL

    override fun onMessageReceived(event: MessageEvent) {
        if (event.path == "/hr_update") {
            val bpm = String(event.data).toIntOrNull() ?: 0
            if (bpm > 0) {
                _currentBpm.value = bpm
                lastWatchMessageTime = System.currentTimeMillis()
            }
        } else if (event.path == "/motion_status") {
            val still = String(event.data).toBoolean()
            _isWatchStill.value = still
            serviceScope.launch {
                preferenceManager.saveWatchStill(still)
            }
        } else if (event.path == "/sleep_detected") {
            if (_isSleepRescueActive.value) {
                Log.d("BreathingService", "Sleep detected via Wear OS! Fading out...")
                audioManager.fadeVolume(0f, 60000L) {
                    stopSession()
                }
            }
        } else if (event.path == "/standalone_sync") {
            val sessionJson = JSONObject(String(event.data))
            val timestamp = sessionJson.getLong("timestamp")
            val duration = sessionJson.getInt("duration")
            
            serviceScope.launch(Dispatchers.IO) {
                sessionDao.insert(
                    SessionEntity(
                        timestamp = timestamp,
                        sessionName = "Watch Standalone",
                        inhale = 4f, holdIn = 4f, exhale = 4f, holdOut = 4f,
                        totalElapsed = duration,
                        isPanic = false,
                        hrDropDelta = null,
                        pacingMatch = 100,
                    ),
                )
            }
        } else if (event.path == "/toggle_pause") {
            togglePause()
        } else if (event.path == "/stop_session") {
            stopSession()
        }
    }

    private var audioCuesEnabled = true
    private var vibrationEnabled = false
    private var backgroundSoundType = 0
    private var breathingMethod = 0
    private var hrMethod = 0
    
    private var pacerStyle = 0
    private var pacerVolume = 1.0f
    private var hapticInhaleStyle = 0
    private var hapticHoldStyle = 0
    private var hapticExhaleStyle = 0
    private var hapticIntensity = 1.0f

    private var initialHr: Int? = null
    private var finalHr: Int? = null
    private var sessionStartTime: Instant? = null
    private var sessionName: String? = null
    private var isPanicSession = false

    private val _phase = MutableStateFlow(BreathPhase.INHALE)
    val phase = _phase.asStateFlow()

    private val _ticksLeft = MutableStateFlow(value = 0f)
    val ticksLeft = _ticksLeft.asStateFlow()

    private val _isPaused = MutableStateFlow(value = true)
    val isPaused = _isPaused.asStateFlow()

    private val _isServiceActive = MutableStateFlow(value = false)
    val isServiceActive = _isServiceActive.asStateFlow()

    private val _currentBpm = MutableStateFlow(value = 0)
    val currentBpm = _currentBpm.asStateFlow()

    private val _isChestTracking = MutableStateFlow(value = false)
    val isChestTracking = _isChestTracking.asStateFlow()

    private val _respiratorySignal = MutableStateFlow(value = 0f)
    val respiratorySignal = _respiratorySignal.asStateFlow()

    private val _isWatchStill = MutableStateFlow(value = true)
    private val _lastSessionId = MutableStateFlow<Long?>(value = null)
    val lastSessionId = _lastSessionId.asStateFlow()

    private val _isRFScanning = MutableStateFlow(value = false)
    val isRFScanning = _isRFScanning.asStateFlow()
    private val _rfProgress = MutableStateFlow(value = 0f)
    val rfProgress = _rfProgress.asStateFlow()
    private val _currentRfBpm = MutableStateFlow(value = 0f)
    val currentRfBpm = _currentRfBpm.asStateFlow()

    private val _isApneaActive = MutableStateFlow(value = false)
    val isApneaActive = _isApneaActive.asStateFlow()
    private val _isSleepRescueActive = MutableStateFlow(value = false)
    val isSleepRescueActive = _isSleepRescueActive.asStateFlow()

    private val _apneaRound = MutableStateFlow(value = 1)
    val apneaRound = _apneaRound.asStateFlow()
    private val _apneaTotalRounds = MutableStateFlow(value = 1)
    val apneaTotalRounds = _apneaTotalRounds.asStateFlow()
    private val _currentContractions = MutableStateFlow(value = 0)
    val currentContractions = _currentContractions.asStateFlow()
    private val _blackoutGuardArmed = MutableStateFlow(value = false)
    val blackoutGuardArmed = _blackoutGuardArmed.asStateFlow()

    // Diagnostic Specifics
    private val _diagnosticPhase = MutableStateFlow(0) 
    val diagnosticPhase = _diagnosticPhase.asStateFlow()
    private val _diagnosticReport = MutableStateFlow<BreathingGrader.DiagnosticReport?>(null)
    val diagnosticReport = _diagnosticReport.asStateFlow()

    private var intervals = floatArrayOf(4f, 4f, 4f, 4f)
    private var sessionSeconds = 60
    private var totalElapsedMs = 0L
    private var healthPollingJob: Job? = null

    inner class LocalBinder : Binder() {
        fun getService(): BreathingService = this@BreathingService
    }

    override fun onCreate() {
        super.onCreate()
        audioManager = BreathAudioManager(this)
        hapticManager = HapticManager(this)
        preferenceManager = PreferenceManager(this)
        healthConnectManager = HealthConnectManager(this)
        sleepDetectionManager = SleepDetectionManager(this)
        bleHeartRateManager = BleHeartRateManager(this)
        sessionDao = AppDatabase.getDatabase(this).sessionDao()
        
        chestTracker = ChestTracker(
            this,
            onPeakDetected = { peak -> 
                if (currentSessionType != SessionType.DIAGNOSTIC || _diagnosticPhase.value == 2) {
                    detectedPeaks.add(peak)
                }
            },
            onContractionDetected = {
                if ((_isApneaActive.value) && (_phase.value != BreathPhase.INHALE)) {
                    _currentContractions.value += 1
                    resetBlackoutTimer()
                }
            },
            onHoldEnded = {
                if ((_isApneaActive.value) && (_phase.value != BreathPhase.INHALE)) {
                    _ticksLeft.value = 0.1f 
                }
            }
        ) { signal ->
            _respiratorySignal.value = signal
        }
        
        serviceScope.launch { preferenceManager.audioCuesEnabled.collect { audioCuesEnabled = it } }
        serviceScope.launch { preferenceManager.vibrationEnabled.collect { vibrationEnabled = it } }
        serviceScope.launch { preferenceManager.backgroundSoundType.collect { backgroundSoundType = it } }
        serviceScope.launch { preferenceManager.breathingTrackingMethod.collect { breathingMethod = it } }
        serviceScope.launch { preferenceManager.heartRateTrackingMethod.collect { hrMethod = it } }
        serviceScope.launch { preferenceManager.pacerStyle.collect { pacerStyle = it } }
        serviceScope.launch { preferenceManager.pacerVolume.collect { pacerVolume = it } }
        serviceScope.launch { preferenceManager.backgroundVolume.collect { audioManager.setBaseVolume(it) } }
        serviceScope.launch { preferenceManager.hapticInhaleStyle.collect { hapticInhaleStyle = it } }
        serviceScope.launch { preferenceManager.hapticHoldStyle.collect { hapticHoldStyle = it } }
        serviceScope.launch { preferenceManager.hapticExhaleStyle.collect { hapticExhaleStyle = it } }
        serviceScope.launch { preferenceManager.hapticIntensity.collect { hapticIntensity = it } }
        
        serviceScope.launch {
            _currentBpm.collect { hr ->
                if (hr > 0) {
                    if (initialHr == null) initialHr = hr
                    finalHr = hr
                }
            }
        }

        serviceScope.launch {
            bleHeartRateManager.currentBpm.collect { bpm ->
                if (bpm > 0) {
                    _currentBpm.value = bpm
                    lastWatchMessageTime = System.currentTimeMillis() + 10000L 
                }
            }
        }
        
        _isServiceActive.value = true
        createNotificationChannel()
        Wearable.getMessageClient(this).addListener(this)
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, createNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(1, createNotification())
        }
        return START_NOT_STICKY
    }

    private val detectedPeaks = mutableListOf<Long>()

    fun startSession(intervals: FloatArray, duration: Int, isPanic: Boolean = false, name: String? = null) {
        currentSessionType = SessionType.NORMAL
        _lastSessionId.value = null
        this.intervals = intervals
        this.sessionSeconds = duration
        this.totalElapsedMs = 0L
        this.isPanicSession = isPanic
        this.sessionName = name
        this.sessionStartTime = Instant.now()
        this.detectedPeaks.clear()
        _currentBpm.value = 0
        initialHr = null
        finalHr = null
        
        _phase.value = BreathPhase.INHALE
        _ticksLeft.value = intervals[0]
        _isPaused.value = false
        
        if (audioCuesEnabled) {
            audioManager.startBackgroundAmbience(backgroundSoundType)
            audioManager.playPhaseCue(BreathPhase.INHALE, pacerStyle, pacerVolume)
        }
        
        if (breathingMethod == 2) {
            chestTracker?.setDiagnosticMode(false)
            chestTracker?.start()
            _isChestTracking.value = true
        }
        
        if (hrMethod == 1) startHealthPolling()
        DndManager.setSessionFocusState(this, activate = true)
        startTimer()
    }

    fun startDiagnosticSession() {
        currentSessionType = SessionType.DIAGNOSTIC
        _lastSessionId.value = null
        _diagnosticPhase.value = 1
        this.sessionSeconds = 180
        this.totalElapsedMs = 0L
        this.sessionStartTime = Instant.now()
        this.detectedPeaks.clear()
        _currentBpm.value = 0
        
        _isPaused.value = false
        chestTracker?.setDiagnosticMode(true)
        chestTracker?.start()
        _isChestTracking.value = true
        
        startHealthPolling()
        startTimer()
    }

    fun startRFScanner() {
        currentSessionType = SessionType.RF_SCANNER
        this.sessionSeconds = 140
        this.totalElapsedMs = 0L
        _isRFScanning.value = true
        _rfProgress.value = 0f
        _isPaused.value = false
        DndManager.setSessionFocusState(this, true)
        startTimer()
    }

    fun startApneaSession(type: ApneaType, rounds: Int, baseHold: Int, baseRest: Int, step: Int) {
        currentSessionType = SessionType.APNEA
        _lastSessionId.value = null
        val table = ApneaTableGenerator.generateTable(type, rounds, baseHold, baseRest, step)
        _apneaTotalRounds.value = rounds
        _apneaRound.value = 1
        _isApneaActive.value = true
        _isPaused.value = false
        this.sessionName = type.label
        this.sessionStartTime = Instant.now()
        chestTracker?.setApneaMode(true)
        chestTracker?.start()
        DndManager.setSessionFocusState(this, true)
        this.totalElapsedMs = 0L
        
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            for (i in 0 until rounds) {
                _apneaRound.value = i + 1
                val round = table[i]
                if (round.restSeconds > 0) {
                    _phase.value = BreathPhase.INHALE 
                    _ticksLeft.value = round.restSeconds.toFloat()
                    if (audioCuesEnabled) audioManager.playPhaseCue(BreathPhase.INHALE)
                    while (_ticksLeft.value > 0.1f) {
                        if (!_isPaused.value) {
                            delay(100L)
                            _ticksLeft.value -= 0.1f
                            totalElapsedMs += 100
                        } else delay(100L)
                    }
                }
                _phase.value = BreathPhase.HOLD_IN
                _ticksLeft.value = round.holdSeconds.toFloat()
                if (audioCuesEnabled) audioManager.playPhaseCue(BreathPhase.HOLD_IN)
                while (_ticksLeft.value > 0.1f) {
                    if (!_isPaused.value) {
                        delay(100L)
                        _ticksLeft.value -= 0.1f
                        totalElapsedMs += 100
                    } else delay(100L)
                }
            }
            stopSession()
        }
    }

    fun startSleepRescueSession(intervals: FloatArray, duration: Int) {
        _isSleepRescueActive.value = true
        startSession(intervals, duration)
    }

    fun togglePause() {
        _isPaused.value = !_isPaused.value
        if (_isPaused.value) audioManager.pauseBackgroundMusic()
        else audioManager.resumeBackgroundMusic()
    }

    @OptIn(ExperimentalMindfulnessSessionApi::class)
    fun stopSession() {
        timerJob?.cancel()
        chestTracker?.stop()
        _isChestTracking.value = false
        
        val elapsed = (totalElapsedMs / 1000).toInt()
        val start = sessionStartTime
        val end = Instant.now()
        
        if (currentSessionType == SessionType.DIAGNOSTIC) {
            generateDiagnosticReport(start, end)
        } else if (elapsed > 5) {
            processNormalSessionEnd(elapsed, start, end)
        }

        _isPaused.value = true
        _ticksLeft.value = 0f
        _isServiceActive.value = false
        _isApneaActive.value = false
        _isSleepRescueActive.value = false
        stopHealthPolling()
        audioManager.stopBackgroundMusic()
        DndManager.setSessionFocusState(this, false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun processNormalSessionEnd(elapsed: Int, start: Instant?, end: Instant) {
        val drop = if ((initialHr != null) && (finalHr != null)) initialHr!! - finalHr!! else null
        serviceScope.launch(Dispatchers.IO) {
            val adherence = if (breathingMethod != 0) {
                if (detectedPeaks.isNotEmpty()) BreathingGrader.gradeSession(intervals, detectedPeaks) else 0
            } else null
            
            val hrv = if (start != null) healthConnectManager.readLatestHrv(start, end)?.toFloat() else null
            val vagalTone = BreathingGrader.calculateVagalTone(hrv)
            val oxyResult = BreathingGrader.calculateAdaptiveOxyScore(adherence, drop, hrv)
            
                val session = SessionEntity(
                    timestamp = System.currentTimeMillis(),
                    sessionName = sessionName,
                    inhale = intervals[0], holdIn = intervals[1], exhale = intervals[2], holdOut = intervals[3],
                    totalElapsed = elapsed, isPanic = isPanicSession,
                    grade = adherence, hrDropDelta = drop, pacingMatch = adherence,
                    oxyScore = if (oxyResult.sources.isNotEmpty()) oxyResult.finalScore else null,
                    musicCredits = null, hrvRmssd = hrv, vagalTone = vagalTone,
                    apneaContractions = if (currentSessionType == SessionType.APNEA) _currentContractions.value else null,
                    restingHeartRate = initialHr
                )
            val id = sessionDao.insert(session)
            questManager.onSessionCompleted(session)
            _lastSessionId.value = id
            
            if (elapsed >= 30 && start != null) healthConnectManager.writeMindfulnessSession(start, end)
        }
    }

    private fun generateDiagnosticReport(start: Instant?, end: Instant) {
        serviceScope.launch(Dispatchers.IO) {
            val hrv = if (start != null) healthConnectManager.readLatestHrv(start, end)?.toFloat() else null
            val breathType = chestTracker?.detectBreathingType() ?: ChestTracker.BreathingType.UNKNOWN
            val rAge = if (hrv != null) BreathingGrader.calculateRespiratoryAge(hrv, 30) else 30
            
            val report = BreathingGrader.DiagnosticReport(
                baselineOxyScore = 65, 
                breathingType = breathType,
                respiratoryAge = rAge,
                coherenceScore = 72,
                recoveryIndex = 60,
                trainingFocus = if (breathType == ChestTracker.BreathingType.SHALLOW_CHEST) "Focus on Exhale Extension" else "Maintain Consistency"
            )
            _diagnosticReport.value = report
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (totalElapsedMs < sessionSeconds * 1000L || sessionSeconds == 0) {
                if (!_isPaused.value) {
                    if (currentSessionType == SessionType.DIAGNOSTIC) {
                        handleDiagnosticTimerStep()
                    } else if (currentSessionType == SessionType.NORMAL) {
                        handleNormalTimerStep()
                    }
                    totalElapsedMs += 100
                    if (totalElapsedMs % 1000L == 0L) updateNotification()
                }
                delay(100L)
            }
            stopSession()
        }
    }

    private fun handleNormalTimerStep() {
        if (_ticksLeft.value > 0.15f) {
            _ticksLeft.value -= 0.1f
            if (backgroundSoundType > 0) {
                val progress = (_ticksLeft.value / intervals[_phase.value.index]).coerceIn(0f, 1f)
                val dynamicVol = when (_phase.value) {
                    BreathPhase.INHALE -> 0.4f + (1f - progress) * 0.6f
                    BreathPhase.EXHALE -> 0.4f + progress * 0.6f
                    else -> 0.4f
                }
                audioManager.updateDynamicVolume(dynamicVol)
            }
        } else {
            val nextPhase = when (_phase.value) {
                BreathPhase.INHALE -> BreathPhase.HOLD_IN
                BreathPhase.HOLD_IN -> BreathPhase.EXHALE
                BreathPhase.EXHALE -> BreathPhase.HOLD_OUT
                BreathPhase.HOLD_OUT -> BreathPhase.INHALE
            }
            _phase.value = nextPhase
            _ticksLeft.value = intervals[nextPhase.index]
            broadcastSessionState()
            if (audioCuesEnabled) audioManager.playPhaseCue(nextPhase, pacerStyle, pacerVolume)
        }
    }

    private fun handleDiagnosticTimerStep() {
        val second = (totalElapsedMs / 1000).toInt()
        when {
            second < 60 -> {
                if (_diagnosticPhase.value != 1) _diagnosticPhase.value = 1
                _ticksLeft.value = (60 - second).toFloat()
            }
            second < 120 -> {
                if (_diagnosticPhase.value != 2) {
                    _diagnosticPhase.value = 2
                    _phase.value = BreathPhase.INHALE
                    _ticksLeft.value = 4f
                }
                handleNormalTimerStep() 
            }
            else -> {
                if (_diagnosticPhase.value != 3) {
                    _diagnosticPhase.value = 3
                    audioManager.stopBackgroundMusic()
                }
                _ticksLeft.value = (180 - second).toFloat()
            }
        }
    }

    fun playSamplePacer() {
        audioManager.playPhaseCue(BreathPhase.INHALE, pacerStyle, pacerVolume)
    }

    fun playPreviewAmbience(type: Int) {
        serviceScope.launch {
            audioManager.startBackgroundAmbience(type)
            delay(3000L)
            if (_isPaused.value) audioManager.stopBackgroundMusic()
        }
    }

    fun consumeLastSessionId() {
        _lastSessionId.value = null
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("OxyBeat Active")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(1, createNotification())
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "OxyBeat Service", NotificationManager.IMPORTANCE_LOW)
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun startHealthPolling() {
        healthPollingJob?.cancel()
        healthPollingJob = serviceScope.launch {
            while (true) {
                if (!_isPaused.value && (System.currentTimeMillis() - lastWatchMessageTime > 5000)) {
                    val now = Instant.now()
                    val records = healthConnectManager.readHeartRate(now.minusSeconds(60), now)
                    if (records.isNotEmpty()) {
                        val lastBpm = records.last().samples.lastOrNull()?.beatsPerMinute?.toInt() ?: 0
                        if (lastBpm > 0) _currentBpm.value = lastBpm
                    }
                }
                delay(2000L)
            }
        }
    }

    private fun stopHealthPolling() {
        healthPollingJob?.cancel()
        healthPollingJob = null
    }

    private fun resetBlackoutTimer() {}

    private fun broadcastSessionState(isActive: Boolean = true) {
        serviceScope.launch {
            try {
                val stateJson = JSONObject().apply {
                    put("phase", _phase.value.label)
                    put("ticksLeft", _ticksLeft.value)
                    put("isPaused", _isPaused.value)
                    put("sessionName", sessionName ?: "Breathing Session")
                    put("isActive", isActive)
                }
                val nodes = Wearable.getNodeClient(this@BreathingService).connectedNodes.await()
                for (node in nodes) {
                    Wearable.getMessageClient(this@BreathingService)
                        .sendMessage(node.id, "/session_state_update", stateJson.toString().toByteArray())
                }
            } catch (e: Exception) {}
        }
    }

    private fun syncPatternToWatch() {
        serviceScope.launch {
            try {
                val patternJson = JSONObject().apply {
                    put("inhale", intervals[0])
                    put("holdIn", intervals[1])
                    put("exhale", intervals[2])
                    put("holdOut", intervals[3])
                }
                val nodes = Wearable.getNodeClient(this@BreathingService).connectedNodes.await()
                for (node in nodes) {
                    Wearable.getMessageClient(this@BreathingService)
                        .sendMessage(node.id, "/pattern_update", patternJson.toString().toByteArray())
                }
            } catch (e: Exception) {}
        }
    }

    companion object {
        const val CHANNEL_ID = "breathing_service_channel"
    }
}
