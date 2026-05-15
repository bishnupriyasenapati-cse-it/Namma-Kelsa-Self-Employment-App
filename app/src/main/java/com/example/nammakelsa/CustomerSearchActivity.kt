package com.example.nammakelsa

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class CustomerSearchActivity : ComponentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchWorkerEditText: EditText

    private lateinit var workerList: ArrayList<WorkerModel>
    private lateinit var filteredList: ArrayList<WorkerModel>

    private lateinit var adapter: WorkerAdapter
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_search)

        recyclerView = findViewById(R.id.workersRecyclerView)
        searchWorkerEditText = findViewById(R.id.searchWorkerEditText)

        db = FirebaseFirestore.getInstance()

        workerList = ArrayList()
        filteredList = ArrayList()

        adapter = WorkerAdapter(filteredList)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fetchWorkersFromFirebase()
        searchWorkers()
    }

    private fun fetchWorkersFromFirebase() {

        db.collection("workers")
            .get()
            .addOnSuccessListener { result ->

                workerList.clear()
                filteredList.clear()

                for (document in result) {

                    val worker = document.toObject(WorkerModel::class.java)

                    worker.workerId = document.id

                    workerList.add(worker)
                }

                filteredList.addAll(workerList)

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Failed to fetch workers",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun searchWorkers() {

        searchWorkerEditText.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    filterWorkers(s.toString())
                }

                override fun afterTextChanged(s: Editable?) {
                }
            }
        )
    }

    private fun filterWorkers(query: String) {

        filteredList.clear()

        val searchText = query.trim().lowercase()

        if (searchText.isEmpty()) {

            filteredList.addAll(workerList)

        } else {

            for (worker in workerList) {

                val name = worker.name.lowercase()
                val skill = worker.skill.lowercase()
                val location = worker.location.lowercase()

                if (
                    name.contains(searchText) ||
                    skill.contains(searchText) ||
                    location.contains(searchText)
                ) {
                    filteredList.add(worker)
                }
            }
        }

        adapter.notifyDataSetChanged()
    }
}