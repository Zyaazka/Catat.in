package com.defizya.catatin

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.defizya.catatin.database.DBHelper
import java.text.NumberFormat
import java.util.*

class DashboardActivity : AppCompatActivity() {
    private lateinit var tvHalo: TextView
    private lateinit var tvPemasukan: TextView
    private lateinit var tvPengeluaran: TextView
    private lateinit var tvSaldo: TextView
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
        setContentView(R.layout.activity_dashboard)

        // ===== INIT VIEW =====
        tvHalo = findViewById(R.id.tvHalo)
        tvPemasukan = findViewById(R.id.tvTotalPemasukan)
        tvPengeluaran = findViewById(R.id.tvTotalPengeluaran)
        tvSaldo = findViewById(R.id.tvSaldo)
        tvBulan = findViewById(R.id.tvBulan)

        // ===== SESSION =====
        val session = SessionManager(this)
        userId = session.getUserId()

        if (userId == -1) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        tvHalo.text = "Halo, ${session.getUsername()}"

        // ===== BULAN SEKARANG =====
        val cal = Calendar.getInstance()
        currentMonth = cal.get(Calendar.MONTH) + 1
        currentYear = cal.get(Calendar.YEAR)

        refreshDashboard()

        // ===== GANTI BULAN =====
        findViewById<ImageView>(R.id.btnPrevMonth).setOnClickListener {
            currentMonth--
            if (currentMonth < 1) {
                currentMonth = 12
                currentYear--
            }
            refreshDashboard()
        }

        findViewById<ImageView>(R.id.btnNextMonth).setOnClickListener {
            currentMonth++
            if (currentMonth > 12) {
                currentMonth = 1
                currentYear++
            }
            refreshDashboard()
        }

        // ===== LOGOUT =====
        findViewById<ImageView>(R.id.btnLogout).setOnClickListener {
            session.logout()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        // ===== BOTTOM NAV =====
        findViewById<ImageView>(R.id.navHome).setOnClickListener {}

        findViewById<ImageView>(R.id.navTambah).setOnClickListener {
            startActivity(Intent(this, TambahActivity::class.java))
        }

        findViewById<ImageView>(R.id.navList).setOnClickListener {
            startActivity(Intent(this, CatatanActivity::class.java))
        }

        findViewById<ImageView>(R.id.navAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    private fun refreshDashboard() {
        tvBulan.text = "${namaBulan[currentMonth - 1]} $currentYear"

        val db = DBHelper(this)
        val listTransaksi = db.getTransaksiByBulan(userId, currentMonth, currentYear)

        var pemasukan = 0
        var pengeluaran = 0

        for (t in listTransaksi) {
            if (t.jenis == "Pemasukan") pemasukan += t.jumlah
            else pengeluaran += t.jumlah
        }

        val saldo = pemasukan - pengeluaran
        val rupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

        tvPemasukan.text = rupiah.format(pemasukan)
        tvPengeluaran.text = rupiah.format(pengeluaran)
        tvSaldo.text = rupiah.format(saldo)
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }
}