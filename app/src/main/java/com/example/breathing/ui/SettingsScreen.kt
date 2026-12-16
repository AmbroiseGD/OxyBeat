package com.example.breathing.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.net.toUri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.compose.ui.res.stringResource
import com.example.breathing.R
import com.example.breathing.BreathPhase
import com.example.breathing.DndManager
import com.example.breathing.SessionCalculator
import com.example.breathing.data.HealthConnectManager
import com.example.breathing.data.PreferenceManager
import com.example.breathing.notifications.NotificationHelper
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.BleStrapPairingDialog
import com.example.breathing.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    preferenceManager: PreferenceManager,
    onTestPPG: () -> Unit,
    onNavigateToAudio: () -> Unit,
    onNavigateToHaptics: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Service Connection for previews
    var breathingService by remember { mutableStateOf<BreathingService?>(null) }
    val connection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as BreathingService.LocalBinder
                breathingService = binder.getService()
            }
            override fun onServiceDisconnected(name: ComponentName?) {
                breathingService = null
            }
        }
    }

    DisposableEffect(Unit) {
        val intent = Intent(context, BreathingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        onDispose {
            context.unbindService(connection)
        }
    }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasNotificationPermission = it }

    val prefInhale by preferenceManager.inhale.collectAsState(initial = 4.0f)
    val prefHoldIn by preferenceManager.holdIn.collectAsState(initial = 4.0f)
    val prefExhale by preferenceManager.exhale.collectAsState(initial = 4.0f)
    val prefHoldOut by preferenceManager.holdOut.collectAsState(initial = 4.0f)
    val prefTargetSeconds by preferenceManager.targetSeconds.collectAsState(initial = 60)
    val prefSelectedSessionSeconds by preferenceManager.selectedSessionSeconds.collectAsState(initial = 60)
    val prefPanicDetectionEnabled by preferenceManager.panicDetectionEnabled.collectAsState(initial = false)
    val prefShowPanicButton by preferenceManager.showPanicButton.collectAsState(initial = true)
    val prefVibrationEnabled by preferenceManager.vibrationEnabled.collectAsState(initial = false)
    val prefAudioCuesEnabled by preferenceManager.audioCuesEnabled.collectAsState(initial = true)
    val prefBackgroundSound by preferenceManager.backgroundSoundType.collectAsState(initial = 0)
    val prefVoiceGuidance by preferenceManager.voiceGuidanceEnabled.collectAsState(initial = false)
    val prefBreathingMethod by preferenceManager.breathingTrackingMethod.collectAsState(initial = 0)
    val prefHeartRateMethod by preferenceManager.heartRateTrackingMethod.collectAsState(initial = 0)
    val prefIsAsymmetric by preferenceManager.isAsymmetricMode.collectAsState(initial = false)
    val prefStartDelay by preferenceManager.startDelaySeconds.collectAsState(initial = 0)
    val prefUserName by preferenceManager.userName.collectAsState(initial = "")
    val prefHidePanicTimer by preferenceManager.hidePanicTimer.collectAsState(initial = false)


    val prefHapticInhaleStyle by preferenceManager.hapticInhaleStyle.collectAsState(initial = 0)
    val prefHapticHoldStyle by preferenceManager.hapticHoldStyle.collectAsState(initial = 0)
    val prefHapticExhaleStyle by preferenceManager.hapticExhaleStyle.collectAsState(initial = 0)
    val prefHapticIntensity by preferenceManager.hapticIntensity.collectAsState(initial = 1.0f)
    
    // Sensor status
    val hrActive = prefHeartRateMethod != 0
    val breathingActive = prefBreathingMethod != 0
    val biofeedbackPossible = hrActive && breathingActive

    var sessionTargetSeconds by remember { mutableIntStateOf(prefTargetSeconds) }

    LaunchedEffect(prefTargetSeconds) {
        sessionTargetSeconds = prefTargetSeconds
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.settings_title)) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Tip Jar Section
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.settings_tip_jar), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.settings_tip_jar_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    
                    Spacer(Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (com.example.breathing.BuildConfig.EXTERNAL_TIP_LINKS) {
                            Button(onClick = { SupportLinks.open(context, SupportLinks.TIP_URL) }, modifier = Modifier.weight(1f)) {
                                Text("Support OxyBeat ❤️")
                            }
                        }
                        OutlinedButton(onClick = { SupportLinks.open(context, SupportLinks.SOURCE_URL) }, modifier = Modifier.weight(1f)) {
                            Text("Source code")
                        }
                    }
                    Text(
                        "OxyBeat is free and open source (GPL-3.0). Every feature is unlocked for everyone.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            ExpandableSection(title = stringResource(R.string.settings_pattern), initialExpanded = true) {
                Text(stringResource(R.string.settings_presets), style = MaterialTheme.typography.titleSmall)
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    PresetChip("Square", intArrayOf(4, 4, 4, 4)) {
                        scope.launch {
                            preferenceManager.saveIntervals(4.0f, 4.0f, 4.0f, 4.0f)
                            preferenceManager.saveAsymmetricMode(false)
                        }
                    }
                    PresetChip("Relax", intArrayOf(4, 7, 8, 0)) {
                        scope.launch {
                            preferenceManager.saveIntervals(4.0f, 7.0f, 8.0f, 0.0f)
                            preferenceManager.saveAsymmetricMode(true)
                        }
                    }
                    PresetChip("Lungs", intArrayOf(5, 3, 5, 2)) {
                        scope.launch {
                            preferenceManager.saveIntervals(5.0f, 3.0f, 5.0f, 2.0f)
                            preferenceManager.saveAsymmetricMode(true)
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(stringResource(R.string.settings_mode))
                    Spacer(Modifier.width(16.dp))
                    FilterChip(selected = !prefIsAsymmetric, onClick = { scope.launch { preferenceManager.saveAsymmetricMode(false) } }, label = { Text(stringResource(R.string.settings_box)) })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = prefIsAsymmetric, onClick = { scope.launch { preferenceManager.saveAsymmetricMode(true) } }, label = { Text(stringResource(R.string.settings_individual)) })
                }

                if (prefIsAsymmetric) {
                    Text(
                        text = "⚠️ Custom patterns may disable some audio cues for precision.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OxySolarAmber,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (!prefIsAsymmetric) {
                    Text(stringResource(R.string.settings_box_size, prefInhale, "0.1s"))

                    Slider(
                        value = prefInhale,
                        onValueChange = { v ->
                            val newVal = (v * 10).toInt() / 10f
                            scope.launch { preferenceManager.saveIntervals(newVal, newVal, newVal, newVal) }
                        },
                        valueRange = 1f..15f,
                        steps = 139
                    )
                } else {
                    Text(stringResource(R.string.settings_individual_phases), fontWeight = FontWeight.Bold)
                    val currentIntervals = floatArrayOf(prefInhale, prefHoldIn, prefExhale, prefHoldOut)
                    BreathPhase.entries.forEach { phase ->
                        var textValue by remember(currentIntervals[phase.index]) { mutableStateOf(currentIntervals[phase.index].toString()) }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text("${phase.label}:", modifier = Modifier.width(80.dp))
                            Slider(
                                value = currentIntervals[phase.index],
                                onValueChange = { v ->
                                    val newValue = (v * 10).toInt() / 10f
                                    val newIntervals = currentIntervals.copyOf()
                                    newIntervals[phase.index] = newValue
                                    scope.launch { preferenceManager.saveIntervals(newIntervals[0], newIntervals[1], newIntervals[2], newIntervals[3]) }
                                },
                                valueRange = 0f..15f,
                                modifier = Modifier.weight(1f)
                            )
                            
                            OutlinedTextField(
                                value = textValue,
                                onValueChange = { text ->
                                    textValue = text
                                    val value = text.toFloatOrNull()
                                    if (value != null && value in 0f..15f) {
                                        val newIntervals = currentIntervals.copyOf()
                                        newIntervals[phase.index] = value
                                        scope.launch { preferenceManager.saveIntervals(newIntervals[0], newIntervals[1], newIntervals[2], newIntervals[3]) }
                                    }
                                },
                                modifier = Modifier.width(85.dp).padding(start = 8.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            ExpandableSection(title = stringResource(R.string.settings_session_basics)) {
                Text(stringResource(R.string.settings_user_name), style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = prefUserName,
                    onValueChange = { scope.launch { preferenceManager.saveUserName(it) } },
                    placeholder = { Text(stringResource(R.string.settings_breather_placeholder)) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    singleLine = true
                )
                
                Spacer(Modifier.height(16.dp))
                
                Text(stringResource(R.string.settings_start_delay, prefStartDelay), style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = prefStartDelay.toFloat(),
                    onValueChange = { scope.launch { preferenceManager.saveStartDelay(it.toInt()) } },
                    valueRange = 0f..5f,
                    steps = 4
                )
                
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.settings_target_duration, formatTime(sessionTargetSeconds)))
                Slider(
                    value = sessionTargetSeconds.toFloat(),
                    onValueChange = { 
                        sessionTargetSeconds = it.toInt()
                        scope.launch { preferenceManager.saveTargetSeconds(sessionTargetSeconds) }
                    },
                    valueRange = 10f..600f,
                    modifier = Modifier.fillMaxWidth()
                )
                
                val options = SessionCalculator.calculateOptions(sessionTargetSeconds, floatArrayOf(prefInhale, prefHoldIn, prefExhale, prefHoldOut))
                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        FilterChip(
                            selected = prefSelectedSessionSeconds == option.totalSeconds,
                            onClick = { scope.launch { preferenceManager.saveSelectedSessionSeconds(option.totalSeconds) } },
                            label = { Text(option.description) }
                        )
                    }
                }
            }

            ExpandableSection(title = "Language") {
                val languages = listOf(
                    "System Default" to "",
                    "English" to "en",
                    "Français" to "fr",
                    "Deutsch" to "de",
                    "Español" to "es",
                    "Português" to "pt",
                    "简体中文" to "zh",
                    "हिन्दी" to "hi",
                    "العربية" to "ar",
                    "한국어" to "ko",
                    "日本語" to "ja",
                    "संस्कृतम्" to "sa",
                    "ไทย" to "th"
                )
                
                val currentLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                var expanded by remember { mutableStateOf(false) }
                var selectedLanguageName by remember(currentLocale) {
                    mutableStateOf(languages.find { it.second == currentLocale }?.first ?: languages.first().first)
                }

                var showRestartDialog by remember { mutableStateOf(false) }
                var pendingLocaleCode by remember { mutableStateOf("") }
                
                // Localized text state for the dialog
                var dialogTitle by remember { mutableStateOf("Restart Required") }
                var dialogText by remember { mutableStateOf("To apply the new language across all features (including notifications), OxyBeat needs to restart. Restart now?") }
                var dialogConfirm by remember { mutableStateOf("Restart Now") }
                var dialogDismiss by remember { mutableStateOf("Later") }

                if (showRestartDialog) {
                    AlertDialog(
                        onDismissRequest = { showRestartDialog = false },
                        title = { Text(dialogTitle) },
                        text = { Text(dialogText) },
                        confirmButton = {
                            Button(onClick = {
                                showRestartDialog = false
                                
                                val appLocale: LocaleListCompat = if (pendingLocaleCode.isEmpty()) {
                                    LocaleListCompat.getEmptyLocaleList()
                                } else {
                                    LocaleListCompat.forLanguageTags(pendingLocaleCode)
                                }
                                
                                // Apply the locale change
                                AppCompatDelegate.setApplicationLocales(appLocale)
                                
                                // Clean restart logic
                                scope.launch {
                                    delay(400.milliseconds) 
                                    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                                    intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                    Runtime.getRuntime().exit(0)
                                }
                            }) {
                                Text(dialogConfirm)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showRestartDialog = false }) {
                                Text(dialogDismiss)
                            }
                        }
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedLanguageName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Language") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        languages.forEach { (name, code) ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    selectedLanguageName = name
                                    expanded = false
                                    pendingLocaleCode = code
                                    
                                    // PRE-FETCH LOCALIZED STRINGS for the dialog
                                    try {
                                        val targetLocale = if (code.isEmpty()) Locale.getDefault() else Locale.forLanguageTag(code)
                                        val config = Configuration(context.applicationContext.resources.configuration)
                                        config.setLocale(targetLocale)
                                        val localizedContext = context.createConfigurationContext(config)
                                        
                                        dialogTitle = localizedContext.getString(R.string.settings_restart_title) 
                                        dialogText = localizedContext.getString(R.string.settings_restart_desc)
                                        dialogConfirm = localizedContext.getString(R.string.settings_restart_confirm)
                                        dialogDismiss = localizedContext.getString(R.string.settings_restart_later)
                                    } catch (e: Exception) {
                                        Log.e("Settings", "Failed to fetch localized strings: ${e.message}")
                                        // Fallback to English
                                        dialogTitle = "Restart Required"
                                        dialogText = "To apply the new language, OxyBeat needs to restart."
                                        dialogConfirm = "Restart Now"
                                        dialogDismiss = "Later"
                                    }
                                    
                                    showRestartDialog = true
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
            }

            ExpandableSection(title = stringResource(R.string.settings_audio_haptics)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_audio_cues))
                    Spacer(Modifier.weight(1f))
                    Switch(checked = prefAudioCuesEnabled, onCheckedChange = {
                        scope.launch { preferenceManager.saveAudioVibrationSettings(it, prefVibrationEnabled) }
                    })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_vibration_cues))
                    Spacer(Modifier.weight(1f))
                    Switch(checked = prefVibrationEnabled, onCheckedChange = {
                        scope.launch { preferenceManager.saveAudioVibrationSettings(prefAudioCuesEnabled, it) }
                    })
                }
                
                if (prefVibrationEnabled) {
                    Button(
                        onClick = onNavigateToHaptics,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.settings_edit_haptic, ""))
                    }
                    
                    Text("Sample Haptics", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), modifier = Modifier.padding(top = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val hapticManager = remember { com.example.breathing.logic.HapticManager(context) }
                        Button(onClick = { hapticManager.playPhaseCue(BreathPhase.INHALE, prefHapticInhaleStyle, prefHapticIntensity) }, modifier = Modifier.weight(1f)) { Text("Inhale") }
                        Button(onClick = { hapticManager.playPhaseCue(BreathPhase.HOLD_IN, prefHapticHoldStyle, prefHapticIntensity) }, modifier = Modifier.weight(1f)) { Text("Hold") }
                        Button(onClick = { hapticManager.playPhaseCue(BreathPhase.EXHALE, prefHapticExhaleStyle, prefHapticIntensity) }, modifier = Modifier.weight(1f)) { Text("Exhale") }
                    }
                }
                
                if (prefAudioCuesEnabled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onNavigateToAudio,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_config_audio, ""))
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.settings_background_sound), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.settings_preview_note), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val soundOptions = listOf("None", "White Noise", "Ocean", "Rain", "Birds", "Fire", "Clair De Lune")
                    
                    Column {
                        FlowRow(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            soundOptions.forEachIndexed { index, label ->
                                val selected = prefBackgroundSound == index
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 4.dp)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = MaterialTheme.shapes.medium
                                        )
                                        .combinedClickable(
                                            onClick = { scope.launch { preferenceManager.saveBackgroundSound(index) } },
                                            onLongClick = { 
                                                Log.d("SettingsScreen", "Long pressed $label")
                                                Toast.makeText(context, "Preview: $label", Toast.LENGTH_SHORT).show()
                                                breathingService?.playPreviewAmbience(index) 
                                            }
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                        Text(stringResource(R.string.settings_voice_guidance))
                        Spacer(Modifier.weight(1f))
                        Switch(checked = prefVoiceGuidance, onCheckedChange = { scope.launch { preferenceManager.saveVoiceGuidance(it) } })
                    }
                }
            }

            ExpandableSection(title = stringResource(R.string.settings_advanced_tracking)) {
                Text(stringResource(R.string.settings_breathing), style = MaterialTheme.typography.titleSmall)
                TrackingMethodItem(stringResource(R.string.settings_none), "No feedback.", prefBreathingMethod == 0) { scope.launch { preferenceManager.saveTrackingMethods(0, prefHeartRateMethod) } }
                TrackingMethodItem(stringResource(R.string.settings_wearable), "Watch data.", prefBreathingMethod == 1) { scope.launch { preferenceManager.saveTrackingMethods(1, prefHeartRateMethod) } }
                TrackingMethodItem("Phone on Chest", "Accelerometer.", prefBreathingMethod == 2) {
                    scope.launch { preferenceManager.saveTrackingMethods(2, prefHeartRateMethod) }
                }

                if (!breathingActive) {
                    Text("⚠️ Breathing tracking is inactive.", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                }

                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.settings_heart_rate), style = MaterialTheme.typography.titleSmall, color = if (hrActive) Color.Unspecified else Color.Gray)
                TrackingMethodItem(stringResource(R.string.settings_none), "No pulse.", prefHeartRateMethod == 0) { scope.launch { preferenceManager.saveTrackingMethods(prefBreathingMethod, 0) } }
                TrackingMethodItem(stringResource(R.string.settings_wearable), "Watch pulse.", prefHeartRateMethod == 1) { scope.launch { preferenceManager.saveTrackingMethods(prefBreathingMethod, 1) } }
                
                val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> 
                    if (granted) scope.launch { preferenceManager.saveTrackingMethods(prefBreathingMethod, 2) }
                }

                TrackingMethodItem("Camera PPG (experimental)", "Pulse detection.", prefHeartRateMethod == 2) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        scope.launch { preferenceManager.saveTrackingMethods(prefBreathingMethod, 2) }
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }

                // 3. BLE Strap (v20)
                var showBleDialog by remember { mutableStateOf(false) }
                val bluetoothPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
                } else {
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                }

                val blePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
                    if (results.values.all { it }) showBleDialog = true
                }

                TrackingMethodItem("External BLE Strap", "High-fidelity 1Hz stream.", prefHeartRateMethod == 3) {
                    if (bluetoothPermissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }) {
                        showBleDialog = true
                    } else {
                        blePermissionLauncher.launch(bluetoothPermissions)
                    }
                }

                if (showBleDialog) {
                    BleStrapPairingDialog(
                        onDismiss = { showBleDialog = false },
                        onConnected = { 
                            scope.launch { preferenceManager.saveTrackingMethods(prefBreathingMethod, 3) }
                            showBleDialog = false
                        }
                    )
                }

                if (!hrActive) {
                    Text("⚠️ Heart rate tracking is inactive.", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                }
                
                if (prefHeartRateMethod == 2) {
                    Button(onClick = onTestPPG, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.settings_test_ppg)) }
                }

                if (!biofeedbackPossible) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Bio-Feedback and grading are disabled while sensors are inactive.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OxySolarAmber,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            ExpandableSection(title = stringResource(R.string.settings_security_system)) {
                // Floating Pacer Control
                var hasOverlayPermission by remember { mutableStateOf(android.provider.Settings.canDrawOverlays(context)) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Floating Pacer Overlay")
                        Text("Keep the pacer visible over other apps.", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                    }
                    Switch(
                        checked = hasOverlayPermission, // Simple check for now
                        onCheckedChange = {
                            if (android.provider.Settings.canDrawOverlays(context)) {
                                val intent = Intent(context, com.example.breathing.service.FloatingPacerService::class.java)
                                if (it) context.startForegroundService(intent)
                                else context.stopService(intent)
                            } else {
                                val intent = Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri())
                                context.startActivity(intent)
                            }
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Hide Countdown in Panic Mode", modifier = Modifier.weight(1f))
                    Switch(
                        checked = prefHidePanicTimer,
                        onCheckedChange = { scope.launch { preferenceManager.saveHidePanicTimer(it) } }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_panic_detection))
                    Spacer(Modifier.weight(1f))
                    Switch(
                        checked = prefPanicDetectionEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                scope.launch {
                                    preferenceManager.savePanicDetectionEnabled(enabled)
                                    if (enabled) {
                                        NotificationHelper.schedulePanicDetection(context)
                                        NotificationHelper.scheduleStressAI(context)
                                    } else {
                                        NotificationHelper.cancelPanicDetection(context)
                                        NotificationHelper.cancelStressAI(context)
                                    }
                                }
                            }
                        }
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.settings_show_panic))
                    Spacer(Modifier.weight(1f))
                    Switch(
                        checked = prefShowPanicButton,
                        onCheckedChange = { scope.launch { preferenceManager.saveShowPanicButton(it) } }
                    )
                }
                
                Button(
                    onClick = { 
                        scope.launch {
                            val healthConnectManager = HealthConnectManager(context)
                            val restingHr = healthConnectManager.fetchRestingHeartRate()
                            if (restingHr != null) {
                                preferenceManager.saveRestingHr(restingHr.toFloat())
                                Toast.makeText(context, "Baseline updated to ${restingHr.toInt()} BPM", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "No resting HR found in Health Connect.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_recalibrate_hr))
                }
                
                if (!DndManager.hasPolicyAccess(context)) {
                    Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(stringResource(R.string.settings_grant_dnd))
                    }
                }
            }

            ExpandableSection(title = stringResource(R.string.settings_credits_legal)) {
                Text(stringResource(R.string.settings_music_attribution), style = MaterialTheme.typography.titleSmall)
                Text(
                    "• Clair de Lune (Debussy, public domain), recording by Laurens Goedhart, CC BY 3.0\n  https://creativecommons.org/licenses/by/3.0/\n  Source: Wikimedia Commons\n• Ambient sounds (noise, ocean, rain, birds, fire): synthesized for OxyBeat, GPL-3.0\n• OxyBeat source code: GPL-3.0",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Spacer(Modifier.height(24.dp))
                
                Button(
                    onClick = { scope.launch { preferenceManager.saveMainOnboardingSeen(false) } },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Text(stringResource(R.string.settings_watch_onboarding))
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "OxyBeat is a wellness tool and not a medical device. Consult a physician before starting any intense breathwork.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
