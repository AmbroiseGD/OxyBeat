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
import com.example.breathing.BreathPhase
import com.example.breathing.data.PreferenceManager
import com.example.breathing.ui.theme.OxyDeepSlate
import com.example.breathing.ui.theme.OxyOxygenCyan
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HapticProfileScreen(
    preferenceManager: PreferenceManager,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    
    val inhaleStyle by preferenceManager.hapticInhaleStyle.collectAsState(initial = 0)
    val holdStyle by preferenceManager.hapticHoldStyle.collectAsState(initial = 0)
    val exhaleStyle by preferenceManager.hapticExhaleStyle.collectAsState(initial = 0)
    val intensity by preferenceManager.hapticIntensity.collectAsState(initial = 1.0f)
    
    val styles = listOf("Default", "Crescendo", "Wave", "Ticks")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Haptic Profile") },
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
                "PER-PHASE TACTILE SETTINGS",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Spacer(Modifier.height(24.dp))
            
            HapticPhaseItem(
                label = "Inhale Phase",
                currentStyle = inhaleStyle,
                options = styles,
                onStyleSelected = { scope.launch { preferenceManager.saveHapticProfile(it, holdStyle, exhaleStyle, intensity) } }
            )
            
            HapticPhaseItem(
                label = "Hold Phase",
                currentStyle = holdStyle,
                options = styles,
                onStyleSelected = { scope.launch { preferenceManager.saveHapticProfile(inhaleStyle, it, exhaleStyle, intensity) } }
            )
            
            HapticPhaseItem(
                label = "Exhale Phase",
                currentStyle = exhaleStyle,
                options = styles,
                onStyleSelected = { scope.launch { preferenceManager.saveHapticProfile(inhaleStyle, holdStyle, it, intensity) } }
            )
            
            Spacer(Modifier.height(32.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(Modifier.height(32.dp))
            
            Text(
                "VIBRATION INTENSITY",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Slider(
                value = intensity,
                onValueChange = { scope.launch { preferenceManager.saveHapticProfile(inhaleStyle, holdStyle, exhaleStyle, it) } },
                valueRange = 0f..1f,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}

@Composable
fun HapticPhaseItem(
    label: String,
    currentStyle: Int,
    options: List<String>,
    onStyleSelected: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { index, name ->
                FilterChip(
                    selected = currentStyle == index,
                    onClick = { onStyleSelected(index) },
                    label = { Text(name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OxyOxygenCyan,
                        selectedLabelColor = OxyDeepSlate
                    )
                )
            }
        }
    }
}
