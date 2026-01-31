package com.defizya.catatin

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.defizya.catatin.database.DBHelper
import java.text.NumberFormat
import java.util.*

class CatatanActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var tvSaldoAkhir: TextView
    private lateinit var tvBulan: TextView

    private var currentMonth = 0
    private var currentYear = 0
    private var userId = -1

    private val namaBulan = arrayOf(
        "Januari","Februari","Maret","April","Mei","Juni",
        "Juli","Agustus","September","Oktober","November","Desember"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catatan)

        // ===== SESSION =====
        val session = SessionManager(this)
        userId = session.getUserId()

        if (userId == -1) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // ===== INIT VIEW =====
        listView = findViewById(R.id.listCatatan)
        tvSaldoAkhir = findViewById(R.id.tvSaldoAkhir)
        tvBulan = findViewById(R.id.tvBulan)

        // ===== BULAN SEKARANG =====
        val cal = Calendar.getInstance()
        currentMonth = cal.get(Calendar.MONTH) + 1
        currentYear = cal.get(Calendar.YEAR)

        refreshList()

        // ===== GANTI BULAN =====
        findViewById<ImageView>(R.id.btnPrevMonth).setOnClickListener {
            currentMonth--
            if (currentMonth < 1) {
                currentMonth = 12
                currentYear--
            }
            refreshList()
        }

        findViewById<ImageView>(R.id.btnNextMonth).setOnClickListener {
            currentMonth++
            if (currentMonth > 12) {
                currentMonth = 1
                currentYear++
            }
            refreshList()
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
            // sudah di halaman ini
        }

        findViewById<ImageView>(R.id.navAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    private fun refreshList() {
        tvBulan.text = "${namaBulan[currentMonth - 1]} $currentYear"

        val db = DBHelper(this)
        val list = db.getTransaksiByBulan(userId, currentMonth, currentYear)

        listView.adapter = CatatanAdapter(this, list)

        var saldo = 0
        for (t in list) {
            if (t.jenis == "Pemasukan") saldo += t.jumlah
            else saldo -= t.jumlah
        }

        val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        tvSaldoAkhir.text = "Saldo Akhir: ${format.format(saldo)}"
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }
}