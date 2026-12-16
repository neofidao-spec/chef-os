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
import com.chefos.app.data.entity.Ingredient
import com.chefos.app.data.entity.WasteRecord
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun WasteScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var wastes by remember { mutableStateOf<List<WasteRecord>>(emptyList()) }
    var ingredients by remember { mutableStateOf<List<Ingredient>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    var ingredientId by remember { mutableStateOf<Long?>(null) }
    var qty by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Expired") }
    var reason by remember { mutableStateOf("Telah lewat masa simpan") }
    var station by remember { mutableStateOf("Dapur") }
    var wasteDate by remember { mutableStateOf(Time.today()) }
    var corrective by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(repository, refresh) {
        wastes = repository.waste()
        ingredients = repository.ingredients()
    }

    val selected = ingredients.firstOrNull { it.id == ingredientId }

    ScreenScaffold(
        title = "Waste",
        subtitle = "Catatan pemborosan bahan",
        actions = {
            TextButton(onClick = {
                ingredientId = ingredients.firstOrNull()?.id
                qty = ""
                cost = ""
                category = "Expired"
                reason = "Telah lewat masa simpan"
                station = "Dapur"
                wasteDate = Time.today()
                corrective = ""
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah")
                Spacer(Modifier.width(4.dp))
                Text("Waste")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            if (wastes.isEmpty()) {
                Text("Belum ada catatan waste.")
            } else {
                wastes.forEach { item ->
                    val ing = ingredients.firstOrNull { it.id == item.ingredientId }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(ing?.name ?: "Bahan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${item.wasteDate} • ${item.quantity} ${item.unit} • ${item.category}")
                            Text(item.reason, style = MaterialTheme.typography.bodySmall)
                            Text("Biaya: ${Money(item.cost)} • Stok: ${item.station}", style = MaterialTheme.typography.bodySmall)
                            if (item.correctiveAction.isNotBlank()) Text("Tindakan: ${item.correctiveAction}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Catat waste") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { menuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (selected == null) "Pilih bahan" else "${selected.name} (${selected.unit})")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            ingredients.forEach { item ->
                                DropdownMenuItem(text = { Text("${item.name} (${item.unit})") }, onClick = {
                                    ingredientId = item.id
                                    menuOpen = false
                                })
                            }
                        }
                    }
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Qty") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Biaya") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Kategori") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Alasan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = station, onValueChange = { station = it }, label = { Text("Staasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wasteDate, onValueChange = { wasteDate = it }, label = { Text("Tanggal") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = corrective, onValueChange = { corrective = it }, label = { Text("Tindakan korektif") }, modifier = Modifier.fillMaxWidth())
                    Text("Stok bahan akan dikurangi otomatis dari batch terlama.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val ing = selected
                    val qtyValue = qty.toDoubleOrNull()
                    val costValue = cost.toDoubleOrNull() ?: 0.0
                    if (ing == null || qtyValue == null || qtyValue <= 0.0) {
                        message = "Pilih bahan dan qty lebih dari nol"
                    } else {
                        scope.launch {
                            val id = repository.addWasteWithStock(
                                ingredientId = ing.id,
                                quantity = qtyValue,
                                unit = ing.unit,
                                cost = costValue,
                                category = category.ifBlank { "Expired" },
                                reason = reason.ifBlank { "Waste" },
                                station = station.ifBlank { "Dapur" },
                                date = wasteDate,
                                corrective = corrective,
                                recordedBy = null
                            )
                            if (id > 0) {
                                showDialog = false
                                message = "Waste dicatat dan stok berkurang"
                                wastes = repository.waste()
                            } else {
                                message = "Gagal mencatat waste: stok tidak cukup"
                            }
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }
}