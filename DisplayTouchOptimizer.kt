package com.example.touchopt.optimizer

import com.example.touchopt.shizuku.ShizukuRunner

object DisplayTouchOptimizer {

    /**
     * Pointer speed: rentang standar Android -7 s.d. 7 (7 = maksimum).
     */
    fun setMaxPointerSpeed(speed: Int = 7): Result<String> {
        val clamped = speed.coerceIn(-7, 7)
        return ShizukuRunner.execShell("settings put system pointer_speed $clamped")
    }

    /**
     * Optimasi respons layar sentuh (mengurangi delay gesture/touch bawaan jika didukung).
     */
    fun applyTouchOptimization(): Result<String> {
        val cmd = """
            settings put secure long_press_timeout 250 &&
            settings put secure multi_press_timeout 250
        """.trimIndent()
        return ShizukuRunner.execShell(cmd)
    }

    /**
     * Lock refresh rate ke 60 Hz (min & peak) untuk target 60 FPS stabil.
     */
    fun lockFps60(): Result<String> {
        val cmd = """
            settings put system min_refresh_rate 60 &&
            settings put system peak_refresh_rate 60 &&
            settings put global refresh_rate_mode 0
        """.trimIndent()
        return ShizukuRunner.execShell(cmd)
    }

    /**
     * Mengubah DPI layar kustom (240..720).
     */
    fun setCustomDpi(dpi: Int): Result<String> {
        val safeDpi = dpi.coerceIn(240, 720)
        return ShizukuRunner.execShell("wm density $safeDpi")
    }

    /**
     * Reset DPI ke bawaan pabrik/ROM.
     */
    fun resetDpi(): Result<String> = ShizukuRunner.execShell("wm density reset")
}
