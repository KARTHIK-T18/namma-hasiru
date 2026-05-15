package com.nammahasiru.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammahasiru.R
import com.nammahasiru.data.PlantEntity
import java.text.SimpleDateFormat
import java.util.*

// FIX #12: RecyclerView adapter — was missing entirely
class PlantAdapter(
    private val onItemClick: (PlantEntity) -> Unit
) : ListAdapter<PlantEntity, PlantAdapter.PlantViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PlantEntity>() {
            override fun areItemsTheSame(old: PlantEntity, new: PlantEntity) = old.id == new.id
            override fun areContentsTheSame(old: PlantEntity, new: PlantEntity) = old == new
        }
        private val DATE_FORMAT = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    }

    inner class PlantViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvPlantName)
        val tvStatus: TextView = view.findViewById(R.id.tvPlantStatus)
        val tvDate: TextView = view.findViewById(R.id.tvPlantDate)
        val tvCoords: TextView = view.findViewById(R.id.tvPlantCoords)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plant, parent, false)
        return PlantViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlantViewHolder, position: Int) {
        val plant = getItem(position)
        holder.tvName.text = plant.speciesName
        holder.tvStatus.text = plant.status
        holder.tvDate.text = "Planted: ${DATE_FORMAT.format(Date(plant.datePlanted))}"
        holder.tvCoords.text = "%.4f, %.4f".format(plant.latitude, plant.longitude)
        holder.itemView.setOnClickListener { onItemClick(plant) }
    }
}
