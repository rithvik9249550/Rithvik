package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RestTimerState(
    val visible: Boolean = false,
    val running: Boolean = false,
    val totalSec: Int = 90,
    val remainingSec: Int = 90,
    val finishedBanner: Boolean = false
)

class RestTimerController(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    private var tickerJob: Job? = null
    private var soundEnabled: Boolean = true
    private var vibrationEnabled: Boolean = true

    fun configureAlerts(sound: Boolean, vibration: Boolean) {
        soundEnabled = sound
        vibrationEnabled = vibration
    }

    fun start(seconds: Int = _state.value.totalSec) {
        val clamped = seconds.coerceIn(10, 600)
        tickerJob?.cancel()
        _state.value = RestTimerState(
            visible = true,
            running = true,
            totalSec = clamped,
            remainingSec = clamped,
            finishedBanner = false
        )
        launchTicker()
    }

    fun togglePause() {
        val current = _state.value
        if (current.remainingSec <= 0) {
            start(current.totalSec)
            return
        }
        if (current.running) {
            tickerJob?.cancel()
            _state.value = current.copy(running = false)
        } else {
            _state.value = current.copy(running = true, visible = true, finishedBanner = false)
            launchTicker()
        }
    }

    fun reset() {
        tickerJob?.cancel()
        val total = _state.value.totalSec
        _state.value = _state.value.copy(running = false, remainingSec = total, finishedBanner = false)
    }

    fun adjust(deltaSec: Int) {
        val current = _state.value
        val newRem = (current.remainingSec + deltaSec).coerceIn(10, 600)
        val newTotal = maxOf(current.totalSec, newRem)
        _state.value = current.copy(remainingSec = newRem, totalSec = newTotal, finishedBanner = false)
    }

    fun show() {
        _state.value = _state.value.copy(visible = true)
    }

    fun dismiss() {
        tickerJob?.cancel()
        _state.value = _state.value.copy(visible = false, running = false, finishedBanner = false)
    }

    private fun launchTicker() {
        tickerJob = scope.launch {
            while (_state.value.running && _state.value.remainingSec > 0) {
                delay(1000L)
                val next = (_state.value.remainingSec - 1).coerceAtLeast(0)
                if (next == 0) {
                    _state.value = _state.value.copy(remainingSec = 0, running = false, finishedBanner = true)
                    triggerAlert()
                } else {
                    _state.value = _state.value.copy(remainingSec = next)
                }
            }
        }
    }

    private fun triggerAlert() {
        if (soundEnabled) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 75)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
            } catch (_: Exception) {
                // Ignore if audio unavailable
            }
        }
        if (vibrationEnabled) {
            try {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(VibratorManager::class.java)?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 180, 90, 220), -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(250)
                }
            } catch (_: Exception) {
                // Ignore if vibrator unavailable
            }
        }
    }
}
