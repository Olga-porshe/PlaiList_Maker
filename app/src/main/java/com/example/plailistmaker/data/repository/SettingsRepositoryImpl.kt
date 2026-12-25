

package com.example.plailistmaker.data.repository

import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import com.example.plailistmaker.domain.models.ThemeSettings
import com.example.plailistmaker.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val sharedPreferences: SharedPreferences
) : SettingsRepository {

    override fun getThemeSettings(): ThemeSettings {
        val mode = sharedPreferences.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        return ThemeSettings(darkTheme = mode == AppCompatDelegate.MODE_NIGHT_YES)
    }

    override fun updateThemeSetting(settings: ThemeSettings) {
        val mode = if (settings.darkTheme) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        sharedPreferences.edit().putInt(KEY_NIGHT_MODE, mode).apply()
    }

    private companion object {
        const val KEY_NIGHT_MODE = "night_mode"
    }
}


