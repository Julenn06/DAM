package com.julen.pasaporteapp.network

import com.julen.pasaporteapp.model.CountryDetailResponse
import com.julen.pasaporteapp.model.CountryResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("countries")
    suspend fun lortuHerrialdeak(
        @Query("fields") fields: String = "alpha2Code,name,capital,region,flags"
    ): List<CountryResponse>

    @GET("alpha/{code}")
    suspend fun lortuHerrialdea(@Path("code") code: String): CountryDetailResponse

    @GET("independent/true")
    suspend fun lortuIndependenteak(
        @Query("fields") fields: String = "alpha2Code,name,flags"
    ): List<CountryResponse>
}
