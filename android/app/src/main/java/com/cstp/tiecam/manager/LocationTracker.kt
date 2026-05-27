package com.cstp.tiecam.manager

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Looper
import androidx.compose.runtime.mutableStateOf
import com.google.android.gms.location.*

class LocationTracker(context: Context) {
    private val fusedClient   = LocationServices.getFusedLocationProviderClient(context)
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    var location = mutableStateOf<Location?>(null)
    var bearing  = mutableStateOf<Float?>(null)

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            location.value = result.lastLocation
        }
    }

    private val gravity  = FloatArray(3)
    private val geomag   = FloatArray(3)
    private val rotation = FloatArray(9)
    private val orient   = FloatArray(3)
    private var sensorMask = 0

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    sensorMask = sensorMask or 1
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    System.arraycopy(event.values, 0, geomag, 0, 3)
                    sensorMask = sensorMask or 2
                }
            }
            if (sensorMask == 3) {
                SensorManager.getRotationMatrix(rotation, null, gravity, geomag)
                SensorManager.getOrientation(rotation, orient)
                val deg = Math.toDegrees(orient[0].toDouble()).toFloat()
                bearing.value = (deg + 360f) % 360f
            }
        }
        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
    }

    @SuppressLint("MissingPermission")
    fun start() {
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L).build()
        fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper())

        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        fusedClient.removeLocationUpdates(locationCallback)
        sensorManager.unregisterListener(sensorListener)
    }

    val headingDescription: String
        get() {
            val b = bearing.value ?: return "Acquiring heading…"
            val dirs = arrayOf("N","NNE","NE","ENE","E","ESE","SE","SSE",
                               "S","SSW","SW","WSW","W","WNW","NW","NNW")
            val idx = ((b + 11.25f) / 22.5f).toInt() % 16
            return "%.0f° %s".format(b, dirs[idx])
        }
}
