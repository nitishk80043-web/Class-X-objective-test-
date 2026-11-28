package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.local.PreferencesManager
import com.example.data.repository.BsebRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BsebApplication : Application() {
  private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
  val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
  val repository: BsebRepository by lazy {
    BsebRepository(
      dao = database.bsebDao(),
      seeder = DatabaseSeeder(this, database),
      preferencesManager = preferencesManager,
    )
  }

  override fun onCreate() {
    super.onCreate()
    applicationScope.launch {
      repository.initialize()
    }
  }
}
