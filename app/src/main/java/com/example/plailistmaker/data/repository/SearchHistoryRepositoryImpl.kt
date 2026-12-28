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

    override fun saveHistory(tracks: List<Track>) {
        val json = gson.toJson(tracks.map { it.toDto() })
        sharedPreferences.edit().putString(HISTORY_KEY, json).apply()
    }

    companion object {
        const val HISTORY_KEY = "search_history"
    }
}

