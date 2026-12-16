package com.chefos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.chefos.app.ui.theme.ChefOSTheme
import com.chefos.app.ui.ChefApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChefOSTheme {
                ChefApp()
            }
        }
    }
}
