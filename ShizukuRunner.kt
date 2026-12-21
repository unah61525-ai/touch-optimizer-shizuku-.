package com.example.touchopt.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuRunner {

    fun isServiceAvailable(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Throwable) {
        false
    }

    fun hasPermission(): Boolean {
        if (!isServiceAvailable()) return false
        return if (Shizuku.isPreV11()) {
            false
        } else {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }
    }

    fun requestPermission(requestCode: Int = 1001) {
        if (isServiceAvailable() && !Shizuku.isPreV11()) {
            Shizuku.requestPermission(requestCode)
        }
    }

    fun execShell(command: String): Result<String> {
        if (!hasPermission()) {
            return Result.failure(IllegalStateException("Izin Shizuku belum diberikan atau layanan mati."))
        }
        return runCatching {
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val error = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            val exitCode = process.waitFor()
            if (exitCode != 0) {
                throw RuntimeException("Exit $exitCode: ${error.ifBlank { output }}")
            }
            output.trim()
        }
    }
}
