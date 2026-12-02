package com.julen.pasaporteapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.julen.pasaporteapp.databinding.ActivityGaldetegiaBinding
import com.julen.pasaporteapp.model.CountryResponse
import com.julen.pasaporteapp.network.RetrofitHelper
import com.julen.pasaporteapp.preferences.Hobespenak
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GaldetegiaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGaldetegiaBinding
    private lateinit var hobespenak: Hobespenak
    private lateinit var botoiak: List<MaterialButton>

    private var herrialdeak: List<CountryResponse> = emptyList()
    private var partida: List<CountryResponse> = emptyList()
    private var aukerak: List<CountryResponse> = emptyList()
    private var galderaZenbakia = 0
    private var asmatuak = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGaldetegiaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hobespenak = Hobespenak(this)
        botoiak = listOf(binding.btnAukera1, binding.btnAukera2, binding.btnAukera3, binding.btnAukera4)
        initListeners()
        setupNav()
        loadCountries()
    }

    private fun initListeners() {
        binding.btnAukera1.setOnClickListener { erantzun(0) }
        binding.btnAukera2.setOnClickListener { erantzun(1) }
        binding.btnAukera3.setOnClickListener { erantzun(2) }
        binding.btnAukera4.setOnClickListener { erantzun(3) }
        binding.btnHurrengoa.setOnClickListener { hurrengoa() }
        binding.btnBerriroJokatu.setOnClickListener { loadCountries() }
    }

    private fun loadCountries() {
        binding.progressBar.visibility = View.VISIBLE
        binding.llAmaiera.visibility = View.GONE
        lifecycleScope.launch {
            try {
                herrialdeak = RetrofitHelper.api.lortuIndependenteak()
                hasiPartida()
            } catch (e: Exception) {
                Log.e("Galdetegia", "Errorea herrialdeak kargatzean: ${e.message}")
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun hasiPartida() {
        partida = herrialdeak.shuffled().take(10)
        galderaZenbakia = 0
        asmatuak = 0
        binding.svGaldera.visibility = View.VISIBLE
        erakutsiGaldera()
    }

    private fun erakutsiGaldera() {
        val zuzena = partida[galderaZenbakia]

        // 3 oker + zuzena eta nahastu
        val okerrak = herrialdeak.filter { it.alpha2Code != zuzena.alpha2Code }.shuffled().take(3)
        aukerak = (okerrak + zuzena).shuffled()

        binding.tvGalderaZenbakia.text = "${galderaZenbakia + 1}. galdera / 10"
        binding.tvAsmatuak.text = "Asmatuak: $asmatuak"
        Glide.with(this).load(zuzena.flags?.png).into(binding.ivBandera)

        for (i in 0..3) {
            botoiak[i].text = aukerak[i].name
            botoiak[i].isEnabled = true
            botoiak[i].setBackgroundColor(Color.TRANSPARENT)
        }
        binding.btnHurrengoa.isEnabled = false
    }

    private fun erantzun(aukeratua: Int) {
        val zuzena = partida[galderaZenbakia]
        val berdea = ContextCompat.getColor(this, R.color.berdea)
        val gorria = ContextCompat.getColor(this, R.color.gorria)

        if (aukerak[aukeratua].alpha2Code == zuzena.alpha2Code) {
            asmatuak++
            botoiak[aukeratua].setBackgroundColor(berdea)
        } else {
            botoiak[aukeratua].setBackgroundColor(gorria)
            for (i in 0..3) {
                if (aukerak[i].alpha2Code == zuzena.alpha2Code) {
                    botoiak[i].setBackgroundColor(berdea)
                }
            }
        }

        for (botoia in botoiak) {
            botoia.isEnabled = false
        }
        binding.btnHurrengoa.isEnabled = true
        binding.tvAsmatuak.text = "Asmatuak: $asmatuak"
    }

    private fun hurrengoa() {
        galderaZenbakia++
        if (galderaZenbakia < 10) {
            erakutsiGaldera()
        } else {
            amaituPartida()
        }
    }

    private fun amaituPartida() {
        binding.svGaldera.visibility = View.GONE
        binding.llAmaiera.visibility = View.VISIBLE
        binding.tvEmaitza.text = getString(R.string.emaitza_testua, asmatuak, 10)

        //errekorra gorde hobea bada
        lifecycleScope.launch {
            val errekorra = hobespenak.errekorra.first()
            if (asmatuak > errekorra) {
                hobespenak.gordeErrekorra(asmatuak)
                binding.tvErrekorra.text = getString(R.string.errekorra_testua, asmatuak)
            } else {
                binding.tvErrekorra.text = getString(R.string.errekorra_testua, errekorra)
            }
        }
    }

    private fun setupNav() {
        binding.btnHasiera.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)) }
        binding.btnPasaportea.setOnClickListener { startActivity(Intent(this, PasaporteaActivity::class.java)) }
        binding.btnGaldetegia.setOnClickListener { startActivity(Intent(this, GaldetegiaActivity::class.java)) }
        binding.btnEzarpenak.setOnClickListener { startActivity(Intent(this, EzarpenakActivity::class.java)) }
    }
}
