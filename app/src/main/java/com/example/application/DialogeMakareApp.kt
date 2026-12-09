package com.example.application

import android.app.Application
import com.example.exporter.ZipExporter
import com.example.storage.ProjectStorageManager
import com.example.storage.ThemePreferencesManager

class DialogeMakareApp : Application() {

    lateinit var projectStorage: ProjectStorageManager
        private set

    lateinit var themePreferences: ThemePreferencesManager
        private set

    lateinit var zipExporter: ZipExporter
        private set

    override fun onCreate() {
        super.onCreate()
        projectStorage = ProjectStorageManager(this)
        themePreferences = ThemePreferencesManager(this)
        zipExporter = ZipExporter(this)
        projectStorage.ensureSeededIfEmpty()
    }
}
