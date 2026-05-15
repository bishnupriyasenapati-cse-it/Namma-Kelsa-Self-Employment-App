package com.example.nammakelsa

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etEmail =
            findViewById<EditText>(R.id.etEmail)

        val etPassword =
            findViewById<EditText>(R.id.etPassword)

        val btnLogin =
            findViewById<Button>(R.id.btnLogin)

        val btnRegisterTab =
            findViewById<Button>(R.id.btnRegisterTab)

        // SHOW / HIDE PASSWORD

        etPassword.setOnTouchListener { _, event ->

            if (event.action == MotionEvent.ACTION_UP) {

                val drawableEnd =
                    etPassword.compoundDrawables[2]

                if (drawableEnd != null &&
                    event.rawX >= (
                            etPassword.right -
                                    drawableEnd.bounds.width() -
                                    etPassword.paddingEnd
                            )
                ) {

                    isPasswordVisible = !isPasswordVisible

                    if (isPasswordVisible) {

                        etPassword.inputType =
                            InputType.TYPE_CLASS_TEXT or
                                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD

                    } else {

                        etPassword.inputType =
                            InputType.TYPE_CLASS_TEXT or
                                    InputType.TYPE_TEXT_VARIATION_PASSWORD
                    }

                    etPassword.setSelection(
                        etPassword.text.length
                    )

                    return@setOnTouchListener true
                }
            }

            false
        }

        // LOGIN BUTTON

        btnLogin.setOnClickListener {

            val email =
                etEmail.text.toString().trim()

            val password =
                etPassword.text.toString().trim()

            if (email.isEmpty()) {

                Toast.makeText(
                    this,
                    "Enter Email",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (password.isEmpty()) {

                Toast.makeText(
                    this,
                    "Enter Password",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(
                email,
                password
            )

                .addOnCompleteListener(this) { task ->

                    if (task.isSuccessful) {

                        val uid =
                            auth.currentUser!!.uid

                        // FETCH ROLE FROM FIRESTORE

                        db.collection("users")
                            .document(uid)
                            .get()

                            .addOnSuccessListener { document ->

                                val role =
                                    document.getString("role")

                                Toast.makeText(
                                    this,
                                    "Login Successful",
                                    Toast.LENGTH_SHORT
                                ).show()

                                if (role == "worker") {

                                    startActivity(
                                        Intent(
                                            this,
                                            WorkerDashboardActivity::class.java
                                        )
                                    )

                                } else if (role == "customer") {

                                    startActivity(
                                        Intent(
                                            this,
                                            CustomerDashboardActivity::class.java
                                        )
                                    )

                                } else {

                                    Toast.makeText(
                                        this,
                                        "Role not found",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                finish()
                            }

                            .addOnFailureListener {

                                Toast.makeText(
                                    this,
                                    "Failed to fetch role",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                    } else {

                        Toast.makeText(
                            this,
                            "Login Failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }

        // REGISTER TAB

        btnRegisterTab.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )
        }
    }
}