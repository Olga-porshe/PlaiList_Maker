

package com.example.plailistmaker.data.network

import com.example.plailistmaker.data.dto.TrackSearchResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ItunesApi {
    @GET("/search")
    fun search(
        @Query("term") term: String,
        @Query("entity") entity: String = "song"
    ): Call<TrackSearchResponse>
}