package cz.bornasp.charging.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmTriggerReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "AlarmTriggerReceiver"
        const val ALARM_ID_EXTRA = "alarm_id"
        const val BATTERY_LEVEL_EXTRA = "battery_level"
        
        // Matches your real manifest intent filter namespace
        const val ACTION_ALARM_TRIGGER = "cz.bornasp.charging.ALARM_TRIGGER"
    }
    
    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.action ?: return
        Log.d(TAG, "Received broadcast intent: action=$action")
        
        when (action) {
            Intent.ACTION_BATTERY_CHANGED -> {
                // ChargeMonitor already actively hooks this up via context-registration
                Log.d(TAG, "System battery state update intercepted.")
            }
            ACTION_ALARM_TRIGGER -> {
                val alarmId = intent.getIntExtra(ALARM_ID_EXTRA, -1)
                val batteryLevel = intent.getIntExtra(BATTERY_LEVEL_EXTRA, -1)
                Log.d(TAG, "Processing active alarm trigger Event -> ID: $alarmId, Level: $batteryLevel%")
                
                context?.let { ctx ->
                    // TODO: Route execution to your AlarmPlayer or Notification worker
                    // e.g., AlarmPlayer(ctx).startPlayback(alarmId)
                }
            }
        }
    }
}