package com.example.plailistmaker.domain.interactor.impl

import com.example.plailistmaker.domain.interactor.SettingsInteractor
import com.example.plailistmaker.domain.models.ThemeSettings
import com.example.plailistmaker.domain.repository.SettingsRepository

class SettingsInteractorImpl(
    private val repository: SettingsRepository
) : SettingsInteractor {

    override fun getThemeSettings(): ThemeSettings = repository.getThemeSettings()

    override fun updateThemeSetting(settings: ThemeSettings) = repository.updateThemeSetting(settings)
}