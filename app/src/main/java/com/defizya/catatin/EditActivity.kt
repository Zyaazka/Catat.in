package com.defizya.catatin

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.defizya.catatin.database.DBHelper
import java.util.*

class EditActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        val inputJenis = findViewById<Spinner>(R.id.inputJenis)
        val inputDeskripsi = findViewById<EditText>(R.id.inputDeskripsi)
        val inputJumlah = findViewById<EditText>(R.id.inputJumlah)
        val inputTanggal = findViewById<EditText>(R.id.inputTanggal)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnHapus = findViewById<Button>(R.id.btnHapus)

        val db = DBHelper(this)
        val session = SessionManager(this)
        val userId = session.getUserId()

        if (userId == -1) {
            finish()
            return
        }

        // Spinner
        val jenisList = arrayOf("Pemasukan", "Pengeluaran")
        inputJenis.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jenisList)

        // Ambil ID
        val id = intent.getIntExtra("id", -1)
        if (id == -1) {
            toast("Data tidak ditemukan")
            finish()
            return
        }

        // Ambil data transaksi
        val transaksi = db.getTransaksiById(id)
        if (transaksi == null) {
            toast("Data tidak ditemukan")
            finish()
            return
        }

        // Set data awal
        inputJenis.setSelection(jenisList.indexOf(transaksi.jenis))
        inputDeskripsi.setText(transaksi.deskripsi)
        inputJumlah.setText(transaksi.jumlah.toString())
        inputTanggal.setText(transaksi.tanggal)

        // DATE PICKER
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

            // Batasi sampai hari ini
            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }

        // UPDATE
        btnUpdate.setOnClickListener {
            val deskripsi = inputDeskripsi.text.toString().trim()
            val jumlahText = inputJumlah.text.toString().trim()
            val tanggal = inputTanggal.text.toString().trim()

            if (deskripsi.isEmpty() || jumlahText.isEmpty() || tanggal.isEmpty()) {
                toast("Semua field wajib diisi")
                return@setOnClickListener
            }

            val jumlah = jumlahText.toIntOrNull()
            if (jumlah == null || jumlah <= 0) {
                toast("Jumlah harus angka lebih dari 0")
                return@setOnClickListener
            }

            val updated = db.updateTransaksi(
                id,
                inputJenis.selectedItem.toString(),
                deskripsi,
                jumlah,
                tanggal
            )

            if (updated) {
                toast("Catatan berhasil diupdate")
                finish()
            } else {
                toast("Gagal update catatan")
            }
        }

        // DELETE
        btnHapus.setOnClickListener {
            db.deleteTransaksi(id)
            toast("Catatan dihapus")
            finish()
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}