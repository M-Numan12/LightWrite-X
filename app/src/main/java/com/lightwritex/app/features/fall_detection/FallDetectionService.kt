package com.lightwritex.app.features.fall_detection

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.lightwritex.app.LightWriteXApplication
import com.lightwritex.app.MainActivity
import com.lightwritex.app.R
import com.lightwritex.app.core.constants.AppConstants
import com.lightwritex.app.core.constants.EmergencyConstants
import com.lightwritex.app.core.utils.DeviceUtils

class FallDetectionService : Service() {

    private lateinit var sensorManager: SensorManager
    private val impactDetector = ImpactDetector()
    private var lastTriggerTimeMs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        sensorManager = SensorManager(this)
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopMonitoring()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_UPDATE_SENSITIVITY -> {
                val sens = intent.getFloatExtra(
                    EXTRA_SENSITIVITY,
                    EmergencyConstants.DEFAULT_SENSITIVITY
                )
                impactDetector.sensitivity = sens
                return START_STICKY
            }
            else -> {
                val sens = intent?.getFloatExtra(
                    EXTRA_SENSITIVITY,
                    EmergencyConstants.DEFAULT_SENSITIVITY
                ) ?: EmergencyConstants.DEFAULT_SENSITIVITY
                impactDetector.sensitivity = sens
                startAsForeground()
                startMonitoring()
                return START_STICKY
            }
        }
    }

    private fun startAsForeground() {
        val notification = buildMonitoringNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                EmergencyConstants.FOREGROUND_SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(EmergencyConstants.FOREGROUND_SERVICE_NOTIFICATION_ID, notification)
        }
    }

    private fun startMonitoring() {
        val app = application as? LightWriteXApplication
        val manager = app?.container?.fallDetectionManager
        manager?.setMonitoringState(true)

        sensorManager.startListening(
            onAccelerometer = { ax, ay, az, ts ->
                val result = impactDetector.onAccelerometerSample(ax, ay, az, ts)
                if (result.impactDetected && (ts - lastTriggerTimeMs) > COOLDOWN_MS) {
                    lastTriggerTimeMs = ts
                    DeviceUtils.vibrateAlert(this, 600L)
                    manager?.publishImpactDetected(result)
                    showEmergencyCountdownNotification(result)
                }
            },
            onGyroscope = { gx, gy, gz ->
                impactDetector.onGyroscopeSample(gx, gy, gz)
            },
            onTelemetryUpdate = { telemetry ->
                manager?.publishTelemetry(telemetry)
            }
        )
    }

    private fun stopMonitoring() {
        sensorManager.stopListening()
        impactDetector.reset()
        val app = application as? LightWriteXApplication
        app?.container?.fallDetectionManager?.setMonitoringState(false)
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val monitorChannel = NotificationChannel(
            EmergencyConstants.NOTIFICATION_CHANNEL_IMPACT_ID,
            getString(R.string.notification_channel_impact),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Monitors accelerometer and gyroscope for severe phone impacts."
        }
        val alertChannel = NotificationChannel(
            EmergencyConstants.NOTIFICATION_CHANNEL_EMERGENCY_ID,
            getString(R.string.notification_channel_emergency),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "High-priority alerts when a severe phone impact triggers SOS countdown."
        }
        nm.createNotificationChannel(monitorChannel)
        nm.createNotificationChannel(alertChannel)
    }

    private fun buildMonitoringNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, EmergencyConstants.NOTIFICATION_CHANNEL_IMPACT_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("LightWrite X Impact Monitoring Active")
            .setContentText("Monitoring phone sensors for severe impact. Tap to open.")
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun showEmergencyCountdownNotification(assessment: ImpactAssessment) {
        val alertIntent = Intent(this, MainActivity::class.java).apply {
            action = AppConstants.ACTION_OPEN_EMERGENCY_COUNTDOWN
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            101,
            alertIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, EmergencyConstants.NOTIFICATION_CHANNEL_EMERGENCY_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Possible Severe Phone Impact Detected")
            .setContentText("${assessment.reason} Tap to cancel SOS countdown.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        val nm = getSystemService(NotificationManager::class.java)
        nm?.notify(EmergencyConstants.EMERGENCY_ALERT_NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        stopMonitoring()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.lightwritex.app.START_IMPACT_MONITOR"
        const val ACTION_STOP = "com.lightwritex.app.STOP_IMPACT_MONITOR"
        const val ACTION_UPDATE_SENSITIVITY = "com.lightwritex.app.UPDATE_SENSITIVITY"
        const val EXTRA_SENSITIVITY = "extra_sensitivity"
        private const val COOLDOWN_MS = 20_000L
    }
}
