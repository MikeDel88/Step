package fr.app.step

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StepForegroundService: Service() {

    private val notification by lazy {
        NotificationCompat.Builder(this, "channel_step")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Step counter")
            .setContentText("Counting steps : 0")
    }

    private val stepSensor by lazy {
        StepSensor(this)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
       when(intent?.action) {
           StepAction.START.toString() -> {
               Log.d("Step", "start()")
               start()
           }
           StepAction.STOP.toString() -> {
               Log.d("Step", "stop()")
               stopSelf()
           }
       }
        return super.onStartCommand(intent, flags, startId)
    }

    enum class StepAction {
        START, STOP
    }

    @SuppressLint("MissingPermission")
    private fun start() {
        CoroutineScope(Dispatchers.IO).launch {
            stepSensor
                .steps()
                .collect { steps ->
                    NotificationManagerCompat
                        .from(this@StepForegroundService)
                        .notify(1, notification
                            .setContentText("Counting steps :$steps")
                            .build()
                        )
                    Log.d("Step", "steps: $steps")
                }
        }
        startForeground(1, notification.build())
    }

}