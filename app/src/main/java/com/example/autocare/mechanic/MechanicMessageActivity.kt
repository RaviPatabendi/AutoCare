package com.example.autocare.mechanic

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R

class MechanicMessageActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MechanicMessageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mechanic_messages)

        recyclerView = findViewById(R.id.recyclerMessages)
        recyclerView.layoutManager = LinearLayoutManager(this)


        val messageList = listOf(
            MechanicMessageModel("KM-2829 Gtr", "The check engine light is on", "08:43"),
            MechanicMessageModel("CAH-2525 Alto", "Hello", "Tue"),
            MechanicMessageModel("CCA-2545 BYD", "How much?", "Sun"),
            MechanicMessageModel("KM-8798 Premio", "Okay no problem", "23 Mar")
        )

        adapter = MechanicMessageAdapter(messageList)
        recyclerView.adapter = adapter
    }
}
