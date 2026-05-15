package com.example.nammakelsa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class SearchWorkerActivity : ComponentActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_worker)

        db = FirebaseFirestore.getInstance()

        val etSearchSkill =
            findViewById<EditText>(R.id.etSearchSkill)

        val btnSearch =
            findViewById<Button>(R.id.btnSearch)

        val recyclerWorkers =
            findViewById<RecyclerView>(R.id.recyclerWorkers)

        recyclerWorkers.layoutManager =
            LinearLayoutManager(this)

        btnSearch.setOnClickListener {

            val skill =
                etSearchSkill.text.toString().trim()

            if (skill.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please enter skill",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            db.collection("workers")
                .whereEqualTo("skill", skill)
                .whereEqualTo("available", true)
                .get()
                .addOnSuccessListener { documents ->

                    val workerList =
                        ArrayList<WorkerModel>()

                    for (document in documents) {

                        val worker =
                            document.toObject(WorkerModel::class.java)

                        workerList.add(worker)
                    }

                    recyclerWorkers.adapter =
                        WorkerAdapter(workerList)
                }
                .addOnFailureListener {

                    Toast.makeText(
                        this,
                        "Search Failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }
}