package com.example.autocare

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.autocare.models.Mechanic
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot

class FindMechanicActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var db: FirebaseFirestore
    private lateinit var searchButton: TextView

    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private val DEFAULT_ZOOM = 14f
    private val DEFAULT_LOCATION = LatLng(6.9271, 79.8612)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_find_mechanic)

        db = FirebaseFirestore.getInstance()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map_fragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        searchButton = findViewById(R.id.searchButton)
        searchButton.setOnClickListener {
            getDeviceLocation(true)
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true

        // --- Set custom InfoWindow ---
        googleMap.setInfoWindowAdapter(object : GoogleMap.InfoWindowAdapter {
            override fun getInfoWindow(marker: Marker): View? = null // use default frame
            override fun getInfoContents(marker: Marker): View {
                val view = LayoutInflater.from(this@FindMechanicActivity)
                    .inflate(R.layout.custom_info_window, null)

                view.findViewById<TextView>(R.id.tvGarageName).text = marker.title
                val snippetParts = marker.snippet?.split("|")
                view.findViewById<TextView>(R.id.tvContact).text = snippetParts?.get(2)?.trim() ?: ""

                // The last TextView acts as "BOOK" button (infoWindow click handles it)
                return view
            }
        })

        // --- InfoWindow click navigates to booking ---
        googleMap.setOnInfoWindowClickListener { marker ->
            val intent = Intent(this, MechanicBookingActivity::class.java)
            intent.putExtra("MECHANIC_NAME", marker.title)
            val contactNumber = marker.snippet?.split("|")?.get(2)?.split(":")?.get(1)?.trim()
            intent.putExtra("MECHANIC_CONTACT", contactNumber)
            startActivity(intent)
        }

        googleMap.setOnMarkerClickListener(this)
        checkLocationPermission()
    }

    // --- Permissions ---
    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
            return
        }
        googleMap.isMyLocationEnabled = true
        getDeviceLocation(false)
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                googleMap.isMyLocationEnabled = true
                getDeviceLocation(true)
            } else {
                Toast.makeText(this, "Location permission denied. Showing default area.", Toast.LENGTH_LONG).show()
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_LOCATION, 10f))
                fetchMechanicsFromFirestore(null)
            }
        }
    }

    private fun getDeviceLocation(moveMap: Boolean) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            checkLocationPermission()
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            val currentLatLng = if (location != null) LatLng(location.latitude, location.longitude) else DEFAULT_LOCATION
            if (moveMap) {
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, DEFAULT_ZOOM))
            }
            fetchMechanicsFromFirestore(location)
        }.addOnFailureListener {
            Toast.makeText(this, "Location not available. Showing default area.", Toast.LENGTH_SHORT).show()
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_LOCATION, 10f))
            fetchMechanicsFromFirestore(null)
        }
    }

    // --- Fetch mechanics ---
    private fun fetchMechanicsFromFirestore(userLocation: Location?) {
        googleMap.clear()
        val maxDistanceMeters = 10000.0 // 10 km

        db.collection("mechanics")
            .get()
            .addOnSuccessListener { result: QuerySnapshot ->
                if (result.isEmpty) {
                    Toast.makeText(this, "No verified mechanics found.", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                var foundCount = 0
                var firstLocation: LatLng? = null

                for (document in result) {
                    try {
                        val mechanic = document.toObject(Mechanic::class.java)
                        if (!mechanic.isListed) continue
                        if (mechanic.latitude == 0.0 || mechanic.longitude == 0.0) continue

                        val mechanicLatLng = LatLng(mechanic.latitude, mechanic.longitude)
                        val distance: Float? = userLocation?.let {
                            val mechanicLocation = Location("mechanic").apply {
                                latitude = mechanic.latitude
                                longitude = mechanic.longitude
                            }
                            it.distanceTo(mechanicLocation)
                        }

                        if (distance == null || distance <= maxDistanceMeters) {
                            if (firstLocation == null) firstLocation = mechanicLatLng

                            googleMap.addMarker(
                                MarkerOptions()
                                    .position(mechanicLatLng)
                                    .title(mechanic.garageName)
                                    .snippet("Distance: ${distance?.div(1000)?.let { "%.1f".format(it) } ?: "-"} km | Rating: ${mechanic.rating} | Contact: ${mechanic.contact}")
                            )
                            foundCount++
                        }

                    } catch (e: Exception) {
                        Log.e("FindMechanic", "Error parsing document ${document.id}", e)
                    }
                }

                firstLocation?.let { googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(it, DEFAULT_ZOOM)) }
                Toast.makeText(this, "Found $foundCount mechanics nearby.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Log.e("FindMechanic", "Error fetching mechanics: ${e.message}")
                Toast.makeText(this, "Error fetching data.", Toast.LENGTH_LONG).show()
            }
    }

    override fun onMarkerClick(marker: Marker): Boolean {
        marker.showInfoWindow()
        return true
    }
}
