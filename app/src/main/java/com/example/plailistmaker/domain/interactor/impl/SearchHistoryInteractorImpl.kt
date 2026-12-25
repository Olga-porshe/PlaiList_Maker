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
        val history = repository.getHistory().toMutableList()


        history.removeAll { it.trackId == track.trackId }

        history.add(0, track)

        if (history.size > MAX_HISTORY_SIZE) {
            history.subList(MAX_HISTORY_SIZE, history.size).clear()
        }

        repository.saveHistory(history)
    }

    override fun clearHistory() {
        repository.saveHistory(emptyList())
    }

    companion object {
        private const val MAX_HISTORY_SIZE = 10
    }
}

