package com.julen.pasaporteapp

import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.julen.pasaporteapp.databinding.ActivityPlanifikatzaileaBinding
import kotlin.math.roundToInt

class PlanifikatzaileaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlanifikatzaileaBinding
    private var izena = ""
    private var eskualdea = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlanifikatzaileaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        izena = intent.getStringExtra("izena") ?: ""
        eskualdea = intent.getStringExtra("eskualdea") ?: ""
        initUI()
        initListeners()
    }

    private fun initUI() {
        binding.tvIzenburua.text = "Bidaia: $izena"
        binding.tvEskualdea.text = eskualdea
        binding.tvEgunak.text = binding.sbEgunak.progress.toString()
        binding.tvBidaiariak.text = binding.sbBidaiariak.progress.toString()
    }

    private fun initListeners() {
        binding.sbEgunak.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvEgunak.text = progress.toString()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.sbBidaiariak.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvBidaiariak.text = progress.toString()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.btnKalkulatu.setOnClickListener { kalkulatu() }

        binding.btnHasiera.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)) }
        binding.btnPasaportea.setOnClickListener { startActivity(Intent(this, PasaporteaActivity::class.java)) }
        binding.btnGaldetegia.setOnClickListener { startActivity(Intent(this, GaldetegiaActivity::class.java)) }
        binding.btnEzarpenak.setOnClickListener { startActivity(Intent(this, EzarpenakActivity::class.java)) }
    }

    private fun kalkulatu() {
        val egunak = binding.sbEgunak.progress
        val bidaiariak = binding.sbBidaiariak.progress

        var prezioa = 100
        var estiloa = getString(R.string.estandarra)
        if (binding.rbMotxilaria.isChecked) {
            prezioa = 50
            estiloa = getString(R.string.motxilaria)
        } else if (binding.rbLuxua.isChecked) {
            prezioa = 250
            estiloa = getString(R.string.luxua)
        }

        var asegurua = 0
        if (binding.swAsegurua.isChecked) {
            asegurua = 5
        }

        val biderkatzailea = when (eskualdea) {
            "Africa" -> 0.8
            "Asia" -> 0.9
            "Americas" -> 1.0
            "Europe" -> 1.2
            "Oceania" -> 1.3
            else -> 1.0
        }

        // formula: egunak * bidaiariak * (prezioa + asegurua) * biderkatzailea
        val guztira = (egunak * bidaiariak * (prezioa + asegurua) * biderkatzailea).roundToInt()

        val intent = Intent(this, EmaitzaActivity::class.java)
        intent.putExtra("guztira", guztira)
        intent.putExtra("izena", izena)
        intent.putExtra("egunak", egunak)
        intent.putExtra("bidaiariak", bidaiariak)
        intent.putExtra("estiloa", estiloa)
        intent.putExtra("prezioa", prezioa)
        intent.putExtra("asegurua", binding.swAsegurua.isChecked)
        intent.putExtra("eskualdea", eskualdea)
        intent.putExtra("biderkatzailea", biderkatzailea)
        startActivity(intent)
    }
}
