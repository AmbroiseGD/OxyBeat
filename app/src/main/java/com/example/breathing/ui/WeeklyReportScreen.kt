package com.example.breathing.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.data.InsightDao
import com.example.breathing.data.WeeklyReportEntity
import com.example.breathing.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyReportScreen(
    insightDao: InsightDao,
    onBack: () -> Unit
) {
    val report by produceState<WeeklyReportEntity?>(initialValue = null) {
        value = insightDao.getLatestReport()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weekly Insight") },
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (report == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No report available yet. Keep practicing!", color = Color.White.copy(alpha = 0.5f))
                }
            } else {
                val r = report!!
                Text("WEEK ${r.weekNumber}, ${r.year}", style = MaterialTheme.typography.labelSmall, color = OxyOxygenCyan, letterSpacing = 2.sp)
                
                Spacer(Modifier.height(32.dp))

                ComparisonCard(
                    title = "PRACTICE VOLUME",
                    value = "${r.totalMinutes} min",
                    change = r.minutesChange,
                    color = OxyOxygenCyan
                )

                Spacer(Modifier.height(16.dp))

                ComparisonCard(
                    title = "AVG OXY SCORE",
                    value = "${r.avgOxyScore}",
                    change = r.oxyScoreChange,
                    color = OxyPulseEmerald
                )

                Spacer(Modifier.height(16.dp))

                ComparisonCard(
                    title = "VAGAL POWER",
                    value = "%.2f".format(r.avgVagalTone),
                    change = r.vagalChange,
                    isAbsolute = true,
                    color = OxyBioViolet
                )

                Spacer(Modifier.height(32.dp))

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("MOST USED PATTERN", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                        Text(r.topPattern, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Total Sessions: ${r.sessionCount}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun ComparisonCard(title: String, value: String, change: Float, isAbsolute: Boolean = false, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                Text(value, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
            
            Column(horizontalAlignment = Alignment.End) {
                val isPositive = change > 0
                val sign = if (isPositive) "+" else ""
                val text = if (isAbsolute) "$sign%.2f".format(change) else "$sign${(change * 100).toInt()}%"
                
                Text(
                    text = text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPositive) OxyPulseEmerald else if (change < 0) Color.Red else Color.Gray
                )
                Text("vs last week", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.3f))
            }
        }
    }
}
