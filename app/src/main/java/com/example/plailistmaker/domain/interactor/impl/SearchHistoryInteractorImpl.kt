package com.example.plailistmaker.domain.interactor.impl

import com.example.plailistmaker.domain.interactor.SearchHistoryInteractor
import com.example.plailistmaker.domain.models.HistoryState
import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.repository.SearchHistoryRepository

class SearchHistoryInteractorImpl(
    private val repository: SearchHistoryRepository
) : SearchHistoryInteractor {

    override fun getHistoryState(query: String, hasFocus: Boolean): HistoryState {
        val history = repository.getHistory()
        val isVisible = hasFocus && query.isEmpty() && history.isNotEmpty()
        return HistoryState(isVisible = isVisible, items = history)
    }

    override fun addTrack(track: Track) {
        repository.addTrack(track)
    }

    override fun clearHistory() {
        repository.clearHistory()
    }
}
