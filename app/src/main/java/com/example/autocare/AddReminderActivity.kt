package com.example.autocare

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class AddReminderActivity : AppCompatActivity() {

    private lateinit var spinnerVehicle: Spinner
    private lateinit var spinnerType: Spinner
    private lateinit var etTitle: EditText
    private lateinit var etDueDate: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnAddReminder: Button

    private var vehicleList = mutableListOf<String>() // Vehicles list

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_reminder)

        spinnerVehicle = findViewById(R.id.spinnerVehicle)
        spinnerType = findViewById(R.id.spinnerType)
        etTitle = findViewById(R.id.etTitle)
        etDueDate = findViewById(R.id.etDueDate)
        etDescription = findViewById(R.id.etDescription)
        btnAddReminder = findViewById(R.id.btnAddReminder)


        val types = arrayOf("Service", "Insurance", "License", "Emission Test")
        spinnerType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)


        loadUserVehicles()


        etDueDate.setOnClickListener {
            val c = Calendar.getInstance()
            val dpd = DatePickerDialog(this, { _, year, month, day ->
                etDueDate.setText("$day/${month + 1}/$year")
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            dpd.show()
        }

        btnAddReminder.setOnClickListener {
            saveReminder()
        }
        val backBtn = findViewById<ImageView>(R.id.btnBack)

        backBtn.setOnClickListener {
            finish()
        }

    }

    private fun loadUserVehicles() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dbRef = FirebaseDatabase.getInstance().getReference("vehicles").child(uid)

        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                vehicleList.clear()
                for (vehicleSnap in snapshot.children) {
                    val make = vehicleSnap.child("make").getValue(String::class.java)
                    val model = vehicleSnap.child("model").getValue(String::class.java)
                    if (!make.isNullOrEmpty() && !model.isNullOrEmpty()) {
                        val displayName = "$make $model" // Example: Toyota KDH
                        vehicleList.add(displayName)
                    }
                }
                if (vehicleList.isEmpty()) vehicleList.add("No vehicle added")
                val adapter = ArrayAdapter(this@AddReminderActivity, android.R.layout.simple_spinner_dropdown_item, vehicleList)
                spinnerVehicle.adapter = adapter
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }


    private fun saveReminder() {
        val vehicle = spinnerVehicle.selectedItem.toString()
        if (vehicle == "No vehicle added") {
            Toast.makeText(this, "Please add a vehicle first", Toast.LENGTH_SHORT).show()
            return
        }

        val type = spinnerType.selectedItem.toString()
        val title = etTitle.text.toString().trim()
        val dueDate = etDueDate.text.toString().trim()
        val desc = etDescription.text.toString().trim()

        if (title.isEmpty() || dueDate.isEmpty()) {
            Toast.makeText(this, "Please enter title and due date", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dbRef = FirebaseDatabase.getInstance().getReference("reminders").child(uid)
        val key = dbRef.push().key!!

        val reminder = Reminder(key, vehicle, type, title, dueDate, desc, "Upcoming")

        dbRef.child(key).setValue(reminder).addOnSuccessListener {
            Toast.makeText(this, "Reminder added successfully", Toast.LENGTH_SHORT).show()
            scheduleReminder(reminder)
            finish()
        }
    }

    private fun scheduleReminder(reminder: Reminder) {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val dueDate = sdf.parse(reminder.dueDate!!) ?: return

        val calendar = Calendar.getInstance().apply {
            time = dueDate
            add(Calendar.DAY_OF_MONTH, -1) // 1 day before reminder
            set(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.MINUTE, 19)
            set(Calendar.SECOND, 0)
        }

        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("title", reminder.title)
            putExtra("vehicle", reminder.vehicle)
            putExtra("dueDate", reminder.dueDate)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            reminder.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
    }
}
