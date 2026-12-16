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
import com.chefos.app.data.entity.PurchaseOrder
import com.chefos.app.data.entity.PurchaseOrderItem
import com.chefos.app.data.entity.Supplier
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun PurchasingScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var pos by remember { mutableStateOf<List<PurchaseOrder>>(emptyList()) }
    var suppliers by remember { mutableStateOf<List<Supplier>>(emptyList()) }
    var ingredients by remember { mutableStateOf<List<Ingredient>>(emptyList()) }
    var itemsByPo by remember { mutableStateOf<Map<Long, List<PurchaseOrderItem>>>(emptyMap()) }
    var showPo by remember { mutableStateOf(false) }
    var showSupplier by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    var supplierId by remember { mutableStateOf<Long?>(null) }
    var ingredientId by remember { mutableStateOf<Long?>(null) }
    var qtyText by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var orderDate by remember { mutableStateOf(Time.today()) }
    var promisedDate by remember { mutableStateOf("") }
    var poNotes by remember { mutableStateOf("") }

    var supplierName by remember { mutableStateOf("") }
    var supplierContact by remember { mutableStateOf("") }
    var supplierPhone by remember { mutableStateOf("") }
    var supplierEmail by remember { mutableStateOf("") }
    var supplierAddress by remember { mutableStateOf("") }
    var supplierTerms by remember { mutableStateOf("") }

    var menuSupplier by remember { mutableStateOf(false) }
    var menuIngredient by remember { mutableStateOf(false) }

    LaunchedEffect(repository, refresh) {
        pos = repository.purchaseOrders()
        suppliers = repository.suppliers()
        ingredients = repository.ingredients()
        val loaded = mutableMapOf<Long, List<PurchaseOrderItem>>()
        for (po in pos) loaded[po.id] = repository.purchaseOrderItems(po.id)
        itemsByPo = loaded
    }

    val supplierLabel = { id: Long -> suppliers.firstOrNull { it.id == id }?.name ?: "Supplier" }
    val ingredientLabel = { id: Long -> ingredients.firstOrNull { it.id == id }?.name ?: "Bahan" }

    ScreenScaffold(
        title = "Pembelian",
        subtitle = "Supplier, pesanan, dan penerimaan",
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { showSupplier = true }) { Text("Supplier") }
                TextButton(onClick = {
                    supplierId = suppliers.firstOrNull()?.id
                    ingredientId = ingredients.firstOrNull()?.id
                    qtyText = ""
                    priceText = ""
                    orderDate = Time.today()
                    promisedDate = ""
                    poNotes = ""
                    showPo = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    Spacer(Modifier.width(4.dp))
                    Text("PO")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            Text("Supplier", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (suppliers.isEmpty()) Text("Belum ada supplier.") else suppliers.forEach { supplier ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(supplier.name, fontWeight = FontWeight.SemiBold)
                        Text(supplier.contactPerson, style = MaterialTheme.typography.bodySmall)
                        Text("${supplier.phone} • ${supplier.email}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Pesanan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (pos.isEmpty()) Text("Belum ada PO.") else pos.forEach { po ->
                val items = itemsByPo[po.id].orEmpty()
                val total = items.sumOf { it.total }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(po.code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${po.orderDate} • ${supplierLabel(po.supplierId)} • ${po.status}")
                        Text("Total: ${Money(total)} • item: ${items.size}")
                        items.forEach { item ->
                            Text("${ingredientLabel(item.ingredientId)} • ${item.quantity} ${item.unit} @ ${Money(item.unitPrice)}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (po.status != "received") {
                            TextButton(onClick = {
                                scope.launch {
                                    val ok = repository.receivePurchaseOrder(po.id, items.map { it.id to it.quantity })
                                    if (ok) {
                                        message = "Penerimaan dicatat dan stok bertambah"
                                        pos = repository.purchaseOrders()
                                        val loaded = mutableMapOf<Long, List<PurchaseOrderItem>>()
                                        for (item in pos) loaded[item.id] = repository.purchaseOrderItems(item.id)
                                        itemsByPo = loaded
                                    } else {
                                        message = "Gagal memproses penerimaan"
                                    }
                                }
                            }) { Text("Terima semua") }
                        }
                    }
                }
            }
        }
    }

    if (showSupplier) {
        AlertDialog(
            onDismissRequest = { showSupplier = false },
            title = { Text("Tambah supplier") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = supplierName, onValueChange = { supplierName = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supplierContact, onValueChange = { supplierContact = it }, label = { Text("Contact person") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supplierPhone, onValueChange = { supplierPhone = it }, label = { Text("Telepon") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supplierEmail, onValueChange = { supplierEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supplierAddress, onValueChange = { supplierAddress = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supplierTerms, onValueChange = { supplierTerms = it }, label = { Text("Keterangan pembayaran") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val id = repository.addSupplier(
                            Supplier(
                                name = supplierName.trim(),
                                contactPerson = supplierContact,
                                phone = supplierPhone,
                                email = supplierEmail,
                                address = supplierAddress,
                                paymentTerms = supplierTerms,
                                createdAt = Time.now()
                            )
                        )
                        if (id > 0) {
                            showSupplier = false
                            message = "Supplier ditambahkan"
                            suppliers = repository.suppliers()
                        } else {
                            message = "Nama supplier wajib diisi"
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showSupplier = false }) { Text("Batal") } }
        )
    }

    if (showPo) {
        AlertDialog(
            onDismissRequest = { showPo = false },
            title = { Text("Buat pesanan") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { menuSupplier = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (supplierId == null) "Pilih supplier" else supplierLabel(supplierId!!))
                        }
                        DropdownMenu(expanded = menuSupplier, onDismissRequest = { menuSupplier = false }) {
                            suppliers.forEach { item ->
                                DropdownMenuItem(text = { Text(item.name) }, onClick = { supplierId = item.id; menuSupplier = false })
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { menuIngredient = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (ingredientId == null) "Pilih bahan" else ingredientLabel(ingredientId!!))
                        }
                        DropdownMenu(expanded = menuIngredient, onDismissRequest = { menuIngredient = false }) {
                            ingredients.forEach { item ->
                                DropdownMenuItem(text = { Text("${item.name} (${item.unit})") }, onClick = { ingredientId = item.id; menuIngredient = false })
                            }
                        }
                    }
                    OutlinedTextField(value = qtyText, onValueChange = { qtyText = it }, label = { Text("Qty") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Harga satuan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = orderDate, onValueChange = { orderDate = it }, label = { Text("Tanggal order") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = promisedDate, onValueChange = { promisedDate = it }, label = { Text("Target kedatangan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = poNotes, onValueChange = { poNotes = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val sid = supplierId
                    val iid = ingredientId
                    val qty = qtyText.toDoubleOrNull()
                    val price = priceText.toDoubleOrNull()
                    if (sid == null || iid == null || qty == null || qty <= 0.0 || price == null || price < 0.0) {
                        message = "Lengkapi supplier, bahan, qty, dan harga"
                    } else {
                        scope.launch {
                            val ingredient = ingredients.firstOrNull { it.id == iid }!!
                            val item = PurchaseOrderItem(
                                poId = 0,
                                ingredientId = iid,
                                quantity = qty,
                                unit = ingredient.unit,
                                unitPrice = price,
                                total = qty * price
                            )
                            val po = PurchaseOrder(
                                code = "PO-${Time.today().replace("-", "")}-${System.currentTimeMillis() % 100000}",
                                supplierId = sid,
                                orderDate = orderDate,
                                promisedDate = promisedDate.ifBlank { null },
                                status = "ordered",
                                total = qty * price,
                                notes = poNotes,
                                createdAt = Time.now()
                            )
                            val id = repository.addPurchaseOrder(po, listOf(item))
                            if (id > 0) {
                                showPo = false
                                message = "Pesanan dibuat"
                                pos = repository.purchaseOrders()
                                val loaded = mutableMapOf<Long, List<PurchaseOrderItem>>()
                                for (item2 in pos) loaded[item2.id] = repository.purchaseOrderItems(item2.id)
                                itemsByPo = loaded
                            } else {
                                message = "Gagal membuat pesanan"
                            }
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showPo = false }) { Text("Batal") } }
        )
    }
}