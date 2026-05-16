package com.example.charging.data.db

import androidx.room.TypeConverter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {
    
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    
    @TypeConverter
    fun fromLocalDateTime(date: LocalDateTime?): String? {
        return date?.format(formatter)
    }
    
    @TypeConverter
    fun toLocalDateTime(dateString: String?): LocalDateTime? {
        return dateString?.let { LocalDateTime.parse(it, formatter) }
    }
    
    @TypeConverter
    fun fromAlarmType(type: AlarmType?): String? {
        return type?.name
    }
    
    @TypeConverter
    fun toAlarmType(value: String?): AlarmType? {
        return value?.let { AlarmType.valueOf(it) }
    }
}