package com.example.autocare

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.Onboard.ForgotPasswordActivity
import com.example.autocare.Onboard.SignUpActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var loginButton: Button
    private lateinit var signUpPrompt: TextView
    private lateinit var forgotPasswordPrompt: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        emailEditText = findViewById(R.id.editTextEmail)
        passwordEditText = findViewById(R.id.editTextPassword)
        loginButton = findViewById(R.id.buttonLogin)
        signUpPrompt = findViewById(R.id.textSignUpPrompt)
        forgotPasswordPrompt = findViewById(R.id.textViewForgotPassword)

        loginButton.setOnClickListener { performLogin() }

        signUpPrompt.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        forgotPasswordPrompt.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in both email and password.", Toast.LENGTH_SHORT).show()
            return
        }

        // role passed from UserSelectionActivity (default to "user" if not set)
        val roleFromIntent = intent.getStringExtra("role") ?: "user"

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    auth.currentUser?.let { firebaseUser ->
                        val uid = firebaseUser.uid
                        checkAndFinalizeLogin(uid, roleFromIntent)
                    }
                } else {
                    Toast.makeText(this, "Login Failed. Check your email or password.", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun checkAndFinalizeLogin(uid: String, roleFromIntent: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                // prefer explicit roleFromIntent, else fallback to document value
                val docRole = document.getString("role")
                val finalRole = if (roleFromIntent.isNotEmpty()) roleFromIntent else (docRole ?: "user")

                // Save session for later screens
                SessionManager.saveUser(this, uid, finalRole)

                // Ensure users/{uid} contains role
                db.collection("users").document(uid).set(mapOf("role" to finalRole), SetOptions.merge())

                Toast.makeText(this, "Login Successful!", Toast.LENGTH_LONG).show()

                // Navigate to main/dashboard
                val intent = Intent(this, DashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                // On failure, still set session with provided role
                SessionManager.saveUser(this, uid, roleFromIntent)
                db.collection("users").document(uid).set(mapOf("role" to roleFromIntent), SetOptions.merge())
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_LONG).show()
                val intent = Intent(this, DashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
    }
}
