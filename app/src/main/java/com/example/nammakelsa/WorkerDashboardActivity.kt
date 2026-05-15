package com.example.nammakelsa

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerDashboardActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var contentContainer: LinearLayout
    private lateinit var txtWorkerName: TextView

    private var currentWorkerName = "Worker"
    private var currentWorkerId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_dashboard)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        currentWorkerId = auth.currentUser?.uid ?: ""

        txtWorkerName = findViewById(R.id.txtWorkerName)
        contentContainer = findViewById(R.id.contentContainer)

        val btnWorkerProfile = findViewById<Button>(R.id.btnWorkerProfile)
        val btnBookings = findViewById<Button>(R.id.btnBookings)
        val btnCompletedHistory = findViewById<Button>(R.id.btnCompletedHistory)
        val btnWorkerReviews = findViewById<Button>(R.id.btnWorkerReviews)
        val switchAvailability = findViewById<Switch>(R.id.switchAvailability)

        loadWorkerName()
        listenForNewBookings()
        listenForNewReviews()

        btnWorkerProfile.setOnClickListener {
            startActivity(Intent(this, WorkerProfileActivity::class.java))
        }

        btnBookings.setOnClickListener {
            startActivity(Intent(this, WorkerBookingsActivity::class.java))
        }

        btnCompletedHistory.setOnClickListener {
            loadBookings("completed")
        }

        btnWorkerReviews.setOnClickListener {
            loadWorkerReviews()
        }

        switchAvailability.setOnCheckedChangeListener { _, isChecked ->
            if (currentWorkerId.isNotEmpty()) {
                db.collection("workers")
                    .document(currentWorkerId)
                    .update("available", isChecked)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadWorkerName()
    }

    private fun listenForNewBookings() {
        if (currentWorkerId.isEmpty()) return

        db.collection("bookings")
            .whereEqualTo("workerId", currentWorkerId)
            .whereEqualTo("bookingPopupShown", false)
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null || snapshot.isEmpty) return@addSnapshotListener

                for (doc in snapshot.documents) {
                    val customerName = doc.getString("customerName") ?: "Customer"
                    val appointmentDate = doc.getString("appointmentDate") ?: "Not added"
                    val appointmentTime = doc.getString("appointmentTime") ?: "Not added"
                    val issue = doc.getString("issue") ?: "Service"

                    AlertDialog.Builder(this)
                        .setTitle("New Appointment Booked")
                        .setMessage(
                            "$customerName booked your service.\n\n" +
                                    "Date: $appointmentDate\n" +
                                    "Time: $appointmentTime\n" +
                                    "Issue: $issue"
                        )
                        .setPositiveButton("OK") { dialog, _ ->
                            db.collection("bookings")
                                .document(doc.id)
                                .update("bookingPopupShown", true)

                            dialog.dismiss()
                        }
                        .setCancelable(false)
                        .show()
                }
            }
    }

    private fun listenForNewReviews() {
        if (currentWorkerId.isEmpty()) return

        db.collection("reviews")
            .whereEqualTo("workerId", currentWorkerId)
            .whereEqualTo("reviewPopupShown", false)
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null || snapshot.isEmpty) return@addSnapshotListener

                for (doc in snapshot.documents) {
                    val customerName = doc.getString("customerName") ?: "Customer"
                    val rating = doc.get("rating")?.toString() ?: "0"
                    val review = doc.getString("review") ?: "No review message"

                    AlertDialog.Builder(this)
                        .setTitle("New Review Received")
                        .setMessage(
                            "$customerName gave you $rating/5 stars.\n\n" +
                                    "Review:\n$review"
                        )
                        .setPositiveButton("OK") { dialog, _ ->
                            db.collection("reviews")
                                .document(doc.id)
                                .update("reviewPopupShown", true)

                            dialog.dismiss()
                        }
                        .setCancelable(false)
                        .show()
                }
            }
    }

    private fun loadWorkerName() {
        if (currentWorkerId.isEmpty()) return

        db.collection("workers")
            .document(currentWorkerId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    currentWorkerName = document.getString("name") ?: "Worker"
                    txtWorkerName.text = "Welcome, $currentWorkerName 👋"
                }
            }
    }

    private fun loadBookings(status: String) {
        contentContainer.removeAllViews()

        if (currentWorkerId.isEmpty()) {
            addMessage("Worker not logged in")
            return
        }

        db.collection("bookings")
            .whereEqualTo("workerId", currentWorkerId)
            .whereEqualTo("status", status)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    addMessage("No $status bookings found")
                    return@addOnSuccessListener
                }

                for (document in result) {
                    val customerName = document.getString("customerName") ?: "Not added"
                    val customerPhone = document.getString("customerPhone") ?: "Not added"
                    val customerLocation = document.getString("customerLocation") ?: "Not added"
                    val appointmentDate = document.getString("appointmentDate") ?: "Not added"
                    val appointmentTime = document.getString("appointmentTime") ?: "Not added"
                    val issue = document.getString("issue") ?: "Not added"

                    addBookingCard(
                        customerName,
                        customerPhone,
                        customerLocation,
                        appointmentDate,
                        appointmentTime,
                        issue
                    )
                }
            }
            .addOnFailureListener {
                addMessage("Failed to load bookings")
            }
    }

    private fun addBookingCard(
        customerName: String,
        customerPhone: String,
        customerLocation: String,
        appointmentDate: String,
        appointmentTime: String,
        issue: String
    ) {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(30, 30, 30, 30)
        card.background = getDrawable(R.drawable.card_white)
        card.elevation = 8f

        val textView = TextView(this)
        textView.text =
            "👤 Customer: $customerName\n\n" +
                    "📞 Phone: $customerPhone\n\n" +
                    "📍 Location: $customerLocation\n\n" +
                    "📅 Date: $appointmentDate\n\n" +
                    "⏰ Time: $appointmentTime\n\n" +
                    "🛠 Issue: $issue"

        textView.textSize = 16f
        textView.setTextColor(Color.BLACK)

        card.addView(textView)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 25)
        card.layoutParams = params

        contentContainer.addView(card)
    }

    private fun loadWorkerReviews() {
        contentContainer.removeAllViews()

        if (currentWorkerId.isEmpty()) {
            addMessage("Worker not logged in")
            return
        }

        db.collection("reviews")
            .whereEqualTo("workerId", currentWorkerId)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    addMessage("No Reviews Found")
                    return@addOnSuccessListener
                }

                for (document in result) {
                    val customerName = document.getString("customerName") ?: "Customer"
                    val rating = document.get("rating")?.toString() ?: "0"
                    val review = document.getString("review") ?: "No review message"

                    addReviewCard(customerName, rating, review)
                }
            }
            .addOnFailureListener {
                addMessage("Failed to load reviews")
            }
    }

    private fun addReviewCard(
        customerName: String,
        rating: String,
        review: String
    ) {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(30, 30, 30, 30)
        card.background = getDrawable(R.drawable.card_white)
        card.elevation = 8f

        val textView = TextView(this)
        textView.text =
            "👤 Customer: $customerName\n\n" +
                    "⭐ Rating: $rating/5\n\n" +
                    "💬 Review:\n$review"

        textView.textSize = 16f
        textView.setTextColor(Color.BLACK)

        card.addView(textView)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 25)
        card.layoutParams = params

        contentContainer.addView(card)
    }

    private fun addMessage(message: String) {
        val tv = TextView(this)
        tv.text = message
        tv.textSize = 18f
        tv.setTextColor(Color.BLACK)
        tv.setPadding(25, 25, 25, 25)
        tv.background = getDrawable(R.drawable.card_white)

        contentContainer.addView(tv)
    }
}