package com.example.autocare

import DocumentFragment
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.example.autocare.databinding.FragmentHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private lateinit var databaseRef: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("vehicles")
        databaseRef = FirebaseDatabase.getInstance().getReference("users")

        loadFirstVehicle()
        fetchUserProfile()


        binding.btnAddVehicle.setOnClickListener {
            startActivity(Intent(requireContext(), MyVehicleActivity::class.java))
        }


        binding.findMechanicCard.setOnClickListener {
            startActivity(Intent(requireContext(), FindMechanicActivity::class.java))
        }


        binding.messagesCard.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, MessagesFragment())
                .addToBackStack(null)
                .commit()
        }


        binding.reminderCard.setOnClickListener {
            startActivity(Intent(requireContext(), RemindersActivity::class.java))
        }


        binding.documentsCard.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, DocumentFragment())
                .addToBackStack(null)
                .commit()
        }


        binding.reportCard.setOnClickListener {
            startActivity(Intent(requireContext(), GenerateReportActivity::class.java))
        }


        binding.feedbackCard.setOnClickListener {
            startActivity(Intent(requireContext(), FeedbackActivity::class.java))
        }
    }

    private fun loadFirstVehicle() {
        val userId = auth.currentUser?.uid ?: return

        database.child(userId).limitToFirst(1).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (vehicleSnap in snapshot.children) {
                    val vehicle = vehicleSnap.getValue(Vehicle::class.java)
                    vehicle?.let {
                        binding.tvVehicleModel.text = "${it.make} ${it.model}"
                        binding.tvLicensePlate.text = it.licensePlate
                    }
                    break
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchUserProfile() {
        val uid = auth.currentUser?.uid ?: return

        databaseRef.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.child("name").getValue(String::class.java)
                val imageUrl = snapshot.child("profileImageUrl").getValue(String::class.java)

                binding.homeUserNameText.text = name ?: "User"

                if (!imageUrl.isNullOrEmpty()) {
                    binding.proimg.load(imageUrl) {
                        crossfade(true)
                        placeholder(R.drawable.ic_user_avatar)
                        error(R.drawable.ic_user_avatar)
                        transformations(coil.transform.CircleCropTransformation())
                    }
                } else {
                    binding.proimg.setImageResource(R.drawable.ic_user_avatar)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
