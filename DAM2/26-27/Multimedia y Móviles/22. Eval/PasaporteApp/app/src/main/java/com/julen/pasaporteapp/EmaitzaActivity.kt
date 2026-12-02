package com.julen.pasaporteapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.julen.pasaporteapp.databinding.ActivityEmaitzaBinding

class EmaitzaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmaitzaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmaitzaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initUI()

        binding.btnBerriroKalkulatu.setOnClickListener { finish() }
        binding.btnHasiera.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)) }
        binding.btnPasaportea.setOnClickListener { startActivity(Intent(this, PasaporteaActivity::class.java)) }
        binding.btnGaldetegia.setOnClickListener { startActivity(Intent(this, GaldetegiaActivity::class.java)) }
        binding.btnEzarpenak.setOnClickListener { startActivity(Intent(this, EzarpenakActivity::class.java)) }
    }

    private fun initUI() {
        val guztira = intent.getIntExtra("guztira", 0)
        val izena = intent.getStringExtra("izena")
        val estiloa = intent.getStringExtra("estiloa")
        val prezioa = intent.getIntExtra("prezioa", 0)
        val asegurua = intent.getBooleanExtra("asegurua", false)
        val eskualdea = intent.getStringExtra("eskualdea")
        val biderkatzailea = intent.getDoubleExtra("biderkatzailea", 1.0)

        binding.tvIzenburua.text = "Bidaia: $izena"
        binding.tvGuztira.text = "$guztira €"

        // kolorea prezioaren arabera
        if (guztira <= 1000) {
            binding.tvKategoria.text = getString(R.string.ihesaldi_merkea)
            binding.llGuztira.setBackgroundColor(ContextCompat.getColor(this, R.color.berdea))
        } else if (guztira <= 3000) {
            binding.tvKategoria.text = getString(R.string.bidaia_moderatua)
            binding.llGuztira.setBackgroundColor(ContextCompat.getColor(this, R.color.laranja))
        } else {
            binding.tvKategoria.text = getString(R.string.bidaia_handia)
            binding.llGuztira.setBackgroundColor(ContextCompat.getColor(this, R.color.gorria))
        }

        binding.tvEgunak.text = intent.getIntExtra("egunak", 1).toString()
        binding.tvBidaiariak.text = intent.getIntExtra("bidaiariak", 1).toString()
        binding.tvEstiloa.text = getString(R.string.estiloa_formatua, estiloa, prezioa)
        if (asegurua) {
            binding.tvAsegurua.text = "Bai (+5 € eguneko)"
        } else {
            binding.tvAsegurua.text = "Ez"
        }
        binding.tvEskualdea.text = getString(R.string.eskualdea_formatua, eskualdea, biderkatzailea)
    }
}
