package com.starowl.app

import android.app.Application
import com.starowl.app.data.backup.BackupManager
import com.starowl.app.data.local.PreferencesManager
import com.starowl.app.data.local.StarOwlDatabase
import com.starowl.app.data.repository.StarOwlRepository

class StarOwlApplication : Application() {
    lateinit var database: StarOwlDatabase
        private set
    lateinit var preferencesManager: PreferencesManager
        private set
    lateinit var repository: StarOwlRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = StarOwlDatabase.getInstance(this)
        preferencesManager = PreferencesManager(this)
        val backupManager = BackupManager(database)
        repository = StarOwlRepository(database, backupManager)
    }
}
