package br.com.calisteniaqueimacalorias.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Emite apitos sonoros (ToneGenerator) e vibração tátil na troca de fase e contagem regressiva.
 */
class WorkoutFeedbackManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 85)
    }.getOrNull()

    fun playCountdownTick(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 110) }
        }
        if (vibrationEnabled) {
            vibrate(55L)
        }
    }

    fun playPhaseChange(soundEnabled: Boolean, vibrationEnabled: Boolean, isWorkStart: Boolean) {
        if (soundEnabled) {
            val tone = if (isWorkStart) {
                ToneGenerator.TONE_PROP_ACK
            } else {
                ToneGenerator.TONE_PROP_BEEP2
            }
            runCatching { toneGenerator?.startTone(tone, 260) }
        }
        if (vibrationEnabled) {
            vibratePattern(if (isWorkStart) longArrayOf(0, 180, 70, 180) else longArrayOf(0, 260))
        }
    }

    fun playWorkoutComplete(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500) }
        }
        if (vibrationEnabled) {
            vibratePattern(longArrayOf(0, 150, 80, 150, 80, 320))
        }
    }

    private fun vibrate(durationMs: Long) {
        val vib = vibrator ?: return
        runCatching {
            if (vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    private fun vibratePattern(timings: LongArray) {
        val vib = vibrator ?: return
        runCatching {
            if (vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createWaveform(timings, -1))
            }
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
