package com.chefos.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chefos.app.ui.components.ScreenScaffold

@Composable
fun ModulePlaceholder(title: String, subtitle: String = "Modul CHEF OS") {
    ScreenScaffold(title = title, subtitle = subtitle) { padding ->
        Card(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                "Modul ini akan menampilkan manajemen ${title.lowercase()}.",
                modifier = Modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
