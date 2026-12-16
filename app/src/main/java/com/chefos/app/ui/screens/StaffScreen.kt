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
import com.chefos.app.data.entity.Attendance
import com.chefos.app.data.entity.Employee
import com.chefos.app.data.entity.KitchenTask
import com.chefos.app.data.entity.Shift
import com.chefos.app.data.entity.TrainingRecord
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun StaffScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var employees by remember { mutableStateOf<List<Employee>>(emptyList()) }
    var tasks by remember { mutableStateOf<List<KitchenTask>>(emptyList()) }
    var attendance by remember { mutableStateOf<List<Attendance>>(emptyList()) }
    var trainings by remember { mutableStateOf<List<TrainingRecord>>(emptyList()) }
    var shifts by remember { mutableStateOf<List<Shift>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }

    var showEmployee by remember { mutableStateOf(false) }
    var showTask by remember { mutableStateOf(false) }
    var showAttendance by remember { mutableStateOf(false) }
    var showTraining by remember { mutableStateOf(false) }
    var showShift by remember { mutableStateOf(false) }

    var empCode by remember { mutableStateOf("") }
    var empName by remember { mutableStateOf("") }
    var empPosition by remember { mutableStateOf("") }
    var empStation by remember { mutableStateOf("") }
    var empPhone by remember { mutableStateOf("") }
    var empEmail by remember { mutableStateOf("") }
    var empHire by remember { mutableStateOf("") }

    var taskTitle by remember { mutableStateOf("") }
    var taskDate by remember { mutableStateOf(Time.today()) }
    var taskStation by remember { mutableStateOf("Dapur") }
    var taskPriority by remember { mutableStateOf("normal") }
    var taskNotes by remember { mutableStateOf("") }
    var taskAssignee by remember { mutableStateOf<Long?>(null) }
    var taskMenu by remember { mutableStateOf(false) }

    var attEmployee by remember { mutableStateOf<Long?>(null) }
    var attDate by remember { mutableStateOf(Time.today()) }
    var attCheckIn by remember { mutableStateOf("") }
    var attCheckOut by remember { mutableStateOf("") }
    var attStatus by remember { mutableStateOf("present") }
    var attMenu by remember { mutableStateOf(false) }

    var trainEmployee by remember { mutableStateOf<Long?>(null) }
    var trainTitle by remember { mutableStateOf("") }
    var trainCategory by remember { mutableStateOf("Sertifikasi") }
    var trainDate by remember { mutableStateOf("") }
    var trainScore by remember { mutableStateOf("") }
    var trainExpiry by remember { mutableStateOf("") }
    var trainNotes by remember { mutableStateOf("") }
    var trainMenu by remember { mutableStateOf(false) }

    var shiftName by remember { mutableStateOf("") }
    var shiftDate by remember { mutableStateOf(Time.today()) }
    var shiftStart by remember { mutableStateOf("07:00") }
    var shiftEnd by remember { mutableStateOf("15:00") }

    LaunchedEffect(repository, refresh) {
        employees = repository.employees()
        tasks = repository.tasks()
        attendance = repository.attendance()
        trainings = repository.trainingRecords()
        shifts = repository.shifts()
    }

    val employeeName = { id: Long? -> employees.firstOrNull { it.id == id }?.name ?: "Belum diisi" }

    ScreenScaffold(
        title = "Karyawan",
        subtitle = "Karyawan, tugas, absensi, dan training",
        actions = {
            Row {
                TextButton(onClick = {
                    empCode = ""; empName = ""; empPosition = ""; empStation = ""; empPhone = ""; empEmail = ""; empHire = ""
                    showEmployee = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Karyawan")
                }
                TextButton(onClick = {
                    taskTitle = ""; taskDate = Time.today(); taskStation = "Dapur"; taskPriority = "normal"; taskNotes = ""; taskAssignee = employees.firstOrNull()?.id
                    showTask = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Tugas")
                }
                TextButton(onClick = {
                    attEmployee = employees.firstOrNull()?.id; attDate = Time.today(); attCheckIn = ""; attCheckOut = ""; attStatus = "present"
                    showAttendance = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Absensi")
                }
                TextButton(onClick = {
                    trainEmployee = employees.firstOrNull()?.id; trainTitle = ""; trainCategory = "Sertifikasi"; trainDate = ""; trainScore = ""; trainExpiry = ""; trainNotes = ""
                    showTraining = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Training")
                }
                TextButton(onClick = {
                    shiftName = ""; shiftDate = Time.today(); shiftStart = "07:00"; shiftEnd = "15:00"
                    showShift = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Shift")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            Text("Karyawan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (employees.isEmpty()) Text("Belum ada karyawan.") else employees.forEach { employee ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(employee.name, fontWeight = FontWeight.SemiBold)
                        Text("${employee.employeeCode} • ${employee.position}", style = MaterialTheme.typography.bodySmall)
                        Text("${employee.station} • ${employee.phone}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Tugas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (tasks.isEmpty()) Text("Belum ada tugas.") else tasks.take(50).forEach { task ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(task.title, fontWeight = FontWeight.SemiBold)
                            Text("${task.date} • ${task.station} • ${task.status} • ${employeeName(task.assigneeId)}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (task.status != "done") {
                            TextButton(onClick = {
                                scope.launch {
                                    repository.completeTask(task.id, true)
                                    tasks = repository.tasks()
                                }
                            }) { Text("Selesai") }
                        }
                    }
                }
            }
            Text("Absensi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (attendance.isEmpty()) Text("Belum ada absensi.") else attendance.take(50).forEach { item ->
                Card(Modifier.fillMaxWidth()) {
                    Text("${employeeName(employees.find { it.id == item.employeeId }?.id)} • ${item.date} • ${item.status} • in ${item.checkIn ?: "-"} out ${item.checkOut ?: "-"}", modifier = Modifier.padding(12.dp))
                }
            }
            Text("Training", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (trainings.isEmpty()) Text("Belum ada training.") else trainings.take(50).forEach { item ->
                Card(Modifier.fillMaxWidth()) {
                    Text("${employeeName(employees.find { it.id == item.employeeId }?.id)} • ${item.title} • ${item.conductedDate ?: "-"} • skor ${item.score ?: "-"}", modifier = Modifier.padding(12.dp))
                }
            }
            Text("Shift", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (shifts.isEmpty()) Text("Belum ada shift.") else shifts.take(50).forEach { item ->
                Card(Modifier.fillMaxWidth()) {
                    Text("${item.date} • ${item.name} • ${item.startTime}–${item.endTime}", modifier = Modifier.padding(12.dp))
                }
            }
        }
    }

    if (showEmployee) {
        AlertDialog(
            onDismissRequest = { showEmployee = false },
            title = { Text("Tambah karyawan") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = empCode, onValueChange = { empCode = it }, label = { Text("Kode karyawan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = empName, onValueChange = { empName = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = empPosition, onValueChange = { empPosition = it }, label = { Text("Jabatan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = empStation, onValueChange = { empStation = it }, label = { Text("Staasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = empPhone, onValueChange = { empPhone = it }, label = { Text("Telepon") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = empEmail, onValueChange = { empEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = empHire, onValueChange = { empHire = it }, label = { Text("Tanggal bergabung") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (empCode.isBlank() || empName.isBlank()) {
                        message = "Kode dan nama wajib diisi"
                    } else {
                        scope.launch {
                            val id = repository.addEmployee(
                                Employee(
                                    employeeCode = empCode.trim(),
                                    name = empName.trim(),
                                    position = empPosition.ifBlank { "Staf" },
                                    station = empStation,
                                    phone = empPhone,
                                    email = empEmail,
                                    hireDate = empHire.ifBlank { null },
                                    createdAt = Time.now()
                                )
                            )
                            if (id > 0) {
                                showEmployee = false
                                message = "Karyawan ditambahkan"
                                employees = repository.employees()
                            } else {
                                message = "Gagal menambah karyawan"
                            }
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showEmployee = false }) { Text("Batal") } }
        )
    }

    if (showTask) {
        AlertDialog(
            onDismissRequest = { showTask = false },
            title = { Text("Tambah tugas") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = taskTitle, onValueChange = { taskTitle = it }, label = { Text("Judul tugas") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = taskDate, onValueChange = { taskDate = it }, label = { Text("Tanggal") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = taskStation, onValueChange = { taskStation = it }, label = { Text("Staasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = taskPriority, onValueChange = { taskPriority = it }, label = { Text("Prioritas") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = taskNotes, onValueChange = { taskNotes = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { taskMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Penanggung jawab: ${employeeName(taskAssignee)}")
                        }
                        DropdownMenu(expanded = taskMenu, onDismissRequest = { taskMenu = false }) {
                            employees.forEach { item ->
                                DropdownMenuItem(text = { Text(item.name) }, onClick = { taskAssignee = item.id; taskMenu = false })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (taskTitle.isBlank()) {
                        message = "Judul tugas wajib diisi"
                    } else {
                        scope.launch {
                            repository.addTask(
                                KitchenTask(
                                    title = taskTitle.trim(),
                                    date = taskDate,
                                    station = taskStation.ifBlank { "Dapur" },
                                    assigneeId = taskAssignee,
                                    priority = taskPriority.ifBlank { "normal" },
                                    status = "open",
                                    notes = taskNotes,
                                    createdAt = Time.now()
                                )
                            )
                            showTask = false
                            message = "Tugas dibuat"
                            tasks = repository.tasks()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showTask = false }) { Text("Batal") } }
        )
    }

    if (showAttendance) {
        AlertDialog(
            onDismissRequest = { showAttendance = false },
            title = { Text("Tambah absensi") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { attMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Karyawan: ${employeeName(attEmployee)}")
                        }
                        DropdownMenu(expanded = attMenu, onDismissRequest = { attMenu = false }) {
                            employees.forEach { item ->
                                DropdownMenuItem(text = { Text(item.name) }, onClick = { attEmployee = item.id; attMenu = false })
                            }
                        }
                    }
                    OutlinedTextField(value = attDate, onValueChange = { attDate = it }, label = { Text("Tanggal") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = attCheckIn, onValueChange = { attCheckIn = it }, label = { Text("Check-in") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = attCheckOut, onValueChange = { attCheckOut = it }, label = { Text("Check-out") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = attStatus, onValueChange = { attStatus = it }, label = { Text("Status") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val emp = attEmployee
                    if (emp == null) {
                        message = "Pilih karyawan"
                    } else {
                        scope.launch {
                            repository.addAttendance(
                                Attendance(
                                    employeeId = emp,
                                    date = attDate,
                                    checkIn = attCheckIn.ifBlank { null },
                                    checkOut = attCheckOut.ifBlank { null },
                                    status = attStatus.ifBlank { "present" }
                                )
                            )
                            showAttendance = false
                            message = "Absensi disimpan"
                            attendance = repository.attendance()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAttendance = false }) { Text("Batal") } }
        )
    }

    if (showTraining) {
        AlertDialog(
            onDismissRequest = { showTraining = false },
            title = { Text("Tambah training") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { trainMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Karyawan: ${employeeName(trainEmployee)}")
                        }
                        DropdownMenu(expanded = trainMenu, onDismissRequest = { trainMenu = false }) {
                            employees.forEach { item ->
                                DropdownMenuItem(text = { Text(item.name) }, onClick = { trainEmployee = item.id; trainMenu = false })
                            }
                        }
                    }
                    OutlinedTextField(value = trainTitle, onValueChange = { trainTitle = it }, label = { Text("Judul training") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = trainCategory, onValueChange = { trainCategory = it }, label = { Text("Kategori") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = trainDate, onValueChange = { trainDate = it }, label = { Text("Tanggal pelaksanaan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = trainScore, onValueChange = { trainScore = it }, label = { Text("Skor") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = trainExpiry, onValueChange = { trainExpiry = it }, label = { Text("Kedaluwarsa") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = trainNotes, onValueChange = { trainNotes = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val emp = trainEmployee
                    if (emp == null || trainTitle.isBlank()) {
                        message = "Pilih karyawan dan isi judul training"
                    } else {
                        scope.launch {
                            repository.addTraining(
                                TrainingRecord(
                                    employeeId = emp,
                                    title = trainTitle.trim(),
                                    category = trainCategory.ifBlank { "Sertifikasi" },
                                    conductedDate = trainDate.ifBlank { null },
                                    score = trainScore.toDoubleOrNull(),
                                    expiryDate = trainExpiry.ifBlank { null },
                                    notes = trainNotes,
                                    createdAt = Time.now()
                                )
                            )
                            showTraining = false
                            message = "Training dicatat"
                            trainings = repository.trainingRecords()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showTraining = false }) { Text("Batal") } }
        )
    }

    if (showShift) {
        AlertDialog(
            onDismissRequest = { showShift = false },
            title = { Text("Tambah shift") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = shiftName, onValueChange = { shiftName = it }, label = { Text("Nama shift") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = shiftDate, onValueChange = { shiftDate = it }, label = { Text("Tanggal") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = shiftStart, onValueChange = { shiftStart = it }, label = { Text("Mulai") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = shiftEnd, onValueChange = { shiftEnd = it }, label = { Text("Selesai") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (shiftName.isBlank()) {
                        message = "Nama shift wajib diisi"
                    } else {
                        scope.launch {
                            repository.addShift(
                                Shift(
                                    date = shiftDate,
                                    name = shiftName.trim(),
                                    startTime = shiftStart,
                                    endTime = shiftEnd,
                                    createdAt = Time.now()
                                )
                            )
                            showShift = false
                            message = "Shift ditambahkan"
                            shifts = repository.shifts()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showShift = false }) { Text("Batal") } }
        )
    }
}