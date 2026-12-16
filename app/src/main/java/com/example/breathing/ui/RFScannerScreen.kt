package com.example.breathing.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.BreathPhase
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.theme.OxyDeepSlate
import com.example.breathing.ui.theme.OxyOxygenCyan
import com.example.breathing.ui.theme.OxyPulseEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RFScannerScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    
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
        onDispose {
            context.unbindService(connection)
        }
    }
    
    val isScanning by (breathingService?.isRFScanning?.collectAsState() ?: remember { mutableStateOf(false) })
    val progress by (breathingService?.rfProgress?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    val currentBpm by (breathingService?.currentRfBpm?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    val phase by (breathingService?.phase?.collectAsState() ?: remember { mutableStateOf(BreathPhase.INHALE) })
    val ticksLeft by (breathingService?.ticksLeft?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    val hr by (breathingService?.currentBpm?.collectAsState() ?: remember { mutableIntStateOf(0) })

    val animatedProgress by animateFloatAsState(targetValue = progress, label = "Progress")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RF Calibration") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OxyDeepSlate,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OxyDeepSlate)
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Resonance Frequency Scanner",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Text(
                "Finding your optimal breathing rate...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 8.dp)
            )
            
            Spacer(Modifier.height(48.dp))
            
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 8.dp,
                    color = OxyOxygenCyan,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${(progress * 100).toInt()}%",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "COMPLETE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
            
            Spacer(Modifier.height(48.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Step", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                            Text("${currentBpm} BPM", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OxyPulseEmerald)
                        }
                        
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Heart Rate", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (hr > 0) "$hr" else "--", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(16.dp))
                    
                    Text(
                        text = "${phase.label}: ${"%.1f".format(ticksLeft)}s",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (phase == BreathPhase.INHALE) OxyOxygenCyan else OxyPulseEmerald
                    )
                }
            }
            
            Spacer(Modifier.height(48.dp))
            
            if (!isScanning) {
                Button(
                    onClick = { breathingService?.startRFScanner() },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("START CALIBRATION")
                }
            } else {
                Text(
                    "Please breathe following the pacer...",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}
