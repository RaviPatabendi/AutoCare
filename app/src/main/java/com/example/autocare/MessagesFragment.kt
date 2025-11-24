package com.example.autocare

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MessagesFragment : Fragment() {

    private lateinit var recyclerMessages: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_messages, container, false)

        // RecyclerView setup
        recyclerMessages = view.findViewById(R.id.recyclerMessages)

        val messages = listOf(
            Message("Sujith Auto", "The check engine light is on", "08:43", R.drawable.sujithauto),
            Message("Royal Auto Distributors", "hello", "Tue", R.drawable.royalauto),
            Message("Unique Auto", "How much", "Sun", R.drawable.uniqueauto),
            Message("Auto Miraj", "Okay no problem", "23 Mar", R.drawable.automiraj),
            Message("Auto Repair", "😄", "18 Mar", R.drawable.autorepair)
        )

        recyclerMessages.layoutManager = LinearLayoutManager(requireContext())
        recyclerMessages.adapter = MessageAdapter(messages) { message ->
            // item click here if needed
        }

        // ✔ FIXED - Correct way to access floating button
        val newChatBtn = view.findViewById<ImageView>(R.id.btnNewChat)

        newChatBtn.setOnClickListener {
            val intent = Intent(requireContext(), NewChatActivity::class.java)
            startActivity(intent)
        }

        // Back button
        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            requireActivity().onBackPressed()
        }

        return view
    }
}
