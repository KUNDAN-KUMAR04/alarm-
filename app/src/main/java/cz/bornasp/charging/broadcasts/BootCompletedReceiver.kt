package cz.bornasp.charging.broadcasts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import cz.bornasp.charging.service.ChargeMonitor

/**
 * Broadcast receiver that initializes the application after the device completes boot.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // 1. Safe argument verification handles nullable platform intents safely
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || 
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            
            Log.d("BootCompletedReceiver", "Device boot detected. Attempting to start ChargeMonitor.")

            val serviceIntent = Intent(context, ChargeMonitor::class.java)
            
            // 2. Exception handling safeguards against strict Android 14+ background launch limitations
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } catch (e: Exception) {
                Log.e("BootCompletedReceiver", "Foreground service launch blocked by the OS post-boot", e)
            }
        }
    }
}