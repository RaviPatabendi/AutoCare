package com.example.autocare.Onboard


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.mechanic.MechanicDashboardActivity
import com.example.autocare.R
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MechanicLoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var loginButton: Button
    private lateinit var signUpLink: TextView
    private lateinit var forgotPasswordLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mechanic_login)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()


        emailEditText = findViewById(R.id.editTextEmailMechLogin)
        passwordEditText = findViewById(R.id.editTextPasswordMechLogin)
        loginButton = findViewById(R.id.buttonMechanicLogin)
        signUpLink = findViewById(R.id.textViewSignUpLinkMech)
        forgotPasswordLink = findViewById(R.id.textViewForgotPasswordLinkMech)

        loginButton.setOnClickListener {
            performLogin()
        }


        signUpLink.setOnClickListener {
            val intent = Intent(this, MechanicSignUpActivity::class.java)
            startActivity(intent)
        }


        forgotPasswordLink.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter email and password.", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    auth.currentUser?.let {

                        checkIfMechanic(it.uid)
                    }
                } else {
                    Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun checkIfMechanic(uid: String) {

        db.collection("mechanics").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {

                    Toast.makeText(this, "Mechanic Login Successful.", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, com.example.autocare.mechanic.MechanicDashboardActivity::class.java) // ⬅️ Dashboard වෙත
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {

                    Toast.makeText(this, "Access Denied. Please use the Vehicle Owner Login.", Toast.LENGTH_LONG).show()
                    auth.signOut()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Database Error. Try again.", Toast.LENGTH_SHORT).show()
            }
    }
}