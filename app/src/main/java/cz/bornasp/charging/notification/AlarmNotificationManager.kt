package com.example.charging.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.charging.ui.MainActivity

class AlarmNotificationManager(private val context: Context) {
    
    private val notificationManager = 
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannels()
    }
    
    companion object {
        const val ALARM_CHANNEL_ID = "charge_alarms_channel"
        const val REGULAR_CHANNEL_ID = "charging_status_channel"
        private const val TAG = "AlarmNotificationManager"
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Alarm channel with sound and vibration
            val alarmChannel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "Charge Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for battery charge level alarms"
                enableVibration(true)
                setShowBadge(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(alarmChannel)
            
            // Regular notification channel (silent)
            val regularChannel = NotificationChannel(
                REGULAR_CHANNEL_ID,
                "Charging Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Regular charging status updates"
                enableVibration(false)
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(regularChannel)
            
            Log.d(TAG, "Notification channels created")
        }
    }
    
    fun showAlarmNotification(
        alarmId: Int,
        title: String,
        message: String,
        batteryLevel: Int,
        autoCancel: Boolean = true
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("alarm_id", alarmId)
            putExtra("battery_level", batteryLevel)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentIntent(pendingIntent)
            .setAutoCancel(autoCancel)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pendingIntent, true)
            .build()
        
        notificationManager.notify(alarmId, notification)
        Log.d(TAG, "Alarm notification shown: id=$alarmId, battery=$batteryLevel%")
    }
    
    fun showStatusNotification(
        notificationId: Int,
        title: String,
        message: String,
        autoCancel: Boolean = false
    ) {
        val notification = NotificationCompat.Builder(context, REGULAR_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(autoCancel)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        notificationManager.notify(notificationId, notification)
    }
    
    fun cancelNotification(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }
    
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
}