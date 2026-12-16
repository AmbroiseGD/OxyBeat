package com.example.breathing.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.breathing.data.PreferenceManager
import com.example.breathing.logic.ApneaType
import com.example.breathing.ui.theme.OxyDeepSlate
import com.example.breathing.ui.theme.OxyOxygenCyan
import com.example.breathing.ui.theme.OxySolarAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApneaDashboardScreen(
    preferenceManager: PreferenceManager,
    onBack: () -> Unit,
    onStartSession: (ApneaType, Int, Int, Int, Int) -> Unit
) {
    val maxHold by preferenceManager.maxApneaHold.collectAsState(initial = 0)
    
    var showSafetyDialog by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(ApneaType.CO2_TOLERANCE) }
    
    // Table Config
    var rounds by remember { mutableIntStateOf(8) }
    var holdTime by remember { mutableIntStateOf(120) } // 2 mins
    var restTime by remember { mutableIntStateOf(120) } // 2 mins
    var step by remember { mutableIntStateOf(15) } // 15s increment/decrement

    if (showSafetyDialog) {
        ApneaSafetyDialog(
            onDismiss = { showSafetyDialog = false },
            onConfirm = {
                showSafetyDialog = false
                onStartSession(selectedType, rounds, holdTime, restTime, step)
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Apnea Training") },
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
            // PB Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = OxySolarAmber.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = OxySolarAmber)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Personal Best Hold", style = MaterialTheme.typography.labelSmall, color = OxySolarAmber)
                        Text(formatTime(maxHold), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            
            Spacer(Modifier.height(32.dp))
            
            Text("SELECT TRAINING TABLE", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.7f))
            
            Spacer(Modifier.height(16.dp))
            
            ApneaTableCard(
                type = ApneaType.CO2_TOLERANCE,
                description = "Increase CO2 tolerance by decreasing recovery time between holds.",
                selected = selectedType == ApneaType.CO2_TOLERANCE,
                onClick = { selectedType = ApneaType.CO2_TOLERANCE }
            )
            
            ApneaTableCard(
                type = ApneaType.O2_EFFICIENCY,
                description = "Increase O2 efficiency by extending hold times with fixed recovery.",
                selected = selectedType == ApneaType.O2_EFFICIENCY,
                onClick = { selectedType = ApneaType.O2_EFFICIENCY }
            )

            ApneaTableCard(
                type = ApneaType.MAX_HOLD,
                description = "Push your absolute limits. Timer counts UP. Full safety guard active.",
                selected = selectedType == ApneaType.MAX_HOLD,
                onClick = { selectedType = ApneaType.MAX_HOLD }
            )
            
            Spacer(Modifier.height(32.dp))
            
            Text("TABLE CONFIGURATION", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.7f))
            
            Spacer(Modifier.height(16.dp))
            
            ConfigSlider(label = "Rounds", value = rounds.toFloat(), range = 1f..12f, steps = 10, unit = "") { rounds = it.toInt() }
            ConfigSlider(label = "Base Hold", value = holdTime.toFloat(), range = 30f..300f, steps = 8, unit = "s") { holdTime = it.toInt() }
            ConfigSlider(label = "Base Rest", value = restTime.toFloat(), range = 30f..300f, steps = 8, unit = "s") { restTime = it.toInt() }
            ConfigSlider(label = "Step", value = step.toFloat(), range = 5f..30f, steps = 4, unit = "s") { step = it.toInt() }

            Spacer(Modifier.height(48.dp))
            
            Button(
                onClick = { showSafetyDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OxyOxygenCyan, contentColor = OxyDeepSlate)
            ) {
                Text("START TRAINING", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ApneaTableCard(
    type: ApneaType,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) OxyOxygenCyan.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)
        ),
        border = if (selected) BorderStroke(2.dp, OxyOxygenCyan) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(type.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (selected) OxyOxygenCyan else Color.White)
            Text(description, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun ConfigSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, steps: Int, unit: String, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Text("${value.toInt()}$unit", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = OxyOxygenCyan)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(thumbColor = OxyOxygenCyan, activeTrackColor = OxyOxygenCyan)
        )
    }
}

@Composable
fun ApneaSafetyDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    var check1 by remember { mutableStateOf(false) }
    var check2 by remember { mutableStateOf(false) }
    var check3 by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = OxySolarAmber) },
        title = { Text("Safety Interlock") },
        text = {
            Column {
                Text("Apnea training carries significant risks. By proceeding, you verify:")
                Spacer(Modifier.height(16.dp))
                
                SafetyCheckItem(label = "I am in a DRY environment (NOT in water).", checked = check1, onCheckedChange = { check1 = it })
                SafetyCheckItem(label = "I am seated or lying down on a soft surface.", checked = check2, onCheckedChange = { check2 = it })
                SafetyCheckItem(label = "I understand the Blackout Guard Siren logic.", checked = check3, onCheckedChange = { check3 = it })
                
                Spacer(Modifier.height(8.dp))
                Text("NEVER practice in water or while driving.", color = Color.Red, style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm, 
                enabled = check1 && check2 && check3,
                colors = ButtonDefaults.buttonColors(containerColor = OxyOxygenCyan, contentColor = OxyDeepSlate)
            ) {
                Text("I AGREE & START")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = Color.White) }
        },
        containerColor = OxyDeepSlate,
        titleContentColor = Color.White,
        textContentColor = Color.White.copy(alpha = 0.8f)
    )
}

@Composable
fun SafetyCheckItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 4.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = OxyOxygenCyan, uncheckedColor = Color.White.copy(alpha = 0.3f))
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White)
    }
}
