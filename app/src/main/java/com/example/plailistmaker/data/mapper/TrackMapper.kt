
package com.example.plailistmaker.data.mapper

import com.example.plailistmaker.data.dto.TrackDto
import com.example.plailistmaker.domain.models.Track

fun TrackDto.toTrack(): Track {
    return Track(
        trackId = trackId ?: 0L,
        trackName = trackName ?: "",
        artistName = artistName ?: "",
        trackTimeMillis = trackTimeMillis,
        artworkUrl100 = artworkUrl100,
        collectionName = collectionName,
        releaseDate = releaseDate,
        primaryGenreName = primaryGenreName,
        country = country,
        previewUrl = previewUrl
    )
}

fun Track.toDto(): TrackDto {
    return TrackDto(
        trackId = trackId,
        trackName = trackName,
        artistName = artistName,
        trackTimeMillis = trackTimeMillis,
        artworkUrl100 = artworkUrl100,
        collectionName = collectionName,
        releaseDate = releaseDate,
        primaryGenreName = primaryGenreName,
        country = country,
        previewUrl = previewUrl
    )
}
