package com.example.breathing.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.breathing.DndManager
import com.example.breathing.R
import com.example.breathing.data.PreferenceManager
import com.example.breathing.ui.theme.OxyDeepSlate
import com.example.breathing.ui.theme.OxyOxygenCyan
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    preferenceManager: PreferenceManager,
    onComplete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 6 })
    
    val userName by preferenceManager.userName.collectAsState(initial = "")

    Box(modifier = Modifier.fillMaxSize().background(OxyDeepSlate)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> WelcomePage()
                1 -> AudioOverlayPage()
                2 -> PermissionsPage()
                3 -> BiometricBaselinePage(preferenceManager)
                4 -> PersonalizePage(
                    userName = userName,
                    onNameChange = { scope.launch { preferenceManager.saveUserName(it) } }
                )
                5 -> DiagnosticNudgePage()
            }
        }

        // Bottom Controls
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp)
                .fillMaxWidth()
        ) {
            // Page Indicator
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(6) { index ->
                    val color = if (pagerState.currentPage == index) OxyOxygenCyan else Color.White.copy(alpha = 0.2f)
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            // Next/Finish Button
            FloatingActionButton(
                onClick = {
                    if (pagerState.currentPage < 5) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        scope.launch { 
                            preferenceManager.saveMainOnboardingSeen(true)
                            onComplete() 
                        }
                    }
                },
                modifier = Modifier.align(Alignment.CenterEnd),
                containerColor = OxyOxygenCyan,
                contentColor = OxyDeepSlate
            ) {
                Icon(
                    imageVector = if (pagerState.currentPage == 5) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun DiagnosticNudgePage() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🫁", fontSize = 64.sp)
        Spacer(Modifier.height(24.dp))
        Text(
            "HOW DO YOU BREATHE?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Before we start, we recommend a 3-minute Respiratory Audit to find your baseline and training focus.",
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(32.dp))
        Text(
            "Next: The Respiratory Audit",
            style = MaterialTheme.typography.labelSmall,
            color = OxyOxygenCyan,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WelcomePage() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_clean),
            contentDescription = null,
            modifier = Modifier.size(240.dp)
        )
        Text(
            stringResource(R.string.onboarding_oxybeat),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            stringResource(R.string.onboarding_resonant_pulse),
            style = MaterialTheme.typography.headlineSmall,
            color = OxyOxygenCyan
        )
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.onboarding_welcome_desc),
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun AudioOverlayPage() {
    OnboardingTemplate(
        title = stringResource(R.string.onboarding_audio_title),
        description = stringResource(R.string.onboarding_audio_desc),
        emoji = "🎵"
    )
}

@Composable
fun PermissionsPage() {
    val context = LocalContext.current
    var dndGranted by remember { mutableStateOf(DndManager.hasPolicyAccess(context)) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🧘", fontSize = 64.sp)
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.onboarding_distractions_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.onboarding_distractions_desc),
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(32.dp))
        
        if (!dndGranted) {
            Button(
                onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) },
                colors = ButtonDefaults.buttonColors(containerColor = OxyOxygenCyan, contentColor = OxyDeepSlate)
            ) {
                Text(stringResource(R.string.onboarding_enable_dnd))
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Check, contentDescription = null, tint = OxyOxygenCyan)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.onboarding_focus_ready), color = OxyOxygenCyan, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PersonalizePage(userName: String, onNameChange: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("👋", fontSize = 64.sp)
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.onboarding_name_question),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = userName,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.onboarding_name_label)) },
            placeholder = { Text(stringResource(R.string.settings_breather_placeholder)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OxyOxygenCyan,
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                focusedLabelColor = OxyOxygenCyan,
                unfocusedLabelColor = Color.White.copy(alpha = 0.5f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.onboarding_name_desc),
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.5f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun BiometricBaselinePage(preferenceManager: PreferenceManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val healthConnectManager = remember { com.example.breathing.data.HealthConnectManager(context) }
    
    var restingHr by remember { mutableStateOf<Double?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        restingHr = healthConnectManager.fetchRestingHeartRate()
        restingHr?.let { preferenceManager.saveRestingHr(it.toFloat()) }
        isLoading = false
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("❤️", fontSize = 64.sp)
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.onboarding_biometric_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.onboarding_biometric_desc),
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.7f)
        )
        
        Spacer(Modifier.height(32.dp))
        
        if (isLoading) {
            CircularProgressIndicator(color = OxyOxygenCyan)
        } else if (restingHr != null) {
            Text(
                stringResource(R.string.onboarding_resting_hr, restingHr!!.toInt()),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = OxyOxygenCyan
            )
            Text(
                stringResource(R.string.onboarding_health_connect),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.5f)
            )
        } else {
            Text(
                stringResource(R.string.onboarding_resting_hr, 70),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.5f)
            )
            Text(
                stringResource(R.string.onboarding_default_baseline),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { 
                    scope.launch {
                        isLoading = true
                        restingHr = healthConnectManager.fetchRestingHeartRate()
                        restingHr?.let { preferenceManager.saveRestingHr(it.toFloat()) }
                        isLoading = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
            ) {
                Text(stringResource(R.string.onboarding_retry_fetch), color = Color.White)
            }
        }
    }
}

@Composable
fun OnboardingTemplate(title: String, description: String, emoji: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 64.sp)
        Spacer(Modifier.height(24.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            description,
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
