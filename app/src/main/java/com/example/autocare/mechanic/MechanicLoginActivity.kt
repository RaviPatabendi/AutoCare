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

class MechanicLoginActivity : AppCompatActivity() {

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
        setContentView(R.layout.activity_mechanic_login) // ensure you have this layout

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
        signUpPrompt.setOnClickListener { startActivity(Intent(this, SignUpActivity::class.java)) }
        forgotPasswordPrompt.setOnClickListener { startActivity(Intent(this, ForgotPasswordActivity::class.java)) }
    }

    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in both email and password.", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    auth.currentUser?.let { firebaseUser ->
                        val uid = firebaseUser.uid
                        finalizeMechanicLogin(uid)
                    }
                } else {
                    Toast.makeText(this, "Login Failed. Check your email or password.", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun finalizeMechanicLogin(uid: String) {
        // save session as mechanic and ensure role on user doc
        SessionManager.saveUser(this, uid, "mechanic")
        db.collection("users").document(uid).set(mapOf("role" to "mechanic"), SetOptions.merge())

        Toast.makeText(this, "Mechanic login successful", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
