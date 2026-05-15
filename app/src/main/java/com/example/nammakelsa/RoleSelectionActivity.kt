package com.example.nammakelsa

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity

class RoleSelectionActivity : ComponentActivity() {

    private lateinit var btnCustomer: Button
    private lateinit var btnWorker: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        btnCustomer = findViewById(R.id.btnCustomer)
        btnWorker = findViewById(R.id.btnWorker)

        btnCustomer.setOnClickListener {
            startActivity(
                Intent(this, CustomerDashboardActivity::class.java)
            )
        }

        btnWorker.setOnClickListener {
            startActivity(
                Intent(this, WorkerDashboardActivity::class.java)
            )
        }
    }
}