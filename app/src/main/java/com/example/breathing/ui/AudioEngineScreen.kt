package com.example.breathing.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.breathing.data.PreferenceManager
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.theme.OxyDeepSlate
import com.example.breathing.ui.theme.OxyOxygenCyan
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AudioEngineScreen(
    preferenceManager: PreferenceManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Service Connection for previews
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        onDispose {
            context.unbindService(connection)
        }
    }
    
    val pacerStyle by preferenceManager.pacerStyle.collectAsState(initial = 0)
    val pacerVolume by preferenceManager.pacerVolume.collectAsState(initial = 1.0f)
    val backgroundVolume by preferenceManager.backgroundVolume.collectAsState(initial = 0.5f)
    val beatFollowerEnabled by preferenceManager.beatFollowerEnabled.collectAsState(initial = false)
    
    val styles = listOf("Woodblock", "Soft Synth", "Ocean Wave")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audio Engine") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "PACER BEAT OVERLAY STYLE",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Spacer(Modifier.height(16.dp))
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                styles.forEachIndexed { index, label ->
                    FilterChip(
                        selected = pacerStyle == index,
                        onClick = { 
                            scope.launch { 
                                preferenceManager.saveAudioEngineSettings(index, pacerVolume) 
                                // Immediate feedback
                                breathingService?.playSamplePacer()
                            } 
                        },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OxyOxygenCyan,
                            selectedLabelColor = OxyDeepSlate
                        )
                    )
                }
            }
            
            Spacer(Modifier.height(32.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(Modifier.height(32.dp))
            
            Text(
                "PACER OVERLAY VOLUME",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Slider(
                value = pacerVolume,
                onValueChange = { 
                    scope.launch { 
                        preferenceManager.saveAudioEngineSettings(pacerStyle, it) 
                        // Beep for feedback
                        breathingService?.playSamplePacer()
                    } 
                },
                valueRange = 0f..1f,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            Spacer(Modifier.height(32.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(Modifier.height(32.dp))

            Text(
                "AMBIENCE BACKGROUND VOLUME",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.7f)
            )

            Slider(
                value = backgroundVolume,
                onValueChange = { scope.launch { preferenceManager.saveBackgroundVolume(it) } },
                valueRange = 0f..1f,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            
            Spacer(Modifier.height(32.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(Modifier.height(32.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "BIOFEEDBACK HR BEAT FOLLOWER",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OxyOxygenCyan
                            )
                            Text(
                                "Automatically slows pacer beat as your heart rate drops.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        Switch(
                            checked = beatFollowerEnabled,
                            onCheckedChange = { scope.launch { preferenceManager.saveBeatFollowerEnabled(it) } }
                        )
                    }
                }
            }
        }
    }
}
