package com.julen.pasaporteapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.julen.pasaporteapp.preferences.Hobespenak
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class PasaporteApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // modu iluna hasieratik jartzeko
        val iluna = runBlocking { Hobespenak(this@PasaporteApp).moduIluna.first() }
        AppCompatDelegate.setDefaultNightMode(
            if (iluna) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
