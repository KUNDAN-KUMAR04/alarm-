package com.example.charging.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import com.example.charging.data.db.AlarmEntity
import kotlinx.coroutines.*

class AlarmPlayer(private val context: Context) {
    
    private var mediaPlayer: MediaPlayer? = null
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())
    
    companion object {
        private const val TAG = "AlarmPlayer"
    }
    
    suspend fun playAlarm(alarm: AlarmEntity) = withContext(Dispatchers.Main) {
        Log.d(TAG, "Playing alarm: threshold=${alarm.thresholdPercentage}%, volume=${alarm.volumeLevel}")
        
        try {
            // Play sound
            playSound(alarm)
            
            // Play vibration pattern
            alarm.vibrationPattern?.let {
                playVibration(it)
            }
            
            // Keep playing for specified repeat count
            repeat(alarm.repeatCount - 1) {
                delay(5000) // Wait 5 seconds between repeats
                if (mediaPlayer?.isPlaying != true) {
                    playSound(alarm)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error playing alarm", e)
        }
    }
    
    private fun playSound(alarm: AlarmEntity) {
        val soundUri = when {
            !alarm.soundUri.isNullOrEmpty() -> {
                try {
                    Uri.parse(alarm.soundUri)
                } catch (e: Exception) {
                    Log.w(TAG, "Invalid sound URI, using default", e)
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                }
            }
            else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        }
        
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, soundUri)
                setVolume(
                    alarm.volumeLevel / 100f,
                    alarm.volumeLevel / 100f
                )
                prepare()
                start()
                
                Log.d(TAG, "Sound started: URI=$soundUri, volume=${alarm.volumeLevel}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error playing sound", e)
        }
    }
    
    private fun playVibration(patternString: String) {
        try {
            val pattern = patternString
                .split(",")
                .map { it.trim().toLong() }
                .toLongArray()
            
            if (pattern.isEmpty()) return
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effect = VibrationEffect.createWaveform(pattern, -1)
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, -1)
            }
            
            Log.d(TAG, "Vibration started: pattern=$patternString")
        } catch (e: Exception) {
            Log.e(TAG, "Error playing vibration", e)
        }
    }
    
    fun stop() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
            mediaPlayer = null
            vibrator?.cancel()
            Log.d(TAG, "Alarm stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping alarm", e)
        }
    }
    
    fun release() {
        stop()
        coroutineScope.cancel()
    }
}
