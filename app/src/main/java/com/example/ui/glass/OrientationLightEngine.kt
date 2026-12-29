package com.example.ui.glass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sin

/**
 * Normalized light source position (-1..1) driven by device orientation.
 * Only read inside DrawScope or small visual layers so full screens never recompose on tilt.
 */
@Immutable
data class GlassLightState(
    val x: Float = -0.35f,
    val y: Float = -0.55f,
    val isLiveSensor: Boolean = false
)

/**
 * Tracks device tilt using TYPE_ROTATION_VECTOR (or accelerometer fallback) with
 * DisplayManager rotation remapping, ~30 Hz throttling, and low-pass damping.
 */
@Composable
fun rememberGlassLightState(
    enabled: Boolean,
    reducedMotion: Boolean
): State<GlassLightState> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(GlassLightState()) }

    DisposableEffect(context, enabled, reducedMotion) {
        if (!enabled || reducedMotion) {
            state.value = GlassLightState(x = -0.35f, y = -0.55f, isLiveSensor = false)
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
        val accelSensor = if (rotationSensor == null) {
            sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        } else null

        if (sensorManager == null || (rotationSensor == null && accelSensor == null)) {
            state.value = GlassLightState(x = -0.35f, y = -0.55f, isLiveSensor = false)
            return@DisposableEffect onDispose {}
        }

        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        var lastEmitNs = 0L
        var smoothX = -0.35f
        var smoothY = -0.55f
        val minIntervalNs = 33_000_000L // ~30 Hz throttling for battery efficiency
        val damping = 0.14f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.timestamp - lastEmitNs < minIntervalNs) return
                lastEmitNs = event.timestamp

                val targetX: Float
                val targetY: Float

                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR ||
                    event.sensor.type == Sensor.TYPE_GAME_ROTATION_VECTOR
                ) {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    val displayRotation = displayManager
                        ?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                    val (axisX, axisY) = when (displayRotation) {
                        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                    }
                    SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                    SensorManager.getOrientation(remappedMatrix, orientationAngles)
                    // orientationAngles[2] = roll, [1] = pitch
                    targetX = (sin(orientationAngles[2].toDouble()) * 1.6).toFloat().coerceIn(-1f, 1f)
                    targetY = (sin(orientationAngles[1].toDouble()) * 1.4 - 0.15).toFloat().coerceIn(-1f, 1f)
                } else {
                    val gx = event.values.getOrNull(0) ?: 0f
                    val gy = event.values.getOrNull(1) ?: 0f
                    targetX = (-gx / 7.5f).coerceIn(-1f, 1f)
                    targetY = (gy / 9.8f - 0.45f).coerceIn(-1f, 1f)
                }

                smoothX += (targetX - smoothX) * damping
                smoothY += (targetY - smoothY) * damping
                state.value = GlassLightState(x = smoothX, y = smoothY, isLiveSensor = true)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val activeSensor = rotationSensor ?: accelSensor
        if (activeSensor != null) {
            sensorManager.registerListener(listener, activeSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return state
}
