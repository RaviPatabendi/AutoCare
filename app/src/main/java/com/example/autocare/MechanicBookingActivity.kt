package com.example.autocare

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MechanicBookingActivity : AppCompatActivity() {

    private lateinit var spinnerVehicles: Spinner
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText
    private lateinit var btnBook: Button

    private lateinit var database: DatabaseReference

    data class Vehicle(val model: String = "", val number: String = "") {
        override fun toString(): String {
            return "$model - $number"
        }
    }

    private val vehicleList = ArrayList<Vehicle>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mechanic_booking)

        spinnerVehicles = findViewById(R.id.spinnerVehicles)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        btnBook = findViewById(R.id.btnBook)

        database = FirebaseDatabase.getInstance().reference

        loadVehiclesFromFirebase()

        etDate.setOnClickListener { pickDate() }
        etTime.setOnClickListener { pickTime() }

        btnBook.setOnClickListener {
            bookService()
        }
    }


    private fun loadVehiclesFromFirebase() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val ref = FirebaseDatabase.getInstance().reference
            .child("vehicles")
            .child(userId)

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                vehicleList.clear()

                if (snapshot.exists()) {
                    for (ds in snapshot.children) {
                        val model = ds.child("model").value?.toString() ?: ""
                        val number = ds.child("licensePlate").value?.toString() ?: ""

                        vehicleList.add(Vehicle(model, number))
                    }
                }

                if (vehicleList.isEmpty()) {
                    Toast.makeText(
                        this@MechanicBookingActivity,
                        "No vehicles found. Please add a vehicle.",
                        Toast.LENGTH_LONG
                    ).show()
                }

                val adapter = ArrayAdapter(
                    this@MechanicBookingActivity,
                    android.R.layout.simple_spinner_item,
                    vehicleList
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerVehicles.adapter = adapter
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@MechanicBookingActivity,
                    "Failed to load: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }



    private fun pickDate() {
        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val month = calendar.get(java.util.Calendar.MONTH)
        val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            etDate.setText("$y-${m + 1}-$d")
        }, year, month, day).show()
    }


    private fun pickTime() {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        val minute = calendar.get(java.util.Calendar.MINUTE)

        TimePickerDialog(this, { _, h, m ->
            etTime.setText(String.format("%02d:%02d", h, m))
        }, hour, minute, true).show()
    }


    private fun bookService() {
        if (vehicleList.isEmpty()) {
            Toast.makeText(this, "Add a vehicle first", Toast.LENGTH_SHORT).show()
            return
        }

        val vehicle = spinnerVehicles.selectedItem as Vehicle
        val date = etDate.text.toString()
        val time = etTime.text.toString()

        if (date.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(
            this,
            "Booking Confirmed for ${vehicle.model} (${vehicle.number}) on $date at $time",
            Toast.LENGTH_SHORT
        ).show()

        // TODO: Save booking to Firebase (I can add that too)
    }
}
