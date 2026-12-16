package com.example.breathing.wear

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.material.*
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    private var currentHr by mutableIntStateOf(0)
    private var connectedNodes by mutableStateOf<List<Node>>(emptyList())
    private var isStill by mutableStateOf(true)
    private var sensorPermissionStatus by mutableStateOf("Checking...")
    private var hasHrPermission by mutableStateOf(false)
    
    private var standaloneActive by mutableStateOf(false)
    private var standalonePhase by mutableStateOf("")
    private var standaloneTimeLeft by mutableFloatStateOf(0f)

    private var phoneSessionActive by mutableStateOf(false)
    private var phonePhase by mutableStateOf("")
    private var phoneTicksLeft by mutableFloatStateOf(0f)
    private var phoneIsPaused by mutableStateOf(true)

    private var hrService: WearHeartRateService? = null
    
    companion object {
        private const val PERMISSION_REQUEST_CODE = 1001
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as WearHeartRateService.LocalBinder
            val s = binder.getService()
            hrService = s
            lifecycleScope.launch {
                s.currentHr.collect { currentHr = it }
            }
            lifecycleScope.launch {
                s.isStill.collect { isStill = it }
            }
            lifecycleScope.launch {
                s.standaloneActive.collect { standaloneActive = it }
            }
            lifecycleScope.launch {
                s.standalonePhase.collect { standalonePhase = it }
            }
            lifecycleScope.launch {
                s.standaloneTimeLeft.collect { standaloneTimeLeft = it }
            }
            lifecycleScope.launch {
                s.phoneSessionActive.collect { phoneSessionActive = it }
            }
            lifecycleScope.launch {
                s.phonePhase.collect { phonePhase = it }
            }
            lifecycleScope.launch {
                s.phoneTicksLeft.collect { phoneTicksLeft = it }
            }
            lifecycleScope.launch {
                s.phoneIsPaused.collect { phoneIsPaused = it }
            }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            hrService = null
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (granted) {
                sensorPermissionStatus = "All Ready"
                hasHrPermission = true
                startHrService()
            } else {
                sensorPermissionStatus = "Permission Denied"
                Toast.makeText(this, "Permissions required for monitoring", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkPermissionsAndStart()

        val capabilityClient = Wearable.getCapabilityClient(this)
        lifecycleScope.launch {
            try {
                while(true) {
                    val capabilityInfo = capabilityClient.getCapability(
                        "oxybeat_phone_app",
                        com.google.android.gms.wearable.CapabilityClient.FILTER_REACHABLE
                    ).await()
                    connectedNodes = capabilityInfo.nodes.toList()
                    kotlinx.coroutines.delay(5000L)
                }
            } catch (e: Exception) {
                Log.e("OxyWatch", "Capability error: ${e.message}")
            }
        }

        setContent {
            WearApp(
                hr = currentHr, 
                isConnected = connectedNodes.isNotEmpty(), 
                isStill = isStill,
                status = sensorPermissionStatus,
                hasPermission = hasHrPermission,
                standaloneActive = standaloneActive,
                standalonePhase = standalonePhase,
                standaloneTimeLeft = standaloneTimeLeft,
                phoneSessionActive = phoneSessionActive,
                phonePhase = phonePhase,
                phoneTicksLeft = phoneTicksLeft,
                phoneIsPaused = phoneIsPaused,
                onStartStandalone = { hrService?.startStandaloneSession() },
                onStopStandalone = { hrService?.stopStandaloneSession() },
                onTogglePhonePause = {
                    lifecycleScope.launch {
                        try {
                            val messageClient = Wearable.getMessageClient(this@MainActivity)
                            for (node in connectedNodes) {
                                messageClient.sendMessage(node.id, "/toggle_pause", ByteArray(0)).await()
                            }
                        } catch (e: Exception) {}
                    }
                },
                onStopPhoneSession = {
                    lifecycleScope.launch {
                        try {
                            val messageClient = Wearable.getMessageClient(this@MainActivity)
                            for (node in connectedNodes) {
                                messageClient.sendMessage(node.id, "/stop_session", ByteArray(0)).await()
                            }
                        } catch (e: Exception) {}
                    }
                },
                onStartOnPhone = {
                    lifecycleScope.launch {
                        try {
                            val messageClient = Wearable.getMessageClient(this@MainActivity)
                            for (node in connectedNodes) {
                                messageClient.sendMessage(node.id, "/start_phone_session", ByteArray(0)).await()
                            }
                            Toast.makeText(this@MainActivity, "Session started on phone!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {}
                    }
                },
                onGrantPermission = { checkPermissionsAndStart() }
            )
        }
    }

    private fun checkPermissionsAndStart() {
        val activityGranted = checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        val sensorsGranted = checkSelfPermission(Manifest.permission.BODY_SENSORS) == PackageManager.PERMISSION_GRANTED
        
        if (activityGranted && sensorsGranted) {
            sensorPermissionStatus = "All Ready"
            hasHrPermission = true
            startHrService()
        } else {
            sensorPermissionStatus = "Requesting Permission..."
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACTIVITY_RECOGNITION, Manifest.permission.BODY_SENSORS),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun startHrService() {
        val intent = Intent(this, WearHeartRateService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unbindService(connection)
        } catch (e: Exception) {}
    }
}

@Composable
fun WearApp(
    hr: Int, 
    isConnected: Boolean, 
    isStill: Boolean, 
    status: String, 
    hasPermission: Boolean, 
    standaloneActive: Boolean,
    standalonePhase: String,
    standaloneTimeLeft: Float,
    phoneSessionActive: Boolean,
    phonePhase: String,
    phoneTicksLeft: Float,
    phoneIsPaused: Boolean,
    onStartStandalone: () -> Unit,
    onStopStandalone: () -> Unit,
    onTogglePhonePause: () -> Unit,
    onStopPhoneSession: () -> Unit,
    onStartOnPhone: () -> Unit,
    onGrantPermission: () -> Unit
) {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                // Branded Logo
                Image(
                    painter = painterResource(id = com.example.breathing.wear.R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                if (!hasPermission) {
                    Text(status, textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.caption2)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onGrantPermission, modifier = Modifier.fillMaxWidth()) {
                        Text("Setup", fontSize = 10.sp)
                    }
                } else if (standaloneActive) {
                    Text(standalonePhase, color = Color.Cyan, fontWeight = FontWeight.Bold)
                    Text("%.1f".format(standaloneTimeLeft), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    CompactButton(onClick = onStopStandalone, colors = ButtonDefaults.secondaryButtonColors()) {
                        Text("Stop", fontSize = 10.sp)
                    }
                } else if (phoneSessionActive) {
                    // MIRROR MODE
                    Text("MIRRORED", fontSize = 9.sp, color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.sp)
                    Text(phonePhase, color = Color.Green, fontWeight = FontWeight.Bold)
                    Text("%.1f".format(phoneTicksLeft), fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
                    
                    Spacer(Modifier.height(8.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactButton(onClick = onTogglePhonePause) {
                            Text(if (phoneIsPaused) "Resume" else "Pause", fontSize = 9.sp)
                        }
                        CompactButton(onClick = onStopPhoneSession, colors = ButtonDefaults.secondaryButtonColors()) {
                            Text("Stop", fontSize = 9.sp)
                        }
                    }
                } else {
                    // Pulsing Heart Icon
                    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 0.9f,
                        targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = if (hr > 0) (60000 / hr) else 1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "Scale"
                    )

                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = if (isStill) Color.Red else Color.Yellow,
                        modifier = Modifier.size(24.dp).scale(pulseScale)
                    )

                    Text(text = if (hr > 0) "$hr" else "--", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(if (isConnected) Color.Green else Color.Gray, shape = CircleShape))
                        Spacer(Modifier.width(4.dp))
                        Text(text = if (isConnected) "LINKED" else "OFFLINE", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactButton(
                            onClick = onStartOnPhone,
                            modifier = Modifier.weight(1f),
                            enabled = isConnected,
                            colors = ButtonDefaults.primaryButtonColors()
                        ) {
                            Text("Phone", fontSize = 9.sp)
                        }

                        CompactButton(
                            onClick = onStartStandalone,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.secondaryButtonColors()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Wrist", fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
