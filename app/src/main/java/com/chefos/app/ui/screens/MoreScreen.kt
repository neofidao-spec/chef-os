package com.chefos.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chefos.app.data.entity.User
import com.chefos.app.ui.components.ScreenScaffold

data class ModuleItem(
    val title: String,
    val description: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun MoreScreen(
    currentUser: User,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val modules = listOf(
        ModuleItem("Produksi", "Rencana dan eksekusi produksi", "production", Icons.Filled.Build),
        ModuleItem("Pembelian", "Supplier, PO, dan penerimaan", "purchasing", Icons.Filled.ShoppingCart),
        ModuleItem("Laporan", "Ringkasan, food cost, dan laporan", "reports", Icons.Filled.Assessment),
        ModuleItem("Keamanan pangan", "Suhu, checklist, dan kebersihan", "safety", Icons.Filled.Security),
        ModuleItem("Karyawan", "Karyawan, tugas, absensi, training", "staff", Icons.Filled.People),
        ModuleItem("Waste", "Catatan dan analisis pemborosan", "waste", Icons.Filled.Delete),
        ModuleItem("Menu", "Katalog, penjualan, dan klasifikasi", "menu", Icons.Filled.RestaurantMenu),
        ModuleItem("Asisten dapur", "Panduan dan jawaban offline", "assistant", Icons.Filled.SupportAgent),
        ModuleItem("Pengaturan", "Pengguna, audit, dan backup", "settings", Icons.Filled.Settings)
    )

    ScreenScaffold(title = "Lainnya", subtitle = "Semua modul CHEF OS") { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("${currentUser.displayName} • ${currentUser.role}", style = MaterialTheme.typography.bodySmall)
            modules.forEach { module ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onNavigate(module.route) }) {
                    Row(Modifier.padding(16.dp)) {
                        Icon(module.icon, contentDescription = null)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(module.title, style = MaterialTheme.typography.titleMedium)
                            Text(module.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Keluar") }
        }
    }
}