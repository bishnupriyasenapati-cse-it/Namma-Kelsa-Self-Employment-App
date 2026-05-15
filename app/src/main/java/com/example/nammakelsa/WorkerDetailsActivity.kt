package com.example.nammakelsa

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WorkerDetailsActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private var phoneNumber = ""
    private var selectedDate = ""
    private var selectedTime = ""
    private var workerId = ""

    private lateinit var btnBook: Button
    private lateinit var btnSelectDate: Button
    private lateinit var btnSelectTime: Button

    private lateinit var etCustomerName: EditText
    private lateinit var etCustomerPhone: EditText
    private lateinit var etCustomerLocation: EditText
    private lateinit var etIssue: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_details)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val tvWorkerName = findViewById<TextView>(R.id.tvWorkerName)
        val tvSkill = findViewById<TextView>(R.id.tvSkill)
        val tvPhone = findViewById<TextView>(R.id.tvPhone)
        val tvLocation = findViewById<TextView>(R.id.tvLocation)

        val btnCall = findViewById<Button>(R.id.btnCall)

        btnBook = findViewById(R.id.btnBook)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        btnSelectTime = findViewById(R.id.btnSelectTime)

        etCustomerName = findViewById(R.id.etCustomerName)
        etCustomerPhone = findViewById(R.id.etCustomerPhone)
        etCustomerLocation = findViewById(R.id.etCustomerLocation)
        etIssue = findViewById(R.id.etIssue)

        workerId = intent.getStringExtra("workerId") ?: ""

        val workerName =
            intent.getStringExtra("workerName") ?: "Worker"

        val skill =
            intent.getStringExtra("skill") ?: "Skill"

        phoneNumber =
            intent.getStringExtra("phone") ?: ""

        val location =
            intent.getStringExtra("location") ?: "Location"

        tvWorkerName.text = workerName
        tvSkill.text = skill
        tvPhone.text = "Phone: $phoneNumber"
        tvLocation.text = "Location: $location"

        btnCall.setOnClickListener {

            val cleanPhone = phoneNumber
                .replace(" ", "")
                .replace("-", "")
                .replace("Phone:", "")
                .trim()

            if (cleanPhone.isNotEmpty()) {

                try {

                    val callIntent =
                        Intent(Intent.ACTION_DIAL)

                    callIntent.data =
                        Uri.parse("tel:$cleanPhone")

                    startActivity(callIntent)

                } catch (e: Exception) {

                    Toast.makeText(
                        this,
                        "Unable to open dialer",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } else {

                Toast.makeText(
                    this,
                    "Phone number not available",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnSelectDate.setOnClickListener {
            openDatePicker()
        }

        btnSelectTime.setOnClickListener {
            openTimePicker()
        }

        btnBook.setOnClickListener {
            bookAppointment(workerName, skill)
        }
    }

    private fun openDatePicker() {

        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->

                selectedDate =
                    "$day/${month + 1}/$year"

                btnSelectDate.text =
                    selectedDate
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)

        ).show()
    }

    private fun openTimePicker() {

        val calendar = Calendar.getInstance()

        TimePickerDialog(
            this,
            { _, hour, minute ->

                selectedTime =
                    String.format(
                        "%02d:%02d",
                        hour,
                        minute
                    )

                btnSelectTime.text =
                    selectedTime
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false

        ).show()
    }

    private fun bookAppointment(
        workerName: String,
        skill: String
    ) {

        val customerId =
            auth.currentUser?.uid ?: ""

        val customerName =
            etCustomerName.text.toString().trim()

        val customerPhone =
            etCustomerPhone.text.toString().trim()

        val customerLocation =
            etCustomerLocation.text.toString().trim()

        val issue =
            etIssue.text.toString().trim()

        if (
            workerId.isEmpty() ||
            customerName.isEmpty() ||
            customerPhone.isEmpty() ||
            customerLocation.isEmpty() ||
            issue.isEmpty() ||
            selectedDate.isEmpty() ||
            selectedTime.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Please fill all details",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val bookedAt =
            SimpleDateFormat(
                "dd/MM/yyyy hh:mm a",
                Locale.getDefault()
            ).format(Date())

        val booking =
            hashMapOf(

                "customerId" to customerId,
                "customerName" to customerName,
                "customerPhone" to customerPhone,
                "customerLocation" to customerLocation,
                "issue" to issue,

                "workerId" to workerId,
                "workerName" to workerName,
                "workerSkill" to skill,
                "workerPhone" to phoneNumber,

                "appointmentDate" to selectedDate,
                "appointmentTime" to selectedTime,
                "bookedAt" to bookedAt,

                "status" to "pending",

                "completedByWorker" to false,
                "completionNotified" to false,
                "reviewGiven" to false,

                "bookingPopupShown" to false,
                "reviewPopupShown" to false
            )

        db.collection("bookings")
            .add(booking)

            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Appointment Booked Successfully",
                    Toast.LENGTH_SHORT
                ).show()

                btnBook.text =
                    "Appointment Booked"

                btnBook.isEnabled = false
            }

            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Booking Failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}