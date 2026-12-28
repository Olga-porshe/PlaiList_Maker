

package com.example.plailistmaker.domain.repository

import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.util.Consumer

interface TracksRepository {
    fun searchTracks(query: String, consumer: Consumer<List<Track>>)
}