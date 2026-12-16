package com.chefos.app

import android.app.Application
import com.chefos.app.data.db.ChefDatabase
import com.chefos.app.data.repo.ChefRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ChefApplication : Application() {
    lateinit var container: AppContainer
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.repository.prepare()
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        appScope.cancel()
    }
}

class AppContainer(context: android.content.Context) {
    val database: ChefDatabase = ChefDatabase.get(context)
    val repository: ChefRepository = ChefRepository(database)
}
