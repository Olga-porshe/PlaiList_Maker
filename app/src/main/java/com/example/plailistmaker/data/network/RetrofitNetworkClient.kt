package com.example.plailistmaker.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.plailistmaker.data.dto.TrackSearchRequest
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitNetworkClient(private val context: Context) {

    private val itunesApi = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .client(OkHttpClient.Builder().build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ItunesApi::class.java)

    fun doRequest(dto: Any): Response {
        if (!isConnected()) {
            return Response().apply {
                resultCode = NO_CONNECTION_CODE
                message = "Нет подключения к сети"
            }
        }

        return when (dto) {
            is TrackSearchRequest -> {
                try {
                    val retrofitResponse = itunesApi.search(dto.term).execute()
                    val body = retrofitResponse.body()
                    if (body != null && retrofitResponse.code() in 200..299) {
                        Response().apply {
                            resultCode = retrofitResponse.code()
                            value = body
                        }
                    } else {
                        Response().apply { resultCode = retrofitResponse.code() }
                    }
                } catch (e: Exception) {
                    Response().apply {
                        resultCode = SERVER_ERROR_CODE
                        message = e.message
                    }
                }
            }
            else -> Response().apply { resultCode = BAD_REQUEST_CODE }
        }
    }

    private fun isConnected(): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = connectivityManager?.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    companion object {
        const val NO_CONNECTION_CODE = -1
        const val BAD_REQUEST_CODE = 400
        const val SERVER_ERROR_CODE = 500
    }
}