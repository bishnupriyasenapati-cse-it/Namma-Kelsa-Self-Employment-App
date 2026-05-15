package com.example.nammakelsa

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerCompletedHistoryActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var historyContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_completed_history)

        db = FirebaseFirestore.getInstance()
        historyContainer = findViewById(R.id.historyContainer)

        loadCompletedHistory()
    }

    private fun loadCompletedHistory() {

        val currentWorkerId = FirebaseAuth.getInstance().currentUser?.uid

        if (currentWorkerId == null) {
            Toast.makeText(this, "Worker not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("bookings")
            .whereEqualTo("workerId", currentWorkerId)
            .whereEqualTo("status", "completed")
            .get()
            .addOnSuccessListener { result ->

                historyContainer.removeAllViews()

                if (result.isEmpty) {

                    val emptyText = TextView(this)
                    emptyText.text = "No completed history found"
                    emptyText.textSize = 18f
                    emptyText.setTextColor(Color.BLACK)
                    emptyText.setPadding(20, 20, 20, 20)

                    historyContainer.addView(emptyText)
                    return@addOnSuccessListener
                }

                for (document in result) {

                    val customerName =
                        document.getString("customerName") ?: "No Name"

                    val customerPhone =
                        document.getString("customerPhone") ?: "No Phone"

                    val customerLocation =
                        document.getString("customerLocation") ?: "No Location"

                    val appointmentDate =
                        document.getString("appointmentDate") ?: "No Date"

                    val appointmentTime =
                        document.getString("appointmentTime") ?: "No Time"

                    val issue =
                        document.getString("issue") ?: "No Issue"

                    val status =
                        document.getString("status") ?: "completed"

                    val textView = TextView(this)

                    textView.text =
                        "Completed Work\n\n" +
                                "Customer: $customerName\n\n" +
                                "Phone: $customerPhone\n\n" +
                                "Location: $customerLocation\n\n" +
                                "Date: $appointmentDate\n\n" +
                                "Time: $appointmentTime\n\n" +
                                "Issue: $issue\n\n" +
                                "Status: $status"

                    textView.textSize = 16f
                    textView.setTextColor(Color.BLACK)

                    textView.setPadding(40, 40, 40, 40)

                    textView.setBackgroundColor(Color.WHITE)

                    val params = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )

                    params.setMargins(0, 0, 0, 30)

                    textView.layoutParams = params

                    historyContainer.addView(textView)
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Failed to load history",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}