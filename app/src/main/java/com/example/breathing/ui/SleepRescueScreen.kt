package com.example.breathing.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.breathing.service.BreathingService

@Composable
fun SleepRescueScreen(
    service: BreathingService,
    onBack: () -> Unit
) {
    val phase by service.phase.collectAsState()
    val ticksLeft by service.ticksLeft.collectAsState()
    val isActive by service.isSleepRescueActive.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            service.startSleepRescueSession(floatArrayOf(4f, 7f, 8f, 0f), 0)
        }
    }

    // Dark mode colors
    val bgColor = Color(0xFF020617) // Slate 950
    val accentColor = Color(0xFF38BDF8) // Cyan

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Sleep Rescue",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(60.dp))

            // Large Circular Pacer (Simple)
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = 1f,
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White.copy(alpha = 0.1f),
                    strokeWidth = 8.dp
                )
                CircularProgressIndicator(
                    progress = { if (isActive) (ticksLeft / 8f).coerceIn(0f, 1f) else 0f }, // Max phase in 4-7-8 is 8s
                    modifier = Modifier.fillMaxSize(),
                    color = accentColor,
                    strokeWidth = 8.dp
                )
                Text(
                    text = if (isActive) phase.label else "Ready",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(60.dp))

            if (!isActive) {
                Button(
                    onClick = { 
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
                                service.startSleepRescueSession(floatArrayOf(4f, 7f, 8f, 0f), 0)
                            } else {
                                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                            }
                        } else {
                            // Below Q, permission is granted at install time
                            service.startSleepRescueSession(floatArrayOf(4f, 7f, 8f, 0f), 0)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("Start 4-7-8 Relax", color = Color.Black)
                }
            } else {
                Text(
                    text = "Sleep detection active.\nAudio will fade automatically.",
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 14.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                OutlinedButton(
                    onClick = { service.stopSession() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Text("Stop Session")
                }
            }
        }
    }
}
