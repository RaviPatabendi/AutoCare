package com.example.autocare.mechanic

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.R

class AddServiceActivity : AppCompatActivity() {

    private lateinit var etServiceName: EditText
    private lateinit var btnAddService: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_service)

        etServiceName = findViewById(R.id.etServiceName)
        btnAddService = findViewById(R.id.btnAddService)

        btnAddService.setOnClickListener {
            val serviceName = etServiceName.text.toString().trim()

            if (serviceName.isEmpty()) {
                Toast.makeText(this, "Please enter a service name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            val resultIntent = Intent()
            resultIntent.putExtra("newService", serviceName)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}
