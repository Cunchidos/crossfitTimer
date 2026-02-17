package com.crossfit.timer.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class VibrationManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun vibrateCountdownTick() {
        vibrate(50)
    }

    fun vibrateGo() {
        vibrate(200)
    }

    fun vibrateWarning() {
        vibrate(30)
    }

    fun vibrateRoundTransition() {
        vibrate(150)
    }

    fun vibrateComplete() {
        vibratePattern(longArrayOf(0, 200, 100, 200))
    }

    private fun vibrate(durationMs: Long) {
        vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun vibratePattern(pattern: LongArray) {
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }
}
