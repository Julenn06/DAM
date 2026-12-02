package com.julen.pasaporteapp

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.julen.pasaporteapp.database.AppDatabase
import com.julen.pasaporteapp.database.VisitedCountryDao
import com.julen.pasaporteapp.databinding.ActivityEzarpenakBinding
import com.julen.pasaporteapp.preferences.Hobespenak
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EzarpenakActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEzarpenakBinding
    private lateinit var hobespenak: Hobespenak
    private lateinit var dao: VisitedCountryDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEzarpenakBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hobespenak = Hobespenak(this)
        dao = AppDatabase.lortuDatubasea(this).visitedCountryDao()
        initListeners()
        initUI()
        initNabigazioa()
    }

    private fun initUI() {
        lifecycleScope.launch {
            binding.swModuIluna.isChecked = hobespenak.moduIluna.first()
            binding.sliderZutabeak.value = hobespenak.zutabeak.first().toFloat()
        }

        lifecycleScope.launch {
            hobespenak.errekorra.collect { errekorra ->
                binding.tvErrekorra.text = getString(R.string.puntuazio_onena, errekorra)
            }
        }

        lifecycleScope.launch {
            dao.lortuKodeak().collect { kodeak ->
                binding.tvBisitatuak.text = getString(R.string.bisitatutako_herrialdeak, kodeak.size)
            }
        }
    }

    private fun initListeners() {
        binding.swModuIluna.setOnCheckedChangeListener { _, iluna ->
            lifecycleScope.launch {
                hobespenak.gordeModuIluna(iluna)
                if (iluna) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }
            }
        }

        binding.sliderZutabeak.addOnChangeListener { _, balioa, _ ->
            lifecycleScope.launch { hobespenak.gordeZutabeak(balioa.toInt()) }
        }

        binding.btnErrekorraEzabatu.setOnClickListener {
            erakutsiBaieztapena(getString(R.string.errekorra_galdera)) {
                lifecycleScope.launch {
                    hobespenak.gordeErrekorra(0)
                    Toast.makeText(this@EzarpenakActivity, R.string.errekorra_ezabatuta, Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnPasaporteaHustu.setOnClickListener {
            erakutsiBaieztapena(getString(R.string.pasaportea_galdera)) {
                lifecycleScope.launch {
                    dao.ezabatuDenak()
                    Toast.makeText(this@EzarpenakActivity, R.string.pasaportea_hustuta, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // dialogoa ziur zaudela galdetzeko
    private fun erakutsiBaieztapena(mezua: String, onartu: () -> Unit) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_confirm)

        val tvMezua = dialog.findViewById<TextView>(R.id.tvMezua)
        val btnUtzi = dialog.findViewById<Button>(R.id.btnUtzi)
        val btnOnartu = dialog.findViewById<Button>(R.id.btnOnartu)

        tvMezua.text = mezua
        btnUtzi.setOnClickListener { dialog.dismiss() }
        btnOnartu.setOnClickListener {
            onartu()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun initNabigazioa() {
        binding.btnHasiera.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)) }
        binding.btnPasaportea.setOnClickListener { startActivity(Intent(this, PasaporteaActivity::class.java)) }
        binding.btnGaldetegia.setOnClickListener { startActivity(Intent(this, GaldetegiaActivity::class.java)) }
        binding.btnEzarpenak.setOnClickListener { startActivity(Intent(this, EzarpenakActivity::class.java)) }
    }
}
