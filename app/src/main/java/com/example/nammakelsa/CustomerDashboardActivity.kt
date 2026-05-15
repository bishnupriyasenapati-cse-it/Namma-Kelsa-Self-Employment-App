package com.example.nammakelsa

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.ComponentActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class CustomerDashboardActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var txtCustomerName: TextView
    private lateinit var txtProfileTitle: TextView
    private lateinit var txtProfileDetails: TextView

    private lateinit var topWorkersContainer: LinearLayout
    private lateinit var reviewsContainer: LinearLayout

    private lateinit var layoutDashboard: ScrollView
    private lateinit var layoutWorkers: ScrollView
    private lateinit var layoutReviews: ScrollView

    private lateinit var tabDashboard: TextView
    private lateinit var tabWorkers: TextView
    private lateinit var tabReviews: TextView

    private var customerName = "Customer"
    private var pendingReviewBookingId: String? = null
    private var popupShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        txtCustomerName = findViewById(R.id.txtCustomerName)
        txtProfileTitle = findViewById(R.id.txtProfileTitle)
        txtProfileDetails = findViewById(R.id.txtProfileDetails)

        topWorkersContainer = findViewById(R.id.topWorkersContainer)
        reviewsContainer = findViewById(R.id.reviewsContainer)

        layoutDashboard = findViewById(R.id.layoutDashboard)
        layoutWorkers = findViewById(R.id.layoutWorkers)
        layoutReviews = findViewById(R.id.layoutReviews)

        tabDashboard = findViewById(R.id.tabDashboard)
        tabWorkers = findViewById(R.id.tabWorkers)
        tabReviews = findViewById(R.id.tabReviews)

        findViewById<Button>(R.id.btnCustomerProfile).setOnClickListener {
            startActivity(Intent(this, CustomerProfileActivity::class.java))
        }

        findViewById<Button>(R.id.btnSearchWorker).setOnClickListener {
            startActivity(Intent(this, CustomerSearchActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        tabDashboard.setOnClickListener { showTab("dashboard") }
        tabWorkers.setOnClickListener { showTab("workers") }
        tabReviews.setOnClickListener { showTab("reviews") }

        showTab("dashboard")
        loadAllData()
    }

    override fun onResume() {
        super.onResume()
        popupShown = false
        loadAllData()
    }

    private fun loadAllData() {
        loadCustomerProfile()
        loadWorkers()
        loadReviews()
        checkCompletedWork()
    }

    private fun showTab(tab: String) {
        layoutDashboard.visibility = if (tab == "dashboard") View.VISIBLE else View.GONE
        layoutWorkers.visibility = if (tab == "workers") View.VISIBLE else View.GONE
        layoutReviews.visibility = if (tab == "reviews") View.VISIBLE else View.GONE

        tabDashboard.background = getDrawable(if (tab == "dashboard") R.drawable.button_gradient else R.drawable.card_white)
        tabWorkers.background = getDrawable(if (tab == "workers") R.drawable.button_gradient else R.drawable.card_white)
        tabReviews.background = getDrawable(if (tab == "reviews") R.drawable.button_gradient else R.drawable.card_white)
    }

    private fun loadCustomerProfile() {
        val customerId = auth.currentUser?.uid ?: return

        db.collection("customers").document(customerId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    customerName = doc.getString("name") ?: "Customer"
                    val phone = doc.getString("phone") ?: "Not added"
                    val address = doc.getString("address") ?: "Not added"

                    txtCustomerName.text = "Namaskara, $customerName 👋"
                    txtProfileTitle.text = "Your Profile"
                    txtProfileDetails.text = "Name: $customerName\nPhone: $phone\nAddress: $address"
                    findViewById<Button>(R.id.btnCustomerProfile).text = "Edit Profile"
                } else {
                    txtCustomerName.text = "Namaskara, Customer 👋"
                    txtProfileTitle.text = "Create Your Profile"
                    txtProfileDetails.text = "Name: Not added\nPhone: Not added\nAddress: Not added"
                    findViewById<Button>(R.id.btnCustomerProfile).text = "Add Profile"
                }
            }
    }

    private fun loadWorkers() {
        topWorkersContainer.removeAllViews()

        db.collection("workers").get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    addMessage(topWorkersContainer, "No registered workers found.")
                    return@addOnSuccessListener
                }

                for (doc in result) {
                    val name = doc.getString("name") ?: "Worker"
                    val skill = doc.getString("skill") ?: "Not added"
                    val phone = doc.getString("phone") ?: "Not added"
                    val address = doc.getString("address") ?: "Not added"
                    val experience = doc.getString("experience") ?: "Not added"
                    val available = doc.getBoolean("available") ?: false

                    addWorkerCard(name, skill, phone, address, experience, available)
                }
            }
            .addOnFailureListener {
                addMessage(topWorkersContainer, "Failed to load workers.")
            }
    }

    private fun addWorkerCard(
        name: String,
        skill: String,
        phone: String,
        address: String,
        experience: String,
        available: Boolean
    ) {
        val card = createCard()

        val title = TextView(this)
        title.text = "👷 $name"
        title.textSize = 21f
        title.setTypeface(null, Typeface.BOLD)
        title.setTextColor(Color.BLACK)

        val details = TextView(this)
        details.text =
            "Skill: $skill\n\n" +
                    "Phone: $phone\n\n" +
                    "Address: $address\n\n" +
                    "Experience: $experience\n\n" +
                    "Status: ${if (available) "Available" else "Not Available"}"
        details.textSize = 15f
        details.setTextColor(Color.DKGRAY)
        details.setPadding(0, 14, 0, 0)

        card.addView(title)
        card.addView(details)

        topWorkersContainer.addView(card)
    }

    private fun checkCompletedWork() {
        val customerId = auth.currentUser?.uid ?: return

        db.collection("bookings")
            .whereEqualTo("customerId", customerId)
            .whereEqualTo("status", "completed")
            .whereEqualTo("completedByWorker", true)
            .whereEqualTo("completionNotified", false)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty || popupShown) return@addOnSuccessListener

                val booking = result.documents[0]
                val workerId = booking.getString("workerId") ?: return@addOnSuccessListener
                val workerName = booking.getString("workerName") ?: "Worker"

                popupShown = true
                pendingReviewBookingId = booking.id

                AlertDialog.Builder(this)
                    .setTitle("Work Completed ✅")
                    .setMessage("Your work by $workerName is completed. Please give your review.")
                    .setPositiveButton("Give Review") { _, _ ->
                        db.collection("bookings").document(booking.id)
                            .update("completionNotified", true)

                        showReviewDialog(workerId, workerName)
                    }
                    .setNegativeButton("Later") { _, _ ->
                        db.collection("bookings").document(booking.id)
                            .update("completionNotified", true)
                    }
                    .show()
            }
    }

    private fun showReviewDialog(workerId: String, workerName: String) {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(35, 20, 35, 10)

        val ratingInput = EditText(this)
        ratingInput.hint = "Rating 1 to 5"
        ratingInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        val reviewInput = EditText(this)
        reviewInput.hint = "Write your review"
        reviewInput.minLines = 3

        layout.addView(ratingInput)
        layout.addView(reviewInput)

        AlertDialog.Builder(this)
            .setTitle("Review $workerName")
            .setView(layout)
            .setPositiveButton("Submit") { _, _ ->
                val rating = ratingInput.text.toString().trim().toIntOrNull()
                val review = reviewInput.text.toString().trim()

                if (rating == null || rating < 1 || rating > 5 || review.isEmpty()) {
                    Toast.makeText(this, "Enter valid rating and review", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                saveReview(workerId, workerName, rating, review)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveReview(
        workerId: String,
        workerName: String,
        rating: Int,
        review: String
    ) {
        val customerId = auth.currentUser?.uid ?: return

        val reviewData = hashMapOf(
            "workerId" to workerId,
            "workerName" to workerName,
            "customerId" to customerId,
            "customerName" to customerName,
            "rating" to rating,
            "review" to review,
            "createdAt" to Timestamp.now()
        )

        db.collection("reviews").add(reviewData)
            .addOnSuccessListener {
                pendingReviewBookingId?.let { bookingId ->
                    db.collection("bookings").document(bookingId)
                        .update("reviewGiven", true)
                }

                Toast.makeText(this, "Review submitted successfully", Toast.LENGTH_SHORT).show()
                pendingReviewBookingId = null
                loadReviews()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to submit review", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadReviews() {
        reviewsContainer.removeAllViews()

        db.collection("reviews")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    addMessage(reviewsContainer, "No customer reviews yet.")
                    return@addOnSuccessListener
                }

                for (doc in result) {
                    val customer = doc.getString("customerName") ?: "Customer"
                    val workerName = doc.getString("workerName") ?: "Worker"
                    val review = doc.getString("review") ?: ""
                    val rating = doc.get("rating")?.toString() ?: "0"

                    addReviewCard(customer, workerName, rating, review)
                }
            }
    }

    private fun addReviewCard(
        customer: String,
        workerName: String,
        rating: String,
        review: String
    ) {
        val card = createCard()

        val text = TextView(this)
        text.text =
            "Review Given To: $workerName\n\n" +
                    "Rating: ⭐ $rating/5\n\n" +
                    "Review: $review\n\n" +
                    "By: $customer"
        text.textSize = 15f
        text.setTextColor(Color.BLACK)

        card.addView(text)
        reviewsContainer.addView(card)
    }

    private fun createCard(): LinearLayout {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(24, 22, 24, 22)
        card.background = getDrawable(R.drawable.card_white)
        card.elevation = 7f

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 18)
        card.layoutParams = params

        return card
    }

    private fun addMessage(container: LinearLayout, message: String) {
        val text = TextView(this)
        text.text = message
        text.textSize = 15f
        text.setTextColor(Color.DKGRAY)
        text.setPadding(18, 18, 18, 18)
        text.background = getDrawable(R.drawable.card_white)

        container.addView(text)
    }
}