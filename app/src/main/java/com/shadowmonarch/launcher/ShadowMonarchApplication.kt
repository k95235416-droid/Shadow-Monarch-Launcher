package com.shadowmonarch.launcher

import android.app.Application
import com.shadowmonarch.launcher.data.profile.ProfileDatabase
import com.shadowmonarch.launcher.data.settings.LauncherSettingsStore

class ShadowMonarchApplication : Application() {
    lateinit var settingsStore: LauncherSettingsStore
        private set
    lateinit var profileDatabase: ProfileDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        settingsStore = LauncherSettingsStore(this)
        profileDatabase = ProfileDatabase.create(this)
    }
}
