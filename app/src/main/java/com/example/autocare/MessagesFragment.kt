package com.example.autocare

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.autocare.models.ChatListItem
import com.example.autocare.ChatRepository
import com.example.autocare.ChatListAdapter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MessagesFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()
    private val chatRepo = ChatRepository()
    private lateinit var recyclerChats: RecyclerView
    private val chatItems = mutableListOf<ChatListItem>()
    private lateinit var adapter: ChatListAdapter
    private var chatListener: ListenerRegistration? = null



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_messages, container, false)

        val btnNewChat = view.findViewById<ImageView>(R.id.btnNewChat)
        btnNewChat.setOnClickListener {
            val i = Intent(requireContext(), NewChatActivity::class.java)
            startActivity(i)
        }


        // Get current user info using SessionManager singleton
        val currentUid = SessionManager.getUserId(requireContext()) ?: ""
        val currentRole = SessionManager.getUserRole(requireContext()) ?: "user"

        recyclerChats = view.findViewById(R.id.recyclerMessages)

        adapter = ChatListAdapter(
            items = chatItems,
            onItemClick = { item ->
                val i = Intent(requireContext(), ChatBoxActivity::class.java)
                i.putExtra("otherId", item.otherId)
                startActivity(i)
            },
            onItemLongPress = { item ->
                showDeleteChatConfirmation(item)
            }
        )

        recyclerChats.layoutManager = LinearLayoutManager(requireContext())
        recyclerChats.adapter = adapter

        loadChatsForCurrentUser(currentUid, currentRole)

        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        // Refresh chat list when returning to this fragment
        val currentUid = SessionManager.getUserId(requireContext()) ?: ""
        val currentRole = SessionManager.getUserRole(requireContext()) ?: "user"
        if (currentUid.isNotEmpty()) {
            loadChatsForCurrentUser(currentUid, currentRole)
        }
    }

    private fun loadChatsForCurrentUser(currentUid: String, currentRole: String) {
        if (currentUid.isEmpty()) return

        // Remove old listener if exists
        chatListener?.remove()

        chatListener = db.collection("chats")
            .whereArrayContains("participants", currentUid)
            .addSnapshotListener { snap, exc ->
                if (exc != null || snap == null) return@addSnapshotListener

                // Clear existing items
                chatItems.clear()
                val processedChats = mutableSetOf<String>() // Track processed chats to avoid duplicates

                snap.documents.forEach { doc ->
                    val chatId = doc.id
                    // Skip if already processed
                    if (processedChats.contains(chatId)) return@forEach
                    processedChats.add(chatId)

                    val participants = doc.get("participants") as? List<*>
                    val otherId = participants?.firstOrNull { it != currentUid }?.toString() ?: ""
                    if (otherId.isEmpty()) return@forEach

                    // launch coroutine for fetching user details & last message
                    lifecycleScope.launch(Dispatchers.Main) {
                        try {
                            // Try to get from users collection first, then mechanics collection
                            var userSnap = db.collection("users").document(otherId).get().await()
                            var otherRole = userSnap.getString("role") ?: "user"
                            var otherName = userSnap.getString("name") ?: otherId
                            var profileUrl = userSnap.getString("profileUrl")

                            // If not found in users, try mechanics collection
                            if (!userSnap.exists() || otherName == otherId) {
                                val mechanicSnap = db.collection("mechanics").document(otherId).get().await()
                                if (mechanicSnap.exists()) {
                                    otherRole = "mechanic"
                                    otherName = mechanicSnap.getString("name") ?: otherId
                                    profileUrl = mechanicSnap.getString("profileUrl") ?: mechanicSnap.getString("profileImageUrl")
                                }
                            }

                            // Allow only user<->mechanic chats (if you want)
                            if ((currentRole == "user" && otherRole == "mechanic") ||
                                (currentRole == "mechanic" && otherRole == "user") ||
                                (true) // or remove this filter to show all
                            ) {
                                val lastMsgSnap = db.collection("chats").document(chatId)
                                    .collection("messages")
                                    .orderBy("timestamp")
                                    .limitToLast(1)
                                    .get()
                                    .await()

                                val lastDoc = lastMsgSnap.documents.firstOrNull()
                                val lastText = lastDoc?.getString("text")
                                    ?: if (lastDoc?.getString("imageUrl") != null) "[Image]" else ""
                                val ts = lastDoc?.getLong("timestamp") ?: 0L
                                val time = if (ts > 0L) java.text.SimpleDateFormat("hh:mm a").format(java.util.Date(ts)) else ""

                                // Check if chat already exists to avoid duplicates
                                val existingIndex = chatItems.indexOfFirst { it.chatId == chatId }
                                val chatItem = ChatListItem(
                                    chatId = chatId,
                                    otherId = otherId,
                                    name = otherName,
                                    lastMessage = lastText,
                                    time = time,
                                    profileUrl = profileUrl
                                )

                                if (existingIndex >= 0) {
                                    chatItems[existingIndex] = chatItem
                                } else {
                                    chatItems.add(chatItem)
                                }
                                adapter.notifyDataSetChanged()
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
    }

    private fun showDeleteChatConfirmation(chatItem: ChatListItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Chat")
            .setMessage("Are you sure you want to delete this chat with ${chatItem.name}?")
            .setPositiveButton("Yes") { _, _ ->
                deleteChat(chatItem)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun deleteChat(chatItem: ChatListItem) {
        if (chatItem.chatId.isEmpty()) {
            Toast.makeText(requireContext(), "Cannot delete chat", Toast.LENGTH_SHORT).show()
            return
        }

        chatRepo.deleteChat(chatItem.chatId) { success, exception ->
            if (success) {
                Toast.makeText(requireContext(), "Chat deleted", Toast.LENGTH_SHORT).show()
            } else {
                exception?.printStackTrace()
                Toast.makeText(requireContext(), "Failed to delete chat", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        chatListener?.remove()
        chatListener = null
    }
}