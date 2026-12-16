package com.example.breathing.wear

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.health.services.client.HealthServices
import androidx.health.services.client.MeasureCallback
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.DeltaDataType
import com.example.breathing.wear.data.WearDatabase
import com.example.breathing.wear.data.StandaloneSessionEntity
import com.example.breathing.wear.data.WatchPreferenceManager
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sqrt

class WearHeartRateService : Service(), SensorEventListener, MessageClient.OnMessageReceivedListener {

    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())

    private val _currentHr = MutableStateFlow(0)
    val currentHr = _currentHr.asStateFlow()

    private val _isStill = MutableStateFlow(true)
    val isStill = _isStill.asStateFlow()

    private val _standaloneActive = MutableStateFlow(false)
    val standaloneActive = _standaloneActive.asStateFlow()

    private val _standalonePhase = MutableStateFlow("Breathe")
    val standalonePhase = _standalonePhase.asStateFlow()

    private val _standaloneTimeLeft = MutableStateFlow(0f)
    val standaloneTimeLeft = _standaloneTimeLeft.asStateFlow()

    private val _vagalTone = MutableStateFlow(0f)
    val vagalTone = _vagalTone.asStateFlow()

    private val _oxyScore = MutableStateFlow(0f)
    val oxyScore = _oxyScore.asStateFlow()

    // Phone Session Mirroring
    private val _phoneSessionActive = MutableStateFlow(false)
    val phoneSessionActive = _phoneSessionActive.asStateFlow()

    private val _phonePhase = MutableStateFlow("")
    val phonePhase = _phonePhase.asStateFlow()

    private val _phoneTicksLeft = MutableStateFlow(0f)
    val phoneTicksLeft = _phoneTicksLeft.asStateFlow()

    private val _phoneIsPaused = MutableStateFlow(true)
    val phoneIsPaused = _phoneIsPaused.asStateFlow()

    private lateinit var sensorManager: SensorManager
    private lateinit var watchPrefs: WatchPreferenceManager
    private var accelerometer: Sensor? = null
    private var pacerJob: Job? = null
    private var syncJob: Job? = null
    private var measureCallback: MeasureCallback? = null
    private lateinit var database: WearDatabase
    
    private var sessionBpmValues = mutableListOf<Int>()
    private var sessionStartTime: Long = 0

    inner class LocalBinder : Binder() {
        fun getService(): WearHeartRateService = this@WearHeartRateService
    }

    override fun onMessageReceived(event: MessageEvent) {
        when (event.path) {
            "/vagal_tone_update" -> {
                val tone = String(event.data).toFloatOrNull() ?: 0f
                _vagalTone.value = tone
                serviceScope.launch { watchPrefs.saveMetrics(tone, null) }
            }
            "/oxy_score_update" -> {
                val score = String(event.data).toFloatOrNull() ?: 0f
                _oxyScore.value = score
                serviceScope.launch { watchPrefs.saveMetrics(null, score) }
            }
            "/pattern_update" -> {
                try {
                    val json = JSONObject(String(event.data))
                    val inhale = json.getDouble("inhale").toFloat()
                    val holdIn = json.getDouble("holdIn").toFloat()
                    val exhale = json.getDouble("exhale").toFloat()
                    val holdOut = json.getDouble("holdOut").toFloat()
                    serviceScope.launch { watchPrefs.savePattern(inhale, holdIn, exhale, holdOut) }
                } catch (e: Exception) {}
            }
            "/session_state_update" -> {
                try {
                    val json = JSONObject(String(event.data))
                    _phonePhase.value = json.getString("phase")
                    _phoneTicksLeft.value = json.getDouble("ticksLeft").toFloat()
                    _phoneIsPaused.value = json.getBoolean("isPaused")
                    _phoneSessionActive.value = json.optBoolean("isActive", true)
                    Log.d("OxyWatchMirror", "Sync: ${_phonePhase.value} - ${_phoneTicksLeft.value}")
                } catch (e: Exception) {}
            }
            "/start_phone_session" -> {
                // Handled on phone side, but we might want to acknowledge or something
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        database = WearDatabase.getDatabase(this)
        watchPrefs = WatchPreferenceManager(this)
        
        serviceScope.launch {
            watchPrefs.vagalTone.collect { _vagalTone.value = it }
        }
        serviceScope.launch {
            watchPrefs.oxyScore.collect { _oxyScore.value = it }
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        
        createNotificationChannel()
        startForeground(1001, createNotification())
        
        serviceScope.launch {
            checkCapabilitiesAndStart()
        }
        startSyncEngine()
        Wearable.getMessageClient(this).addListener(this)
    }

    override fun onBind(intent: Intent?): IBinder = binder

    private fun startSyncEngine() {
        syncJob?.cancel()
        syncJob = serviceScope.launch {
            while (true) {
                try {
                    val unsynced = database.sessionDao().getUnsyncedSessions()
                    if (unsynced.isNotEmpty()) {
                        val messageClient = Wearable.getMessageClient(this@WearHeartRateService)
                        val nodes = Wearable.getNodeClient(this@WearHeartRateService).connectedNodes.await()
                        
                        for (session in unsynced) {
                            val sessionJson = JSONObject().apply {
                                put("timestamp", session.timestamp)
                                put("duration", session.durationSeconds)
                                put("avgBpm", session.avgBpm)
                            }
                            
                            var success = false
                            for (node in nodes) {
                                try {
                                    messageClient.sendMessage(node.id, "/standalone_sync", sessionJson.toString().toByteArray()).await()
                                    success = true
                                } catch (e: Exception) {}
                            }
                            
                            if (success) {
                                database.sessionDao().markAsSynced(session.id)
                                Log.d("OxyWatchSync", "Synced standalone session: ${session.id}")
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("OxyWatchSync", "Sync error: ${e.message}")
                }
                delay(60000L) 
            }
        }
    }

    fun startStandaloneSession() {
        pacerJob?.cancel()
        _standaloneActive.value = true
        sessionBpmValues.clear()
        sessionStartTime = System.currentTimeMillis()

        pacerJob = serviceScope.launch {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            var currentPhaseIndex = 0
            val phaseLabels = listOf("INHALE", "HOLD", "EXHALE", "HOLD")
            
            // Get latest pattern once
            var intervals = floatArrayOf(4f, 4f, 4f, 4f)
            try {
                intervals = watchPrefs.pattern.first()
            } catch (e: Exception) {}

            while (true) {
                _standalonePhase.value = phaseLabels[currentPhaseIndex]
                _standaloneTimeLeft.value = intervals[currentPhaseIndex]
                
                // Skip phase if duration is 0
                if (intervals[currentPhaseIndex] > 0.1f) {
                    // Vibrate for phase start
                    val effect = when (currentPhaseIndex) {
                        0 -> android.os.VibrationEffect.createWaveform(longArrayOf(0, 100, 50, 100), -1)
                        2 -> android.os.VibrationEffect.createOneShot(300, 200)
                        else -> android.os.VibrationEffect.createOneShot(50, 150)
                    }
                    vibrator.vibrate(effect)

                    while (_standaloneTimeLeft.value > 0.1f) {
                        delay(100L)
                        _standaloneTimeLeft.value -= 0.1f
                    }
                }
                currentPhaseIndex = (currentPhaseIndex + 1) % 4
            }
        }
    }

    fun stopStandaloneSession() {
        pacerJob?.cancel()
        pacerJob = null
        _standaloneActive.value = false
        
        // Save to DB
        val duration = ((System.currentTimeMillis() - sessionStartTime) / 1000).toInt()
        if (duration > 10) {
            val avgBpm = if (sessionBpmValues.isNotEmpty()) sessionBpmValues.average().toInt() else null
            serviceScope.launch(Dispatchers.IO) {
                database.sessionDao().insert(
                    StandaloneSessionEntity(
                        timestamp = sessionStartTime,
                        durationSeconds = duration,
                        avgBpm = avgBpm
                    )
                )
            }
        }
        
        _standaloneTimeLeft.value = 0f
    }

    private suspend fun checkCapabilitiesAndStart() {
        val measureClient = HealthServices.getClient(this).measureClient
        try {
            val capabilities = measureClient.getCapabilitiesAsync().await()
            if (capabilities.supportedDataTypesMeasure.contains(DataType.HEART_RATE_BPM)) {
                startHeartRateTracking()
            }
        } catch (e: Exception) {
            startHeartRateTracking()
        }
    }

    private fun startHeartRateTracking() {
        try {
            val measureClient = HealthServices.getClient(this).measureClient
            val messageClient = Wearable.getMessageClient(this)
            val nodeClient = Wearable.getNodeClient(this)

            measureCallback = object : MeasureCallback {
                override fun onAvailabilityChanged(dataType: DeltaDataType<*, *>, availability: Availability) {}
                
                override fun onDataReceived(data: DataPointContainer) {
                    val hrSamples = data.getData(DataType.HEART_RATE_BPM)
                    if (hrSamples.isNotEmpty()) {
                        val bpm = hrSamples.last().value.toInt()
                        _currentHr.value = bpm
                        if (_standaloneActive.value) sessionBpmValues.add(bpm)
                        
                        serviceScope.launch {
                            try {
                                val nodes = nodeClient.connectedNodes.await()
                                for (node in nodes) {
                                    messageClient.sendMessage(node.id, "/hr_update", bpm.toString().toByteArray())
                                    messageClient.sendMessage(node.id, "/motion_status", _isStill.value.toString().toByteArray())
                                }
                            } catch (e: Exception) {}
                        }
                    }
                }
            }
            measureClient.registerMeasureCallback(DataType.HEART_RATE_BPM, measureCallback!!)
            startMockHRGenerator(messageClient, nodeClient)
        } catch (e: Exception) {
            val messageClient = Wearable.getMessageClient(this)
            val nodeClient = Wearable.getNodeClient(this)
            startMockHRGenerator(messageClient, nodeClient)
        }
    }
    
    private fun startMockHRGenerator(messageClient: com.google.android.gms.wearable.MessageClient, nodeClient: com.google.android.gms.wearable.NodeClient) {
        var baseHr = 72
        var direction = 1
        serviceScope.launch {
            while (true) {
                try {
                    delay(2000) 
                    baseHr += direction
                    if (baseHr >= 95) direction = -1
                    if (baseHr <= 60) direction = 1
                    _currentHr.value = baseHr
                    if (_standaloneActive.value) sessionBpmValues.add(baseHr)
                    
                    val nodes = nodeClient.connectedNodes.await()
                    for (node in nodes) {
                        messageClient.sendMessage(node.id, "/hr_update", baseHr.toString().toByteArray())
                        messageClient.sendMessage(node.id, "/motion_status", _isStill.value.toString().toByteArray())
                    }
                } catch (e: Exception) {}
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val magnitude = sqrt(x*x + y*y + z*z)
        val delta = abs(magnitude - 9.8f)
        _isStill.value = delta < 0.5f
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "wear_hr_channel")
            .setContentTitle("OxyBeat Active")
            .setContentText("Syncing biometrics...")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("wear_hr_channel", "OxyBeat HR Sync", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Wearable.getMessageClient(this).removeListener(this)
        sensorManager.unregisterListener(this)
    }
}
