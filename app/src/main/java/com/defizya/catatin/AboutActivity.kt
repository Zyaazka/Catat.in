package com.defizya.catatin

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val session = SessionManager(this)

        // ===== CEK LOGIN =====
        if (session.getUserId() == -1) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // ===== VIEW =====
        val tvNama = findViewById<TextView>(R.id.tvNama)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val imgUser = findViewById<ImageView>(R.id.imgUser)

        // ===== SET DATA USER =====
        tvNama.text = session.getNama()
        tvEmail.text = session.getEmail()

        // ===== LOGOUT (sementara via klik icon user) =====
        imgUser.setOnClickListener {
            session.logout()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        // ===== BOTTOM NAV =====
        findViewById<ImageView>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.navTambah).setOnClickListener {
            startActivity(Intent(this, TambahActivity::class.java))
        }

        findViewById<ImageView>(R.id.navList).setOnClickListener {
            startActivity(Intent(this, CatatanActivity::class.java))
        }

        findViewById<ImageView>(R.id.navAbout).setOnClickListener {
            // sudah di halaman ini
        }
    }
}