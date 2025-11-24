package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R
// 1. 🟢 නිවැරදි UserSelectionActivity එක Import කරන්න
import com.example.autocare.Onboard.UserSelectionActivity // ඔබගේ Manifest එක අනුව .Onboard පැකේජයේ ඇති UserSelectionActivity

class Onboard3Activity : AppCompatActivity() {

    private lateinit var getStartedButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_onboard3)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        getStartedButton = findViewById(R.id.buttonGetStartedFinal)

        getStartedButton.setOnClickListener {


            val intent = Intent(this, UserSelectionActivity::class.java)
            startActivity(intent)


            finishAffinity()
        }
    }
}