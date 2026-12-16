package com.chefos.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chefos.app.data.Time
import com.chefos.app.data.entity.CleaningLog
import com.chefos.app.data.entity.Employee
import com.chefos.app.data.entity.SafetyLimit
import com.chefos.app.data.entity.TemperatureLog
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun SafetyScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var logs by remember { mutableStateOf<List<TemperatureLog>>(emptyList()) }
    var cleanings by remember { mutableStateOf<List<CleaningLog>>(emptyList()) }
    var limits by remember { mutableStateOf<List<SafetyLimit>>(emptyList()) }
    var employees by remember { mutableStateOf<List<Employee>>(emptyList()) }
    var showTemp by remember { mutableStateOf(false) }
    var showCleaning by remember { mutableStateOf(false) }
    var showLimit by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    var processArea by remember { mutableStateOf("Dapur") }
    var parameter by remember { mutableStateOf("Suhu pendingin") }
    var temperature by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("C") }
    var result by remember { mutableStateOf("ok") }
    var corrective by remember { mutableStateOf("") }
    var tempEmployee by remember { mutableStateOf<Long?>(null) }
    var tempMenu by remember { mutableStateOf(false) }

    var cleanArea by remember { mutableStateOf("Dapur") }
    var cleanTask by remember { mutableStateOf("") }
    var cleanAt by remember { mutableStateOf(Time.today()) }
    var cleanEmployee by remember { mutableStateOf<Long?>(null) }
    var cleanMenu by remember { mutableStateOf(false) }

    var limitArea by remember { mutableStateOf("Dapur") }
    var limitParameter by remember { mutableStateOf("Suhu pendingin") }
    var minTemp by remember { mutableStateOf("") }
    var maxTemp by remember { mutableStateOf("") }
    var limitUnit by remember { mutableStateOf("C") }
    var limitNote by remember { mutableStateOf("") }

    LaunchedEffect(repository, refresh) {
        logs = repository.temperatureLogs()
        cleanings = repository.cleaningLogs()
        limits = repository.safetyLimits()
        employees = repository.employees()
    }

    ScreenScaffold(
        title = "Keamanan pangan",
        subtitle = "Suhu, checklist, dan batas aman",
        actions = {
            Row {
                TextButton(onClick = { showLimit = true }) { Text("Batas") }
                TextButton(onClick = {
                    processArea = "Dapur"
                    parameter = "Suhu pendingin"
                    temperature = ""
                    unit = "C"
                    result = "ok"
                    corrective = ""
                    showTemp = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Suhu")
                }
                TextButton(onClick = {
                    cleanArea = "Dapur"
                    cleanTask = ""
                    cleanAt = Time.today()
                    showCleaning = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Checklist")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            Text("Catatan suhu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (logs.isEmpty()) Text("Belum ada catatan suhu.") else logs.take(50).forEach { log ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${log.processArea} • ${log.parameter}: ${log.temperature} ${log.unit}", fontWeight = FontWeight.SemiBold)
                        Text("${log.checkedAt} • hasil: ${log.result} • ${employees.firstOrNull { it.id == log.employeeId }?.name ?: "Tanpa staf"}", style = MaterialTheme.typography.bodySmall)
                        if (log.correctiveAction.isNotBlank()) Text("Tindakan: ${log.correctiveAction}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Checklist kebersihan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (cleanings.isEmpty()) Text("Belum ada checklist.") else cleanings.take(50).forEach { log ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${log.area} • ${log.task}", fontWeight = FontWeight.SemiBold)
                            Text("${log.scheduledAt} • ${log.status} • ${employees.firstOrNull { it.id == log.employeeId }?.name ?: "Tanpa staf"}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (log.status != "done") {
                            TextButton(onClick = {
                                scope.launch {
                                    repository.completeCleaning(log.id)
                                    cleanings = repository.cleaningLogs()
                                }
                            }) { Text("Selesai") }
                        }
                    }
                }
            }
            Text("Batas aman", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (limits.isEmpty()) Text("Belum ada batas.") else limits.forEach { limit ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${limit.processArea} • ${limit.parameter}", fontWeight = FontWeight.SemiBold)
                        Text("${limit.minTemp ?: "-"} – ${limit.maxTemp ?: "-"} ${limit.unit}", style = MaterialTheme.typography.bodySmall)
                        if (limit.note.isNotBlank()) Text(limit.note, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Karyawan terdaftar: ${employees.size}", style = MaterialTheme.typography.bodySmall)
        }
    }

    if (showTemp) {
        AlertDialog(
            onDismissRequest = { showTemp = false },
            title = { Text("Catat suhu") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = processArea, onValueChange = { processArea = it }, label = { Text("Area proses") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = parameter, onValueChange = { parameter = it }, label = { Text("Parameter") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = temperature, onValueChange = { temperature = it }, label = { Text("Suhu") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Satuan") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = result, onValueChange = { result = it }, label = { Text("Hasil") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = corrective, onValueChange = { corrective = it }, label = { Text("Tindakan korektif") }, modifier = Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { tempMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Staf: ${employees.firstOrNull { it.id == tempEmployee }?.name ?: "Pilih staf"}")
                        }
                        DropdownMenu(expanded = tempMenu, onDismissRequest = { tempMenu = false }) {
                            employees.forEach { item ->
                                DropdownMenuItem(text = { Text(item.name) }, onClick = { tempEmployee = item.id; tempMenu = false })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val temp = temperature.toDoubleOrNull()
                    if (temp == null) {
                        message = "Suhu harus berupa angka"
                    } else {
                        scope.launch {
                            repository.addTemperatureLog(
                                TemperatureLog(
                                    processArea = processArea.ifBlank { "Dapur" },
                                    parameter = parameter.ifBlank { "Suhu" },
                                    temperature = temp,
                                    unit = unit.ifBlank { "C" },
                                    checkedAt = Time.now(),
                                    employeeId = tempEmployee,
                                    result = result.ifBlank { "ok" },
                                    correctiveAction = corrective,
                                    createdAt = Time.now()
                                )
                            )
                            showTemp = false
                            message = "Catatan suhu disimpan"
                            logs = repository.temperatureLogs()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showTemp = false }) { Text("Batal") } }
        )
    }

    if (showCleaning) {
        AlertDialog(
            onDismissRequest = { showCleaning = false },
            title = { Text("Checklist kebersihan") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cleanArea, onValueChange = { cleanArea = it }, label = { Text("Area") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cleanTask, onValueChange = { cleanTask = it }, label = { Text("Tugas") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cleanAt, onValueChange = { cleanAt = it }, label = { Text("Jadwal") }, modifier = Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { cleanMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Staf: ${employees.firstOrNull { it.id == cleanEmployee }?.name ?: "Pilih staf"}")
                        }
                        DropdownMenu(expanded = cleanMenu, onDismissRequest = { cleanMenu = false }) {
                            employees.forEach { item ->
                                DropdownMenuItem(text = { Text(item.name) }, onClick = { cleanEmployee = item.id; cleanMenu = false })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (cleanTask.isBlank()) {
                        message = "Isi tugas checklist"
                    } else {
                        scope.launch {
                            repository.addCleaningLog(
                                CleaningLog(
                                    area = cleanArea.ifBlank { "Dapur" },
                                    task = cleanTask.trim(),
                                    scheduledAt = cleanAt,
                                    employeeId = cleanEmployee,
                                    status = "scheduled",
                                    createdAt = Time.now()
                                )
                            )
                            showCleaning = false
                            message = "Checklist dibuat"
                            cleanings = repository.cleaningLogs()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showCleaning = false }) { Text("Batal") } }
        )
    }

    if (showLimit) {
        AlertDialog(
            onDismissRequest = { showLimit = false },
            title = { Text("Batas aman") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = limitArea, onValueChange = { limitArea = it }, label = { Text("Area proses") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = limitParameter, onValueChange = { limitParameter = it }, label = { Text("Parameter") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = minTemp, onValueChange = { minTemp = it }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = maxTemp, onValueChange = { maxTemp = it }, label = { Text("Max") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = limitUnit, onValueChange = { limitUnit = it }, label = { Text("Satuan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = limitNote, onValueChange = { limitNote = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val min = minTemp.toDoubleOrNull()
                    val max = maxTemp.toDoubleOrNull()
                    if (min == null && max == null) {
                        message = "Isi batas min atau max"
                    } else {
                        scope.launch {
                            repository.addSafetyLimit(
                                SafetyLimit(
                                    processArea = limitArea.ifBlank { "Dapur" },
                                    parameter = limitParameter.ifBlank { "Suhu" },
                                    minTemp = min,
                                    maxTemp = max,
                                    unit = limitUnit.ifBlank { "C" },
                                    note = limitNote
                                )
                            )
                            showLimit = false
                            message = "Batas aman disimpan"
                            limits = repository.safetyLimits()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showLimit = false }) { Text("Batal") } }
        )
    }
}