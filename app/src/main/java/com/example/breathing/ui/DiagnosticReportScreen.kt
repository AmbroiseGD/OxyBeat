package com.example.breathing.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.logic.BreathingGrader
import com.example.breathing.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticReportScreen(
    report: BreathingGrader.DiagnosticReport,
    onDone: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Baseline Audit Report") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OxyDeepSlate, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OxyDeepSlate)
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "YOUR RESPIRATORY PROFILE",
                style = MaterialTheme.typography.labelSmall,
                color = OxyOxygenCyan,
                letterSpacing = 2.sp
            )
            
            Spacer(Modifier.height(32.dp))
            
            // Hero Metric: Respiratory Age
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("RESPIRATORY AGE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                    Text("${report.respiratoryAge}", fontSize = 72.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("YEARS OLD", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OxyOxygenCyan)
                    
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(Modifier.height(16.dp))
                    
                    Text(
                        "Based on your HRV responsiveness during guided pacing.",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            // Detail Metrics
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetricDetailCard(
                    label = "OXY SCORE",
                    value = "${report.baselineOxyScore}",
                    desc = "Overall Baseline",
                    modifier = Modifier.weight(1f)
                )
                MetricDetailCard(
                    label = "COHERENCE",
                    value = "${report.coherenceScore}%",
                    desc = "Cardiac Sync",
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(Modifier.height(24.dp))
            
            // Breathing Type
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = OxyPulseEmerald)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("BREATHING TYPE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                        Text(report.breathingType.label, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            // Training Focus
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = OxyBioViolet.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("TRAINING FOCUS", style = MaterialTheme.typography.labelSmall, color = OxyBioViolet)
                    Text(report.trainingFocus, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            
            Spacer(Modifier.height(48.dp))
            
            Button(
                onClick = {}, 
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("SHARE BASELINE CARD")
            }
            
            Spacer(Modifier.height(16.dp))
            
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("FINISH AUDIT")
            }
        }
    }
}

@Composable
fun MetricDetailCard(label: String, value: String, desc: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.3f), fontSize = 10.sp)
        }
    }
}
