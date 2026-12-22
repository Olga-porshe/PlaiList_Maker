
package com.example.plailistmaker.data.repository

import android.os.Handler
import android.os.Looper
import com.example.plailistmaker.data.dto.TrackSearchRequest
import com.example.plailistmaker.data.dto.TrackSearchResponse
import com.example.plailistmaker.data.mapper.toTrack
import com.example.plailistmaker.data.network.RetrofitNetworkClient
import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.repository.TracksRepository
import com.example.plailistmaker.domain.util.Consumer

class TracksRepositoryImpl(
    private val networkClient: RetrofitNetworkClient
) : TracksRepository {

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun searchTracks(query: String, consumer: Consumer<List<Track>>) {
        Thread {
            try {
                val response = networkClient.doRequest(TrackSearchRequest(query))
                if (response.resultCode == HTTP_OK && response.value is TrackSearchResponse) {
                    val tracks = (response.value as TrackSearchResponse).results.map { it.toTrack() }
                    mainHandler.post { consumer.accept(tracks) }
                } else {
                    mainHandler.post { consumer.onError(Exception(response.message ?: "Ошибка запроса")) }
                }
            } catch (e: Exception) {
                mainHandler.post { consumer.onError(e) }
            }
        }.start()
    }

    companion object {
        private const val HTTP_OK = 200
    }
}
