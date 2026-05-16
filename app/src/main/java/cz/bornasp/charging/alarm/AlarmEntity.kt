package com.example.charging.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.OffsetDateTime

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoIncrement = true) val id: Int = 0,
    val thresholdPercentage: Int,
    val alarmType: AlarmType, // Room uses a TypeConverter or saves Enums as TEXT/INT
    val isEnabled: Int = 1, // 1 for true, 0 for false in SQLite
    val soundUri: String?,
    val vibrationPattern: String?,
    val volumeLevel: Int = 100,
    val repeatCount: Int = 1,
    val createdAt: String // Saved as TEXT (ISO-8601 string or via OffsetDateTimeConverter)
)

enum class AlarmType {
    INCREASING,
    DECREASING
}