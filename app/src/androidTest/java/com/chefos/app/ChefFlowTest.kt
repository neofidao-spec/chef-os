package com.chefos.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChefFlowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun wait(vararg texts: String, timeout: Long = 10_000) {
        texts.forEach { text ->
            composeRule.waitUntil(timeout) {
                composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
            }
        }
    }

    @Test
    fun loginNavigateAllModulesAndLogout() {
        composeRule.onNodeWithText("Username").performTextInput("admin")
        composeRule.onNodeWithText("Kata sandi").performTextInput("Admin@12345")
        composeRule.onNodeWithText("Masuk").performClick()
        wait("Dasar")

        composeRule.onNodeWithText("Resep").performClick()
        wait("Chicken Grill")

        composeRule.onNodeWithText("Stok").performClick()
        wait("Ayam")

        composeRule.onNodeWithText("Laporan").performClick()
        wait("Laporan")

        val modules = listOf(
            "Produksi" to "Rencana",
            "Pembelian" to "Pesanan",
            "Keamanan pangan" to "Catatan suhu",
            "Karyawan" to "Karyawan",
            "Waste" to "Waste",
            "Menu" to "Katalog menu",
            "Asisten dapur" to "Cari panduan",
            "Pengaturan" to "Pengguna"
        )
        for ((module, expected) in modules) {
            composeRule.onNodeWithText("Lainnya").performClick()
            composeRule.onNodeWithText(module).performClick()
            wait(expected)
        }

        composeRule.onNodeWithText("Lainnya").performClick()
        composeRule.onNodeWithText("Keluar").performClick()
        wait("Username")

        composeRule.onNodeWithText("Username").performTextInput("admin")
        composeRule.onNodeWithText("Kata sandi").performTextInput("Admin@12345")
        composeRule.onNodeWithText("Masuk").performClick()
        wait("Dasar")
        composeRule.onNodeWithText("Resep").performClick()
        composeRule.onNodeWithText("Chicken Grill").assertIsDisplayed()
    }
}