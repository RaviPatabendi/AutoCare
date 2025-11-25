package com.example.autocare

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.models.ReviewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FeedbackActivity : AppCompatActivity() {

    private lateinit var spinner: Spinner
    private lateinit var etService: EditText
    private lateinit var etFeedback: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var btnSubmit: Button
    private lateinit var recycler: RecyclerView

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val reviewList = ArrayList<ReviewModel>()
    private lateinit var adapter: ReviewAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.feedback_activity)

        // Initialize views
        spinner = findViewById(R.id.spinnerMechanic)
        etService = findViewById(R.id.etServiceType)
        etFeedback = findViewById(R.id.etFeedback)
        ratingBar = findViewById(R.id.ratingBar)
        btnSubmit = findViewById(R.id.btnSubmit)
        recycler = findViewById(R.id.reviewRecycler)

        // Setup RecyclerView
        adapter = ReviewAdapter(reviewList, ::onEditClick, ::onDeleteClick)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Load data
        loadMechanics()
        loadReviews()

        // Submit button click
        btnSubmit.setOnClickListener { submitFeedback() }
    }

    /** Load mechanics into spinner safely */
    private fun loadMechanics() {
        db.collection("mechanics").get()
            .addOnSuccessListener { querySnapshot ->
                val names = querySnapshot.mapNotNull { doc -> doc.getString("name") }
                if (names.isNotEmpty()) {
                    val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
                    spinner.adapter = adapter
                } else {
                    Toast.makeText(this, "No mechanics found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load mechanics", Toast.LENGTH_SHORT).show()
            }
    }

    /** Submit feedback safely */
    private fun submitFeedback() {
        val userId = auth.uid
        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val mech = spinner.selectedItem?.toString() ?: ""
        val service = etService.text.toString().trim()
        val feedback = etFeedback.text.toString().trim()
        val rating = ratingBar.rating

        if (mech.isEmpty() || service.isEmpty() || feedback.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val id = db.collection("reviews").document().id

        val data = ReviewModel(
            reviewId = id,
            userId = userId,
            mechanic = mech,
            serviceType = service,
            feedback = feedback,
            rating = rating,
            date = System.currentTimeMillis()
        )

        db.collection("reviews").document(id).set(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Feedback submitted!", Toast.LENGTH_SHORT).show()
                etFeedback.setText("")
                ratingBar.rating = 0f
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to submit feedback", Toast.LENGTH_SHORT).show()
            }
    }

    /** Load user reviews safely */
    private fun loadReviews() {
        val userId = auth.uid ?: return

        db.collection("reviews")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Failed to load reviews", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                reviewList.clear()
                snapshot?.forEach { doc ->
                    doc.toObject(ReviewModel::class.java)?.let { reviewList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }
    }

    /** Delete review safely */
    private fun onDeleteClick(review: ReviewModel) {
        db.collection("reviews").document(review.reviewId)
            .delete()
            .addOnSuccessListener { Toast.makeText(this, "Review deleted", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { Toast.makeText(this, "Failed to delete review", Toast.LENGTH_SHORT).show() }
    }

    /** Edit review safely */
    private fun onEditClick(review: ReviewModel) {
        val dialog = AlertDialog.Builder(this)
        val input = EditText(this)
        input.setText(review.feedback)

        dialog.setTitle("Edit Feedback")
        dialog.setView(input)

        dialog.setPositiveButton("Update") { _, _ ->
            val newFeedback = input.text.toString().trim()
            if (newFeedback.isNotEmpty()) {
                db.collection("reviews").document(review.reviewId)
                    .update("feedback", newFeedback)
                    .addOnSuccessListener { Toast.makeText(this, "Feedback updated", Toast.LENGTH_SHORT).show() }
                    .addOnFailureListener { Toast.makeText(this, "Failed to update feedback", Toast.LENGTH_SHORT).show() }
            } else {
                Toast.makeText(this, "Feedback cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.setNegativeButton("Cancel", null)
        dialog.show()
    }
}
