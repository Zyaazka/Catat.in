package com.defizya.catatin

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.defizya.catatin.database.DBHelper

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val session = SessionManager(this)

        // ===== AUTO LOGIN =====
        if (session.getUserId() != -1) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
            return
        }

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.tvLogin)
        val tvDaftar = findViewById<TextView>(R.id.tvDaftar)

        val db = DBHelper(this)

        btnLogin.setOnClickListener {

            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                toast("Username dan password wajib diisi")
                return@setOnClickListener
            }

            val user = db.loginUser(username, password)

            if (user != null) {
                session.saveUser(
                    user.id,
                    user.nama,
                    user.username,
                    user.email
                )

                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            } else {
                toast("Username atau password salah")
            }
        }

        tvDaftar.setOnClickListener {
            startActivity(Intent(this, DaftarActivity::class.java))
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}