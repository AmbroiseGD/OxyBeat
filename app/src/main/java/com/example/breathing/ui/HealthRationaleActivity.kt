package com.example.breathing.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.ui.theme.OxyDeepSlate
import com.example.breathing.ui.theme.OxyOxygenCyan

class HealthRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = OxyDeepSlate) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = OxyOxygenCyan
                    )
                    
                    Spacer(Modifier.height(24.dp))
                    
                    Text(
                        "Privacy & Health",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(Modifier.height(16.dp))
                    
                    Text(
                        "OxyBeat uses your heart rate and activity data from Health Connect to provide personalized stress detection and sync your breathing sessions with your fitness history.",
                        textAlign = TextAlign.Center,
                        color = Color.White.copy(alpha = 0.7f),
                        lineHeight = 24.sp
                    )
                    
                    Spacer(Modifier.height(48.dp))
                    
                    Button(
                        onClick = { finish() },
                        colors = ButtonDefaults.buttonColors(containerColor = OxyOxygenCyan, contentColor = OxyDeepSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continue", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
