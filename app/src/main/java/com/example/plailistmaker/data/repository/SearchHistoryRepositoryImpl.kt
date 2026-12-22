
package com.example.plailistmaker.data.repository

import android.content.SharedPreferences
import com.example.plailistmaker.data.dto.TrackDto
import com.example.plailistmaker.data.mapper.toDto
import com.example.plailistmaker.data.mapper.toTrack
import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.repository.SearchHistoryRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SearchHistoryRepositoryImpl(
    private val sharedPreferences: SharedPreferences
) : SearchHistoryRepository {

    private val gson = Gson()

    override fun getHistory(): List<Track> {
        val json = sharedPreferences.getString(HISTORY_KEY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<TrackDto>>() {}.type
            gson.fromJson<List<TrackDto>>(json, type)?.map { it.toTrack() } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun addTrack(track: Track) {
        val history = getHistory().filter { it.trackId != track.trackId }.toMutableList()
        history.add(0, track)
        if (history.size > MAX_HISTORY_SIZE) {
            history.subList(MAX_HISTORY_SIZE, history.size).clear()
        }
        sharedPreferences.edit()
            .putString(HISTORY_KEY, gson.toJson(history.map { it.toDto() }))
            .apply()
    }

    override fun clearHistory() {
        sharedPreferences.edit().remove(HISTORY_KEY).apply()
    }

    companion object {
        const val HISTORY_KEY = "search_history"
        const val MAX_HISTORY_SIZE = 10
    }
}
