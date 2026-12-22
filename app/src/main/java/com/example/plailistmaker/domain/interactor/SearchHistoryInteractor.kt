

package com.example.plailistmaker.domain.interactor

import com.example.plailistmaker.domain.models.HistoryState
import com.example.plailistmaker.domain.models.Track



interface SearchHistoryInteractor {
    fun getHistoryState(query: String, hasFocus: Boolean): HistoryState
    fun addTrack(track: Track)
    fun clearHistory()
}







