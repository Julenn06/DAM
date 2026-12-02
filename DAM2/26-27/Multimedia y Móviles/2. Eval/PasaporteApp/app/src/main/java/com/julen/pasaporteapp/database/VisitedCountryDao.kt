package com.julen.pasaporteapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitedCountryDao {

    @Query("SELECT * FROM visited_country_table")
    fun lortuDenak(): Flow<List<VisitedCountryEntity>>

    @Query("SELECT code FROM visited_country_table")
    fun lortuKodeak(): Flow<List<String>>

    @Query("SELECT * FROM visited_country_table WHERE code = :code")
    suspend fun lortuKodez(code: String): VisitedCountryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun txertatu(herrialdea: VisitedCountryEntity)

    @Update
    suspend fun eguneratu(herrialdea: VisitedCountryEntity)

    @Delete
    suspend fun ezabatu(herrialdea: VisitedCountryEntity)

    @Query("DELETE FROM visited_country_table")
    suspend fun ezabatuDenak()
}
