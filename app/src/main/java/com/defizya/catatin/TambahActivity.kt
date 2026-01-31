package com.defizya.catatin

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.defizya.catatin.database.DBHelper
import java.util.*

class TambahActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah)

        val inputJenis = findViewById<Spinner>(R.id.inputJenis)
        val inputDeskripsi = findViewById<EditText>(R.id.inputDeskripsi)
        val inputJumlah = findViewById<EditText>(R.id.inputJumlah)
        val inputTanggal = findViewById<EditText>(R.id.inputTanggal)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)

        val session = SessionManager(this)
        val userId = session.getUserId()

        if (userId == -1) {
            toast("Silakan login terlebih dahulu")
            finish()
            return
        }

        val db = DBHelper(this)

        // ===== SPINNER JENIS =====
        val jenisList = arrayOf(
            "Pilih Jenis Transaksi",
            "Pemasukan",
            "Pengeluaran"
        )

        inputJenis.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            jenisList
        )

        // ===== DATE PICKER =====
        inputTanggal.setOnClickListener {
            val cal = Calendar.getInstance()

            val datePicker = DatePickerDialog(
                this,
                { _, y, m, d ->
                    inputTanggal.setText(
                        String.format("%02d/%02d/%04d", d, m + 1, y)
                    )
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )

            // 🔒 Tidak boleh lebih dari hari ini
            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }

        // ===== SIMPAN =====
        btnSimpan.setOnClickListener {

            val jenis = inputJenis.selectedItem.toString()
            val deskripsi = inputDeskripsi.text.toString().trim()
            val jumlahText = inputJumlah.text.toString().trim()
            val tanggal = inputTanggal.text.toString().trim()

            if (jenis == "Pilih Jenis Transaksi") {
                toast("Pilih jenis transaksi!")
                return@setOnClickListener
            }

            if (deskripsi.isEmpty() || jumlahText.isEmpty() || tanggal.isEmpty()) {
                toast("Semua field wajib diisi!")
                return@setOnClickListener
            }

            val jumlah = jumlahText.toIntOrNull()
            if (jumlah == null || jumlah <= 0) {
                toast("Jumlah harus angka lebih dari 0")
                return@setOnClickListener
            }

            val inserted = db.insertTransaksi(
                userId,
                jenis,
                deskripsi,
                jumlah,
                tanggal
            )

            if (inserted) {
                toast("Catatan berhasil ditambahkan")
                finish() // balik ke dashboard / list
            } else {
                toast("Gagal menambah catatan")
            }
        }

        // ===== BOTTOM NAV =====
        findViewById<ImageView>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.navTambah).setOnClickListener {
            // sudah di halaman ini
        }

        findViewById<ImageView>(R.id.navList).setOnClickListener {
            startActivity(Intent(this, CatatanActivity::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.navAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
            finish()
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}