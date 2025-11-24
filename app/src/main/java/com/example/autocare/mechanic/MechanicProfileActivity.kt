package com.example.autocare.mechanic

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.autocare.AboutAutoCareActivity
import com.example.autocare.ContactSupportActivity
import com.example.autocare.Onboard.ForgotPasswordActivity
import com.example.autocare.Onboard.MechanicLoginActivity
import com.example.autocare.Onboard.UserSelectionActivity
import com.example.autocare.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

data class MechanicProfile(
    var name: String = "",
    var imageUrl: String = "",
    var services: MutableList<String> = mutableListOf(),
    var rating: Float = 0f,
    var isAvailable: Boolean = true
)

class MechanicProfileActivity : AppCompatActivity() {

    private lateinit var tvMechanicName: TextView
    private lateinit var imgAvatar: ImageView
    private lateinit var layoutServices: LinearLayout
    private lateinit var ratingBar: RatingBar
    private lateinit var switchAvailability: Switch

    private lateinit var btnEditProfile: LinearLayout
    private lateinit var btnAddService: LinearLayout
    private lateinit var btnLogout: Button
    private lateinit var btnChangePassword: LinearLayout
    private lateinit var btnContactSupport: LinearLayout
    private lateinit var btnAbout: LinearLayout

    private lateinit var database: DatabaseReference
    private lateinit var mechanicUid: String
    private var mechanicProfile = MechanicProfile()

    companion object {
        const val EDIT_PROFILE_REQUEST = 1001
        const val ADD_SERVICE_REQUEST = 1002
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mechanic_profile)


        imgAvatar = findViewById(R.id.imgAvatar)
        tvMechanicName = findViewById(R.id.tvMechanicName)
        layoutServices = findViewById(R.id.layoutServices)
        ratingBar = findViewById(R.id.ratingBar)
        switchAvailability = findViewById(R.id.switchAvailability)

        btnEditProfile = findViewById(R.id.btnEditProfile)
        btnAddService = findViewById(R.id.btnAddService)
        btnLogout = findViewById(R.id.btnLogout)
        btnChangePassword = findViewById(R.id.btnChangePassword)
        btnContactSupport = findViewById(R.id.btnSupport)
        btnAbout = findViewById(R.id.btnAbout)


        database = FirebaseDatabase.getInstance().getReference("Mechanics")
        mechanicUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        if (mechanicUid.isNotEmpty()) {
            fetchMechanicProfile(mechanicUid)
        }




        btnEditProfile.setOnClickListener {
            val intent = Intent(this, EditMechanicProfileActivity::class.java)
            intent.putExtra("currentName", mechanicProfile.name)
            intent.putExtra("currentImage", mechanicProfile.imageUrl)
            startActivityForResult(intent, EDIT_PROFILE_REQUEST)
        }


        btnAddService.setOnClickListener {
            val intent = Intent(this, AddServiceActivity::class.java)
            startActivityForResult(intent, ADD_SERVICE_REQUEST)
        }


        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, UserSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }


        btnChangePassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }


        btnContactSupport.setOnClickListener {
            startActivity(Intent(this, ContactSupportActivity::class.java))
        }


        btnAbout.setOnClickListener {
            startActivity(Intent(this, AboutAutoCareActivity::class.java))
        }
    }


    private fun fetchMechanicProfile(uid: String) {
        database.child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    mechanicProfile.name = snapshot.child("name").getValue(String::class.java) ?: ""
                    mechanicProfile.imageUrl = snapshot.child("imageUrl").getValue(String::class.java) ?: ""
                    mechanicProfile.rating = snapshot.child("rating").getValue(Float::class.java) ?: 0f
                    mechanicProfile.isAvailable = snapshot.child("isAvailable").getValue(Boolean::class.java) ?: true

                    mechanicProfile.services.clear()
                    snapshot.child("services").children.forEach {
                        it.getValue(String::class.java)?.let { service ->
                            mechanicProfile.services.add(service)
                        }
                    }


                    bindProfile(mechanicProfile)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MechanicProfileActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun bindProfile(profile: MechanicProfile) {
        tvMechanicName.text = profile.name
        ratingBar.rating = profile.rating
        switchAvailability.isChecked = profile.isAvailable

        if (profile.imageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(profile.imageUrl)
                .circleCrop()
                .into(imgAvatar)
        }


        layoutServices.removeAllViews()
        for (service in profile.services) {
            val chip = TextView(this).apply {
                text = service
                setBackgroundResource(R.drawable.bg_card_profile)
                setTextColor(resources.getColor(android.R.color.white))
                setPadding(30, 10, 30, 10)
                textSize = 14f
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(10, 0, 0, 0)
                layoutParams = params


                setOnLongClickListener {
                    val index = layoutServices.indexOfChild(this)
                    if (index != -1) {
                        mechanicProfile.services.removeAt(index)  // remove from list
                        layoutServices.removeViewAt(index)       // remove from UI


                        database.child(mechanicUid).child("services").setValue(mechanicProfile.services)

                        Toast.makeText(this@MechanicProfileActivity, "Service deleted", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
            }
            layoutServices.addView(chip)
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == EDIT_PROFILE_REQUEST && resultCode == Activity.RESULT_OK) {
            val updatedName = data?.getStringExtra("updatedName")
            val updatedImage = data?.getStringExtra("updatedImageUrl")

            updatedName?.let {
                mechanicProfile.name = it
                tvMechanicName.text = it
                database.child(mechanicUid).child("name").setValue(it)
            }

            if (!updatedImage.isNullOrEmpty()) {
                mechanicProfile.imageUrl = updatedImage
                Glide.with(this)
                    .load(updatedImage)
                    .circleCrop()
                    .into(imgAvatar)

                database.child(mechanicUid).child("imageUrl").setValue(updatedImage)
            }
        }

        if (requestCode == ADD_SERVICE_REQUEST && resultCode == Activity.RESULT_OK) {
            val newService = data?.getStringExtra("newService")
            newService?.let {
                mechanicProfile.services.add(it)
                database.child(mechanicUid).child("services").setValue(mechanicProfile.services)
                bindProfile(mechanicProfile)
                Toast.makeText(this, "Service added: $it", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
