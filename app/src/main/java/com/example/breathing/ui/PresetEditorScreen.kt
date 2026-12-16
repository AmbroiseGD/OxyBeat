package com.example.breathing.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.breathing.R
import com.example.breathing.BreathPhase
import com.example.breathing.data.PresetDao
import com.example.breathing.data.PresetEntity
import com.example.breathing.ui.theme.OxyDeepSlate
import com.example.breathing.ui.theme.OxyOxygenCyan
import com.example.breathing.ui.theme.OxySolarAmber
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetEditorScreen(
    presetId: Long,
    presetDao: PresetDao,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var inhale by remember { mutableFloatStateOf(4f) }
    var holdIn by remember { mutableFloatStateOf(4f) }
    var exhale by remember { mutableFloatStateOf(4f) }
    var holdOut by remember { mutableFloatStateOf(4f) }
    var duration by remember { mutableIntStateOf(300) }
    var pacerStyle by remember { mutableIntStateOf(0) }
    var backgroundSound by remember { mutableIntStateOf(0) }

    LaunchedEffect(presetId) {
        if (presetId > 0) {
            val preset = presetDao.getPresetById(presetId)
            preset?.let {
                name = it.name
                inhale = it.inhale
                holdIn = it.holdIn
                exhale = it.exhale
                holdOut = it.holdOut
                duration = it.durationSeconds
                pacerStyle = it.pacerStyle
                backgroundSound = it.backgroundSoundType
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (presetId > 0) stringResource(R.string.presets_edit_title) else stringResource(R.string.presets_new_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.presets_back))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            val preset = PresetEntity(
                                id = if (presetId > 0) presetId else 0,
                                name = name.ifBlank { "Custom Practice" },
                                inhale = inhale,
                                holdIn = holdIn,
                                exhale = exhale,
                                holdOut = holdOut,
                                durationSeconds = duration,
                                pacerStyle = pacerStyle,
                                backgroundSoundType = backgroundSound
                            )
                            if (presetId > 0) presetDao.update(preset) else presetDao.insert(preset)
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = stringResource(R.string.presets_save))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OxyDeepSlate,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.presets_name_label)) },
                placeholder = { Text(stringResource(R.string.presets_custom_practice)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OxyOxygenCyan,
                    focusedLabelColor = OxyOxygenCyan,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )

            Text(
                text = "⚠️ Custom patterns may disable some audio cues for precision.",
                style = MaterialTheme.typography.labelSmall,
                color = OxySolarAmber,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(Modifier.height(24.dp))

            PhaseSlider(stringResource(R.string.presets_inhale), inhale) { inhale = it }
            PhaseSlider(stringResource(R.string.presets_hold_in), holdIn) { holdIn = it }
            PhaseSlider(stringResource(R.string.presets_exhale), exhale) { exhale = it }
            PhaseSlider(stringResource(R.string.presets_hold_out), holdOut) { holdOut = it }

            Spacer(Modifier.height(32.dp))

            Text(stringResource(R.string.presets_duration_label, duration / 60), color = Color.White)
            Slider(
                value = duration.toFloat(),
                onValueChange = { duration = it.toInt() },
                valueRange = 60f..1800f,
                steps = 29,
                colors = SliderDefaults.colors(thumbColor = OxyOxygenCyan, activeTrackColor = OxyOxygenCyan)
            )

            Spacer(Modifier.height(32.dp))

            // New Pacer Style & Sound selection
            val pacerStyles = listOf("Orbital", "Expanding Circle", "Bar Graph")
            val sounds = listOf("None", "White Noise", "Ocean", "Rain", "Birds", "Fire", "Clair De Lune")

            PresetSelectionDropdown(stringResource(R.string.presets_pacer_style), pacerStyles, pacerStyle) { pacerStyle = it }
            Spacer(Modifier.height(16.dp))
            PresetSelectionDropdown(stringResource(R.string.presets_background_sound), sounds, backgroundSound) { backgroundSound = it }
            
            if (presetId > 0) {
                Spacer(Modifier.height(48.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val preset = presetDao.getPresetById(presetId)
                            preset?.let { presetDao.delete(it) }
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f), contentColor = Color.Red)
                ) {
                    Text(stringResource(R.string.presets_delete))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetSelectionDropdown(label: String, options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = options[selectedIndex],
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OxyOxygenCyan,
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                focusedLabelColor = OxyOxygenCyan,
                unfocusedLabelColor = Color.White.copy(alpha = 0.5f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(OxyDeepSlate)
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = { Text(option, color = Color.White) },
                    onClick = {
                        onSelect(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun PhaseSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White.copy(alpha = 0.7f))
            Text("${"%.1f".format(value)}s", color = OxyOxygenCyan, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = { onValueChange((it * 10).toInt() / 10f) },
            valueRange = 0f..15f,
            colors = SliderDefaults.colors(thumbColor = OxyOxygenCyan, activeTrackColor = OxyOxygenCyan)
        )
    }
}
