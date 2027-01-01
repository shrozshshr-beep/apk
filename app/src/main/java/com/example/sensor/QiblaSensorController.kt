package com.example.sensor

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassReading(
    val azimuthTrueNorthDeg: Float = 0f,
    val declinationDeg: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_UNRELIABLE,
    val sensorAvailable: Boolean = true,
    val usingRotationVector: Boolean = false
)

class QiblaSensorController(private val context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private val displayManager = context.getSystemService(DisplayManager::class.java)

    private val rotationVectorSensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometerSensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometerSensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _reading = MutableStateFlow(
        CompassReading(
            sensorAvailable = rotationVectorSensor != null ||
                (accelerometerSensor != null && magnetometerSensor != null),
            usingRotationVector = rotationVectorSensor != null
        )
    )
    val reading: StateFlow<CompassReading> = _reading.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasMagnetic = false

    private var userLat = 30.0444
    private var userLon = 31.2357
    private var smoothedSin = 0.0
    private var smoothedCos = 1.0
    private var initializedSmooth = false

    fun updateCoordinates(latitude: Double, longitude: Double) {
        userLat = latitude
        userLon = longitude
    }

    fun start() {
        val manager = sensorManager ?: run {
            _reading.value = CompassReading(sensorAvailable = false)
            return
        }
        if (rotationVectorSensor != null) {
            manager.registerListener(this, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
            _reading.value = _reading.value.copy(sensorAvailable = true, usingRotationVector = true)
        } else if (accelerometerSensor != null && magnetometerSensor != null) {
            manager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_UI)
            manager.registerListener(this, magnetometerSensor, SensorManager.SENSOR_DELAY_UI)
            _reading.value = _reading.value.copy(sensorAvailable = true, usingRotationVector = false)
        } else {
            _reading.value = CompassReading(sensorAvailable = false)
        }
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val gotMatrix = when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                true
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, gravity, 0, 3)
                hasGravity = true
                hasMagnetic && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                hasMagnetic = true
                hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
            }
            else -> false
        }

        if (!gotMatrix) return

        // Always read screen rotation via DisplayManager per Android API 24-37+ guidelines
        val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        val (axisX, axisY) = when (rotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }

        SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
        SensorManager.getOrientation(remappedMatrix, orientationAngles)

        val magneticAzimuthDeg = ((Math.toDegrees(orientationAngles[0].toDouble()) + 360.0) % 360.0)

        // Apply geomagnetic declination for True North
        val declination = try {
            GeomagneticField(
                userLat.toFloat(),
                userLon.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } catch (_: Exception) {
            0f
        }

        val trueAzimuthDeg = (magneticAzimuthDeg + declination + 360.0) % 360.0
        val rad = Math.toRadians(trueAzimuthDeg)
        val alpha = 0.18
        if (!initializedSmooth) {
            smoothedSin = sin(rad)
            smoothedCos = cos(rad)
            initializedSmooth = true
        } else {
            smoothedSin = smoothedSin * (1.0 - alpha) + sin(rad) * alpha
            smoothedCos = smoothedCos * (1.0 - alpha) + cos(rad) * alpha
        }
        val smoothDeg = ((Math.toDegrees(atan2(smoothedSin, smoothedCos)) + 360.0) % 360.0).toFloat()

        _reading.value = _reading.value.copy(
            azimuthTrueNorthDeg = smoothDeg,
            declinationDeg = declination
        )
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD || sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            _reading.value = _reading.value.copy(accuracy = accuracy)
        }
    }
}
