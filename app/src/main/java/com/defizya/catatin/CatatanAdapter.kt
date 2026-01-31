package com.defizya.catatin

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.defizya.catatin.database.ModelTransaksi

class CatatanAdapter(
    private val context: Context,
    private val list: ArrayList<ModelTransaksi>
) : BaseAdapter() {

    override fun getCount(): Int = list.size
    override fun getItem(position: Int): Any = list[position]
    override fun getItemId(position: Int): Long = list[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_catatan, parent, false)

        val tvTanggal = view.findViewById<TextView>(R.id.tvTanggal)
        val tvDeskripsi = view.findViewById<TextView>(R.id.tvDeskripsi)
        val tvJumlah = view.findViewById<TextView>(R.id.tvJumlah)
        val btnEdit = view.findViewById<ImageView>(R.id.btnEdit)

        val data = list[position]

        tvTanggal.text = data.tanggal
        tvDeskripsi.text = data.deskripsi

        if (data.jenis == "Pemasukan") {
            tvJumlah.text = "+Rp ${data.jumlah}"
            tvJumlah.setTextColor(0xFF00B894.toInt())
            view.setBackgroundColor(0xFFDFFFE9.toInt())
        } else {
            tvJumlah.text = "-Rp ${data.jumlah}"
            tvJumlah.setTextColor(0xFFD63031.toInt())
            view.setBackgroundColor(0xFFFFE5E5.toInt())
        }

        btnEdit.setOnClickListener {
            val intent = Intent(context, EditActivity::class.java)
            intent.putExtra("id", data.id)
            context.startActivity(intent)
        }

        return view
    }
}