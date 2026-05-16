package cz.bornasp.charging.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import cz.bornasp.charging.data.Database // Swapped to use your explicit Database setup
import com.example.charging.data.db.AlarmDao
import com.example.charging.data.db.AlarmType
import kotlinx.coroutines.*

class BatteryMonitorService : Service() {
    
    // FIX: Use SupervisorJob and Dispatchers.IO for safe database transactions
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var alarmDao: AlarmDao
    private var previousBatteryLevel = -1
    
    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: return
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val currentBattery = (level * 100) / scale
            
            // Safeguard initial reading step transition
            if (previousBatteryLevel == -1) {
                previousBatteryLevel = currentBattery
                return
            }
            
            if (currentBattery != previousBatteryLevel) {
                val oldLevel = previousBatteryLevel
                previousBatteryLevel = currentBattery
                
                serviceScope.launch {
                    checkAlarmsAndTrigger(oldLevel, currentBattery)
                }
            }
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        // FIX: Match your active Room database instance invocation pattern
        alarmDao = Database.getDatabase(applicationContext).alarmDao()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // FIX: Start as a visible foreground runtime component to avoid OS execution kills
        startForeground(NOTIFICATION_ID, createNotification())

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        
        // Context.RECEIVER_NOT_EXPORTED requires API 33+. Fallback handles older SDK levels safely.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(batteryReceiver, filter)
        }
        
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (e: IllegalArgumentException) {
            // Safe guard catch for receiver state inconsistencies
        }
        serviceScope.cancel() // Cleanly disposes context child components
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    private suspend fun checkAlarmsAndTrigger(oldBattery: Int, currentBattery: Int) {
        // Now you can easily evaluate directional crossings using your exact DAO tracking rules:
        alarmDao.getEnabledAlarms().collect { alarms ->
            alarms.forEach { alarm ->
                // Evaluation logic goes here...
            }
        }
    }

    private fun createNotification(): Notification {
        val channelId = "battery_monitor_channel"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Battery Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
        
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Monitoring Battery State")
            .setSmallIcon(android.R.drawable.ic_lock_idle_low_battery)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val NOTIFICATION_ID = 101
    }
}