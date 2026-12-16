package com.example.breathing.ui

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import com.example.breathing.R
import com.example.breathing.DndManager
import com.example.breathing.data.PreferenceManager
import com.example.breathing.data.SessionDao
import com.example.breathing.data.SessionEntity
import com.example.breathing.data.PresetDao
import com.example.breathing.logic.MentorIntelligence
import com.example.breathing.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    preferenceManager: PreferenceManager,
    sessionDao: SessionDao,
    presetDao: PresetDao,
    questDao: com.example.breathing.data.QuestDao,
    insightDao: com.example.breathing.data.InsightDao,
    onStartSession: (Boolean, String?, String?) -> Unit,
    onNavigateToSettings: () -> Unit,
    onStartRFScanner: () -> Unit,
    onNavigateToApnea: () -> Unit,
    onNavigateToSleep: () -> Unit,
    onNavigateToPresetEditor: (Long) -> Unit,
    onNavigateToQuests: () -> Unit,
    onNavigateToDiagnostic: () -> Unit,
    onNavigateToZenLamp: () -> Unit,
    onNavigateToWeeklyReport: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val sessions by sessionDao.getAllSessions().collectAsState(initial = emptyList())
    val presets by presetDao.getAllPresets().collectAsState(initial = emptyList())
    val streakRecord by questDao.getStreakRecord().collectAsState(initial = null)
    val streak = streakRecord?.currentStreak ?: remember(sessions) { calculateStreak(sessions) }
    
    val questsWithProgress by questDao.getQuestsWithProgress().collectAsState(initial = emptyList())
    val nearestQuest = remember(questsWithProgress) {
        questsWithProgress
            .filter { it.progress?.isCompleted != true }
            .maxByOrNull { (it.progress?.currentValue ?: 0f) / it.quest.targetValue }
    }

    val prefSelectedSessionSeconds by preferenceManager.selectedSessionSeconds.collectAsState(initial = 300)
    val showPanicButton by preferenceManager.showPanicButton.collectAsState(initial = true)
    val userName by preferenceManager.userName.collectAsState(initial = "")
    
    val latestReports by insightDao.getAllReports().collectAsState(initial = emptyList())
    val rank = remember(sessions) { MentorIntelligence.getResilienceRank(sessions) }

    var hasDndAccess by remember { mutableStateOf(DndManager.hasPolicyAccess(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var showDndGuidance by remember { mutableStateOf(false) }

    if (showDndGuidance) {
        DndGuidanceDialog(onDismiss = { showDndGuidance = false }) {
            showDndGuidance = false
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasDndAccess = DndManager.hasPolicyAccess(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Badge(
                containerColor = if (hasDndAccess) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.clickable { if (!hasDndAccess) showDndGuidance = true else Toast.makeText(context, context.getString(R.string.dashboard_focus_mode_ready), Toast.LENGTH_SHORT).show() }
            ) {
                Text(
                    if (hasDndAccess) stringResource(R.string.dashboard_dnd_ready) else stringResource(R.string.dashboard_dnd_access_required),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            
            IconButton(onClick = onNavigateToSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White.copy(alpha = 0.5f))
            }
        }

        Spacer(Modifier.height(16.dp))
        
        // Hero Section
        BreathingPulseLogo(modifier = Modifier.size(120.dp))
        
        Text(
            text = if (userName.isNotBlank()) userName.trim().uppercase() else stringResource(R.string.dashboard_breather), 
            style = MaterialTheme.typography.headlineLarge, 
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            color = Color.White
        )
        
        Text(
            text = rank.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = OxyOxygenCyan,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Text(
            text = if (sessions.isEmpty()) stringResource(R.string.dashboard_welcome).uppercase() else stringResource(R.string.dashboard_welcome_back).uppercase(), 
            style = MaterialTheme.typography.labelLarge, 
            color = Color.White.copy(alpha = 0.5f),
            letterSpacing = 4.sp
        )
        
        Spacer(Modifier.height(24.dp))
        
        // BIOMETRIC READINESS CARD
        val dailyOxyScore = remember(sessions) { MentorIntelligence.calculateDailyOxyScore(sessions) }
        val vagalTrend = remember(sessions) { sessions.filter { it.vagalTone != null }.take(7).map { it.vagalTone!! }.reversed() }

        if (latestReports.isNotEmpty()) {
            val lastReport = latestReports.first()
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).clickable { onNavigateToWeeklyReport() },
                colors = CardDefaults.cardColors(containerColor = OxyPulseEmerald.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = OxyPulseEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    val improvement = if (lastReport.oxyScoreChange > 0) "up ${(lastReport.oxyScoreChange * 100).toInt()}%" else "steady"
                    Text(
                        text = "Weekly Insight: Resilience is $improvement. Tap to view report.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OxyPulseEmerald
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable { onNavigateToQuests() },
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("RESILIENCE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 2.sp)
                    Text(
                        text = if (dailyOxyScore > 0) "$dailyOxyScore" else "--",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = when {
                            dailyOxyScore >= 90 -> "PEAK FLOW"
                            dailyOxyScore >= 70 -> "STEADY"
                            dailyOxyScore > 0 -> "RECOVERING"
                            else -> "NO DATA"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            dailyOxyScore >= 90 -> OxyPulseEmerald
                            dailyOxyScore >= 70 -> OxyOxygenCyan
                            else -> OxySolarAmber
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                
                if (vagalTrend.size >= 2) {
                    Box(modifier = Modifier.size(width = 80.dp, height = 40.dp)) {
                        Sparkline(vagalTrend, color = OxyBioViolet)
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ResilienceGrid(sessions)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(14.dp))
                        Text("$streak", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    }
                    
                    val freezes = streakRecord?.freezesAvailable ?: 0
                    TextButton(
                        onClick = {
                            if (freezes > 0) {
                                scope.launch {
                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                    val today = sdf.format(Date())
                                    questDao.updateStreakRecord(streakRecord!!.copy(
                                        freezesAvailable = freezes - 1,
                                        lastFreezeDate = today
                                    ))
                                    Toast.makeText(context, "Streak Frozen! ❄️", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "No freezes available.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(24.dp)
                    ) {
                        Icon(Icons.Default.AcUnit, contentDescription = null, modifier = Modifier.size(12.dp), tint = OxyOxygenCyan)
                        Spacer(Modifier.width(4.dp))
                        Text("FREEZE ($freezes)", fontSize = 9.sp, color = OxyOxygenCyan)
                    }
                }
            }
        }

        if (showPanicButton) {
            Spacer(Modifier.height(16.dp))
            OxyButton(
                onClick = { onStartSession(true, "4,4,4,4", context.getString(R.string.dashboard_panic_button)) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                containerColor = Color.Red
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.dashboard_panic_button), color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        nearestQuest?.let { item ->
            val progress = (item.progress?.currentValue ?: 0f) / item.quest.targetValue
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onNavigateToQuests() },
                colors = CardDefaults.cardColors(containerColor = OxyBioViolet.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = OxyBioViolet, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Next: ${item.quest.title} (${(progress * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = OxyBioViolet
                    )
                }
            }
        }

        // Mentor Section
        val recommendation = remember(sessions) { MentorIntelligence.getDailyRecommendation(sessions) }
        
        SectionHeader("FOR YOU")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            onClick = {
                if (recommendation is MentorIntelligence.Recommendation.Growth) {
                    onNavigateToApnea()
                } else {
                    onStartSession(false, recommendation.pattern, recommendation.name)
                }
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(recommendation.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(recommendation.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = recommendation.reasoning,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                )
            }
        }

        SectionHeader("PRACTICE")
        
        // 1. Default Session (From Settings)
        var defaultDuration by remember { mutableIntStateOf(300) }
        LaunchedEffect(prefSelectedSessionSeconds) { defaultDuration = prefSelectedSessionSeconds }

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), modifier = Modifier.size(48.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Adjust, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.dashboard_default_session), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.dashboard_default_description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { onStartSession(false, null, null) }) {
                        Text("START")
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White.copy(alpha = 0.5f))
                    Spacer(Modifier.width(8.dp))
                    Text("Duration: ${defaultDuration / 60} min", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    Spacer(Modifier.weight(1f))
                }
                Slider(
                    value = defaultDuration.toFloat(),
                    onValueChange = { 
                        defaultDuration = it.toInt()
                        scope.launch { preferenceManager.saveSelectedSessionSeconds(defaultDuration) }
                    },
                    valueRange = 60f..1800f,
                    steps = 28,
                    colors = SliderDefaults.colors(thumbColor = OxyOxygenCyan, activeTrackColor = OxyOxygenCyan)
                )
            }
        }

        // 2. Standard Presets
        PatternCard(
            title = stringResource(R.string.shortcut_box_breathing),
            description = "4-4-4-4 · Balanced focus",
            icon = Icons.Default.Square,
            onClick = { onStartSession(false, "4,4,4,4", context.getString(R.string.shortcut_box_breathing)) }
        )
        
        PatternCard(
            title = "Cardiac Coherence",
            description = "5.5-5.5 · Autonomic balance",
            icon = Icons.Default.Favorite,
            onClick = { onStartSession(false, "5.5,0,5.5,0", "Cardiac Coherence") }
        )

        // 3. Custom Presets
        DividerSection(stringResource(R.string.dashboard_custom_presets))
        presets.forEach { preset ->
            PatternCard(
                title = preset.name,
                description = "${preset.inhale}-${preset.holdIn}-${preset.exhale}-${preset.holdOut} · ${preset.durationSeconds/60}m",
                icon = Icons.Default.Bookmark,
                onLongClick = { onNavigateToPresetEditor(preset.id) },
                onClick = { onStartSession(false, "${preset.inhale},${preset.holdIn},${preset.exhale},${preset.holdOut}", preset.name) }
            )
        }
        Button(
            onClick = { onNavigateToPresetEditor(0L) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f), contentColor = OxyOxygenCyan)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.dashboard_create_new))
        }

        SectionHeader("BIO-LAB")
        
        PatternCard(
            title = "Respiratory Audit",
            description = "Find your baseline & Respiratory Age",
            icon = Icons.Default.MonitorHeart,
            onClick = onNavigateToDiagnostic
        )

        PatternCard(
            title = "CO2 Tolerance",
            description = "Apnea Tables · PB: 2m 15s",
            icon = Icons.Default.Timer,
            onClick = onNavigateToApnea
        )
        
        PatternCard(
            title = "Sleep Rescue",
            description = "Relax till Sleep · Auto-stop",
            icon = Icons.Default.NightsStay,
            onClick = onNavigateToSleep
        )

        PatternCard(
            title = "Bedside Mode (The Zen Lamp)",
            description = "Landscape sleep companion for your nightstand.",
            icon = Icons.Default.Lightbulb,
            onClick = onNavigateToZenLamp
        )

        Spacer(Modifier.height(32.dp))
        
        Button(
            onClick = onStartRFScanner,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("🧘", fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.dashboard_resonance_btn))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResilienceGrid(sessions: List<SessionEntity>) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val last30Days = remember(sessions) {
        val cal = Calendar.getInstance()
        val days = mutableListOf<Boolean>()
        val practicedDates = sessions.map { sdf.format(Date(it.timestamp)) }.toSet()
        
        repeat(30) {
            days.add(practicedDates.contains(sdf.format(cal.time)))
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        days.reversed()
    }

    FlowRow(
        modifier = Modifier.width(80.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        maxItemsInEachRow = 6
    ) {
        last30Days.forEach { hasPractice ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = if (hasPractice) OxyPulseEmerald else Color.White.copy(alpha = 0.1f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}

@Composable
fun Sparkline(data: List<Float>, color: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val min = data.minOrNull() ?: 0f
        val max = data.maxOrNull() ?: 1f
        val range = (max - min).coerceAtLeast(0.1f)
        val spacing = width / (data.size - 1)

        val path = Path().apply {
            data.forEachIndexed { index, value ->
                val x = index * spacing
                val y = height - ((value - min) / range * height)
                if (index == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        drawPath(path, color, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun DividerSection(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 16.dp)) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.1f))
        Text(label, modifier = Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.3f))
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.1f))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PatternCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .let { if (onLongClick != null) it.combinedClickable(onClick = onClick, onLongClick = onLongClick) else it.clickable(onClick = onClick) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun StreakSurface(streak: Int) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Surface(
        shape = MaterialTheme.shapes.medium, 
        color = MaterialTheme.colorScheme.surfaceVariant, 
        modifier = Modifier
            .padding(vertical = 16.dp)
            .clickable { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress) }
    ) {
        Row(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFF9800))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.dashboard_streak_days, streak), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DndGuidanceDialog(onDismiss: () -> Unit, onGo: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enable Focus Mode") },
        text = { Text("To silence notifications during your practice, you need to grant 'Do Not Disturb Access'.\n\nOn the next screen, find 'OxyBeat' in the list and set it to 'Allowed'.") },
        confirmButton = { Button(onClick = onGo) { Text("Go to Settings") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun calculateStreak(sessions: List<SessionEntity>): Int {
    if (sessions.isEmpty()) return 0
    val calendar = Calendar.getInstance()
    val today = calendar.get(Calendar.DAY_OF_YEAR)
    val year = calendar.get(Calendar.YEAR)
    val uniqueDays = sessions.map {
        calendar.timeInMillis = it.timestamp
        calendar.get(Calendar.YEAR) to calendar.get(Calendar.DAY_OF_YEAR)
    }.distinct()
    if (uniqueDays.isEmpty()) return 0
    val (latestYear, latestDay) = uniqueDays.first()
    if (latestYear < year || (latestYear == year && latestDay < today - 1)) return 0
    var streak = 1
    for (i in 1 until uniqueDays.size) {
        val (prevYear, prevDay) = uniqueDays[i-1]
        val (currYear, currDay) = uniqueDays[i]
        if (prevYear == currYear && prevDay == currDay + 1) streak++
        else if (prevYear == currYear + 1 && prevDay == 1 && isLastDayOfYear(currDay, currYear)) streak++
        else break
    }
    return streak
}

private fun isLastDayOfYear(day: Int, year: Int): Boolean {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, Calendar.DECEMBER)
    cal.set(Calendar.DAY_OF_MONTH, 31)
    return day == cal.get(Calendar.DAY_OF_YEAR)
}
