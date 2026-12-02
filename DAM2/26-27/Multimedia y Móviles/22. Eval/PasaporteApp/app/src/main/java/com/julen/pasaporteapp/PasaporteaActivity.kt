package com.julen.pasaporteapp

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.julen.pasaporteapp.adapter.BisitatuakAdapter
import com.julen.pasaporteapp.database.AppDatabase
import com.julen.pasaporteapp.database.VisitedCountryDao
import com.julen.pasaporteapp.database.VisitedCountryEntity
import com.julen.pasaporteapp.databinding.ActivityPasaporteaBinding
import kotlinx.coroutines.launch

class PasaporteaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPasaporteaBinding
    private lateinit var dao: VisitedCountryDao
    private lateinit var adapter: BisitatuakAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPasaporteaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dao = AppDatabase.lortuDatubasea(this).visitedCountryDao()
        initUI()
        botoiakKonfiguratu()
    }

    private fun initUI() {
        adapter = BisitatuakAdapter(
            ireki = { irekiXehetasuna(it.code) },
            editatu = { erakutsiOharDialogoa(it) },
            ezabatu = { ezabatu(it) }
        )
        binding.rvBisitatuak.layoutManager = LinearLayoutManager(this)
        binding.rvBisitatuak.adapter = adapter

        // flow-arekin bakarrik eguneratzen da
        lifecycleScope.launch {
            dao.lortuDenak().collect { herrialdeak ->
                val lista = herrialdeak.sortedBy { it.name }
                adapter.updateList(lista)
                binding.tvLaburpena.text = getString(R.string.herrialde_kopurua, herrialdeak.size)
                if (herrialdeak.isEmpty()) {
                    binding.rvBisitatuak.visibility = View.GONE
                    binding.tvHutsik.visibility = View.VISIBLE
                } else {
                    binding.rvBisitatuak.visibility = View.VISIBLE
                    binding.tvHutsik.visibility = View.GONE
                }
            }
        }
    }

    private fun erakutsiOharDialogoa(herrialdea: VisitedCountryEntity) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_note)

        val etOharra = dialog.findViewById<EditText>(R.id.etOharra)
        val btnGorde = dialog.findViewById<Button>(R.id.btnGorde)
        val btnUtzi = dialog.findViewById<Button>(R.id.btnUtzi)

        etOharra.setText(herrialdea.note)

        btnGorde.setOnClickListener {
            val oharra = etOharra.text.toString()
            lifecycleScope.launch { dao.eguneratu(herrialdea.copy(note = oharra)) }
            dialog.dismiss()
        }
        btnUtzi.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    private fun ezabatu(herrialdea: VisitedCountryEntity) {
        lifecycleScope.launch { dao.ezabatu(herrialdea) }
    }

    private fun irekiXehetasuna(kodea: String) {
        val intent = Intent(this, XehetasunaActivity::class.java)
        intent.putExtra(XehetasunaActivity.EXTRA_CODE, kodea)
        startActivity(intent)
    }

    private fun botoiakKonfiguratu() {
        binding.btnHasiera.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)) }
        binding.btnPasaportea.setOnClickListener { startActivity(Intent(this, PasaporteaActivity::class.java)) }
        binding.btnGaldetegia.setOnClickListener { startActivity(Intent(this, GaldetegiaActivity::class.java)) }
        binding.btnEzarpenak.setOnClickListener { startActivity(Intent(this, EzarpenakActivity::class.java)) }
    }
}
