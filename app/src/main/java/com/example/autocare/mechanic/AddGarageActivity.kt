package com.example.autocare.mechanic

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.Onboard.MapPickerActivity
import com.example.autocare.R
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class AddGarageActivity : AppCompatActivity() {

    private lateinit var ownerNameEditText: TextInputEditText
    private lateinit var garageNameEditText: TextInputEditText
    private lateinit var contactEditText: TextInputEditText
    private lateinit var emailEditText: TextInputEditText
    private lateinit var locationEditText: TextInputEditText
    private lateinit var selectLocationButton: Button
    private lateinit var addGarageButton: Button

    private lateinit var db: FirebaseFirestore

    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    private val locationPickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val lat = result.data?.getDoubleExtra("latitude", 0.0) ?: 0.0
                val lon = result.data?.getDoubleExtra("longitude", 0.0) ?: 0.0
                if (lat != 0.0 && lon != 0.0) {
                    selectedLatitude = lat
                    selectedLongitude = lon
                    locationEditText.setText(String.format("%.4f, %.4f", lat, lon))
                } else {
                    Toast.makeText(this, "Location selection failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_garage)

        db = FirebaseFirestore.getInstance()

        ownerNameEditText = findViewById(R.id.editTextOwnerName)
        garageNameEditText = findViewById(R.id.editTextGarageName)
        contactEditText = findViewById(R.id.editTextContact)
        emailEditText = findViewById(R.id.editTextEmail)
        locationEditText = findViewById(R.id.editTextLocation)
        selectLocationButton = findViewById(R.id.buttonSelectLocation)
        addGarageButton = findViewById(R.id.buttonAddGarage)

        locationEditText.isFocusable = false
        locationEditText.keyListener = null

        selectLocationButton.setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)
            locationPickerLauncher.launch(intent)
        }

        addGarageButton.setOnClickListener { addGarage() }
    }

    private fun addGarage() {
        val ownerName = ownerNameEditText.text.toString().trim()
        val garageName = garageNameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val contact = contactEditText.text.toString().trim()

        if (ownerName.isEmpty() || garageName.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedLatitude == null || selectedLongitude == null) {
            Toast.makeText(this, "Please select location", Toast.LENGTH_SHORT).show()
            return
        }

        val garageData = hashMapOf(
            "email" to email,
            "name" to garageName,
            "contact" to contact,
            "latitude" to selectedLatitude,
            "longitude" to selectedLongitude,
            "rating" to 0.0,
            "isListed" to true // 🛑 Map එකේ පෙන්වයි
        )

        db.collection("mechanics")
            .add(garageData as Map<String, Any>)
            .addOnSuccessListener {
                Toast.makeText(this, "Garage added successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}