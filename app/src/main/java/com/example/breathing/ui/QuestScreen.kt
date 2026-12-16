package com.example.breathing.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.data.QuestDao
import com.example.breathing.data.QuestWithProgress
import com.example.breathing.ui.theme.*
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestScreen(
    questDao: QuestDao,
    onBack: () -> Unit
) {
    val questsWithProgress by questDao.getQuestsWithProgress().collectAsState(initial = emptyList())
    
    val categories = listOf("BEGINNER", "MASTERY", "BIOMETRIC")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resilience Quests") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(OxyDeepSlate)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            categories.forEach { category ->
                val categoryQuests = questsWithProgress.filter { it.quest.category == category }
                if (categoryQuests.isNotEmpty()) {
                    item {
                        SectionHeader(category)
                    }
                    items(categoryQuests) { item ->
                        QuestCard(item)
                    }
                }
            }
            
            val trophies = questsWithProgress.filter { it.progress?.isCompleted == true }
            if (trophies.isNotEmpty()) {
                item {
                    SectionHeader("TROPHY ROOM")
                }
                item {
                    TrophyGrid(trophies)
                }
            }
            
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun QuestCard(item: QuestWithProgress) {
    val quest = item.quest
    val progress = item.progress
    val current = progress?.currentValue ?: 0f
    val target = quest.targetValue
    val fraction = (current / target).coerceIn(0f, 1f)
    
    val animatedProgress by animateFloatAsState(targetValue = fraction, label = "QuestProgress")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = MaterialTheme.shapes.small,
                    color = if (progress?.isCompleted == true) OxyPulseEmerald.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (progress?.isCompleted == true) Icons.Default.EmojiEvents else Icons.Default.Star,
                            contentDescription = null,
                            tint = if (progress?.isCompleted == true) OxyPulseEmerald else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(quest.title, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(quest.description, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(MaterialTheme.shapes.extraLarge),
                    color = if (progress?.isCompleted == true) OxyPulseEmerald else OxyOxygenCyan,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = if (progress?.isCompleted == true) "DONE" else "${(fraction * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (progress?.isCompleted == true) OxyPulseEmerald else OxyOxygenCyan
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrophyGrid(trophies: List<QuestWithProgress>) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        trophies.forEach { item ->
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(OxyPulseEmerald.copy(alpha = 0.1f), shape = MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = item.quest.title, tint = OxyPulseEmerald, modifier = Modifier.size(32.dp))
            }
        }
    }
}
