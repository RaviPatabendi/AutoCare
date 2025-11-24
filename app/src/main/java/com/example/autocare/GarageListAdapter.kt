package com.example.autocare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R

class GarageListAdapter(private var garageList: MutableList<String>) :
    RecyclerView.Adapter<GarageListAdapter.GarageViewHolder>() {

    inner class GarageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val garageName: TextView = itemView.findViewById(R.id.txtGarageName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GarageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_garage, parent, false)
        return GarageViewHolder(view)
    }

    override fun onBindViewHolder(holder: GarageViewHolder, position: Int) {
        holder.garageName.text = garageList[position]

        holder.itemView.setOnClickListener {
            // TODO: Open chat with selected mechanic
        }
    }

    override fun getItemCount() = garageList.size

    fun updateList(newList: List<String>) {
        garageList.clear()
        garageList.addAll(newList)
        notifyDataSetChanged()
    }
}
