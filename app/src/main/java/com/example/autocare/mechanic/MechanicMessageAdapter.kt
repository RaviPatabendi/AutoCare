package com.example.autocare.mechanic

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R

data class MechanicMessageModel(
    val vehicle: String,
    val lastMsg: String,
    val time: String
)

class MechanicMessageAdapter(
    private val list: List<MechanicMessageModel>
) : RecyclerView.Adapter<MechanicMessageAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvVehicle: TextView = view.findViewById(R.id.txtVehicle)
        val tvMessage: TextView = view.findViewById(R.id.txtMessage)
        val tvTime: TextView = view.findViewById(R.id.txtTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.tvVehicle.text = item.vehicle
        holder.tvMessage.text = item.lastMsg
        holder.tvTime.text = item.time
    }

    override fun getItemCount(): Int = list.size
}
