package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.LoginActivity
import com.example.autocare.R

class UserSelectionActivity : AppCompatActivity() {

    private lateinit var buttonUser: Button
    private lateinit var buttonMechanic: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_user_selection)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        buttonUser = findViewById(R.id.buttonUser)
        buttonMechanic = findViewById(R.id.buttonMechanic)

        // pass role via intent extras to login activity
        buttonUser.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("role", "user")
            startActivity(intent)
        }

        buttonMechanic.setOnClickListener {
            val intent = Intent(this, MechanicLoginActivity::class.java)
            intent.putExtra("role", "mechanic")
            startActivity(intent)
        }
    }
}
