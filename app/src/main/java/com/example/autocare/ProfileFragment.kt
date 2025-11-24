package com.example.autocare

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import coil.load
import coil.transform.CircleCropTransformation
import com.example.autocare.LoginActivity
import com.example.autocare.Onboard.ForgotPasswordActivity
import com.example.autocare.Onboard.UserSelectionActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProfileFragment : Fragment() {

    private lateinit var imageAvatar: ImageView
    private lateinit var tvUserName: TextView
    private lateinit var layoutVehicles: LinearLayout
    private lateinit var btnAddVehicle: LinearLayout
    private lateinit var databaseRef: DatabaseReference
    private lateinit var auth: FirebaseAuth

    private val EDIT_PROFILE_REQUEST = 1001

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)


        imageAvatar = view.findViewById(R.id.imgAvatar)
        tvUserName = view.findViewById(R.id.tvUserName)
        layoutVehicles = view.findViewById(R.id.layoutVehicles)
        btnAddVehicle = view.findViewById(R.id.btnAddVehicle)

        val btnEditProfile = view.findViewById<LinearLayout>(R.id.btnEditProfile)
        val btnLogout = view.findViewById<View>(R.id.btnLogout)
        val btnChangePassword = view.findViewById<LinearLayout>(R.id.btnChangePassword)
        val btnContactSupport = view.findViewById<LinearLayout>(R.id.btnsurport)
        val btnAbout = view.findViewById<LinearLayout>(R.id.btnabout)

        auth = FirebaseAuth.getInstance()
        databaseRef = FirebaseDatabase.getInstance().getReference("users")
        val vehicleRef = FirebaseDatabase.getInstance().getReference("vehicles")

        val uid = auth.currentUser?.uid ?: return view


        databaseRef.child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.child("name").getValue(String::class.java)
                val imageUrl = snapshot.child("profileImageUrl").getValue(String::class.java)

                tvUserName.text = name ?: "User"

                if (!imageUrl.isNullOrEmpty()) {
                    imageAvatar.load(imageUrl) {
                        transformations(CircleCropTransformation())
                        placeholder(R.drawable.ic_user_avatar)
                        error(R.drawable.ic_user_avatar)
                    }
                } else {
                    imageAvatar.setImageResource(R.drawable.ic_user_avatar)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        // Load all vehicles dynamically
        vehicleRef.child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                layoutVehicles.removeAllViews()

                if (!snapshot.exists()) {
                    val noVehicleText = TextView(requireContext()).apply {
                        text = "No vehicles added yet"
                        textSize = 16f
                        setTextColor(resources.getColor(android.R.color.white))
                    }
                    layoutVehicles.addView(noVehicleText)
                    return
                }

                for (vehicleSnap in snapshot.children) {
                    val vehicle = vehicleSnap.getValue(Vehicle::class.java)
                    vehicle?.let {
                        val cardView = layoutInflater.inflate(
                            R.layout.item_vehicle_card, layoutVehicles, false
                        )

                        val tvName = cardView.findViewById<TextView>(R.id.tvVehicleName)
                        val tvPlate = cardView.findViewById<TextView>(R.id.tvVehiclePlate)

                        tvName.text = "${it.make} ${it.model}"
                        tvPlate.text = it.licensePlate


                        val params = cardView.layoutParams as LinearLayout.LayoutParams
                        params.marginEnd = 12
                        cardView.layoutParams = params

                        layoutVehicles.addView(cardView)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })


        btnEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            intent.putExtra("currentName", tvUserName.text.toString())
            startActivityForResult(intent, EDIT_PROFILE_REQUEST)
        }


        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), UserSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }



        btnChangePassword.setOnClickListener {
            val intent = Intent(requireContext(), ForgotPasswordActivity::class.java)
            startActivity(intent)
        }


        btnContactSupport.setOnClickListener {
            val intent = Intent(requireContext(), ContactSupportActivity::class.java)
            startActivity(intent)
        }


        btnAbout.setOnClickListener {
            val intent = Intent(requireContext(), AboutAutoCareActivity::class.java)
            startActivity(intent)
        }


        btnAddVehicle.setOnClickListener {
            val intent = Intent(requireContext(), MyVehicleActivity::class.java)
            startActivity(intent)
        }

        return view
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == EDIT_PROFILE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            data.getStringExtra("updatedName")?.let { tvUserName.text = it }
            data.getStringExtra("updatedImageUrl")?.let { url ->
                if (url.isNotEmpty()) {
                    imageAvatar.load(url) {
                        transformations(CircleCropTransformation())
                        placeholder(R.drawable.ic_user_avatar)
                        error(R.drawable.ic_user_avatar)
                    }
                }
            }
        }
    }
}
