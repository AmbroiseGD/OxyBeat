package com.example.breathing.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.*
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.*
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.breathing.BreathPhase
import com.example.breathing.MainActivity
import com.example.breathing.R
import com.example.breathing.ui.theme.*
import kotlin.math.roundToInt

class FloatingPacerService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var composeView: ComposeView
    private var params: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        
        createNotificationChannel()
        startForeground(2002, createNotification())

        setupFloatingView()
    }

    private fun setupFloatingView() {
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 100
        }

        composeView = ComposeView(this).apply {
            val lifecycleOwner = object : LifecycleOwner {
                private val lifecycleRegistry = LifecycleRegistry(this)
                override val lifecycle: Lifecycle = lifecycleRegistry
                init { lifecycleRegistry.currentState = Lifecycle.State.RESUMED }
            }
            setViewTreeLifecycleOwner(lifecycleOwner)
            
            val store = ViewModelStore()
            setViewTreeViewModelStoreOwner(object : ViewModelStoreOwner {
                override val viewModelStore: ViewModelStore = store
            })
            
            // For saved state, we need a real owner or a mock
            // Since this is a service, we don't have an activity.
            // Using a simple mock context owner.
            
            setContent {
                FloatingPacerUI(
                    onDrag = { dx, dy ->
                        params?.let {
                            it.x += dx.toInt()
                            it.y += dy.toInt()
                            windowManager.updateViewLayout(this, it)
                        }
                    },
                    onClose = { stopSelf() }
                )
            }
        }

        windowManager.addView(composeView, params)
    }

    private fun createNotification(): Notification {
        return androidx.core.app.NotificationCompat.Builder(this, "floating_pacer_channel")
            .setContentTitle("OxyBeat Overlay Active")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("floating_pacer_channel", "Floating Pacer", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::composeView.isInitialized) {
            windowManager.removeView(composeView)
        }
    }
}

@Composable
fun FloatingPacerUI(onDrag: (Float, Float) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    
    // Bind to BreathingService
    var breathingService by remember { mutableStateOf<BreathingService?>(null) }
    val connection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                breathingService = (service as BreathingService.LocalBinder).getService()
            }
            override fun onServiceDisconnected(name: ComponentName?) { breathingService = null }
        }
    }

    DisposableEffect(Unit) {
        context.bindService(Intent(context, BreathingService::class.java), connection, Context.BIND_AUTO_CREATE)
        onDispose { context.unbindService(connection) }
    }

    val phase by (breathingService?.phase?.collectAsState() ?: remember { mutableStateOf(BreathPhase.INHALE) })
    val ticksLeft by (breathingService?.ticksLeft?.collectAsState() ?: remember { mutableFloatStateOf(0f) })
    
    val phaseColor by animateColorAsState(
        targetValue = when (phase) {
            BreathPhase.INHALE -> OxyOxygenCyan
            BreathPhase.EXHALE -> OxyPulseEmerald
            else -> OxyBioViolet
        },
        label = "OverlayColor"
    )

    Box(
        modifier = Modifier
            .size(100.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            drawCircle(color = phaseColor, style = Stroke(width = 4.dp.toPx()))
            
            // Pulse based on ticks
            val alpha = (ticksLeft % 1f).coerceIn(0.1f, 1f)
            drawCircle(color = phaseColor, alpha = 0.2f * alpha, radius = (size.minDimension / 2 - 4.dp.toPx()) * alpha)
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "%.0f".format(ticksLeft),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }
        
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopEnd).size(24.dp).padding(4.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(12.dp))
        }
    }
}
