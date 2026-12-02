package com.julen.pasaporteapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.julen.pasaporteapp.R
import com.julen.pasaporteapp.database.VisitedCountryEntity
import com.julen.pasaporteapp.databinding.ItemVisitedBinding

class BisitatuakAdapter(
    private val ireki: (VisitedCountryEntity) -> Unit,
    private val editatu: (VisitedCountryEntity) -> Unit,
    private val ezabatu: (VisitedCountryEntity) -> Unit
) : RecyclerView.Adapter<BisitatuakAdapter.BisitatuaViewHolder>() {

    private var herrialdeak: List<VisitedCountryEntity> = emptyList()

    class BisitatuaViewHolder(val binding: ItemVisitedBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BisitatuaViewHolder {
        val binding = ItemVisitedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BisitatuaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BisitatuaViewHolder, position: Int) {
        val herrialdea = herrialdeak[position]
        val binding = holder.binding
        val context = binding.root.context

        var hiriburua = herrialdea.capital
        if (hiriburua.isEmpty()) {
            hiriburua = context.getString(R.string.hiriburu_gabe)
        }

        binding.tvIzena.text = herrialdea.name
        binding.tvHiriburuaEskualdea.text = hiriburua + " · " + herrialdea.region

        if (herrialdea.note.isEmpty()) {
            binding.tvOharra.text = "Oharrik ez"
        } else {
            binding.tvOharra.text = herrialdea.note
        }

        Glide.with(context).load(herrialdea.flagUrl).into(binding.ivBandera)

        binding.root.setOnClickListener { ireki(herrialdea) }
        binding.btnEditatu.setOnClickListener { editatu(herrialdea) }
        binding.btnEzabatu.setOnClickListener { ezabatu(herrialdea) }
    }

    override fun getItemCount(): Int = herrialdeak.size

    fun updateList(berria: List<VisitedCountryEntity>) {
        herrialdeak = berria
        notifyDataSetChanged()
    }
}
