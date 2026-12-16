package com.example.breathing.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import java.text.DateFormat
import java.util.Date
import com.example.breathing.R
import com.example.breathing.data.SessionDao
import com.example.breathing.data.SessionEntity
import com.example.breathing.logic.BreathingGrader
import com.example.breathing.logic.QuestManager
import com.example.breathing.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionSummaryScreen(
    sessionId: Long,
    sessionDao: SessionDao,
    questManager: QuestManager,
    onDone: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val session by produceState<SessionEntity?>(initialValue = null) {
        value = sessionDao.getSessionById(sessionId)
    }
    
    val completedQuests = remember { mutableStateListOf<com.example.breathing.data.QuestEntity>() }
    
    LaunchedEffect(Unit) {
        questManager.completionEvents.collect { quest ->
            completedQuests.add(quest)
        }
    }

    completedQuests.forEach { quest ->
        AlertDialog(
            onDismissRequest = { completedQuests.remove(quest) },
            title = { Text("Quest Completed!") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = OxyPulseEmerald, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(quest.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(quest.description, textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { completedQuests.remove(quest) }) {
                    Text("AWESOME")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Session Summary") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OxyDeepSlate,
                    titleContentColor = Color.White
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (session == null) {
                CircularProgressIndicator(color = OxyOxygenCyan)
            } else {
                val s = session!!
                val formattedDate = remember(s.timestamp) {
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(s.timestamp))
                }
                
                Spacer(Modifier.height(32.dp))

                // Hero Logo (Working version)
                BreathingPulseLogo(modifier = Modifier.size(140.dp))
                
                Text(
                    "SESSION COMPLETE",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(top = 24.dp)
                )
                
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 8.dp)
                )
                
                Spacer(Modifier.height(32.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${s.sessionName ?: "BREATHING SESSION"} · ${formatTime(s.totalElapsed)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = OxyOxygenCyan
                        )
                        
                        Spacer(Modifier.height(24.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            MetricItem(
                                label = "OXY SCORE",
                                value = if (s.oxyScore != null) "${s.oxyScore}" else "LOGGED",
                                color = if (s.oxyScore != null) OxyOxygenCyan else Color.White.copy(alpha = 0.3f)
                            )
                            if (s.apneaContractions != null) {
                                MetricItem(
                                    label = "CONTRACTIONS",
                                    value = "${s.apneaContractions}",
                                    color = OxySolarAmber
                                )
                            } else {
                                MetricItem(
                                    label = "PRECISION",
                                    value = if (s.grade != null) "${s.grade}%" else "--",
                                    color = OxyPulseEmerald
                                )
                            }
                        }
                        
                        Spacer(Modifier.height(16.dp))
                        
                        // Data Sources Legend
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SourceIcon(label = "Pacer", active = s.grade != null)
                            SourceIcon(label = "Pulse", active = s.hrDropDelta != null)
                            SourceIcon(label = "HRV", active = s.hrvRmssd != null)
                        }

                        Spacer(Modifier.height(24.dp))
                        
                        Text(
                            "Pattern: ${"%.1f".format(s.inhale)}-${"%.1f".format(s.holdIn)}-${"%.1f".format(s.exhale)}-${"%.1f".format(s.holdOut)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )

                        s.musicCredits?.let {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = OxyOxygenCyan.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (s.hrDropDelta != null || s.vagalTone != null) {
                            Spacer(Modifier.height(32.dp))
                            val recoveryIndex = remember(s.hrvRmssd, s.hrDropDelta) {
                                BreathingGrader.calculateRecoveryIndex(s.hrvRmssd, s.hrDropDelta)
                            }
                            
                            RecoveryGauge(recoveryIndex)
                            
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "STRESS RECOVERY INDEX",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.5f),
                                letterSpacing = 2.sp
                            )
                        }

                        if (s.vagalTone != null) {
                            Spacer(Modifier.height(24.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            Spacer(Modifier.height(16.dp))
                            
                            Text("BIOMETRIC RESPONSE", style = MaterialTheme.typography.labelSmall, color = OxyOxygenCyan)
                            Spacer(Modifier.height(8.dp))
                            
                            val recoveryLabel = when {
                                s.vagalTone!! > 4.2 -> "Deep Recovery"
                                s.vagalTone!! > 3.8 -> "Active Unwinding"
                                else -> "Steady Focus"
                            }
                            
                            Text(
                                text = recoveryLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Vagal Tone Index: ${"%.2f".format(s.vagalTone)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
                
                Spacer(Modifier.height(48.dp))
                
                Button(
                    onClick = { com.example.breathing.logic.SharingUtils.shareSession(context, s) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("SHARE TO INSTAGRAM")
                }
                
                Spacer(Modifier.height(16.dp))
                
                Button(
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("DONE")
                }
            }
        }
    }
}

@Composable
fun RecoveryGauge(score: Int) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Color.White.copy(alpha = 0.1f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = if (score > 80) OxyPulseEmerald else if (score > 50) OxyOxygenCyan else OxySolarAmber,
                startAngle = 135f,
                sweepAngle = (score / 100f) * 270f,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$score",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
    }
}

@Composable
fun SourceIcon(label: String, active: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    if (active) OxyPulseEmerald else Color.White.copy(alpha = 0.2f),
                    androidx.compose.foundation.shape.CircleShape
                )
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color.White else Color.White.copy(alpha = 0.3f),
            fontSize = 9.sp
        )
    }
}

@Composable
fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
    }
}
