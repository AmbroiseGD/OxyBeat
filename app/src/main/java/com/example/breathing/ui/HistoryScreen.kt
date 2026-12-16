package com.example.breathing.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.R
import com.example.breathing.data.PreferenceManager
import com.example.breathing.data.SessionDao
import com.example.breathing.data.SessionEntity
import com.example.breathing.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(sessionDao: SessionDao, preferenceManager: PreferenceManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessions by sessionDao.getAllSessions().collectAsState(initial = emptyList())

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            scope.launch {
                exportSessionsToCsv(context, uri, sessions)
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let {
            scope.launch {
                com.example.breathing.logic.PdfReportGenerator.generateHealthReport(context, uri, sessions)
                Toast.makeText(context, "PDF Report exported!", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.history_title)) },
                actions = {
                    IconButton(onClick = { exportLauncher.launch("oxybeat_history_${System.currentTimeMillis()}.csv") }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Export CSV")
                    }
                    IconButton(onClick = { pdfLauncher.launch("oxybeat_health_report_${System.currentTimeMillis()}.pdf") }) {
                        Icon(Icons.Default.Assessment, contentDescription = "Export PDF")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OxyDeepSlate,
                    titleContentColor = Color.White,
                    actionIconContentColor = OxyOxygenCyan
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OxyDeepSlate)
                .padding(padding)
        ) {
            if (sessions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.history_empty_state), color = Color.White.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        var visible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { visible = true }
                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn() + expandVertically()
                        ) {
                            AnalyticsSummary(sessions)
                        }
                    }
                    
                    item {
                        WeeklyActivityChart(sessions)
                    }
                    
                    item {
                        ConsistencyHeatmap(sessions)
                    }

                    item {
                        AutonomicHealthCard(sessions)
                    }
                    
                    item {
                        RecoveryTrendChart(sessions)
                    }

                    item {
                        HrDropTrendChart(sessions)
                    }

                    item {
                        Text(
                            stringResource(R.string.history_recent),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }

                    items(sessions) { session ->
                        HistoryItem(session)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsSummary(sessions: List<SessionEntity>) {
    val totalMinutes = sessions.sumOf { it.totalElapsed } / 60
    val avgScore = sessions.mapNotNull { it.oxyScore ?: it.grade }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
    
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricCard(
            label = "TOTAL PRACTICE",
            value = "$totalMinutes min",
            modifier = Modifier.weight(1f),
            color = OxyOxygenCyan
        )
        MetricCard(
            label = "AVG RESILIENCE",
            value = "$avgScore",
            modifier = Modifier.weight(1f),
            color = OxyPulseEmerald
        )
    }
}

@Composable
fun AutonomicHealthCard(sessions: List<SessionEntity>) {
    val rhrTrend = remember(sessions) {
        sessions.filter { it.restingHeartRate != null }
            .take(14)
            .map { it.restingHeartRate!!.toFloat() }
            .reversed()
    }

    if (rhrTrend.size < 2) return

    val startRhr = rhrTrend.first()
    val latestRhr = rhrTrend.last()
    val reduction = (startRhr - latestRhr).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = OxyOxygenCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("AUTONOMIC HEALTH", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.sp)
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("${latestRhr.toInt()} BPM", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("Latest Resting HR", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.4f))
                }
                
                if (reduction > 0) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("-$reduction BPM", fontSize = 24.sp, fontWeight = FontWeight.Black, color = OxyPulseEmerald)
                        Text("Overall Reduction", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.4f))
                    }
                }
            }
            
            Spacer(Modifier.height(16.dp))
            RhrTrendChart(rhrTrend)
        }
    }
}

@Composable
fun RhrTrendChart(data: List<Float>) {
    Box(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val min = (data.minOrNull() ?: 60f) - 5f
            val max = (data.maxOrNull() ?: 80f) + 5f
            val range = max - min
            val spacing = width / (data.size - 1)
            
            val path = Path().apply {
                data.forEachIndexed { index, value ->
                    val x = index * spacing
                    val y = height - ((value - min) / range * height)
                    if (index == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            
            drawPath(
                path = path,
                color = OxyOxygenCyan.copy(alpha = 0.4f),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.sp)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = color)
        }
    }
}

@Composable
fun WeeklyActivityChart(sessions: List<SessionEntity>) {
    val last7Days = remember(sessions) {
        val cal = Calendar.getInstance()
        val days = mutableListOf<Pair<Int, Int>>()
        repeat(7) {
            val d = cal.get(Calendar.DAY_OF_YEAR)
            val minutes = sessions.filter {
                val sessionCal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                sessionCal.get(Calendar.DAY_OF_YEAR) == d
            }.sumOf { it.totalElapsed } / 60
            days.add(cal.get(Calendar.DAY_OF_WEEK) to minutes)
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        days.reversed()
    }

    val maxMinutes = (last7Days.maxOfOrNull { it.second } ?: 1).coerceAtLeast(10)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("WEEKLY VOLUME", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.sp)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(100.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                last7Days.forEach { (day, minutes) ->
                    val heightFactor = minutes.toFloat() / maxMinutes
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .fillMaxHeight(heightFactor.coerceIn(0.05f, 1f))
                                .background(OxyOxygenCyan, shape = MaterialTheme.shapes.extraSmall)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            getDayName(day),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConsistencyHeatmap(sessions: List<SessionEntity>) {
    val currentMonth = Calendar.getInstance()
    val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val sessionDays = sessions.map {
        val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
        if (cal.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
            cal.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR)) {
            cal.get(Calendar.DAY_OF_MONTH)
        } else -1
    }.toSet()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("PRACTICE CONSISTENCY", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.sp)
            Spacer(Modifier.height(16.dp))
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(daysInMonth) { i ->
                    val day = i + 1
                    val hasPractice = sessionDays.contains(day)
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = if (hasPractice) OxyPulseEmerald else Color.White.copy(alpha = 0.1f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun RecoveryTrendChart(sessions: List<SessionEntity>) {
    val vagalTrend = remember(sessions) {
        sessions.filter { it.vagalTone != null }
            .take(14)
            .map { it.vagalTone!! }
            .reversed()
    }

    if (vagalTrend.size < 2) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("VAGAL TONE TREND", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.sp)
            Text("Autonomic balance (ln RMSSD)", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.3f))
            Spacer(Modifier.height(16.dp))
            
            Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val min = (vagalTrend.minOrNull() ?: 2f) * 0.9f
                    val max = (vagalTrend.maxOrNull() ?: 5f) * 1.1f
                    val range = max - min
                    val spacing = width / (vagalTrend.size - 1)
                    
                    val path = Path().apply {
                        vagalTrend.forEachIndexed { index, value ->
                            val x = index * spacing
                            val y = height - ((value - min) / range * height)
                            if (index == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    
                    drawPath(
                        path = path,
                        color = OxyBioViolet,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
fun HrDropTrendChart(sessions: List<SessionEntity>) {
    val drops = remember(sessions) {
        sessions.filter { it.hrDropDelta != null }
            .take(14)
            .map { it.hrDropDelta!!.toFloat() }
            .reversed()
    }

    if (drops.size < 2) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("HR DROP RESPONSE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.sp)
            Spacer(Modifier.height(16.dp))
            
            Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val max = (drops.maxOrNull() ?: 10f).coerceAtLeast(15f)
                    val spacing = width / (drops.size - 1)
                    
                    val path = Path().apply {
                        drops.forEachIndexed { index, drop ->
                            val x = index * spacing
                            val y = height - (drop / max * height)
                            if (index == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    
                    drawPath(
                        path = path,
                        color = OxyOxygenCyan,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }
        }
    }
}

private suspend fun exportSessionsToCsv(context: android.content.Context, uri: Uri, sessions: List<SessionEntity>) {
    withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                val writer = outputStream.bufferedWriter()
                writer.write("Date,Pattern,Duration(s),OxyScore,HR Drop\n")
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                sessions.forEach { session ->
                    val date = sdf.format(Date(session.timestamp))
                    val pattern = "${session.inhale}-${session.holdIn}-${session.exhale}-${session.holdOut}"
                    val hrDrop = session.hrDropDelta ?: ""
                    writer.write("$date,$pattern,${session.totalElapsed},${session.oxyScore ?: session.grade ?: ""},$hrDrop\n")
                }
                writer.flush()
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "History exported successfully!", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

private fun getDayName(dayOfWeek: Int): String {
    return when(dayOfWeek) {
        Calendar.MONDAY -> "M"
        Calendar.TUESDAY -> "T"
        Calendar.WEDNESDAY -> "W"
        Calendar.THURSDAY -> "T"
        Calendar.FRIDAY -> "F"
        Calendar.SATURDAY -> "S"
        Calendar.SUNDAY -> "S"
        else -> ""
    }
}
