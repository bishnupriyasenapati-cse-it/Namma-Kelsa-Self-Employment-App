package com.example.nammakelsa

import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.firestore.FirebaseFirestore

class UpdateAvailabilityActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_availability)

        db = FirebaseFirestore.getInstance()

        val switchAvailable = findViewById<Switch>(R.id.switchAvailable)
        val btnUpdate = findViewById<Button>(R.id.btnUpdateAvailability)

        btnUpdate.setOnClickListener {
            val available = switchAvailable.isChecked

            db.collection("workers")
                .get()
                .addOnSuccessListener { documents ->
                    for (document in documents) {
                        db.collection("workers")
                            .document(document.id)
                            .update("available", available)
                    }

                    Toast.makeText(this, "Availability Updated", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show()
                }
        }
    }
}