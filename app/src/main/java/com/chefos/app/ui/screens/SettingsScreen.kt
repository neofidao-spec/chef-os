package com.chefos.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.chefos.app.data.PasswordHash
import com.chefos.app.data.Time
import com.chefos.app.data.entity.AuditLog
import com.chefos.app.data.entity.Setting
import com.chefos.app.data.entity.User
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var audit by remember { mutableStateOf<List<AuditLog>>(emptyList()) }
    var settings by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var message by remember { mutableStateOf<String?>(null) }

    var showAddUser by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var showAddSetting by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("staff") }
    var password by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(true) }

    var settingKey by remember { mutableStateOf("") }
    var settingValue by remember { mutableStateOf("") }
    var restoreJson by remember { mutableStateOf("") }
    var showRestore by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(repository, refresh) {
        users = repository.users()
        audit = repository.auditLogs()
        settings = repository.settings()
    }

    ScreenScaffold(
        title = "Pengaturan",
        subtitle = "Pengguna, audit, dan pengaturan",
        actions = {
            Row {
                TextButton(onClick = {
                    username = ""; displayName = ""; role = "staff"; password = ""; active = true
                    editingUser = null
                    showAddUser = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Pengguna")
                }
                TextButton(onClick = {
                    settingKey = ""; settingValue = ""
                    showAddSetting = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Setelan")
                }
                TextButton(onClick = {
                    scope.launch {
                        val json = repository.backupJson()
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard.setPrimaryClip(ClipData.newPlainText("CHEF OS backup", json))
                        message = "Backup disalin ke klipboard (${json.length} karakter)"
                    }
                }) { Text("Backup") }
                TextButton(onClick = {
                    restoreJson = ""
                    showRestore = true
                }) { Text("Restore") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            Text("Pengguna", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (users.isEmpty()) Text("Belum ada pengguna.") else users.forEach { user ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(user.displayName, fontWeight = FontWeight.SemiBold)
                            Text("${user.username} • ${user.role} • ${if (user.active) "aktif" else "nonaktif"}", style = MaterialTheme.typography.bodySmall)
                        }
                        Row {
                            TextButton(onClick = {
                                editingUser = user
                                username = user.username
                                displayName = user.displayName
                                role = user.role
                                password = ""
                                active = user.active
                            }) { Text("Edit") }
                            TextButton(onClick = {
                                scope.launch {
                                    repository.deleteUser(user.id)
                                    users = repository.users()
                                    message = "Pengguna dihapus"
                                }
                            }) { Text("Hapus") }
                        }
                    }
                }
            }
            Text("Audit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (audit.isEmpty()) Text("Belum ada log audit.") else audit.take(50).forEach { log ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${log.action} • ${log.entity}", fontWeight = FontWeight.SemiBold)
                        Text("${log.createdAt} • ${log.details}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Setelan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (settings.isEmpty()) Text("Belum ada setelan.") else settings.entries.toList().sortedBy { it.key }.forEach { entry ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(entry.key, fontWeight = FontWeight.SemiBold)
                            Text(entry.value, style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = {
                            settingKey = entry.key
                            settingValue = entry.value
                            showAddSetting = true
                        }) { Text("Ubah") }
                    }
                }
            }
        }
    }

    if (showAddUser) {
        AlertDialog(
            onDismissRequest = { showAddUser = false; editingUser = null },
            title = { Text(if (editingUser == null) "Tambah pengguna" else "Edit pengguna") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Nama tampilan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Kata sandi") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { active = true }) { Text("Aktif") }
                        Button(onClick = { active = false }) { Text("Nonaktif") }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val current = editingUser
                    if (username.isBlank() || displayName.isBlank()) {
                        message = "Username dan nama wajib diisi"
                    } else if (current == null && password.isBlank()) {
                        message = "Kata sandi wajib diisi untuk pengguna baru"
                    } else {
                        scope.launch {
                            val hash = if (password.isBlank()) current?.passwordHash ?: PasswordHash.hash(password) else PasswordHash.hash(password)
                            val user = User(
                                id = current?.id ?: 0L,
                                username = username.trim(),
                                passwordHash = hash,
                                role = role.ifBlank { "staff" },
                                displayName = displayName.trim(),
                                active = active,
                                createdAt = current?.createdAt ?: Time.now()
                            )
                            if (current == null) repository.addUser(user) else repository.updateUser(user)
                            showAddUser = false
                            editingUser = null
                            message = "Pengguna disimpan"
                            users = repository.users()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddUser = false; editingUser = null }) { Text("Batal") } }
        )
    }

    if (showAddSetting) {
        AlertDialog(
            onDismissRequest = { showAddSetting = false },
            title = { Text("Setelan") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = settingKey, onValueChange = { settingKey = it }, label = { Text("Kunci") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = settingValue, onValueChange = { settingValue = it }, label = { Text("Nilai") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (settingKey.isBlank()) {
                        message = "Kunci setelan wajib diisi"
                    } else {
                        scope.launch {
                            repository.putSetting(settingKey.trim(), settingValue)
                            showAddSetting = false
                            message = "Setelan disimpan"
                            settings = repository.settings()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddSetting = false }) { Text("Batal") } }
        )
    }

    if (showRestore) {
        AlertDialog(
            onDismissRequest = { showRestore = false },
            title = { Text("Restore data") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tempel hasil Backup dari perangkat lain atau backup lama. Semua tabel akan diganti.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = restoreJson,
                        onValueChange = { restoreJson = it },
                        label = { Text("JSON backup") },
                        modifier = Modifier.fillMaxWidth().height(240.dp),
                        maxLines = 20
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (restoreJson.isBlank()) {
                        message = "Tempel JSON backup dulu"
                    } else {
                        scope.launch {
                            val ok = repository.restoreJson(restoreJson)
                            if (ok) {
                                restoreJson = ""
                                showRestore = false
                                users = repository.users()
                                audit = repository.auditLogs()
                                settings = repository.settings()
                                message = "Data berhasil dipulihkan"
                            } else {
                                message = "Gagal restore: JSON tidak valid"
                            }
                        }
                    }
                }) { Text("Restore") }
            },
            dismissButton = { TextButton(onClick = { showRestore = false }) { Text("Batal") } }
        )
    }
}