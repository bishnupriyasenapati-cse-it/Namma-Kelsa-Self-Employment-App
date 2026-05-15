package com.example.nammakelsa

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.firestore.FirebaseFirestore

class BookingDetailsActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_booking_details)

        db = FirebaseFirestore.getInstance()

        val tvCustomerName =
            findViewById<TextView>(R.id.tvCustomerName)

        val tvCustomerPhone =
            findViewById<TextView>(R.id.tvCustomerPhone)

        val tvCustomerLocation =
            findViewById<TextView>(R.id.tvCustomerLocation)

        val tvAppointmentDate =
            findViewById<TextView>(R.id.tvAppointmentDate)

        val tvAppointmentTime =
            findViewById<TextView>(R.id.tvAppointmentTime)

        val tvIssue =
            findViewById<TextView>(R.id.tvIssue)

        val btnComplete =
            findViewById<Button>(R.id.btnComplete)

        val bookingId =
            intent.getStringExtra("bookingId") ?: ""

        tvCustomerName.text =
            "Name: ${intent.getStringExtra("customerName") ?: ""}"

        tvCustomerPhone.text =
            "Phone: ${intent.getStringExtra("customerPhone") ?: ""}"

        tvCustomerLocation.text =
            "Location: ${intent.getStringExtra("customerLocation") ?: ""}"

        tvAppointmentDate.text =
            "Date: ${intent.getStringExtra("appointmentDate") ?: ""}"

        tvAppointmentTime.text =
            "Time: ${intent.getStringExtra("appointmentTime") ?: ""}"

        tvIssue.text =
            "Issue: ${intent.getStringExtra("issue") ?: ""}"

        btnComplete.setOnClickListener {

            if (bookingId.isEmpty()) {

                Toast.makeText(
                    this,
                    "Booking ID not found",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val updateData = hashMapOf<String, Any>(

                "status" to "completed",

                "completedByWorker" to true,

                "completionNotified" to false,

                "reviewGiven" to false,

                "completedAt" to System.currentTimeMillis()
            )

            db.collection("bookings")
                .document(bookingId)
                .update(updateData)

                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Work completed successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    btnComplete.text = "Completed"

                    btnComplete.isEnabled = false
                }

                .addOnFailureListener {

                    Toast.makeText(
                        this,
                        "Failed to update",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }
}