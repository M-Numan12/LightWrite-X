package com.lightwritex.app.features.fall_detection

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager as AndroidSensorManager
import kotlin.math.sqrt

data class SensorTelemetry(
    val accelerationMs2: Float = 9.81f,
    val gyroscopeRadS: Float = 0f,
    val hasAccelerometer: Boolean = false,
    val hasGyroscope: Boolean = false
)

class SensorManager(context: Context) : SensorEventListener {
    private val systemSensorManager = context.getSystemService(Context.SENSOR_SERVICE) as AndroidSensorManager
    private val accelerometer: Sensor? = systemSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = systemSensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var onAccel: ((Float, Float, Float, Long) -> Unit)? = null
    private var onGyro: ((Float, Float, Float) -> Unit)? = null
    private var onTelemetry: ((SensorTelemetry) -> Unit)? = null

    private var lastAccelMag = 9.81f
    private var lastGyroMag = 0f
    private var isRegistered = false

    val hasAccelerometer: Boolean get() = accelerometer != null
    val hasGyroscope: Boolean get() = gyroscope != null

    fun startListening(
        onAccelerometer: (ax: Float, ay: Float, az: Float, timestampMs: Long) -> Unit,
        onGyroscope: (gx: Float, gy: Float, gz: Float) -> Unit,
        onTelemetryUpdate: (SensorTelemetry) -> Unit = {}
    ) {
        if (isRegistered) return
        onAccel = onAccelerometer
        onGyro = onGyroscope
        onTelemetry = onTelemetryUpdate

        accelerometer?.let {
            systemSensorManager.registerListener(this, it, AndroidSensorManager.SENSOR_DELAY_GAME)
        }
        gyroscope?.let {
            systemSensorManager.registerListener(this, it, AndroidSensorManager.SENSOR_DELAY_GAME)
        }
        isRegistered = true
    }

    fun stopListening() {
        if (!isRegistered) return
        systemSensorManager.unregisterListener(this)
        isRegistered = false
        onAccel = null
        onGyro = null
        onTelemetry = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val e = event ?: return
        when (e.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = e.values[0]
                val ay = e.values[1]
                val az = e.values[2]
                lastAccelMag = sqrt(ax * ax + ay * ay + az * az)
                onAccel?.invoke(ax, ay, az, System.currentTimeMillis())
                emitTelemetry()
            }
            Sensor.TYPE_GYROSCOPE -> {
                val gx = e.values[0]
                val gy = e.values[1]
                val gz = e.values[2]
                lastGyroMag = sqrt(gx * gx + gy * gy + gz * gz)
                onGyro?.invoke(gx, gy, gz)
                emitTelemetry()
            }
        }
    }

    private fun emitTelemetry() {
        onTelemetry?.invoke(
            SensorTelemetry(
                accelerationMs2 = lastAccelMag,
                gyroscopeRadS = lastGyroMag,
                hasAccelerometer = hasAccelerometer,
                hasGyroscope = hasGyroscope
            )
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
