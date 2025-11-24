package com.example.autocare

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R
import com.google.firebase.firestore.FirebaseFirestore

class NewChatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GarageListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_chat)

        recyclerView = findViewById(R.id.recyclerGarageList)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = GarageListAdapter(mutableListOf())
        recyclerView.adapter = adapter

        loadGarages()
    }

    private fun loadGarages() {
        FirebaseFirestore.getInstance()
            .collection("mechanics")
            .get()
            .addOnSuccessListener { result ->
                val garages = result.documents.mapNotNull { doc ->
                    doc.getString("garageName")
                }
                adapter.updateList(garages)
            }
    }
}