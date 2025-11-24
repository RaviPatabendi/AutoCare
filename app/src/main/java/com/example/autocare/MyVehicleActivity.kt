package com.example.autocare

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MyVehicleActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var vehicleList: ArrayList<Vehicle>
    private lateinit var adapter: VehicleAdapter
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.my_vehicles)

        recyclerView = findViewById(R.id.recyclerVehicles)
        recyclerView.layoutManager = LinearLayoutManager(this)

        vehicleList = ArrayList()


        adapter = VehicleAdapter(vehicleList) { vehicle ->
            confirmDelete(vehicle)
        }

        recyclerView.adapter = adapter

        findViewById<Button>(R.id.btnAddVehicle).setOnClickListener {
            showAddVehicleDialog()
        }

        loadVehicles()
    }

    private fun loadVehicles() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        dbRef = FirebaseDatabase.getInstance().getReference("vehicles").child(userId)

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                vehicleList.clear()
                for (v in snapshot.children) {
                    val vehicle = v.getValue(Vehicle::class.java)
                    if (vehicle != null) {
                        vehicle.id = v.key ?: ""
                        vehicleList.add(vehicle)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MyVehicleActivity, "Failed to load vehicles", Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun confirmDelete(vehicle: Vehicle) {
        AlertDialog.Builder(this)
            .setTitle("Delete Vehicle")
            .setMessage("Are you sure you want to delete ${vehicle.make} ${vehicle.model}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteVehicle(vehicle)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun deleteVehicle(vehicle: Vehicle) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseDatabase.getInstance().getReference("vehicles")
            .child(userId)
            .child(vehicle.id)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Vehicle deleted", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showAddVehicleDialog() {
        val dialogView = layoutInflater.inflate(R.layout.add_vehicle_dialog, null)
        val etMake = dialogView.findViewById<EditText>(R.id.etMake)
        val etModel = dialogView.findViewById<EditText>(R.id.etModel)
        val etYear = dialogView.findViewById<EditText>(R.id.etYear)
        val etColor = dialogView.findViewById<EditText>(R.id.etColor)
        val etLicense = dialogView.findViewById<EditText>(R.id.etLicensePlate)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnAdd = dialogView.findViewById<Button>(R.id.btnAddVehicle)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnAdd.setOnClickListener {
            val make = etMake.text.toString().trim()
            val model = etModel.text.toString().trim()
            val year = etYear.text.toString().trim()
            val color = etColor.text.toString().trim()
            val license = etLicense.text.toString().trim()

            if (make.isEmpty() || model.isEmpty() || year.isEmpty() || color.isEmpty() || license.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newVehicle = Vehicle(make, model, year, color, license)
            saveVehicleToFirebase(newVehicle)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun saveVehicleToFirebase(vehicle: Vehicle) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ref = FirebaseDatabase.getInstance().getReference("vehicles").child(userId)
        val key = ref.push().key ?: return

        vehicle.id = key  // Save the key inside the vehicle object

        ref.child(key).setValue(vehicle)
            .addOnSuccessListener {
                Toast.makeText(this, "Vehicle added successfully!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to add vehicle", Toast.LENGTH_SHORT).show()
            }
    }
}
