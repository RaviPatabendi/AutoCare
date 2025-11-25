package com.example.autocare

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.adapters.GarageListAdapter
import com.example.autocare.User
import com.example.autocare.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore

class NewChatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GarageListAdapter
    private val items = mutableListOf<User>()

    private val db = FirebaseFirestore.getInstance()
    private val chatRepo = ChatRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_chat)

        recyclerView = findViewById(R.id.recyclerGarageList)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = GarageListAdapter(items) { mechanic ->
            startChatWith(mechanic)
        }
        recyclerView.adapter = adapter

        // Get current user role to determine what to load
        val currentRole = SessionManager.getUserRole(this) ?: "user"
        val currentUserId = SessionManager.getUserId(this) ?: ""

        if (currentRole == "mechanic") {
            // If mechanic, load other mechanics
            loadOtherMechanics(currentUserId)
        } else {
            // If user, load registered mechanics from mechanics collection
            loadRegisteredMechanics()
        }
    }

    // Load registered mechanics from "mechanics" collection (for users)
    private fun loadRegisteredMechanics() {
        db.collection("mechanics")
            .get()
            .addOnSuccessListener { snap ->
                items.clear()
                for (d in snap.documents) {
                    val uid = d.id
                    val name = d.getString("name") ?: "Mechanic"
                    val profile = d.getString("profileUrl") ?: d.getString("profileImageUrl")
                    items.add(User(uid = uid, name = name, role = "mechanic", profileUrl = profile))
                }
                adapter.notifyDataSetChanged()

                if (items.isEmpty()) {
                    Toast.makeText(this, "No registered mechanics found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
                Toast.makeText(this, "Failed to load mechanics", Toast.LENGTH_SHORT).show()
            }
    }

    // Load other mechanics (for mechanics to chat with other mechanics)
    private fun loadOtherMechanics(excludeUserId: String) {
        db.collection("mechanics")
            .get()
            .addOnSuccessListener { snap ->
                items.clear()
                for (d in snap.documents) {
                    val uid = d.id
                    // Exclude current mechanic
                    if (uid == excludeUserId) continue

                    val name = d.getString("name") ?: "Mechanic"
                    val profile = d.getString("profileUrl") ?: d.getString("profileImageUrl")
                    items.add(User(uid = uid, name = name, role = "mechanic", profileUrl = profile))
                }
                adapter.notifyDataSetChanged()

                if (items.isEmpty()) {
                    Toast.makeText(this, "No other mechanics found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
                Toast.makeText(this, "Failed to load mechanics", Toast.LENGTH_SHORT).show()
            }
    }

    private fun startChatWith(mechanic: User) {
        val myId = SessionManager.getUserId(this)
        if (myId.isNullOrEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        val otherId = mechanic.uid
        val chatId = makeChatId(myId, otherId)
        chatRepo.ensureChatExists(chatId, listOf(myId, otherId))

        val i = Intent(this, ChatBoxActivity::class.java)
        i.putExtra("otherId", otherId)
        startActivity(i)
        finish()
    }

    private fun makeChatId(a: String, b: String): String {
        return if (a < b) "${a}${b}" else "${b}${a}"
    }
}