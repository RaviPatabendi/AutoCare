package com.example.autocare.mechanic

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.autocare.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch
import java.util.*

class EditMechanicProfileActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var uploadButton: Button
    private lateinit var nameEditText: EditText
    private var selectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 99

    private val supabase: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = "https://ocxlytkzvfkirtvcimat.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9jeGx5dGt6dmZraXJ0dmNpbWF0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTMzODg3MzYsImV4cCI6MjA2ODk2NDczNn0.JRTs5NRCzWev5TUNM4etT0vZOcSdaYlmtWBtKrG8p-A"
        ) {
            install(io.github.jan.supabase.storage.Storage)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mechanic_edit_profile)

        imageView = findViewById(R.id.imageEditMechanic)
        uploadButton = findViewById(R.id.btnSaveMechanicProfile)
        nameEditText = findViewById(R.id.editMechanicName)


        intent.getStringExtra("currentName")?.let {
            nameEditText.setText(it)
        }

        imageView.setOnClickListener { pickImageFromGallery() }

        uploadButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedImageUri != null) {
                uploadImageToSupabase(selectedImageUri!!, name)
            } else {
                updateMechanic(name, null)
            }
        }
    }

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            selectedImageUri?.let { uri ->
                // Use Coil to load image as circle
                imageView.load(uri) {
                    crossfade(true)
                    placeholder(R.drawable.ic_user_avatar)
                    transformations(CircleCropTransformation())
                }
            }
        }
    }


    private fun uploadImageToSupabase(imageUri: Uri, name: String) {
        lifecycleScope.launch {
            try {
                val inputStream = contentResolver.openInputStream(imageUri)
                val bytes = inputStream!!.readBytes()
                inputStream.close()

                val fileName = "mechanic_${UUID.randomUUID()}.jpg"

                supabase.storage.from("profile-pictures")
                    .upload(path = fileName, data = bytes, upsert = true)

                val publicUrl = supabase.storage.from("profile-pictures").publicUrl(fileName)

                updateMechanic(name, publicUrl)

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@EditMechanicProfileActivity, "Upload failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateMechanic(name: String, imageUrl: String?) {
        val mechanicId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val databaseRef = FirebaseDatabase.getInstance().getReference("mechanics").child(mechanicId)

        val updates = mutableMapOf<String, Any>("name" to name)
        imageUrl?.let { updates["profileImageUrl"] = it }

        databaseRef.updateChildren(updates).addOnCompleteListener {

            val result = Intent()
            result.putExtra("updatedName", name)
            result.putExtra("updatedImageUrl", imageUrl)
            setResult(Activity.RESULT_OK, result)
            finish()

            Toast.makeText(this, "Mechanic profile updated!", Toast.LENGTH_SHORT).show()
        }
    }
}
