package com.example.autocare

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.models.Mechanic
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot

class MapViewActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_view)

        // Firestore
        db = FirebaseFirestore.getInstance()

        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Map fragment
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true

        loadMechanics()
    }

    private fun loadMechanics() {
        db.collection("mechanics")
            .get()
            .addOnSuccessListener { result: QuerySnapshot ->

                if (result.isEmpty) {
                    Log.d("MapView", "No mechanics found")
                    return@addOnSuccessListener
                }

                var firstLocation: LatLng? = null

                for (doc in result) {
                    try {
                        val mechanic = doc.toObject(Mechanic::class.java)

                        // Show only listed mechanics
                        if (!mechanic.isListed) continue

                        // Skip if invalid coordinates
                        if (mechanic.latitude == 0.0 || mechanic.longitude == 0.0) continue

                        val position = LatLng(mechanic.latitude, mechanic.longitude)

                        if (firstLocation == null) firstLocation = position

                        mMap.addMarker(
                            MarkerOptions()
                                .position(position)
                                .title(mechanic.garageName)
                                .snippet("Rating: ${mechanic.rating} | Contact: ${mechanic.contact}")
                        )

                    } catch (e: Exception) {
                        Log.e("MapView", "Error parsing mechanic: ${doc.id}", e)
                    }
                }

                // Move camera to first mechanic
                firstLocation?.let {
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(it, 14f))
                }
            }
            .addOnFailureListener { e ->
                Log.e("MapView", "Error fetching mechanics: ${e.message}")
            }
    }
}
