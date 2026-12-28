

package com.example.plailistmaker.domain.interactor

import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.util.Consumer

interface TracksInteractor {
    fun searchTracks(query: String, consumer: Consumer<List<Track>>)
}