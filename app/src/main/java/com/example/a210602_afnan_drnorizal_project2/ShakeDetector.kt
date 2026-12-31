package com.example.a210602_afnan_drnorizal_project2

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

// ---------- Sensor: accelerometer shake detection (Project 2) ----------

// How hard the phone must be shaken. 1.0 g is normal gravity. A smaller number is more sensitive.
private const val SHAKE_THRESHOLD_G = 2.7f

// After one shake is detected, ignore further shakes for this long (milliseconds)
private const val SHAKE_COOLDOWN_MS = 1500L

// Listens to the accelerometer and calls onShake() when the phone is shaken
class ShakeDetector(private val onShake: () -> Unit) : SensorEventListener {

    private var lastShakeTime = 0L

    // Called every time the accelerometer sends a new reading
    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        // Acceleration on the three axes, in m/s squared
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Total acceleration in g. A phone lying still reads about 1 g (gravity only).
        val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH

        if (gForce > SHAKE_THRESHOLD_G) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime > SHAKE_COOLDOWN_MS) {
                lastShakeTime = now
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for shake detection
    }
}

// Composable that turns the sensor on and off for us.
// - The sensor is registered when the app is visible (ON_RESUME)
// - It is unregistered when the app goes to the background (ON_PAUSE) or this screen is closed
// - If enabled is false, the sensor is not used at all (saves battery)
@Composable
fun ShakeEffect(enabled: Boolean, onShake: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Always call the newest onShake, even if the lambda changed after recomposition
    val currentOnShake by rememberUpdatedState(onShake)

    DisposableEffect(lifecycleOwner, enabled) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val detector = ShakeDetector { currentOnShake() }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (enabled && accelerometer != null) {
                        sensorManager.registerListener(
                            detector,
                            accelerometer,
                            SensorManager.SENSOR_DELAY_UI
                        )
                    }
                }
                Lifecycle.Event.ON_PAUSE -> sensorManager.unregisterListener(detector)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        // Runs when this screen leaves the composition or when enabled changes
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(detector)
        }
    }
}
