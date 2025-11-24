package com.example.autocare

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.ImageView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class RemindersActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: Button
    private lateinit var btnBack: ImageView
    private lateinit var adapter: ReminderAdapter
    private val reminderList = mutableListOf<Reminder>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminders)

        recyclerView = findViewById(R.id.recyclerReminders)
        btnAdd = findViewById(R.id.btnAddReminder)
        btnBack = findViewById(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ReminderAdapter(reminderList)
        recyclerView.adapter = adapter


        btnBack.setOnClickListener {
            finish()
        }

        btnAdd.setOnClickListener {
            startActivity(Intent(this, AddReminderActivity::class.java))
        }

        loadReminders()
    }

    private fun loadReminders() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dbRef = FirebaseDatabase.getInstance().getReference("reminders").child(uid)

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                reminderList.clear()
                for (item in snapshot.children) {
                    val reminder = item.getValue(Reminder::class.java)
                    if (reminder != null) reminderList.add(reminder)
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
