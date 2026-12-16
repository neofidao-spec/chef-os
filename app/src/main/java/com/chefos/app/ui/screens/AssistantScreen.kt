package com.chefos.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chefos.app.ui.components.ScreenScaffold

private data class Faq(val question: String, val answer: String)

@Composable
fun AssistantScreen(repository: com.chefos.app.data.repo.ChefRepository, refresh: Int) {
    var query by remember { mutableStateOf("") }
    val faqs = listOf(
        Faq(
            "Bagaimana menghitung biaya resep?",
            "Buka Resep, lalu Edit bahan. Biaya per hasil dihitung dari biaya bahan dan biaya satuan. Gunakan Override biaya satuan bila harga pembelian berbeda."
        ),
        Faq(
            "Apa yang terjadi saat produksi dijalankan?",
            "Produksi mengambil bahan dari batch stok terlebih dahulu, mengurangi stok, dan mencatat barang keluar. Jika stok tidak cukup, eksekusi ditolak."
        ),
        Faq(
            "Bagaimana cara mencatat waste?",
            "Buka Waste, pilih bahan, qty, dan biaya. Aplikasi mengurangi stok dari batch terlama dan mencatat alasan serta tindakan korektif."
        ),
        Faq(
            "Bagaimana cara membedakan stok yang hampir habis?",
            "Pada Inventori, bahan dengan stok di bawah nilai minimum akan ditandai. Periksa juga notifikasi stok rendah di dashboard."
        ),
        Faq(
            "Kapan sebaiknya mencatat suhu?",
            "Catat suhu setiap kali memantau pendinginan, memanaskan, atau penyimpanan. Isi hasil dan tindakan korektif jika di luar batas aman."
        ),
        Faq(
            "Apa perbedaan PO dan penerimaan?",
            "PO adalah rencana pembelian ke supplier. Penerimaan dicatat setelah barang datang dan menambah stok serta catatan penerimaan."
        ),
        Faq(
            "Bagaimana cara mengatur pengguna dan hak akses?",
            "Buka Pengaturan, kelola pengguna dan role. Gunakan password yang kuat dan nonaktifkan akun yang tidak dipakai."
        ),
        Faq(
            "Apakah aplikasi tetap bisa dipakai tanpa internet?",
            "Ya. CHEF OS menyimpan data di perangkat dengan Room. Versi offline ini tidak membutuhkan server berjalan."
        ),
        Faq(
            "Bagaimana cara membackup data?",
            "Gunakan fitur backup/restore di Pengaturan. Simpan file backup di lokasi aman dan uji restore secara berkala."
        ),
        Faq(
            "Apa yang dilakukan dengan data penjualan?",
            "Penjualan dicatat per menu dan tanggal, lalu dipakai untuk laporan omzet, food cost, dan margin."
        )
    )
    val filtered = faqs.filter {
        query.isBlank() || it.question.contains(query, ignoreCase = true) || it.answer.contains(query, ignoreCase = true)
    }

    ScreenScaffold(title = "Asisten dapur", subtitle = "Panduan offline") { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari panduan") },
                modifier = Modifier.fillMaxWidth()
            )
            if (filtered.isEmpty()) {
                Text("Tidak ada panduan yang cocok.")
            } else {
                filtered.forEach { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(item.answer, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Text("Panduan ini berisi langkah umum. Untuk keputusan operasional dan keselamatan, ikuti prosedur resmi dapur Anda.", style = MaterialTheme.typography.bodySmall)
        }
    }
}