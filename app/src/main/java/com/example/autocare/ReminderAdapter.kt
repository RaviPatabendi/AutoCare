package com.example.autocare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class ReminderAdapter(private val reminders: MutableList<Reminder>) :
    RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder>() {

    inner class ReminderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvReminderTitle)
        val tvVehicle: TextView = view.findViewById(R.id.tvVehicle)
        val tvDetails: TextView = view.findViewById(R.id.tvDetails)
        val tvDesc: TextView = view.findViewById(R.id.tvDescription)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val btnMarkDone: Button = view.findViewById(R.id.btnMarkDone)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val item = reminders[position]

        holder.tvTitle.text = item.title
        holder.tvVehicle.text = item.vehicle
        holder.tvDesc.text = item.description
        holder.tvDetails.text = "Due : ${item.dueDate}   Type : ${item.type}"


        updateStatusBadge(holder, item)

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return


        holder.btnMarkDone.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                val currentItem = reminders[pos]
                FirebaseDatabase.getInstance().getReference("reminders")
                    .child(uid)
                    .child(currentItem.id!!)
                    .child("status")
                    .setValue("Completed")
                    .addOnSuccessListener {
                        currentItem.status = "Completed"
                        notifyItemChanged(pos)
                    }
            }
        }


        holder.btnDelete.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                val currentItem = reminders[pos]
                FirebaseDatabase.getInstance().getReference("reminders")
                    .child(uid)
                    .child(currentItem.id!!)
                    .removeValue()
                    .addOnSuccessListener {
                        if (pos < reminders.size) {
                            reminders.removeAt(pos)
                            notifyItemRemoved(pos)
                        }
                    }
            }
        }
    }

    override fun getItemCount(): Int = reminders.size

    private fun updateStatusBadge(holder: ReminderViewHolder, item: Reminder) {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        try {
            val due = sdf.parse(item.dueDate!!)
            val today = Date()

            when {
                item.status == "Completed" -> {
                    holder.tvStatus.text = "Done"
                    holder.tvStatus.setBackgroundResource(R.drawable.status_done_bg)
                }
                due!!.before(today) -> {
                    holder.tvStatus.text = "Overdue"
                    holder.tvStatus.setBackgroundResource(R.drawable.status_overdue_bg)
                }
                else -> {
                    holder.tvStatus.text = "Upcoming"
                    holder.tvStatus.setBackgroundResource(R.drawable.status_upcoming_bg)
                }
            }
        } catch (_: Exception) {
            holder.tvStatus.text = "Upcoming"
            holder.tvStatus.setBackgroundResource(R.drawable.status_upcoming_bg)
        }
    }
}
