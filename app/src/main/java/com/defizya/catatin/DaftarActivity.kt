package com.defizya.catatin

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.defizya.catatin.database.DBHelper

class DaftarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar)

        val inputNama = findViewById<EditText>(R.id.inputNama)
        val inputUsername = findViewById<EditText>(R.id.inputUsername)
        val inputEmail = findViewById<EditText>(R.id.inputEmail)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val inputConfirm = findViewById<EditText>(R.id.inputConfirm)
        val btnDaftar = findViewById<Button>(R.id.btnDaftar)
        val tvMasuk = findViewById<TextView>(R.id.tvMasuk)

        val db = DBHelper(this)

        btnDaftar.setOnClickListener {

            val nama = inputNama.text.toString().trim()
            val username = inputUsername.text.toString().trim()
            val email = inputEmail.text.toString().trim()
            val password = inputPassword.text.toString()
            val confirm = inputConfirm.text.toString()

            when {
                nama.isEmpty() || username.isEmpty() || email.isEmpty()
                        || password.isEmpty() || confirm.isEmpty() -> {
                    toast("Semua field wajib diisi")
                    return@setOnClickListener
                }

                username.length < 4 -> {
                    toast("Username minimal 4 karakter")
                    return@setOnClickListener
                }

                db.isUsernameExist(username) -> {
                    toast("Username sudah digunakan")
                    return@setOnClickListener
                }

                !email.contains("@") -> {
                    toast("Email tidak valid")
                    return@setOnClickListener
                }

                db.isEmailExist(email) -> {
                    toast("Email sudah terdaftar")
                    return@setOnClickListener
                }

                password.length < 6 -> {
                    toast("Password minimal 6 karakter")
                    return@setOnClickListener
                }

                password != confirm -> {
                    toast("Konfirmasi password tidak cocok")
                    return@setOnClickListener
                }
            }

            val success = db.registerUser(
                nama,
                username,
                email,
                password
            )

            if (success) {
                toast("Registrasi berhasil, silakan login")
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                toast("Registrasi gagal")
            }
        }

        tvMasuk.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}