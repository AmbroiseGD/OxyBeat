package com.example.breathing.sensors

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*

@SuppressLint("MissingPermission")
class BleHeartRateManager(private val context: Context) {
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    private var bluetoothGatt: BluetoothGatt? = null
    private var isScanning = false
    private var currentScanCallback: ScanCallback? = null

    private val _currentBpm = MutableStateFlow(0)
    val currentBpm = _currentBpm.asStateFlow()

    private val _connectionState = MutableStateFlow(BluetoothProfile.STATE_DISCONNECTED)
    val connectionState = _connectionState.asStateFlow()

    private val _connectedDeviceName = MutableStateFlow<String?>(null)
    val connectedDeviceName = _connectedDeviceName.asStateFlow()

    private val heartRateServiceUuid = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
    private val heartRateCharUuid = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
    private val configDescriptorUuid = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    fun startScanning(onDeviceFound: (BluetoothDevice) -> Unit) {
        val scanner = bluetoothAdapter.bluetoothLeScanner ?: return
        if (isScanning) return

        val filter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(heartRateServiceUuid))
            .build()
        
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        currentScanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                onDeviceFound(result.device)
            }
            override fun onScanFailed(errorCode: Int) {
                isScanning = false
                Log.e("BleHR", "Scan failed: $errorCode")
            }
        }

        isScanning = true
        scanner.startScan(listOf(filter), settings, currentScanCallback)
        Log.d("BleHR", "Started precise scanning for HR Service (0x180D)")
    }

    fun stopScanning() {
        val scanner = bluetoothAdapter.bluetoothLeScanner ?: return
        if (isScanning && currentScanCallback != null) {
            scanner.stopScan(currentScanCallback)
            isScanning = false
            currentScanCallback = null
            Log.d("BleHR", "Stopped scanning")
        }
    }

    fun connect(device: BluetoothDevice) {
        stopScanning()
        _connectedDeviceName.value = device.name ?: "Unknown Strap"
        // autoConnect = true is key for 1Hz robustness when moving in/out of range
        bluetoothGatt = device.connectGatt(context, true, gattCallback)
    }

    fun disconnect() {
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        _connectedDeviceName.value = null
        _connectionState.value = BluetoothProfile.STATE_DISCONNECTED
        _currentBpm.value = 0
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            _connectionState.value = newState
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                Log.d("BleHR", "Connected to GATT server, discovering services...")
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                Log.w("BleHR", "Disconnected from strap. Waiting for auto-reconnect...")
                _currentBpm.value = 0
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(heartRateServiceUuid)
                val characteristic = service?.getCharacteristic(heartRateCharUuid)
                if (characteristic != null) {
                    gatt.setCharacteristicNotification(characteristic, true)
                    val descriptor = characteristic.getDescriptor(configDescriptorUuid)
                    descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    gatt.writeDescriptor(descriptor)
                    Log.d("BleHR", "HR Notifications enabled (1Hz stream ready)")
                }
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (characteristic.uuid == heartRateCharUuid) {
                val flag = characteristic.properties
                val format = if (flag and 0x01 != 0) BluetoothGattCharacteristic.FORMAT_UINT16 else BluetoothGattCharacteristic.FORMAT_UINT8
                val heartRate = characteristic.getIntValue(format, 1)
                _currentBpm.value = heartRate
            }
        }
    }
}
