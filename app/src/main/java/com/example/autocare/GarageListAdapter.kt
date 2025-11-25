package com.example.autocare.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.autocare.R
import com.example.autocare.User

class GarageListAdapter(
    private val items: List<User>,
    private val onItemClick: (User) -> Unit
) : RecyclerView.Adapter<GarageListAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvMechanicName)
        val tvDetail: TextView = view.findViewById(R.id.tvMechanicDetail)
        val imgProfile: ImageView = view.findViewById(R.id.imgMechanic)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mechanic, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        // show name (mechanic's actual name from registration)
        holder.tvName.text = item.name

        // Don't show "mechanic" text, just show empty or service info
        holder.tvDetail.text = "" // Empty - just show the name

        // load image
        if (!item.profileUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView)
                .load(item.profileUrl)
                .placeholder(R.drawable.icon_profile)
                .into(holder.imgProfile)
        } else {
            holder.imgProfile.setImageResource(R.drawable.icon_profile)
        }

        // click
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}