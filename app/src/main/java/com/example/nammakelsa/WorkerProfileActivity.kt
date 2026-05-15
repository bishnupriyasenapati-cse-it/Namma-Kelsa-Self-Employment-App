package com.example.nammakelsa

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerProfileActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_profile)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val spinnerSkill = findViewById<Spinner>(R.id.spinnerSkill)
        val checkAvailable = findViewById<CheckBox>(R.id.checkAvailable)
        val btnSaveProfile = findViewById<Button>(R.id.btnSaveProfile)

        val skills = arrayOf(
            "Painting",
            "Plumbing",
            "Electrical",
            "Tiling",
            "Carpentry",
            "Gardening",
            "Masonry",
            "Welding"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            skills
        )

        spinnerSkill.adapter = adapter

        loadWorkerProfile(
            etName,
            etPhone,
            etLocation,
            etPrice,
            spinnerSkill,
            checkAvailable
        )

        btnSaveProfile.setOnClickListener {

            val workerId = auth.currentUser?.uid ?: return@setOnClickListener

            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val price = etPrice.text.toString().trim()
            val skill = spinnerSkill.selectedItem.toString()
            val available = checkAvailable.isChecked

            if (
                name.isEmpty() ||
                phone.isEmpty() ||
                location.isEmpty() ||
                price.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Please fill all details",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val workerData = hashMapOf(
                "workerId" to workerId,
                "name" to name,
                "phone" to phone,
                "location" to location,
                "price" to price,
                "skill" to skill,
                "available" to available
            )

            db.collection("workers")
                .document(workerId)
                .set(workerData)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Profile Saved Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Failed to Save Profile",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    private fun loadWorkerProfile(
        etName: EditText,
        etPhone: EditText,
        etLocation: EditText,
        etPrice: EditText,
        spinnerSkill: Spinner,
        checkAvailable: CheckBox
    ) {

        val workerId = auth.currentUser?.uid ?: return

        db.collection("workers")
            .document(workerId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    val name = document.getString("name") ?: ""
                    val phone = document.getString("phone") ?: ""
                    val location = document.getString("location") ?: ""
                    val price = document.getString("price") ?: ""
                    val skill = document.getString("skill") ?: ""
                    val available = document.getBoolean("available") ?: false

                    etName.setText(name)
                    etPhone.setText(phone)
                    etLocation.setText(location)
                    etPrice.setText(price)
                    checkAvailable.isChecked = available

                    val position =
                        (spinnerSkill.adapter as ArrayAdapter<String>)
                            .getPosition(skill)

                    if (position >= 0) {
                        spinnerSkill.setSelection(position)
                    }
                }
            }
    }
}