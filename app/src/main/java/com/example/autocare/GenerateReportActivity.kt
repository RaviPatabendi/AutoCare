package com.example.autocare

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.*

class GenerateReportActivity : AppCompatActivity() {

    private lateinit var startDate: TextView
    private lateinit var endDate: TextView
    private lateinit var spinnerVehicles: Spinner
    private lateinit var btnGeneratePdf: MaterialButton

    private lateinit var radioMaintenance: RadioButton
    private lateinit var radioServiceSummary: RadioButton
    private lateinit var radioExpense: RadioButton
    private lateinit var radioOverview: RadioButton

    private lateinit var backBtn: ImageView

    private lateinit var dbRef: DatabaseReference
    private val vehicleList = ArrayList<Vehicles>()
    private var selectedVehicle: Vehicles? = null

    private val serviceHistory = listOf("Oil change - 10/01/2025", "Brake inspection - 15/02/2025")
    private val maintenanceHistory = listOf("Tyre replacement - 12/01/2025", "Battery check - 18/02/2025")
    private val expenseReport = listOf("Fuel: Rs. 18,000 - Jan 2025", "Insurance: Rs. 95,000 - Feb 2025")
    private val overviewReport = listOf("Vehicle in good condition", "Minor scratches on door")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.generate_report)

        startDate = findViewById(R.id.startDate)
        endDate = findViewById(R.id.endDate)
        spinnerVehicles = findViewById(R.id.spinnerVehicles)
        btnGeneratePdf = findViewById(R.id.btnGeneratePdf)

        radioMaintenance = findViewById(R.id.radioMaintenance)
        radioServiceSummary = findViewById(R.id.radioServiceSummary)
        radioExpense = findViewById(R.id.radioExpense)
        radioOverview = findViewById(R.id.radioOverview)

        backBtn = findViewById(R.id.backBtn)
        backBtn.setOnClickListener { finish() }

        startDate.setOnClickListener { pickDate(startDate) }
        endDate.setOnClickListener { pickDate(endDate) }

        val radios = listOf(radioMaintenance, radioServiceSummary, radioExpense, radioOverview)
        radios.forEach { rb ->
            rb.setOnClickListener {
                radios.forEach { it.isChecked = false }
                rb.isChecked = true
            }
        }

        loadVehiclesFromFirebase()

        btnGeneratePdf.setOnClickListener {
            val selectedRadio = when {
                radioServiceSummary.isChecked -> "service"
                radioMaintenance.isChecked -> "maintenance"
                radioExpense.isChecked -> "expense"
                radioOverview.isChecked -> "overview"
                else -> ""
            }

            if (selectedRadio.isEmpty()) {
                Toast.makeText(this, "Select a report type", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedVehicle == null) {
                Toast.makeText(this, "Select a vehicle", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val start = startDate.text.toString()
            val end = endDate.text.toString()
            if (start.isEmpty() || end.isEmpty()) {
                Toast.makeText(this, "Select start & end dates", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val reportList = when (selectedRadio) {
                "service" -> serviceHistory
                "maintenance" -> maintenanceHistory
                "expense" -> expenseReport
                "overview" -> overviewReport
                else -> emptyList()
            }

            // Pass full vehicle object via intent
            val intent = Intent(this, ReportPreviewActivity::class.java).apply {
                putExtra("reportType", selectedRadio)
                putStringArrayListExtra("reportData", ArrayList(reportList))
                putExtra("startDate", start)
                putExtra("endDate", end)
                putExtra("vehicleObj", selectedVehicle)


            }
            startActivity(intent)
        }
    }

    private fun pickDate(view: TextView) {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            view.text = "${month + 1}/$dayOfMonth/$year"
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.maxDate = System.currentTimeMillis()
            show()
        }
    }

    private fun loadVehiclesFromFirebase() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        dbRef = FirebaseDatabase.getInstance().getReference("vehicles").child(userId)

        dbRef.addListenerForSingleValueEvent(object: ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                vehicleList.clear()
                for (v in snapshot.children) {
                    val vehicle = v.getValue(Vehicles::class.java)
                    if(vehicle != null){ vehicleList.add(vehicle) }
                }
                if(vehicleList.isNotEmpty()) setupVehicleSpinner()
                else Toast.makeText(this@GenerateReportActivity,"No vehicles found", Toast.LENGTH_SHORT).show()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@GenerateReportActivity,"Failed to load vehicles", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupVehicleSpinner() {
        val names = vehicleList.map { "${it.make} ${it.model} (${it.licensePlate})" }

        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, names) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(android.graphics.Color.WHITE)
                view.textSize = 16f
                return view
            }

            override fun getDropDownView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.setTextColor(android.graphics.Color.BLACK)
                view.textSize = 16f
                return view
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerVehicles.adapter = adapter

        spinnerVehicles.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                selectedVehicle = vehicleList[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }
}