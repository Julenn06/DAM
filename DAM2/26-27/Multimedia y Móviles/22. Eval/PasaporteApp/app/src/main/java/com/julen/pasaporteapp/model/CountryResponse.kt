package com.julen.pasaporteapp.model

import com.julen.pasaporteapp.database.VisitedCountryEntity

data class CountryResponse(
    val alpha2Code: String,
    val name: String,
    val capital: String?,
    val region: String?,
    val flags: FlagsResponse?
)

data class FlagsResponse(
    val png: String?
)

data class CountryDetailResponse(
    val alpha2Code: String,
    val name: String,
    val nativeName: String?,
    val capital: String?,
    val region: String?,
    val subregion: String?,
    val population: Int,
    val area: Double?,
    val languages: List<LanguageResponse>?,
    val currencies: List<CurrencyResponse>?,
    val flags: FlagsResponse?
)

data class LanguageResponse(
    val name: String
)

data class CurrencyResponse(
    val name: String,
    val symbol: String?
)

// room-en gordetzeko
fun CountryDetailResponse.toEntity(): VisitedCountryEntity {
    return VisitedCountryEntity(
        code = alpha2Code,
        name = name,
        capital = capital ?: "",
        region = region ?: "",
        flagUrl = flags?.png ?: "",
        note = ""
    )
}
