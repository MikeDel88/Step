package fr.app.step

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

class StepSensor(private val context: Context) {

    private val sensorManager by lazy {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    private val sensor: Sensor? by lazy {
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }

    init {
        if(sensor == null)
            throw IllegalStateException("No step sensor found")
    }

    fun steps() = callbackFlow {
        val listener: SensorEventListener by lazy {
            object : SensorEventListener {

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int
                ) {
                    println("Accuracy changed to: $accuracy")
                }

                override fun onSensorChanged(event: SensorEvent?) {
                    if (event == null) return

                    println("Sensor ${event.values[0]}")
                    val stepsSinceLastReboot = event.values[0].toLong()
                    trySend(stepsSinceLastReboot)
                }
            }
        }

        sensorManager.registerListener(
            listener,
            sensor,
            SensorManager.SENSOR_DELAY_UI
        )

        awaitClose {
            sensorManager.unregisterListener(listener)
        }

    }

}