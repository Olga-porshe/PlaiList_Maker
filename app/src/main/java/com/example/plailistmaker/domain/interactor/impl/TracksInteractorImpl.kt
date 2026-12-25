
package com.example.plailistmaker.domain.interactor.impl

import com.example.plailistmaker.domain.interactor.TracksInteractor
import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.repository.TracksRepository
import com.example.plailistmaker.domain.util.Consumer

class TracksInteractorImpl(
    private val repository: TracksRepository
) : TracksInteractor {

    override fun searchTracks(query: String, consumer: Consumer<List<Track>>) {
        repository.searchTracks(query, consumer)
    }
}
