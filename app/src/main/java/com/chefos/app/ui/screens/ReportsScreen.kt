package com.chefos.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScreenScaffold
import com.chefos.app.ui.components.StatCard

@Composable
fun ReportsScreen(repository: ChefRepository, refresh: Int) {
    var dashboard by remember { mutableStateOf<com.chefos.app.data.repo.DashboardData?>(null) }
    var expenses by remember { mutableStateOf<List<com.chefos.app.data.entity.OperationalExpense>>(emptyList()) }
    var waste by remember { mutableStateOf<List<com.chefos.app.data.entity.WasteRecord>>(emptyList()) }

    LaunchedEffect(repository, refresh) {
        dashboard = repository.dashboard()
        expenses = repository.expenses()
        waste = repository.waste()
    }

    val data = dashboard
    ScreenScaffold(title = "Laporan", subtitle = "Ringkasan offline") { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (data == null) {
                Text("Memuat...")
                return@Column
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Penjualan hari ini", Money(data.salesToday), Modifier.weight(1f))
                androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                StatCard("Food cost hari ini", Money(data.foodCostToday), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Inventori", Money(data.inventoryValue), Modifier.weight(1f))
                androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                StatCard("Biaya operasional", Money(expenses.sumOf { it.amount }), Modifier.weight(1f))
            }
            Text("Biaya operasional", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (expenses.isEmpty()) Text("Belum ada biaya.") else expenses.take(20).forEach { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(item.description, fontWeight = FontWeight.SemiBold)
                            Text(item.date, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(Money(item.amount), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Waste", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (waste.isEmpty()) Text("Belum ada waste.") else waste.take(20).forEach { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(item.reason, fontWeight = FontWeight.SemiBold)
                            Text("${item.wasteDate} • ${item.quantity} ${item.unit}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(Money(item.cost), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
