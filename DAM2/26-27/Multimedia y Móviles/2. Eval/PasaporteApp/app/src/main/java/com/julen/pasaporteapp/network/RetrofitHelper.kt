package com.julen.pasaporteapp.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitHelper {

    private const val OINARRIZKO_URL = "https://countries.dev/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(OINARRIZKO_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
