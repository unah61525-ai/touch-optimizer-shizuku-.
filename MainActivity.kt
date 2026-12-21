package com.example.touchopt

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.touchopt.optimizer.DisplayTouchOptimizer
import com.example.touchopt.shizuku.ShizukuRunner
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private var shizukuReady = mutableStateOf(false)
    private var statusMessage = mutableStateOf("Menunggu status Shizuku...")

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        val granted = grantResult == PackageManager.PERMISSION_GRANTED
        shizukuReady.value = granted
        statusMessage.value = if (granted) "Shizuku aktif & diizinkan." else "Izin Shizuku ditolak."
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        val ready = ShizukuRunner.hasPermission()
        shizukuReady.value = ready
        statusMessage.value = if (ready) "Shizuku aktif & diizinkan." else "Shizuku terdeteksi, ketuk Minta Izin."
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shizukuReady.value = false
        statusMessage.value = "Layanan Shizuku terputus."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    OptimizerScreen(
                        isReady = shizukuReady.value,
                        status = statusMessage.value,
                        onRequestPermission = {
                            if (ShizukuRunner.isServiceAvailable()) {
                                ShizukuRunner.requestPermission()
                            } else {
                                statusMessage.value = "Shizuku belum aktif. Nyalakan lewat Wireless Debugging."
                            }
                        },
                        onAction = { label, block ->
                            val res = block()
                            statusMessage.value = res.fold(
                                onSuccess = { out -> "$label berhasil${if (out.isNotBlank()) ": $out" else "."}" },
                                onFailure = { err -> "$label gagal: ${err.message}" }
                            )
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
    }
}

@Composable
private fun OptimizerScreen(
    isReady: Boolean,
    status: String,
    onRequestPermission: () -> Unit,
    onAction: (String, () -> Result<String>) -> Unit
) {
    var dpiInput by remember { mutableStateOf("411") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Touch & Display Optimizer", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Status: $status",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )

        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isReady) "Shizuku Siap" else "Minta Izin Shizuku")
        }

        HorizontalDivider()

        Button(
            onClick = { onAction("Pointer Max", { DisplayTouchOptimizer.setMaxPointerSpeed(7) }) },
            enabled = isReady,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pointer Maks (7)")
        }

        Button(
            onClick = { onAction("Optimasi Sentuh", { DisplayTouchOptimizer.applyTouchOptimization() }) },
            enabled = isReady,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Optimasi Layar Sentuh")
        }

        Button(
            onClick = { onAction("Lock 60 FPS", { DisplayTouchOptimizer.lockFps60() }) },
            enabled = isReady,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lock 60 FPS (60 Hz)")
        }

        HorizontalDivider()

        OutlinedTextField(
            value = dpiInput,
            onValueChange = { dpiInput = it.filter { ch -> ch.isDigit() } },
            label = { Text("Custom DPI (240 - 720)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val dpi = dpiInput.toIntOrNull() ?: 411
                    onAction("Set DPI $dpi", { DisplayTouchOptimizer.setCustomDpi(dpi) })
                },
                enabled = isReady,
                modifier = Modifier.weight(1f)
            ) {
                Text("Terapkan DPI")
            }

            OutlinedButton(
                onClick = { onAction("Reset DPI", { DisplayTouchOptimizer.resetDpi() }) },
                enabled = isReady,
                modifier = Modifier.weight(1f)
            ) {
                Text("Reset DPI")
            }
        }
    }
}
