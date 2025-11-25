package com.example.autocare

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.adapters.ChatAdapter
import com.example.autocare.models.Message
import com.example.autocare.repositories.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChatBoxActivity : AppCompatActivity() {
    private val PICK_IMAGE = 2001
    private val repo = ChatRepository()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var recycler: RecyclerView
    private lateinit var input: EditText
    private lateinit var sendBtn: ImageButton
    private val messages = mutableListOf<Message>()
    private lateinit var adapter: ChatAdapter

    private lateinit var myId: String
    private lateinit var myRole: String
    private lateinit var otherId: String
    private lateinit var chatId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbox)

        // Read session (uid + role)
        val uid = SessionManager.getUserId(this)
        val role = SessionManager.getUserRole(this)
        if (uid.isNullOrEmpty() || role.isNullOrEmpty()) {
            Toast.makeText(this, "Please select user type and login first.", Toast.LENGTH_SHORT).show()
            val i = Intent(this, com.example.autocare.Onboard.UserSelectionActivity::class.java)
            startActivity(i)
            finish()
            return
        }
        myId = uid
        myRole = role

        // Get otherId from intent
        otherId = intent.getStringExtra("otherId") ?: ""
        if (otherId.isEmpty()) {
            Toast.makeText(this, "Invalid chat partner.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // chat id + ensure chat doc
        chatId = makeChatId(myId, otherId)
        repo.ensureChatExists(chatId, listOf(myId, otherId))

        // views
        recycler = findViewById(R.id.recyclerMessages)
        input = findViewById(R.id.messageInput)
        sendBtn = findViewById(R.id.sendButton)

        adapter = ChatAdapter(messages, myId)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        sendBtn.setOnClickListener {
            val txt = input.text.toString().trim()
            if (txt.isNotEmpty()) {
                val msg = Message(senderId = myId, senderRole = myRole, text = txt)
                repo.sendMessage(chatId, msg) { ok, ex ->
                    if (ok) runOnUiThread { input.text.clear() }
                    else {
                        ex?.printStackTrace()
                        runOnUiThread {
                            Toast.makeText(this, "Send failed: ${ex?.localizedMessage ?: ""}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                pickImage()
            }
        }

        repo.listenMessages(chatId) { list ->
            runOnUiThread {
                messages.clear()
                messages.addAll(list)
                adapter.notifyDataSetChanged()
                if (messages.isNotEmpty()) recycler.scrollToPosition(messages.size - 1)
            }
        }

        // header info
        val profileThumb = findViewById<android.widget.ImageView>(R.id.profileThumb)
        val chatName = findViewById<android.widget.TextView>(R.id.chatName)
        db.collection("users").document(otherId).get().addOnSuccessListener { doc ->
            chatName.text = doc.getString("name") ?: otherId
            val url = doc.getString("profileUrl")
            if (!url.isNullOrEmpty()) com.bumptech.glide.Glide.with(this).load(url).into(profileThumb)
        }
        findViewById<View?>(R.id.btnBack)?.setOnClickListener { onBackPressed() }
    }

    private fun makeChatId(a: String, b: String): String {
        return if (a < b) "${a}_${b}" else "${b}_${a}"
    }

    private fun pickImage() {
        val i = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(i, PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK || data == null) return
        if (requestCode == PICK_IMAGE) {
            val uri: Uri = data.data ?: return
            val inputStream = contentResolver.openInputStream(uri) ?: return
            val bytes = inputStream.readBytes()
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val imageUrl = repo.uploadImage(chatId, bytes)
                    val msg = Message(senderId = myId, senderRole = myRole, text = null, imageUrl = imageUrl)
                    repo.sendMessage(chatId, msg) { ok, ex ->
                        if (!ok) {
                            ex?.printStackTrace()
                            runOnUiThread {
                                Toast.makeText(this@ChatBoxActivity, "Image send failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this@ChatBoxActivity, "Image upload failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
