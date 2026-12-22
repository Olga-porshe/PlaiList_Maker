
package com.example.plailistmaker

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.plailistmaker.data.prefs.KEY_NIGHT_MODE
import com.example.plailistmaker.data.prefs.PREFS_NAME
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val mode = prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}