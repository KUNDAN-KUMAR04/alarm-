package com.example.charging.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.charging.data.db.AlarmDao
import com.example.charging.data.db.AlarmEntity
import com.example.charging.data.db.AlarmType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmsViewModel(private val alarmDao: AlarmDao) : ViewModel() {
    
    val allAlarms: StateFlow<List<AlarmEntity>> = 
        alarmDao.getAllAlarms()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val increasingAlarms: StateFlow<List<AlarmEntity>> =
        alarmDao.getAlarmsByType(AlarmType.INCREASING)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val decreasingAlarms: StateFlow<List<AlarmEntity>> =
        alarmDao.getAlarmsByType(AlarmType.DECREASING)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    fun addAlarm(
        thresholdPercentage: Int,
        alarmType: AlarmType,
        soundUri: String? = null,
        vibrationPattern: String? = null,
        volumeLevel: Int = 100,
        repeatCount: Int = 1
    ) {
        if (thresholdPercentage !in 0..100) return
        
        viewModelScope.launch {
            val alarm = AlarmEntity(
                thresholdPercentage = thresholdPercentage,
                alarmType = alarmType,
                soundUri = soundUri,
                vibrationPattern = vibrationPattern,
                volumeLevel = volumeLevel,
                repeatCount = repeatCount
            )
            alarmDao.insertAlarm(alarm)
        }
    }
    
    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            alarmDao.deleteAlarm(alarm)
        }
    }
    
    fun toggleAlarmEnabled(alarm: AlarmEntity) {
        viewModelScope.launch {
            alarmDao.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }
    
    fun updateAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            alarmDao.updateAlarm(alarm)
        }
    }
    
    fun deleteAlarmById(id: Int) {
        viewModelScope.launch {
            alarmDao.deleteAlarmById(id)
        }
    }
}