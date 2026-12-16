package com.example.breathing.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.breathing.sensors.BleHeartRateManager
import com.example.breathing.ui.theme.OxyOxygenCyan
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@SuppressLint("MissingPermission")
@Composable
fun BleStrapPairingDialog(
    onDismiss: () -> Unit,
    onConnected: () -> Unit
) {
    val context = LocalContext.current
    val bleManager = remember { BleHeartRateManager(context) }
    val discoveredDevices = remember { mutableStateListOf<BluetoothDevice>() }
    var isScanning by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        bleManager.startScanning { device ->
            if (!discoveredDevices.any { it.address == device.address }) {
                discoveredDevices.add(device)
            }
        }
        delay(15.seconds)
        bleManager.stopScanning()
        isScanning = false
    }

    AlertDialog(
        onDismissRequest = {
            bleManager.stopScanning()
            onDismiss()
        },
        title = { Text("Pair HR Strap") },
        text = {
            Column(modifier = Modifier.heightIn(max = 300.dp)) {
                if (isScanning) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), color = OxyOxygenCyan)
                    Text("Searching for Heart Rate straps...", style = MaterialTheme.typography.bodySmall)
                } else if (discoveredDevices.isEmpty()) {
                    Text("No devices found. Ensure your strap is on and in pairing mode.")
                }

                LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                    items(discoveredDevices) { device ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    bleManager.connect(device)
                                    onConnected()
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Bluetooth, contentDescription = null, tint = OxyOxygenCyan)
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(device.name ?: "Unknown Device")
                                Text(device.address, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                bleManager.stopScanning()
                onDismiss()
            }) { Text("CANCEL") }
        }
    )
}
