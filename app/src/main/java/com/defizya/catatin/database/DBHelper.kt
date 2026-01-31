package com.defizya.catatin.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context)
    : SQLiteOpenHelper(context, "catatin.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase?) {

        // ===== USERS =====
        db?.execSQL(
            """
            CREATE TABLE users(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT,
                username TEXT UNIQUE,
                email TEXT,
                password TEXT,
                created_at TEXT
            )
            """.trimIndent()
        )

        // ===== TRANSAKSI =====
        db?.execSQL(
            """
            CREATE TABLE transaksi(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                jenis TEXT,
                deskripsi TEXT,
                jumlah INTEGER,
                tanggal TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, old: Int, new: Int) {
        db?.execSQL("DROP TABLE IF EXISTS transaksi")
        db?.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    // ================= USERS =================

    fun registerUser(
        nama: String,
        username: String,
        email: String,
        password: String
    ): Boolean {
        val cv = ContentValues()
        cv.put("nama", nama)
        cv.put("username", username)
        cv.put("email", email)
        cv.put("password", password)
        cv.put("created_at", System.currentTimeMillis().toString())

        return writableDatabase.insert("users", null, cv) != -1L
    }

    fun isUsernameExist(username: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM users WHERE username = ?",
            arrayOf(username)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    fun loginUser(username: String, password: String): ModelUser? {

        val cursor = readableDatabase.rawQuery(
            """
        SELECT id, nama, username, email
        FROM users
        WHERE username = ? AND password = ?
        """.trimIndent(),
            arrayOf(username, password)
        )

        var user: ModelUser? = null

        if (cursor.moveToFirst()) {
            user = ModelUser(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3)
            )
        }

        cursor.close()
        return user
    }

    fun isEmailExist(email: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM users WHERE email = ?",
            arrayOf(email)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    // ================= TRANSAKSI =================

    fun insertTransaksi(
        userId: Int,
        jenis: String,
        deskripsi: String,
        jumlah: Int,
        tanggal: String
    ): Boolean {

        val cv = ContentValues()
        cv.put("user_id", userId)
        cv.put("jenis", jenis)
        cv.put("deskripsi", deskripsi)
        cv.put("jumlah", jumlah)
        cv.put("tanggal", tanggal)

        return writableDatabase.insert("transaksi", null, cv) != -1L
    }

    fun getAllTransaksiByUser(userId: Int): ArrayList<ModelTransaksi> {

        val list = ArrayList<ModelTransaksi>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM transaksi WHERE user_id = ?",
            arrayOf(userId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    ModelTransaksi(
                        cursor.getInt(0),    // id
                        cursor.getString(2), // jenis
                        cursor.getString(3), // deskripsi
                        cursor.getInt(4),    // jumlah
                        cursor.getString(5)  // tanggal
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    fun getTransaksiByBulan(
        userId: Int,
        bulan: Int,
        tahun: Int
    ): ArrayList<ModelTransaksi> {

        val list = ArrayList<ModelTransaksi>()
        val bulanStr = String.format("%02d", bulan)

        val cursor = readableDatabase.rawQuery(
            """
            SELECT * FROM transaksi
            WHERE user_id = ?
            AND substr(tanggal, 4, 2) = ?
            AND substr(tanggal, 7, 4) = ?
            """.trimIndent(),
            arrayOf(userId.toString(), bulanStr, tahun.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    ModelTransaksi(
                        cursor.getInt(0),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4),
                        cursor.getString(5)
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    fun getTransaksiById(id: Int): ModelTransaksi? {

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM transaksi WHERE id = ?",
            arrayOf(id.toString())
        )

        var data: ModelTransaksi? = null

        if (cursor.moveToFirst()) {
            data = ModelTransaksi(
                cursor.getInt(0),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getInt(4),
                cursor.getString(5)
            )
        }

        cursor.close()
        return data
    }

    fun updateTransaksi(
        id: Int,
        jenis: String,
        deskripsi: String,
        jumlah: Int,
        tanggal: String
    ): Boolean {

        val cv = ContentValues()
        cv.put("jenis", jenis)
        cv.put("deskripsi", deskripsi)
        cv.put("jumlah", jumlah)
        cv.put("tanggal", tanggal)

        return writableDatabase.update(
            "transaksi",
            cv,
            "id=?",
            arrayOf(id.toString())
        ) > 0
    }

    fun deleteTransaksi(id: Int): Boolean {
        return writableDatabase.delete(
            "transaksi",
            "id=?",
            arrayOf(id.toString())
        ) > 0
    }
}