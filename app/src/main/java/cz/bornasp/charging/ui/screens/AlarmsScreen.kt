package com.example.charging.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.charging.data.db.AlarmEntity
import com.example.charging.data.db.AlarmType
import com.example.charging.ui.viewmodel.AlarmsViewModel

@Composable
fun AlarmsScreen(viewModel: AlarmsViewModel) {
    val allAlarms by viewModel.allAlarms.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Alarm")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (allAlarms.isEmpty()) {
                EmptyAlarmsView()
            } else {
                AlarmsList(
                    alarms = allAlarms,
                    onDeleteAlarm = { viewModel.deleteAlarm(it) },
                    onToggleEnabled = { viewModel.toggleAlarmEnabled(it) }
                )
            }
        }
    }
    
    if (showAddDialog) {
        AddAlarmDialog(
            onDismiss = { showAddDialog = false },
            onAddAlarm = { threshold, type ->
                viewModel.addAlarm(
                    thresholdPercentage = threshold,
                    alarmType = type,
                    vibrationPattern = "0,200,100,200" // Default pattern
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AlarmsList(
    alarms: List<AlarmEntity>,
    onDeleteAlarm: (AlarmEntity) -> Unit,
    onToggleEnabled: (AlarmEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(alarms) { alarm ->
            AlarmCard(
                alarm = alarm,
                onDelete = { onDeleteAlarm(alarm) },
                onToggleEnabled = { onToggleEnabled(alarm) }
            )
        }
    }
}

@Composable
fun AlarmCard(
    alarm: AlarmEntity,
    onDelete: () -> Unit,
    onToggleEnabled: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${alarm.thresholdPercentage}%",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = when (alarm.alarmType) {
                        AlarmType.INCREASING -> "Charge Up To"
                        AlarmType.DECREASING -> "Charge Down To"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { onToggleEnabled() }
                )
                
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun AddAlarmDialog(
    onDismiss: () -> Unit,
    onAddAlarm: (Int, AlarmType) -> Unit
) {
    var threshold by remember { mutableStateOf("80") }
    var alarmType by remember { mutableStateOf(AlarmType.INCREASING) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Battery Alarm") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = threshold,
                    onValueChange = { threshold = it.filter { c -> c.isDigit() } },
                    label = { Text("Battery Level (%)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Text(
                    "Alarm Type:",
                    style = MaterialTheme.typography.bodySmall
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AlarmType.values().forEach { type ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = alarmType == type,
                                onClick = { alarmType = type }
                            )
                            Text(
                                text = when (type) {
                                    AlarmType.INCREASING -> "Charge Up To (plugged in)"
                                    AlarmType.DECREASING -> "Charge Down To (unplugged)"
                                },
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    threshold.toIntOrNull()?.let { value ->
                        if (value in 0..100) {
                            onAddAlarm(value, alarmType)
                        }
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EmptyAlarmsView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "No alarms set",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Tap + button to create a battery alarm",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

