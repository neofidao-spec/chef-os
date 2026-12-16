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
import com.chefos.app.data.entity.ProductionPlan
import com.chefos.app.data.entity.Recipe
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun ProductionScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var plans by remember { mutableStateOf<List<ProductionPlan>>(emptyList()) }
    var recipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var records by remember { mutableStateOf<Map<Long, com.chefos.app.data.entity.ProductionRecord>>(emptyMap()) }
    var showAdd by remember { mutableStateOf(false) }
    var executePlan by remember { mutableStateOf<ProductionPlan?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    var recipeId by remember { mutableStateOf<Long?>(null) }
    var planDate by remember { mutableStateOf(Time.today()) }
    var plannedQty by remember { mutableStateOf("1") }
    var station by remember { mutableStateOf("Dapur") }
    var eventName by remember { mutableStateOf("Regular") }
    var notes by remember { mutableStateOf("") }

    var producedText by remember { mutableStateOf("") }
    var wasteText by remember { mutableStateOf("") }

    LaunchedEffect(repository, refresh) {
        plans = repository.productionPlans()
        recipes = repository.recipes()
        val loadedRecords = mutableMapOf<Long, com.chefos.app.data.entity.ProductionRecord>()
        for (plan in plans) {
            repository.productionRecord(plan.id)?.let { loadedRecords[it.planId] = it }
        }
        records = loadedRecords
    }

    val recipeName = { id: Long -> recipes.firstOrNull { it.id == id }?.name ?: "Resep" }

    ScreenScaffold(
        title = "Produksi",
        subtitle = "Rencana dan eksekusi produksi",
        actions = {
            TextButton(onClick = {
                recipeId = recipes.firstOrNull()?.id
                planDate = Time.today()
                plannedQty = "1"
                station = "Dapur"
                eventName = "Regular"
                notes = ""
                showAdd = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah")
                Spacer(Modifier.width(4.dp))
                Text("Rencana")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            if (plans.isEmpty()) {
                Text("Belum ada rencana produksi.")
            } else {
                plans.forEach { plan ->
                    val record = records[plan.id]
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(plan.code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${plan.planDate} • ${recipeName(plan.recipeId)} • rencana ${plan.plannedQty}")
                            Text("Staasi: ${plan.station} • Event: ${plan.eventName} • Status: ${plan.status}")
                            if (record != null) {
                                Text("Tercatat: keluar ${record.producedQty} ${record.unit}, waste ${record.wasteQty}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (plan.status != "done") {
                                TextButton(onClick = {
                                    producedText = plan.plannedQty.toString()
                                    wasteText = "0"
                                    executePlan = plan
                                }) { Text("Jalankan produksi") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Rencana produksi") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { recipeId = recipes.firstOrNull()?.id; /* placeholder dropdown below */ }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (recipeId == null) "Pilih resep" else recipeName(recipeId!!))
                        }
                    }
                    OutlinedTextField(value = planDate, onValueChange = { planDate = it }, label = { Text("Tanggal") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = plannedQty, onValueChange = { plannedQty = it }, label = { Text("Qty rencana") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = station, onValueChange = { station = it }, label = { Text("Staasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eventName, onValueChange = { eventName = it }, label = { Text("Event") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                    Text("Pilih resep lewat daftar di bawah.", style = MaterialTheme.typography.bodySmall)
                    if (recipes.isEmpty()) {
                        Text("Tambahkan resep terlebih dahulu.", color = MaterialTheme.colorScheme.error)
                    } else {
                        recipes.take(30).forEach { item ->
                            TextButton(onClick = { recipeId = item.id }) { Text("${item.name} (${item.code})") }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val rid = recipeId
                    val qty = plannedQty.toDoubleOrNull()
                    if (rid == null || qty == null || qty <= 0.0) {
                        message = "Pilih resep dan qty lebih dari nol"
                    } else {
                        scope.launch {
                            val id = repository.addProductionPlan(
                                ProductionPlan(
                                    code = "PROD-${Time.today().replace("-", "")}-${System.currentTimeMillis() % 100000}",
                                    planDate = planDate,
                                    recipeId = rid,
                                    plannedQty = qty,
                                    station = station.ifBlank { "Dapur" },
                                    eventName = eventName.ifBlank { "Regular" },
                                    notes = notes,
                                    createdAt = Time.now()
                                )
                            )
                            if (id > 0) {
                                showAdd = false
                                message = "Rencana produksi dibuat"
                                plans = repository.productionPlans()
                            } else {
                                message = "Gagal membuat rencana"
                            }
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }

    executePlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { executePlan = null },
            title = { Text("Jalankan produksi") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${plan.code} • ${recipeName(plan.recipeId)}")
                    OutlinedTextField(value = producedText, onValueChange = { producedText = it }, label = { Text("Qty keluar") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wasteText, onValueChange = { wasteText = it }, label = { Text("Qty waste") }, modifier = Modifier.fillMaxWidth())
                    Text("Stok bahan akan dikurangi otomatis.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = producedText.toDoubleOrNull()
                    val w = wasteText.toDoubleOrNull() ?: 0.0
                    if (p == null || p <= 0.0) {
                        message = "Qty keluar harus lebih dari nol"
                    } else {
                        scope.launch {
                            val ok = repository.executeProduction(plan.id, p, w)
                            if (ok) {
                                executePlan = null
                                message = "Produksi disimpan"
                                plans = repository.productionPlans()
                                val loadedRecords = mutableMapOf<Long, com.chefos.app.data.entity.ProductionRecord>()
                                for (item in plans) repository.productionRecord(item.id)?.let { loadedRecords[it.planId] = it }
                                records = loadedRecords
                            } else {
                                message = "Gagal menjalankan produksi: stok tidak cukup"
                            }
                        }
                    }
                }) { Text("Jalankan") }
            },
            dismissButton = { TextButton(onClick = { executePlan = null }) { Text("Batal") } }
        )
    }
}