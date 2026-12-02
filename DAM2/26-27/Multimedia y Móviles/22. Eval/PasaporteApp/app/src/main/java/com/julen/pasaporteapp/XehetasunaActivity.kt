package com.julen.pasaporteapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.julen.pasaporteapp.database.AppDatabase
import com.julen.pasaporteapp.database.VisitedCountryDao
import com.julen.pasaporteapp.databinding.ActivityXehetasunaBinding
import com.julen.pasaporteapp.model.CountryDetailResponse
import com.julen.pasaporteapp.model.toEntity
import com.julen.pasaporteapp.network.RetrofitHelper
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class XehetasunaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CODE = "EXTRA_CODE"
    }

    private lateinit var binding: ActivityXehetasunaBinding
    private lateinit var dao: VisitedCountryDao
    private var herrialdea: CountryDetailResponse? = null
    private var bisitatua = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityXehetasunaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dao = AppDatabase.lortuDatubasea(this).visitedCountryDao()
        val kodea = intent.getStringExtra(EXTRA_CODE) ?: ""
        initListeners()
        kargatuDatuak(kodea)

        binding.btnHasiera.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)) }
        binding.btnPasaportea.setOnClickListener { startActivity(Intent(this, PasaporteaActivity::class.java)) }
        binding.btnGaldetegia.setOnClickListener { startActivity(Intent(this, GaldetegiaActivity::class.java)) }
        binding.btnEzarpenak.setOnClickListener { startActivity(Intent(this, EzarpenakActivity::class.java)) }
    }

    private fun initListeners() {
        binding.fabPasaportea.setOnClickListener { aldatuBisitatua() }
        binding.btnPlanifikatu.setOnClickListener { irekiPlanifikatzailea() }
    }

    private fun kargatuDatuak(kodea: String) {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val emaitza = RetrofitHelper.api.lortuHerrialdea(kodea)
                herrialdea = emaitza
                showCountry(emaitza)
                // begiratu pasaportean dagoen
                bisitatua = dao.lortuKodez(kodea) != null
                eguneratuIkonoa()
            } catch (e: Exception) {
                Toast.makeText(this@XehetasunaActivity, R.string.sare_errorea, Toast.LENGTH_LONG).show()
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun showCountry(herrialdea: CountryDetailResponse) {
        Glide.with(this).load(herrialdea.flags?.png).into(binding.ivBandera)

        binding.tvIzena.text = herrialdea.name
        binding.tvJatorrizkoIzena.text = herrialdea.nativeName
        if (herrialdea.capital.isNullOrEmpty()) {
            binding.tvHiriburua.text = getString(R.string.hiriburu_gabe)
        } else {
            binding.tvHiriburua.text = herrialdea.capital
        }
        binding.tvEskualdea.text = herrialdea.region
        binding.tvAzpieskualdea.text = herrialdea.subregion

        val formatua = NumberFormat.getInstance(Locale("es", "ES"))
        binding.tvBiztanleria.text = getString(R.string.biztanleria_formatua, formatua.format(herrialdea.population))
        binding.tvAzalera.text = getString(R.string.azalera_formatua, formatua.format(herrialdea.area ?: 0.0))

        binding.tvHizkuntzak.text = herrialdea.languages?.joinToString(", ") { it.name }
        binding.tvMonetak.text = herrialdea.currencies?.joinToString(", ") {
            if (it.symbol == null) it.name else "${it.name} (${it.symbol})"
        }
    }

    private fun aldatuBisitatua() {
        val unekoa = herrialdea ?: return
        lifecycleScope.launch {
            if (bisitatua) {
                dao.ezabatu(unekoa.toEntity())
                Toast.makeText(this@XehetasunaActivity, R.string.pasaportetik_kendua, Toast.LENGTH_SHORT).show()
            } else {
                dao.txertatu(unekoa.toEntity())
                Toast.makeText(this@XehetasunaActivity, R.string.pasaportera_gehitua, Toast.LENGTH_SHORT).show()
            }
            bisitatua = !bisitatua
            eguneratuIkonoa()
        }
    }

    private fun eguneratuIkonoa() {
        if (bisitatua) {
            binding.fabPasaportea.setImageResource(R.drawable.ic_bookmark_filled)
        } else {
            binding.fabPasaportea.setImageResource(R.drawable.ic_bookmark)
        }
    }

    private fun irekiPlanifikatzailea() {
        val unekoa = herrialdea ?: return
        val intent = Intent(this, PlanifikatzaileaActivity::class.java)
        intent.putExtra("izena", unekoa.name)
        intent.putExtra("eskualdea", unekoa.region)
        startActivity(intent)
    }
}
