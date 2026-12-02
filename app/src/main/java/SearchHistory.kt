package com.example.plailistmaker

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SearchHistory(private val sharedPreferences: SharedPreferences) {

    companion object {
        private const val HISTORY_KEY = "search_history"
        private const val MAX_HISTORY_SIZE = 10
    }

    private val gson = Gson()

    fun getHistory(): List<Track> {
        val json = sharedPreferences.getString(HISTORY_KEY, null) ?: return emptyList<Track>()
        return try {
            val type = object : TypeToken<List<Track>>() {}.type
            gson.fromJson<List<Track>>(json, type) ?: emptyList<Track>()
        } catch (e: Exception) {
            emptyList<Track>()
        }
    }

    fun addTrack(track: Track) {

        val history = getHistory().filter { it.trackId != track.trackId }.toMutableList()

        history.add(0, track)

        if (history.size > MAX_HISTORY_SIZE) {
            history.subList(MAX_HISTORY_SIZE, history.size).clear()
        }
        save(history)
    }

    fun clearHistory() {
        sharedPreferences.edit().remove(HISTORY_KEY).apply()
    }

    private fun save(history: List<Track>) {
        sharedPreferences.edit().putString(HISTORY_KEY, gson.toJson(history)).apply()
    }
}
