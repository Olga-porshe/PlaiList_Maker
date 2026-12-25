package com.example.plailistmaker.data.dto

import com.google.gson.annotations.SerializedName

data class TrackSearchResponse(
    @SerializedName("resultCount") val resultCount: Int,
    @SerializedName("results") val results: List<TrackDto>
)