package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.R // R.layout.activity_mechanic_sign_up
 import com.example.autocare.Onboard.MechanicSignUpActivity
 import com.example.autocare.Onboard.MapPickerActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class MechanicSignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var garageNameEditText: TextInputEditText
    private lateinit var contactEditText: TextInputEditText
    private lateinit var locationEditText: TextInputEditText
    private lateinit var signUpButton: Button
    private lateinit var loginLink: TextView
    private lateinit var selectLocationButton: Button

    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null


    // Location Picker Activity Result Launcher
    private val locationPickerLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data

            val lat = data?.getDoubleExtra("latitude", 0.0)
            val lon = data?.getDoubleExtra("longitude", 0.0)

            if (lat != null && lon != null && lat != 0.0 && lon != 0.0) {
                selectedLatitude = lat
                selectedLongitude = lon

                // Location text field එක update කිරීම
                val locationText = String.format(Locale.US, "Lat: %.4f, Lon: %.4f", lat, lon)
                locationEditText.setText(locationText)
            } else {
                Toast.makeText(this, "Location selection failed. Please try again.", Toast.LENGTH_SHORT).show()
                selectedLatitude = null
                selectedLongitude = null
                locationEditText.setText("")
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mechanic_sign_up)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        emailEditText = findViewById(R.id.editTextEmailMech)
        passwordEditText = findViewById(R.id.editTextPasswordMech)
        garageNameEditText = findViewById(R.id.editTextGarageName)
        contactEditText = findViewById(R.id.editTextContact)
        locationEditText = findViewById(R.id.editTextLocation)
        signUpButton = findViewById(R.id.buttonMechanicSignUp)
        loginLink = findViewById(R.id.textViewLoginLinkMech)
        selectLocationButton = findViewById(R.id.buttonSelectLocation)

        signUpButton.setOnClickListener {
            registerMechanic()
        }

        selectLocationButton.setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java) // 🛑 MapPickerActivity
            locationPickerLauncher.launch(intent)
        }

        locationEditText.keyListener = null
        locationEditText.isFocusable = false

        loginLink.setOnClickListener {
            val intent = Intent(this, MechanicLoginActivity::class.java) // 🛑 MechanicLoginActivity
            startActivity(intent)
            finish()
        }
    }

    private fun registerMechanic() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val garageName = garageNameEditText.text.toString().trim()
        val contactNumber = contactEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty() || garageName.isEmpty() || contactNumber.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedLatitude == null || selectedLongitude == null) {
            Toast.makeText(this, "Please select your garage location on the map.", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters.", Toast.LENGTH_SHORT).show()
            return
        }

        // Firebase Authentication හරහා user create කිරීම
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.let {
                        // Auth සාර්ථක වූ පසු, Firestore වෙත දත්ත save කරන්න
                        saveMechanicDetailsToFirestore(it.uid, email, garageName, selectedLatitude!!, selectedLongitude!!, contactNumber)
                    }
                } else {
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveMechanicDetailsToFirestore(uid: String, email: String, name: String, latitude: Double, longitude: Double, contact: String) {

        val mechanic = hashMapOf(
            "email" to email,
            "name" to name,
            "latitude" to latitude,
            "longitude" to longitude,
            "rating" to 0.0,
            "contact" to contact,
            "isListed" to false // Sign Up වන අය Map එකේ නොපෙන්වයි
        )

        // Firestore හි mechanics collection එකේ document එකක් ලෙස save කිරීම
        db.collection("mechanics").document(uid)
            .set(mechanic)
            .addOnSuccessListener {

                Toast.makeText(this, "Garage registration successful. Please log in.", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, MechanicLoginActivity::class.java)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->

                Toast.makeText(this, "Database error: ${e.message}", Toast.LENGTH_LONG).show()

            }
    }
}