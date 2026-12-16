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
import com.chefos.app.data.entity.Ingredient
import com.chefos.app.data.entity.StockBatch
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun InventoryScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var ingredients by remember { mutableStateOf<List<Ingredient>>(emptyList()) }
    var batches by remember { mutableStateOf<List<StockBatch>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var qty by remember { mutableStateOf("") }
    var batchNo by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(repository, refresh) {
        ingredients = repository.ingredients()
        batches = repository.stockBatches()
    }

    val selected = ingredients.firstOrNull { it.id == selectedId }

    fun stockFor(ingredientId: Long): Double =
        batches.filter { it.ingredientId == ingredientId }.sumOf { it.quantity }

    ScreenScaffold(
        title = "Inventori",
        subtitle = "Stok batch dan nilai bahan",
        actions = {
            TextButton(onClick = {
                selectedId = ingredients.firstOrNull()?.id
                qty = ""
                batchNo = ""
                expiry = ""
                cost = ""
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah")
                Spacer(Modifier.width(4.dp))
                Text("Stok")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            if (ingredients.isEmpty()) {
                Text("Belum ada bahan.")
            } else {
                ingredients.forEach { ingredient ->
                    val stock = stockFor(ingredient.id)
                    val low = stock < ingredient.minStock
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(ingredient.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Stok: $stock ${ingredient.unit} • minimum: ${ingredient.minStock}")
                            Text("Biaya satuan: ${Money(ingredient.costPerUnit)}")
                            if (low) Text("Stok di bawah minimum", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Tambah stok") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { menuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (selected == null) "Pilih bahan" else "${selected.name} (${selected.unit})")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            ingredients.forEach { item ->
                                DropdownMenuItem(text = { Text("${item.name} (${item.unit})") }, onClick = {
                                    selectedId = item.id
                                    menuOpen = false
                                })
                            }
                        }
                    }
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Qty") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = batchNo, onValueChange = { batchNo = it }, label = { Text("Batch No") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = expiry, onValueChange = { expiry = it }, label = { Text("Kedaluwarsa (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Biaya satuan") }, modifier = Modifier.fillMaxWidth())
                    Text("Isi Qty, Batch, dan biaya satuan.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val ing = selected
                    if (ing == null || qty.toDoubleOrNull() == null || batchNo.isBlank()) {
                        message = "Lengkapi bahan, qty, dan batch"
                    } else {
                        scope.launch {
                            repository.addStock(
                                ingredientId = ing.id,
                                quantity = qty.toDouble(),
                                unit = ing.unit,
                                batchNo = batchNo,
                                expiryDate = expiry.ifBlank { null },
                                costPerUnit = cost.toDoubleOrNull() ?: ing.costPerUnit,
                                supplierId = null
                            )
                            showDialog = false
                            message = "Stok ditambahkan"
                            ingredients = repository.ingredients()
                            batches = repository.stockBatches()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }
}
