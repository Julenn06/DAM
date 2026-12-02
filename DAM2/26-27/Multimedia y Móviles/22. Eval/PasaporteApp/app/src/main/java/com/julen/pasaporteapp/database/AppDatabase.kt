package com.julen.pasaporteapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [VisitedCountryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun visitedCountryDao(): VisitedCountryDao

    companion object {
        private var instantzia: AppDatabase? = null

        // datubasea behin bakarrik sortzeko
        fun lortuDatubasea(context: Context): AppDatabase {
            if (instantzia == null) {
                instantzia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pasaporte_database"
                ).build()
            }
            return instantzia!!
        }
    }
}
