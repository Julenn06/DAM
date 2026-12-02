package com.julen.pasaporteapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.julen.pasaporteapp.adapter.HerrialdeAdapter
import com.julen.pasaporteapp.database.AppDatabase
import com.julen.pasaporteapp.databinding.ActivityMainBinding
import com.julen.pasaporteapp.model.CountryResponse
import com.julen.pasaporteapp.network.RetrofitHelper
import com.julen.pasaporteapp.preferences.Hobespenak
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var hobespenak: Hobespenak
    private lateinit var adapter: HerrialdeAdapter

    private var herrialdeGuztiak: List<CountryResponse> = emptyList()
    private var bilaketa = ""
    private var eskualdea = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hobespenak = Hobespenak(this)
        initUI()
        initListeners()
        initNabigazioa()
        kargatuHerrialdeak()
    }

    private fun initUI() {
        adapter = HerrialdeAdapter { kodea -> irekiXehetasuna(kodea) }
        binding.rvHerrialdeak.layoutManager = GridLayoutManager(this, 2)
        binding.rvHerrialdeak.adapter = adapter

        // datastore-tik zutabeak eta bilaketa
        lifecycleScope.launch {
            val zutabeak = hobespenak.zutabeak.first()
            binding.rvHerrialdeak.layoutManager = GridLayoutManager(this@MainActivity, zutabeak)
            bilaketa = hobespenak.bilaketa.first()
            binding.svBilatu.setQuery(bilaketa, false)
        }

        // room-eko kodeak ikonoarentzat
        lifecycleScope.launch {
            AppDatabase.lortuDatubasea(this@MainActivity).visitedCountryDao().lortuKodeak().collect { kodeak ->
                adapter.eguneratuBisitatuak(kodeak)
            }
        }
    }

    private fun initListeners() {
        binding.svBilatu.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                bilaketa = newText ?: ""
                lifecycleScope.launch { hobespenak.gordeBilaketa(bilaketa) }
                iragazi()
                return true
            }
        })

        binding.chipGuztiak.setOnClickListener { cambiarRegion("") }
        binding.chipAfrica.setOnClickListener { cambiarRegion("Africa") }
        binding.chipAmericas.setOnClickListener { cambiarRegion("Americas") }
        binding.chipAsia.setOnClickListener { cambiarRegion("Asia") }
        binding.chipEurope.setOnClickListener { cambiarRegion("Europe") }
        binding.chipOceania.setOnClickListener { cambiarRegion("Oceania") }
    }

    private fun cambiarRegion(berria: String) {
        eskualdea = berria
        iragazi()
    }

    private fun kargatuHerrialdeak() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                herrialdeGuztiak = RetrofitHelper.api.lortuHerrialdeak().sortedBy { it.name }
                iragazi()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, R.string.sare_errorea, Toast.LENGTH_LONG).show()
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    // filtroa izenarekin eta eskualdearekin
    private fun iragazi() {
        val iragazita = herrialdeGuztiak.filter {
            it.name.contains(bilaketa, ignoreCase = true) && (eskualdea == "" || it.region == eskualdea)
        }
        adapter.updateList(iragazita)
    }

    private fun irekiXehetasuna(kodea: String) {
        val intent = Intent(this, XehetasunaActivity::class.java)
        intent.putExtra(XehetasunaActivity.EXTRA_CODE, kodea)
        startActivity(intent)
    }

    private fun initNabigazioa() {
        binding.btnHasiera.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)) }
        binding.btnPasaportea.setOnClickListener { startActivity(Intent(this, PasaporteaActivity::class.java)) }
        binding.btnGaldetegia.setOnClickListener { startActivity(Intent(this, GaldetegiaActivity::class.java)) }
        binding.btnEzarpenak.setOnClickListener { startActivity(Intent(this, EzarpenakActivity::class.java)) }
    }
}
