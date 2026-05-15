package com.example.nammakelsa

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerBookingsActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var bookingContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_bookings)

        db = FirebaseFirestore.getInstance()
        bookingContainer = findViewById(R.id.bookingContainer)

        loadBookings()
    }

    private fun loadBookings() {
        val currentWorkerId = FirebaseAuth.getInstance().currentUser?.uid

        if (currentWorkerId == null) {
            Toast.makeText(this, "Worker not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("bookings")
            .whereEqualTo("workerId", currentWorkerId)
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { result ->

                bookingContainer.removeAllViews()

                if (result.isEmpty) {
                    val emptyText = TextView(this)
                    emptyText.text = "No bookings found"
                    emptyText.textSize = 18f
                    emptyText.setTextColor(Color.BLACK)
                    emptyText.setPadding(25, 25, 25, 25)
                    bookingContainer.addView(emptyText)
                    return@addOnSuccessListener
                }

                for (document in result) {
                    val bookingId = document.id

                    val customerName = document.getString("customerName") ?: "No Name"
                    val customerPhone = document.getString("customerPhone") ?: "No Phone"
                    val customerLocation = document.getString("customerLocation") ?: "No Location"
                    val appointmentDate = document.getString("appointmentDate") ?: "No Date"
                    val appointmentTime = document.getString("appointmentTime") ?: "No Time"
                    val issue = document.getString("issue") ?: "No Issue"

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
                    textView.setPadding(30, 30, 30, 30)
                    textView.setBackgroundColor(Color.WHITE)

                    textView.setOnClickListener {
                        val intent = Intent(this, BookingDetailsActivity::class.java)

                        intent.putExtra("bookingId", bookingId)
                        intent.putExtra("customerName", customerName)
                        intent.putExtra("customerPhone", customerPhone)
                        intent.putExtra("customerLocation", customerLocation)
                        intent.putExtra("appointmentDate", appointmentDate)
                        intent.putExtra("appointmentTime", appointmentTime)
                        intent.putExtra("issue", issue)

                        startActivity(intent)
                    }

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 25)
                    textView.layoutParams = params

                    bookingContainer.addView(textView)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load bookings", Toast.LENGTH_SHORT).show()
            }
    }
}