package com.example.autocare.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.autocare.R
import com.example.autocare.models.Message

class ChatAdapter(
    private val messages: List<Message>,
    private val currentUserId: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_INCOMING = 0
    private val TYPE_OUTGOING = 1

    inner class IncomingVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.msgText)
        val img: ImageView = view.findViewById(R.id.msgImage)
    }
    inner class OutgoingVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.msgText)
        val img: ImageView = view.findViewById(R.id.msgImage)
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) TYPE_OUTGOING else TYPE_INCOMING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_OUTGOING) {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_message_outgoing, parent, false)
            OutgoingVH(v)
        } else {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_message_incoming, parent, false)
            IncomingVH(v)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        if (holder is OutgoingVH) {
            if (!msg.text.isNullOrEmpty()) {
                holder.tvMessage.visibility = View.VISIBLE
                holder.tvMessage.text = msg.text
            } else holder.tvMessage.visibility = View.GONE

            if (!msg.imageUrl.isNullOrEmpty()) {
                holder.img.visibility = View.VISIBLE
                Glide.with(holder.itemView).load(msg.imageUrl).into(holder.img)
            } else holder.img.visibility = View.GONE

        } else if (holder is IncomingVH) {
            if (!msg.text.isNullOrEmpty()) {
                holder.tvMessage.visibility = View.VISIBLE
                holder.tvMessage.text = msg.text
            } else holder.tvMessage.visibility = View.GONE

            if (!msg.imageUrl.isNullOrEmpty()) {
                holder.img.visibility = View.VISIBLE
                Glide.with(holder.itemView).load(msg.imageUrl).into(holder.img)
            } else holder.img.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = messages.size
}
