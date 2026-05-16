package com.example.charging.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity)
    
    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)
    
    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)
    
    @Query("SELECT * FROM alarms ORDER BY thresholdPercentage DESC")
    fun getAllAlarms(): Flow<List<AlarmEntity>>
    
    @Query("SELECT * FROM alarms WHERE alarmType = :type ORDER BY thresholdPercentage")
    fun getAlarmsByType(type: AlarmType): Flow<List<AlarmEntity>>
    
    @Query("SELECT * FROM alarms WHERE isEnabled = 1")
    fun getEnabledAlarms(): Flow<List<AlarmEntity>>
    
    @Query("SELECT * FROM alarms WHERE isEnabled = 1 AND alarmType = :type")
    fun getEnabledAlarmsByType(type: AlarmType): Flow<List<AlarmEntity>>
    
    @Query("DELETE FROM alarms WHERE id = :id")
    suspend fun deleteAlarmById(id: Int)
    
    @Query("SELECT COUNT(*) FROM alarms")
    suspend fun getAlarmCount(): Int
}