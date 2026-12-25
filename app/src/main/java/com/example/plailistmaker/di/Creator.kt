

package com.example.plailistmaker.di

import android.content.Context
import com.example.plailistmaker.data.network.RetrofitNetworkClient
import com.example.plailistmaker.data.repository.SearchHistoryRepositoryImpl
import com.example.plailistmaker.data.repository.SettingsRepositoryImpl
import com.example.plailistmaker.data.repository.TracksRepositoryImpl
import com.example.plailistmaker.domain.interactor.SearchHistoryInteractor
import com.example.plailistmaker.domain.interactor.SettingsInteractor
import com.example.plailistmaker.domain.interactor.TracksInteractor
import com.example.plailistmaker.domain.interactor.impl.SearchHistoryInteractorImpl
import com.example.plailistmaker.domain.interactor.impl.SettingsInteractorImpl
import com.example.plailistmaker.domain.interactor.impl.TracksInteractorImpl

object Creator {

    fun getTracksInteractor(context: Context): TracksInteractor =
        TracksInteractorImpl(
            TracksRepositoryImpl(
                RetrofitNetworkClient(context.applicationContext)
            )
        )

    fun getSearchHistoryInteractor(context: Context): SearchHistoryInteractor =
        SearchHistoryInteractorImpl(
            SearchHistoryRepositoryImpl(
                context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            )
        )

    fun getSettingsInteractor(context: Context): SettingsInteractor =
        SettingsInteractorImpl(
            SettingsRepositoryImpl(
                context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            )
        )

    private const val PREFS_NAME = "playlist_maker_prefs"
}

