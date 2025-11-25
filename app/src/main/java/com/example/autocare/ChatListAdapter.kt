package com.example.autocare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.autocare.R
import com.example.autocare.models.ChatListItem

class ChatListAdapter(
    private val items: List<ChatListItem>,
    private val onItemClick: (ChatListItem) -> Unit,
    private val onItemLongPress: (ChatListItem) -> Unit
) : RecyclerView.Adapter<ChatListAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvLastMessage: TextView = view.findViewById(R.id.tvLastMessage)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val profileImage: ImageView = view.findViewById(R.id.profileImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_list, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvLastMessage.text = item.lastMessage
        holder.tvTime.text = item.time

        if (!item.profileUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context).load(item.profileUrl).into(holder.profileImage)
        } else {
            holder.profileImage.setImageResource(R.drawable.icon_profile) // fallback
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
        holder.itemView.setOnLongClickListener {
            onItemLongPress(item)
            true
        }
    }

    override fun getItemCount(): Int = items.size
}