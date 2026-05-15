package com.example.nammakelsa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CustomerProfileActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var edtName: EditText
    private lateinit var edtPhone: EditText
    private lateinit var edtAddress: EditText
    private lateinit var btnSaveProfile: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_profile)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        edtName = findViewById(R.id.edtName)
        edtPhone = findViewById(R.id.edtPhone)
        edtAddress = findViewById(R.id.edtAddress)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)

        loadProfile()

        btnSaveProfile.setOnClickListener {
            saveProfile()
        }
    }

    private fun loadProfile() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("customers").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    edtName.setText(document.getString("name"))
                    edtPhone.setText(document.getString("phone"))
                    edtAddress.setText(document.getString("address"))
                    btnSaveProfile.text = "Update Profile"
                }
            }
    }

    private fun saveProfile() {
        val userId = auth.currentUser?.uid ?: return

        val name = edtName.text.toString().trim()
        val phone = edtPhone.text.toString().trim()
        val address = edtAddress.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show()
            return
        }

        val customerData = hashMapOf(
            "name" to name,
            "phone" to phone,
            "address" to address,
            "userId" to userId
        )

        db.collection("customers").document(userId)
            .set(customerData)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show()
            }
    }
}