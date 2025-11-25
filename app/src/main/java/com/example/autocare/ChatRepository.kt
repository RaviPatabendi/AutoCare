package com.example.autocare.repositories

import com.example.autocare.models.Message
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ChatRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    fun listenMessages(chatId: String, onChange: (List<Message>) -> Unit): ListenerRegistration {
        return db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents?.mapNotNull { it.toObject(Message::class.java) } ?: emptyList()
                onChange(list)
            }
    }

    fun sendMessage(chatId: String, message: Message, callback: (Boolean, Exception?) -> Unit) {
        val ref = db.collection("chats").document(chatId).collection("messages").document()
        val msg = message.copy(id = ref.id)
        ref.set(msg)
            .addOnSuccessListener { callback(true, null) }
            .addOnFailureListener { e -> callback(false, e) }
    }

    suspend fun uploadImage(chatId: String, bytes: ByteArray): String {
        val path = "chat_images/$chatId/${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child(path)
        ref.putBytes(bytes).await()
        return ref.downloadUrl.await().toString()
    }

    fun ensureChatExists(chatId: String, participants: List<String>) {
        val docRef = db.collection("chats").document(chatId)
        docRef.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                val map = hashMapOf(
                    "participants" to participants,
                    "createdAt" to com.google.firebase.Timestamp.now()
                )
                docRef.set(map)
            }
        }
    }
}
