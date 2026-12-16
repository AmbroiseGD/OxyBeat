package com.example.breathing.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.breathing.logic.CameraPPGAnalyzer
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PPGDiagnosticsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasCameraPermission = it }

    // Use SideEffect or just a focused LaunchedEffect
    LaunchedEffect(hasCameraPermission) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    var currentBpm by remember { mutableIntStateOf(0) }
    val rawValues = remember { mutableStateListOf<Float>() }
    val maxGraphPoints = 100

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PPG Diagnostics") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (!hasCameraPermission) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Camera permission is required for PPG.")
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Permission")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Place your finger over the rear camera lens and flash.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }

                                val imageAnalysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { analysis ->
                                        analysis.setAnalyzer(
                                            Executors.newSingleThreadExecutor(),
                                            CameraPPGAnalyzer(
                                                onRawValueUpdate = { value ->
                                                    if (rawValues.size >= maxGraphPoints) {
                                                        rawValues.removeAt(0)
                                                    }
                                                    rawValues.add(value.toFloat())
                                                },
                                                onBpmUpdate = { bpm ->
                                                    currentBpm = bpm
                                                }
                                            )
                                        )
                                    }

                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageAnalysis
                                    )
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(32.dp))

                Text("Sensor Waveform", style = MaterialTheme.typography.titleMedium)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black)
                ) {
                    PPGGraph(values = rawValues, color = com.example.breathing.ui.theme.OxyPulseEmerald)
                }

                val signalStability = remember(rawValues) {
                    if (rawValues.size < 10) 0f
                    else {
                        val mean = rawValues.average().toFloat()
                        val variance = rawValues.map { (it - mean) * (it - mean) }.average().toFloat()
                        (1f - (variance / 100f)).coerceIn(0f, 1f)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Signal Quality:", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.width(8.dp))
                    LinearProgressIndicator(
                        progress = { signalStability },
                        modifier = Modifier.width(100.dp).height(4.dp).clip(androidx.compose.foundation.shape.CircleShape),
                        color = if (signalStability > 0.7f) com.example.breathing.ui.theme.OxyPulseEmerald else com.example.breathing.ui.theme.OxySolarAmber
                    )
                }

                Spacer(Modifier.height(32.dp))

                Text("Calculated Heart Rate", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (currentBpm > 0) "$currentBpm BPM" else "--",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun PPGGraph(values: List<Float>, color: Color = Color.Red) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (values.size < 2) return@Canvas
        
        val path = Path()
        val width = size.width
        val height = size.height
        
        val minVal = values.minOrNull() ?: 0f
        val maxVal = values.maxOrNull() ?: 1f
        val range = (maxVal - minVal).coerceAtLeast(0.1f)

        values.forEachIndexed { index, value ->
            val x = index.toFloat() / 100f * width
            val y = height - ((value - minVal) / range * height)
            
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
