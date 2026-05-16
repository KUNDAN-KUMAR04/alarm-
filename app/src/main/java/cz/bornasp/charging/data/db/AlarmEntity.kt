package com.example.charging.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val thresholdPercentage: Int,
    val alarmType: AlarmType,
    val isEnabled: Boolean = true,
    val soundUri: String? = null,
    val vibrationPattern: String? = null,
    val volumeLevel: Int = 100,
    val repeatCount: Int = 1,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class AlarmType {
    INCREASING,  // Alarm when battery charges UP TO this level
    DECREASING   // Alarm when battery discharges DOWN TO this level
}