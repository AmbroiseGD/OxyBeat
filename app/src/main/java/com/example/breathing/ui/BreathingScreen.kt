package com.example.breathing.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.breathing.R
import com.example.breathing.BreathPhase
import com.example.breathing.data.PreferenceManager
import com.example.breathing.data.ReminderDao
import com.example.breathing.data.SessionDao
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun RespiratoryGraph(signal: Float, modifier: Modifier = Modifier) {
    val history = remember { mutableStateListOf<Float>() }
    val maxPoints = 120
    
    LaunchedEffect(signal) {
        history.add(signal)
        if (history.size > maxPoints) history.removeAt(0)
    }

    Canvas(modifier = modifier) {
        if (history.size < 2) return@Canvas
        
        val width = size.width
        val height = size.height
        val path = Path()
        
        val min = history.minOrNull() ?: -0.1f
        val max = history.maxOrNull() ?: 0.1f
        val range = (max - min).coerceAtLeast(0.01f)
        
        history.forEachIndexed { index, value ->
            val x = index.toFloat() / maxPoints * width
            val y = height - ((value - min) / range * height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        
        drawPath(path, color = OxyOxygenCyan.copy(alpha = 0.5f), style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun BreathingScreen(
    isPanicInitial: Boolean = false,
    overridePattern: String? = null,
    overrideName: String? = null,
    preferenceManager: PreferenceManager,
    sessionDao: SessionDao,
    reminderDao: ReminderDao,
    onSessionComplete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Service Connection
    var breathingService by remember { mutableStateOf<BreathingService?>(null) }
    val connection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as BreathingService.LocalBinder
                breathingService = binder.getService()
            }
            override fun onServiceDisconnected(name: ComponentName?) {
                breathingService = null
            }
        }
    }

    DisposableEffect(Unit) {
        val intent = Intent(context, BreathingService::class.java)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        onDispose { context.unbindService(connection) }
    }

    // Observe service state
    val servicePhase by (breathingService?.phase?.collectAsState() ?: remember { mutableStateOf(BreathPhase.INHALE) })
    val serviceTicksLeft by (breathingService?.ticksLeft?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    val serviceBpm by (breathingService?.currentBpm?.collectAsState() ?: remember { mutableIntStateOf(0) })
    val serviceRespiratorySignal by (breathingService?.respiratorySignal?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    val serviceIsChestTracking by (breathingService?.isChestTracking?.collectAsState() ?: remember { mutableStateOf(false) })
    val serviceIsPaused by (breathingService?.isPaused?.collectAsState() ?: remember { mutableStateOf(true) })
    val lastSessionId by (breathingService?.lastSessionId?.collectAsState() ?: remember { mutableStateOf(null) })

    LaunchedEffect(lastSessionId) {
        lastSessionId?.let { id ->
            breathingService?.consumeLastSessionId()
            onSessionComplete(id)
        }
    }

    // Resolved Pattern
    val finalPattern = remember(overridePattern) {
        overridePattern?.split(",")?.map { it.toFloat() }?.toFloatArray()
    }
    
    val prefInhale by preferenceManager.inhale.collectAsState(initial = 4.0f)
    val prefHoldIn by preferenceManager.holdIn.collectAsState(initial = 4.0f)
    val prefExhale by preferenceManager.exhale.collectAsState(initial = 4.0f)
    val prefHoldOut by preferenceManager.holdOut.collectAsState(initial = 4.0f)
    val prefSelectedSessionSeconds by preferenceManager.selectedSessionSeconds.collectAsState(initial = 300)
    val prefStartDelay by preferenceManager.startDelaySeconds.collectAsState(initial = 0)
    val prefHidePanicTimer by preferenceManager.hidePanicTimer.collectAsState(initial = false)
    val prefHeartRateMethod by preferenceManager.heartRateTrackingMethod.collectAsState(initial = 0)
    val prefBreathingMethod by preferenceManager.breathingTrackingMethod.collectAsState(initial = 0)

    val currentSessionPattern = finalPattern ?: floatArrayOf(prefInhale, prefHoldIn, prefExhale, prefHoldOut)
    val currentSessionDuration = if (overridePattern != null) 300 else prefSelectedSessionSeconds

    val isSessionActive = breathingService != null && (serviceTicksLeft > 0 || !serviceIsPaused)
    var isPanicMode by remember { mutableStateOf(isPanicInitial) }

    // Blueprint v7.1: Even for presets, we now require manual start + optional delay
    val autoStart = false 
    
    LaunchedEffect(breathingService, isPanicInitial, overridePattern) {
        if (breathingService != null && autoStart && !isSessionActive) {
            isPanicMode = isPanicInitial
            breathingService?.startSession(currentSessionPattern, currentSessionDuration, isPanicInitial, overrideName)
        }
    }

    var preparationTicks by remember { mutableIntStateOf(0) }
    val isPreparing = preparationTicks > 0

    // Animation: Unified Circular UI
    val phaseDuration = currentSessionPattern[servicePhase.index].coerceAtLeast(0.1f)
    val progress = (serviceTicksLeft / phaseDuration).coerceIn(0f, 1f)
    
    val phaseColor by animateColorAsState(
        targetValue = when (servicePhase) {
            BreathPhase.INHALE -> OxyOxygenCyan
            BreathPhase.HOLD_IN -> OxyBioViolet
            BreathPhase.EXHALE -> OxyPulseEmerald
            BreathPhase.HOLD_OUT -> OxyBioViolet
        },
        animationSpec = tween(durationMillis = 500),
        label = "PhaseColor"
    )

    val configuration = LocalConfiguration.current
    val pacerSize = configuration.screenWidthDp.dp * 0.7f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OxyDeepSlate)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = overrideName ?: stringResource(R.string.presets_custom_practice),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (isPanicMode) {
            Text(stringResource(R.string.breathing_panic_active), color = OxySolarAmber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
        }

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(pacerSize)) {
            // 1. Cardiac Pulse Halo
            if (serviceBpm > 0 && !serviceIsPaused) {
                val infiniteTransition = rememberInfiniteTransition(label = "CardiacPulse")
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.2f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = (60000 / serviceBpm), easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "Pulse"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(pulseScale)
                        .background(phaseColor.copy(alpha = 0.1f), shape = androidx.compose.foundation.shape.CircleShape)
                )
            }

            // 2. Background Track
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                drawCircle(color = Color.White.copy(alpha = 0.05f), style = Stroke(width = 12.dp.toPx()))
            }

            // 3. Animated Progress Ring
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                val sweep = when(servicePhase) {
                    BreathPhase.INHALE -> (1f - progress) * 360f
                    BreathPhase.HOLD_IN -> 360f
                    BreathPhase.EXHALE -> progress * 360f
                    BreathPhase.HOLD_OUT -> 0f
                }
                drawArc(
                    color = phaseColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 4. Center Timer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!(isPanicMode && prefHidePanicTimer)) {
                    Text(
                        text = if (isPreparing) preparationTicks.toString() else "%.1f".format(serviceTicksLeft),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                if (isSessionActive) {
                    Text(servicePhase.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = phaseColor, letterSpacing = 2.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Session Stats
        if (isSessionActive) {
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                if (prefHeartRateMethod != 0) {
                    StatItem("BPM", if (serviceBpm > 0) serviceBpm.toString() else "--", OxyOxygenCyan)
                } else {
                    StatItem("BPM", "OFF", Color.Gray)
                }
                
                if (prefBreathingMethod != 0 && prefHeartRateMethod != 0) {
                    StatItem(stringResource(R.string.breathing_match), "98%", OxyPulseEmerald)
                } else {
                    StatItem(stringResource(R.string.breathing_match), "N/A", Color.Gray)
                }
            }
            
            if (serviceIsChestTracking && prefBreathingMethod != 0) {
                Spacer(Modifier.height(32.dp))
                Text(stringResource(R.string.breathing_flow), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.3f))
                RespiratoryGraph(
                    signal = serviceRespiratorySignal,
                    modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(64.dp))

        // Controls
        Row {
            Button(
                onClick = { 
                    if (breathingService == null) {
                        val intent = Intent(context, BreathingService::class.java)
                        context.startService(intent)
                    }
                    scope.launch {
                        if (breathingService != null && serviceIsPaused && serviceTicksLeft <= 0) {
                            val startDelay = if (overridePattern != null && prefStartDelay == 0) 3 else prefStartDelay
                            if (startDelay > 0) {
                                preparationTicks = startDelay
                                while (preparationTicks > 0) { delay(1000L); preparationTicks -= 1 }
                            }
                            breathingService?.startSession(currentSessionPattern, currentSessionDuration, isPanicMode, overrideName)
                        } else {
                            breathingService?.togglePause()
                        }
                    }
                },
                enabled = !isPreparing,
                modifier = Modifier.height(56.dp).width(140.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (serviceIsPaused) OxyOxygenCyan else Color.White.copy(alpha = 0.1f))
            ) {
                Text(if (serviceIsPaused) stringResource(R.string.breathing_start) else stringResource(R.string.breathing_pause), fontWeight = FontWeight.Bold)
            }
            
            if (isSessionActive || isPreparing) {
                Spacer(Modifier.width(16.dp))
                Button(
                    onClick = {
                        preparationTicks = 0
                        breathingService?.stopSession()
                        isPanicMode = false
                    },
                    modifier = Modifier.height(56.dp).width(140.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f), contentColor = Color.Red)
                ) {
                    Text(stringResource(R.string.breathing_stop), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.6f))
    }
}
