package com.chefos.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.chefos.app.ChefApplication
import com.chefos.app.data.entity.User
import com.chefos.app.ui.screens.AssistantScreen
import com.chefos.app.ui.screens.DashboardScreen
import com.chefos.app.ui.screens.InventoryScreen
import com.chefos.app.ui.screens.LoginScreen
import com.chefos.app.ui.screens.MoreScreen
import com.chefos.app.ui.screens.MenuScreen
import com.chefos.app.ui.screens.ModulePlaceholder
import com.chefos.app.ui.screens.ProductionScreen
import com.chefos.app.ui.screens.PurchasingScreen
import com.chefos.app.ui.screens.RecipesScreen
import com.chefos.app.ui.screens.ReportsScreen
import com.chefos.app.ui.screens.SafetyScreen
import com.chefos.app.ui.screens.SettingsScreen
import com.chefos.app.ui.screens.StaffScreen
import com.chefos.app.ui.screens.WasteScreen

@Composable
fun ChefApp() {
    val context = LocalContext.current
    val repository = remember {
        (context.applicationContext as ChefApplication).container.repository
    }
    var ready by remember { mutableStateOf(false) }
    var user by remember { mutableStateOf<User?>(null) }
    var screen by remember { mutableStateOf("dashboard") }
    var refresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(repository) {
        repository.prepare()
        ready = true
    }

    if (!ready) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentUser = user
    if (currentUser == null) {
        LoginScreen(repository) { loggedIn ->
            user = loggedIn
            screen = "dashboard"
        }
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    "dashboard" to "Dasar",
                    "recipes" to "Resep",
                    "inventory" to "Stok",
                    "reports" to "Laporan",
                    "more" to "Lainnya"
                )
                items.forEach { (route, label) ->
                    NavigationBarItem(
                        selected = screen == route,
                        onClick = { screen = route },
                        label = { Text(label) },
                        icon = {
                            Text(
                                when (route) {
                                    "dashboard" -> "D"
                                    "recipes" -> "R"
                                    "inventory" -> "S"
                                    "reports" -> "L"
                                    else -> "+"
                                }
                            )
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (screen) {
                "dashboard" -> DashboardScreen(repository, refresh)
                "recipes" -> RecipesScreen(repository, refresh)
                "inventory" -> InventoryScreen(repository, refresh)
                "reports" -> ReportsScreen(repository, refresh)
                "production" -> ProductionScreen(repository, refresh)
                "purchasing" -> PurchasingScreen(repository, refresh)
                "safety" -> SafetyScreen(repository, refresh)
                "staff" -> StaffScreen(repository, refresh)
                "waste" -> WasteScreen(repository, refresh)
                "menu" -> MenuScreen(repository, refresh)
                "assistant" -> AssistantScreen(repository, refresh)
                "settings" -> SettingsScreen(repository, refresh)
                "more" -> MoreScreen(currentUser, { screen = it }, { user = null; screen = "dashboard" })
                else -> ModulePlaceholder(
                    title = when (screen) {
                        "production" -> "Produksi"
                        "purchasing" -> "Pembelian"
                        "safety" -> "Keamanan pangan"
                        "staff" -> "Karyawan"
                        "waste" -> "Waste"
                        "menu" -> "Menu"
                        "assistant" -> "Asisten dapur"
                        "settings" -> "Pengaturan"
                        else -> "Modul"
                    },
                    subtitle = "Menyiapkan modul $screen"
                )
            }
        }
    }
}
