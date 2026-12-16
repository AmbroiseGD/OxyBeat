package com.example.breathing.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.BreathPhase
import com.example.breathing.R
import com.example.breathing.logic.BreathingGrader
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RespiratoryDiagnosticScreen(
    onReportReady: (BreathingGrader.DiagnosticReport) -> Unit,
    onBack: () -> Unit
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
        val intent = Intent(context, BreathingService::class.java)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        onDispose { context.unbindService(connection) }
    }

    val diagnosticPhase by (breathingService?.diagnosticPhase?.collectAsState() ?: remember { mutableStateOf(0) })
    val ticksLeft by (breathingService?.ticksLeft?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    val servicePhase by (breathingService?.phase?.collectAsState() ?: remember { mutableStateOf(BreathPhase.INHALE) })
    val diagnosticReport by (breathingService?.diagnosticReport?.collectAsState() ?: remember { mutableStateOf(null) })

    LaunchedEffect(diagnosticReport) {
        diagnosticReport?.let { onReportReady(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Respiratory Audit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OxyDeepSlate, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OxyDeepSlate)
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (diagnosticPhase == 0) {
                DiagnosticIntro {
                    breathingService?.startDiagnosticSession()
                }
            } else {
                DiagnosticActiveUI(diagnosticPhase, ticksLeft, servicePhase)
            }
        }
    }
}

@Composable
fun DiagnosticIntro(onStart: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BreathingPulseLogo(modifier = Modifier.size(140.dp))
        Spacer(Modifier.height(32.dp))
        Text(
            "HOW DO YOU BREATHE?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "This 3-minute audit will measure your respiratory efficiency and autonomic resilience.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = Color.White.copy(alpha = 0.7f)
        )
        
        Spacer(Modifier.height(48.dp))
        
        Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = OxyOxygenCyan)
                    Spacer(Modifier.width(12.dp))
                    Text("Preparation", fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.height(8.dp))
                Text("• Sit comfortably or lie down.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                Text("• Place phone on your lower chest.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                Text("• Wear your Watch if available.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
            }
        }
        
        Spacer(Modifier.weight(1f))
        
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OxyOxygenCyan)
        ) {
            Text("BEGIN AUDIT", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DiagnosticActiveUI(phase: Int, ticks: Float, pacerPhase: BreathPhase) {
    val phaseTitle = when(phase) {
        1 -> "Natural Baseline"
        2 -> "Guided Response"
        3 -> "Recovery Speed"
        else -> ""
    }
    
    val phaseDesc = when(phase) {
        1 -> "Breathe naturally. We are measuring your resting rhythm."
        2 -> "Follow the pacer precisely. Testing HRV flexibility."
        3 -> "Relax completely. Measuring vagal recovery."
        else -> ""
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "PHASE $phase/3",
            style = MaterialTheme.typography.labelSmall,
            color = OxyOxygenCyan,
            letterSpacing = 2.sp
        )
        Text(
            text = phaseTitle.uppercase(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        
        Spacer(Modifier.height(16.dp))
        
        Text(
            text = phaseDesc,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.6f)
        )

        Spacer(Modifier.height(64.dp))
        
        if (phase == 2) {
            // Show Pacer UI
            Text(pacerPhase.label.uppercase(), color = OxyPulseEmerald, fontWeight = FontWeight.Bold)
            Text("%.1f".format(ticks), fontSize = 64.sp, fontWeight = FontWeight.Black, color = Color.White)
        } else {
            // Show Timer Only
            Text("TIME REMAINING", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.3f))
            Text("${ticks.toInt()}s", fontSize = 64.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
        
        Spacer(Modifier.weight(1f))
        
        LinearProgressIndicator(
            progress = { (phase - 1 + (1f - ticks/60f)) / 3f },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(androidx.compose.foundation.shape.CircleShape),
            color = OxyPulseEmerald,
            trackColor = Color.White.copy(alpha = 0.1f)
        )
    }
}
