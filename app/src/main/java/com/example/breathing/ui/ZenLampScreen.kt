package com.example.breathing.ui

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ActivityInfo
import android.os.IBinder
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.BreathPhase
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.theme.OxyDeepSlate
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ZenLampScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    
    // Lock to landscape and keep screen on
    DisposableEffect(Unit) {
        val originalOrientation = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        onDispose {
            activity?.requestedOrientation = originalOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Service Connection
    var breathingService by remember { mutableStateOf<BreathingService?>(null) }
    val connection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                breathingService = (service as BreathingService.LocalBinder).getService()
            }
            override fun onServiceDisconnected(name: ComponentName?) { breathingService = null }
        }
    }

    DisposableEffect(Unit) {
        context.bindService(Intent(context, BreathingService::class.java), connection, Context.BIND_AUTO_CREATE)
        onDispose { context.unbindService(connection) }
    }

    val phase by (breathingService?.phase?.collectAsState() ?: remember { mutableStateOf(BreathPhase.INHALE) })
    val ticksLeft by (breathingService?.ticksLeft?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    val isPaused by (breathingService?.isPaused?.collectAsState() ?: remember { mutableStateOf(true) })

    // Brightness Control (Gesture)
    var brightness by remember { mutableStateOf(0.5f) } // Internal app state
    
    LaunchedEffect(brightness) {
        activity?.window?.let { window ->
            val layoutParams = window.attributes
            layoutParams.screenBrightness = brightness
            window.attributes = layoutParams
        }
    }

    // Clock State
    var currentTime by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while(true) {
            currentTime = Date()
            delay(1000L)
        }
    }
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    // Red-Shift Palette for Sleep
    val zenAmber = Color(0xFFFF4500) // Deep Orange/Red
    val phaseColor by animateColorAsState(
        targetValue = if (phase == BreathPhase.INHALE) zenAmber else zenAmber.copy(alpha = 0.3f),
        animationSpec = tween(1000),
        label = "ZenColor"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    // Drag up increases brightness
                    brightness = (brightness - dragAmount / 500f).coerceIn(0.01f, 1f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Digital Clock (Low Light)
        Text(
            text = timeFormatter.format(currentTime),
            modifier = Modifier.align(Alignment.TopEnd).padding(24.dp),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Light,
            color = zenAmber.copy(alpha = 0.2f)
        )

        Row(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Giant Pulsing Ring
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color = zenAmber.copy(alpha = 0.05f), style = Stroke(width = 4.dp.toPx()))
                    
                    val sweep = when(phase) {
                        BreathPhase.INHALE -> 360f
                        else -> 0f
                    }
                    
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
                        alpha = if (phase == BreathPhase.INHALE) 0.8f else 0.2f
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%.0f".format(ticksLeft),
                        fontSize = 80.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.1f)
                    )
                }
            }

            // Controls
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isPaused) "STANDBY" else phase.label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = zenAmber,
                    letterSpacing = 4.sp
                )
                
                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = { 
                        if (isPaused) {
                            breathingService?.startSession(floatArrayOf(5f, 0f, 5f, 0f), 0, name = "Zen Lamp")
                        } else {
                            breathingService?.togglePause()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = zenAmber.copy(alpha = 0.1f), contentColor = zenAmber)
                ) {
                    Text(if (isPaused) "START FLOW" else "PAUSE")
                }
                
                Spacer(Modifier.height(16.dp))
                
                TextButton(onClick = onBack) {
                    Text("EXIT", color = Color.White.copy(alpha = 0.3f))
                }
            }
        }
        
        // Brightness Indicator (Briefly visible on change)
        Text(
            "Brightness: ${(brightness * 100).toInt()}%",
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.1f)
        )
    }
}
