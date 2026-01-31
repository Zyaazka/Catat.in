package com.defizya.catatin.database

data class ModelTransaksi(
    val id: Int,
    val jenis: String,
    val deskripsi: String,
    val jumlah: Int,
    val tanggal: String
)