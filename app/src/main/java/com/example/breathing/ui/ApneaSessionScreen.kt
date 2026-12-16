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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.BreathPhase
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.theme.*

@Composable
fun ApneaSessionScreen(
    onBack: () -> Unit,
    onSessionComplete: (Long) -> Unit
) {
    val context = LocalContext.current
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
    val round by (breathingService?.apneaRound?.collectAsState() ?: remember { mutableIntStateOf(1) })
    val totalRounds by (breathingService?.apneaTotalRounds?.collectAsState() ?: remember { mutableIntStateOf(1) })
    val isPaused by (breathingService?.isPaused?.collectAsState() ?: remember { mutableStateOf(false) })
    val contractions by (breathingService?.currentContractions?.collectAsState() ?: remember { mutableIntStateOf(0) })
    val blackoutArmed by (breathingService?.blackoutGuardArmed?.collectAsState() ?: remember { mutableStateOf(false) })
    val lastSessionId by (breathingService?.lastSessionId?.collectAsState() ?: remember { mutableStateOf(null) })

    LaunchedEffect(lastSessionId) {
        lastSessionId?.let { onSessionComplete(it) }
    }

    val configuration = LocalConfiguration.current
    val pacerSize = configuration.screenWidthDp.dp * 0.7f

    val phaseColor = when (phase) {
        BreathPhase.INHALE -> OxyPulseEmerald // "Breathe" phase
        else -> OxySolarAmber // "Hold" phase
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OxyDeepSlate),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (blackoutArmed) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = OxySolarAmber.copy(alpha = 0.1f)),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = OxySolarAmber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("BLACKOUT GUARD ACTIVE", style = MaterialTheme.typography.labelSmall, color = OxySolarAmber)
                    }
                }
            }

            Text(
                "Round $round of $totalRounds",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.5f)
            )

            Spacer(Modifier.height(32.dp))

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(pacerSize)) {
                // Background Track
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    drawCircle(color = Color.White.copy(alpha = 0.05f), style = Stroke(width = 12.dp.toPx()))
                }

                // Progress Ring
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                        alpha = 0.3f
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%.0f".format(ticksLeft),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = if (phase == BreathPhase.INHALE) "BREATHE" else "HOLD",
                        style = MaterialTheme.typography.labelLarge,
                        color = phaseColor,
                        letterSpacing = 4.sp
                    )
                    
                    if (phase != BreathPhase.INHALE) {
                        Text(
                            "Contractions: $contractions",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(64.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { breathingService?.togglePause() },
                    modifier = Modifier.height(56.dp).width(140.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
                ) {
                    Text(if (isPaused) "RESUME" else "PAUSE")
                }
                
                Button(
                    onClick = { 
                        breathingService?.stopSession()
                        onBack()
                    },
                    modifier = Modifier.height(56.dp).width(140.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f), contentColor = Color.Red)
                ) {
                    Text("QUIT")
                }
            }
        }
    }
}
