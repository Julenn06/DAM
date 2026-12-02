package com.julen.pasaporteapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.julen.pasaporteapp.R
import com.julen.pasaporteapp.databinding.ItemCountryBinding
import com.julen.pasaporteapp.model.CountryResponse

class HerrialdeAdapter(
    private val klikEgin: (String) -> Unit
) : RecyclerView.Adapter<HerrialdeAdapter.HerrialdeViewHolder>() {

    private var herrialdeak: List<CountryResponse> = emptyList()
    private var bisitatuak: List<String> = emptyList()

    class HerrialdeViewHolder(val binding: ItemCountryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HerrialdeViewHolder {
        val binding = ItemCountryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HerrialdeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HerrialdeViewHolder, position: Int) {
        val herrialdea = herrialdeak[position]
        val binding = holder.binding

        binding.tvIzena.text = herrialdea.name
        if (herrialdea.capital.isNullOrEmpty()) {
            binding.tvHiriburua.text = binding.root.context.getString(R.string.hiriburu_gabe)
        } else {
            binding.tvHiriburua.text = herrialdea.capital
        }
        binding.tvEskualdea.text = herrialdea.region

        Glide.with(binding.root.context)
            .load(herrialdea.flags?.png)
            .placeholder(R.drawable.bandera_lehenetsia)
            .error(R.drawable.bandera_lehenetsia)
            .into(binding.ivBandera)

        if (bisitatuak.contains(herrialdea.alpha2Code)) {
            binding.ivPasaportea.setImageResource(R.drawable.ic_bookmark_filled)
        } else {
            binding.ivPasaportea.setImageResource(R.drawable.ic_bookmark)
        }

        binding.root.setOnClickListener { klikEgin(herrialdea.alpha2Code) }
    }

    override fun getItemCount(): Int = herrialdeak.size

    fun updateList(berria: List<CountryResponse>) {
        herrialdeak = berria
        notifyDataSetChanged()
    }

    fun eguneratuBisitatuak(kodeak: List<String>) {
        bisitatuak = kodeak
        notifyDataSetChanged()
    }
}
