package com.example.plailistmaker.domain.interactor.impl

import com.example.plailistmaker.domain.interactor.SearchHistoryInteractor
import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.repository.SearchHistoryRepository

class SearchHistoryInteractorImpl(
    private val repository: SearchHistoryRepository
) : SearchHistoryInteractor {

    override fun getHistory(): List<Track> = repository.getHistory()

    override fun addTrack(track: Track) = repository.addTrack(track)

    override fun clearHistory() = repository.clearHistory()
}