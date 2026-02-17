package com.crossfit.timer.util

import android.media.AudioManager
import android.media.ToneGenerator

class SoundManager {

    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    } catch (e: Exception) {
        null
    }

    fun playCountdownTick() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
    }

    fun playGoBeep() {
        toneGenerator?.startTone(ToneGenerator.TONE_SUP_CONFIRM, 500)
    }

    fun playWarningBeep() {
        toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 100)
    }

    fun playRoundTransition() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 200)
    }

    fun playWorkStart() {
        toneGenerator?.startTone(ToneGenerator.TONE_SUP_RINGTONE, 300)
    }

    fun playRestStart() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 300)
    }

    fun playComplete() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 800)
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
