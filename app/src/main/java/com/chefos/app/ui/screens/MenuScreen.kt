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
import com.chefos.app.data.entity.MenuItem
import com.chefos.app.data.entity.Recipe
import com.chefos.app.data.entity.SaleRecord
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun MenuScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<MenuItem>>(emptyList()) }
    var recipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var sales by remember { mutableStateOf<List<SaleRecord>>(emptyList()) }
    var costs by remember { mutableStateOf<Map<Long, Double>>(emptyMap()) }
    var showMenu by remember { mutableStateOf(false) }
    var showSale by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Main") }
    var recipeId by remember { mutableStateOf<Long?>(null) }
    var price by remember { mutableStateOf("") }
    var tax by remember { mutableStateOf("0") }
    var description by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(true) }

    var saleMenuId by remember { mutableStateOf<Long?>(null) }
    var saleQty by remember { mutableStateOf("1") }
    var salePrice by remember { mutableStateOf("") }
    var saleDate by remember { mutableStateOf(Time.today()) }
    var saleChannel by remember { mutableStateOf("Dapur") }
    var saleNote by remember { mutableStateOf("") }
    var saleMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(repository, refresh) {
        items = repository.menuItems()
        recipes = repository.recipes()
        sales = repository.sales()
        val loadedCosts = mutableMapOf<Long, Double>()
        for (item in items) {
            item.recipeId?.let { rid -> loadedCosts[item.id] = runCatching { repository.recipeCost(rid).perYield }.getOrDefault(0.0) }
        }
        costs = loadedCosts
    }

    val recipeName = { id: Long? -> recipes.firstOrNull { it.id == id }?.name ?: "Tanpa resep" }

    ScreenScaffold(
        title = "Menu",
        subtitle = "Katalog, harga, dan penjualan",
        actions = {
            Row {
                TextButton(onClick = {
                    code = ""; name = ""; category = "Main"; recipeId = recipes.firstOrNull()?.id; price = ""; tax = "0"; description = ""; active = true
                    showMenu = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Menu")
                }
                TextButton(onClick = {
                    saleMenuId = items.firstOrNull()?.id
                    saleQty = "1"
                    salePrice = ""
                    saleDate = Time.today()
                    saleChannel = "Dapur"
                    saleNote = ""
                    showSale = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("Jual")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            Text("Katalog menu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (items.isEmpty()) Text("Belum ada menu.") else items.forEach { item ->
                val cost = costs[item.id] ?: 0.0
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${item.code} • ${item.category} • ${recipeName(item.recipeId)}")
                        Text("Harga jual: ${Money(item.sellingPrice)} • biaya: ${Money(cost)} • margin: ${Money(item.sellingPrice - cost)}")
                        Text("Pajak: ${item.taxRate}% • status: ${if (item.active) "aktif" else "nonaktif"}", style = MaterialTheme.typography.bodySmall)
                        if (item.description.isNotBlank()) Text(item.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Penjualan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (sales.isEmpty()) Text("Belum ada penjualan.") else sales.take(50).forEach { sale ->
                val menu = items.firstOrNull { it.id == sale.menuItemId }
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(menu?.name ?: "Menu", fontWeight = FontWeight.SemiBold)
                            Text("${sale.saleDate} • ${sale.qty} • ${sale.channel}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(Money(sale.total), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = { Text("Tambah menu") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Kode") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Kategori") }, modifier = Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { recipeId = recipes.firstOrNull()?.id }, modifier = Modifier.fillMaxWidth()) {
                            Text("Resep: ${recipeName(recipeId)}")
                        }
                    }
                    if (recipes.isEmpty()) Text("Tambahkan resep terlebih dahulu.", color = MaterialTheme.colorScheme.error) else {
                        recipes.forEach { item ->
                            TextButton(onClick = { recipeId = item.id }) { Text("${item.name} (${item.code})") }
                        }
                    }
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Harga jual") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tax, onValueChange = { tax = it }, label = { Text("Pajak %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = price.toDoubleOrNull() ?: 0.0
                    if (code.isBlank() || name.isBlank()) {
                        message = "Kode dan nama menu wajib diisi"
                    } else {
                        scope.launch {
                            val id = repository.addMenuItem(
                                MenuItem(
                                    code = code.trim(),
                                    name = name.trim(),
                                    category = category.ifBlank { "Main" },
                                    recipeId = recipeId,
                                    sellingPrice = p,
                                    taxRate = tax.toDoubleOrNull() ?: 0.0,
                                    active = active,
                                    description = description
                                )
                            )
                            if (id > 0) {
                                showMenu = false
                                message = "Menu ditambahkan"
                                items = repository.menuItems()
                            } else {
                                message = "Gagal menambahkan menu"
                            }
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showMenu = false }) { Text("Batal") } }
        )
    }

    if (showSale) {
        AlertDialog(
            onDismissRequest = { showSale = false },
            title = { Text("Catat penjualan") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { saleMenuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Menu: ${items.firstOrNull { it.id == saleMenuId }?.name ?: "Pilih menu"}")
                        }
                        DropdownMenu(expanded = saleMenuOpen, onDismissRequest = { saleMenuOpen = false }) {
                            items.forEach { item ->
                                DropdownMenuItem(text = { Text("${item.name} (${item.code})") }, onClick = {
                                    saleMenuId = item.id
                                    salePrice = item.sellingPrice.toString()
                                    saleMenuOpen = false
                                })
                            }
                        }
                    }
                    OutlinedTextField(value = saleQty, onValueChange = { saleQty = it }, label = { Text("Qty") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = salePrice, onValueChange = { salePrice = it }, label = { Text("Harga satuan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = saleDate, onValueChange = { saleDate = it }, label = { Text("Tanggal") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = saleChannel, onValueChange = { saleChannel = it }, label = { Text("Channel") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = saleNote, onValueChange = { saleNote = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val menuId = saleMenuId
                    val qty = saleQty.toDoubleOrNull()
                    val price = salePrice.toDoubleOrNull()
                    if (menuId == null || qty == null || qty <= 0.0 || price == null || price < 0.0) {
                        message = "Pilih menu dan isi qty/harga"
                    } else {
                        scope.launch {
                            repository.addSale(
                                SaleRecord(
                                    menuItemId = menuId,
                                    saleDate = saleDate,
                                    qty = qty,
                                    unitPrice = price,
                                    total = qty * price,
                                    channel = saleChannel.ifBlank { "Dapur" },
                                    note = saleNote,
                                    createdAt = Time.now()
                                )
                            )
                            showSale = false
                            message = "Penjualan dicatat"
                            sales = repository.sales()
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showSale = false }) { Text("Batal") } }
        )
    }
}