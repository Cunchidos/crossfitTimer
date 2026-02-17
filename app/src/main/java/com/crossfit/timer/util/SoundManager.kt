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
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 500)
    }

    fun playWarningBeep() {
        toneGenerator?.startTone(ToneGenerator.TONE_DTMF_S, 100)
    }

    fun playRoundTransition() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 200)
    }

    fun playWorkStart() {
        // Higher pitch, energetic tone for work intervals
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 300)
    }

    fun playRestStart() {
        // Lower, softer tone for rest intervals
        toneGenerator?.startTone(ToneGenerator.TONE_DTMF_0, 300)
    }

    fun playComplete() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 800)
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
