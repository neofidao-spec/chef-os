package com.chefos.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.data.repo.DashboardData
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScrollContent
import com.chefos.app.ui.components.StatCard
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    repository: ChefRepository,
    refresh: Int
) {
    val scope = rememberCoroutineScope()
    var data by remember { mutableStateOf<DashboardData?>(null) }

    LaunchedEffect(repository, refresh) {
        data = repository.dashboard()
    }

    val current = data
    if (current == null) {
        Text("Memuat data...", Modifier.padding(24.dp))
        return
    }

    ScrollContent {
        Text("Ringkasan operasional", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Data tersimpan offline di perangkat ini.", style = MaterialTheme.typography.bodySmall)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Penjualan hari ini", Money(current.salesToday), Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            StatCard("Food cost hari ini", Money(current.foodCostToday), Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Nilai inventori", Money(current.inventoryValue), Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            StatCard("Tugas terbuka", current.openTasks.toString(), Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Gagal suhu", current.safetyFails.toString(), Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            StatCard("Stok rendah", current.lowStockCount.toString(), Modifier.weight(1f))
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Peringatan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Batch segera kedaluwarsa: ${current.expiringCount}")
                Text("Bahan di bawah minimum: ${current.lowStockCount}")
                Text("Tugas belum selesai: ${current.openTasks}")
            }
        }

        Text("Penjualan terbaru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        val menuNames = current.menuItems.associate { it.id to it.name }
        if (current.recentSales.isEmpty()) {
            Text("Belum ada penjualan.", style = MaterialTheme.typography.bodyMedium)
        } else {
            current.recentSales.take(20).forEach { sale ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(menuNames[sale.menuItemId] ?: "Menu", fontWeight = FontWeight.SemiBold)
                            Text(sale.saleDate, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${sale.qty} x ${Money(sale.unitPrice)}\n${Money(sale.total)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
