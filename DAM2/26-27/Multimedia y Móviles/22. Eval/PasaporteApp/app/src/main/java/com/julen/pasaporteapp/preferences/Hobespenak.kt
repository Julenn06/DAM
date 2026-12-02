package com.julen.pasaporteapp.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "ezarpenak")

class Hobespenak(private val context: Context) {

    companion object {
        val AZKEN_BILAKETA = stringPreferencesKey("azken_bilaketa")
        val ZUTABEAK = intPreferencesKey("columns")
        val MODU_ILUNA = booleanPreferencesKey("dark_mode")
        val ERREKORRA = intPreferencesKey("best_quiz_score")
    }

    val bilaketa: Flow<String> = context.dataStore.data.map { it[AZKEN_BILAKETA] ?: "" }
    val zutabeak: Flow<Int> = context.dataStore.data.map { it[ZUTABEAK] ?: 2 }
    val moduIluna: Flow<Boolean> = context.dataStore.data.map { it[MODU_ILUNA] ?: false }
    val errekorra: Flow<Int> = context.dataStore.data.map { it[ERREKORRA] ?: 0 }

    suspend fun gordeBilaketa(testua: String) {
        context.dataStore.edit { it[AZKEN_BILAKETA] = testua }
    }

    suspend fun gordeZutabeak(zutabeak: Int) {
        context.dataStore.edit { it[ZUTABEAK] = zutabeak }
    }

    suspend fun gordeModuIluna(iluna: Boolean) {
        context.dataStore.edit { it[MODU_ILUNA] = iluna }
    }

    suspend fun gordeErrekorra(puntuazioa: Int) {
        context.dataStore.edit { it[ERREKORRA] = puntuazioa }
    }
}
