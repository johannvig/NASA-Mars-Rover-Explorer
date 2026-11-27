package com.example.movierecap.nasa.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MarsClient {
    const val BASE_URL = "https://mars.nasa.gov/api/"

    fun create(): MarsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(MarsApi::class.java)
}
