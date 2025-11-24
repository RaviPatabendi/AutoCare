package com.example.autocare.mechanic

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.autocare.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MechanicDashboardActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var txtName: TextView
    private lateinit var txtEmail: TextView
    private lateinit var txtStatus: TextView
    private lateinit var cardMessages: LinearLayout
    private lateinit var cardAddGarage: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mechanic)


        imgProfile = findViewById(R.id.imgProfile)
        txtName = findViewById(R.id.txtName)
        txtEmail = findViewById(R.id.txtEmail)
        txtStatus = findViewById(R.id.txtStatus)
        cardMessages = findViewById(R.id.cardMessages)
        cardAddGarage = findViewById(R.id.cardAddGarage)


        imgProfile.setOnClickListener {
            startActivity(Intent(this, MechanicProfileActivity::class.java))
        }


        cardMessages.setOnClickListener {
            startActivity(Intent(this, MechanicMessageActivity::class.java))
        }


        cardAddGarage.setOnClickListener {
            startActivity(Intent(this, AddGarageActivity::class.java))
        }


        loadMechanicDetails()
    }

    private fun loadMechanicDetails() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dbRef = FirebaseDatabase.getInstance()
            .getReference("mechanics")
            .child(uid)

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.child("name").value?.toString() ?: "Mechanic"
                val email = snapshot.child("email").value?.toString() ?: "email not set"
                val imgUrl = snapshot.child("profileImageUrl").value?.toString()
                val isAvailable = snapshot.child("availability").getValue(Boolean::class.java) ?: false


                txtName.text = name
                txtEmail.text = email


                if (isAvailable) {
                    txtStatus.text = "Online"
                    txtStatus.setTextColor(getColor(R.color.green)) // define green in colors.xml
                } else {
                    txtStatus.text = "Offline"
                    txtStatus.setTextColor(getColor(R.color.red)) // define red in colors.xml
                }


                Glide.with(this@MechanicDashboardActivity)
                    .load(imgUrl)
                    .circleCrop()
                    .placeholder(R.drawable.ic_user_avatar)
                    .error(R.drawable.ic_user_avatar)
                    .into(imgProfile)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
