package com.gudangnexus.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.gudangnexus.app.model.AppUser
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.StockMovement
import com.gudangnexus.app.model.UserRole
import com.gudangnexus.app.model.WarehouseItem
import java.security.MessageDigest
import java.util.UUID

class LocalWarehouseDb(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DB_NAME,
    null,
    DB_VERSION
) {
    private val prefs = context.applicationContext.getSharedPreferences("gudang_session", Context.MODE_PRIVATE)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE users (
                uid TEXT PRIMARY KEY,
                email TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                full_name TEXT NOT NULL,
                role TEXT NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE items (
                id TEXT PRIMARY KEY,
                barcode TEXT UNIQUE NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                unit TEXT NOT NULL,
                current_stock INTEGER NOT NULL,
                min_stock INTEGER NOT NULL,
                rack_location TEXT NOT NULL,
                updated_at INTEGER NOT NULL,
                updated_by TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE movements (
                id TEXT PRIMARY KEY,
                item_id TEXT NOT NULL,
                barcode TEXT NOT NULL,
                item_name TEXT NOT NULL,
                type TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                stock_before INTEGER NOT NULL,
                stock_after INTEGER NOT NULL,
                note TEXT NOT NULL,
                is_automatic INTEGER NOT NULL DEFAULT 0,
                user_email TEXT NOT NULL,
                user_name TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS movements")
        db.execSQL("DROP TABLE IF EXISTS items")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val oneHour = 3_600_000L
        val oneDay = 86_400_000L

        val initialUsers = listOf(
            Triple("dev@gudang.id", "admin123", Triple("Developer Utama", UserRole.DEVELOPER, "uid-dev-01")),
            Triple("staf1@gudang.id", "staf123", Triple("Budi Santoso", UserRole.STAFF, "uid-staf-01")),
            Triple("staf2@gudang.id", "staf123", Triple("Siti Rahma", UserRole.STAFF, "uid-staf-02"))
        )
        for ((email, pass, meta) in initialUsers) {
            val (name, role, uid) = meta
            val cv = ContentValues().apply {
                put("uid", uid)
                put("email", email)
                put("password_hash", hashPassword(pass))
                put("full_name", name)
                put("role", role.name)
                put("is_active", 1)
                put("created_at", now - 10 * oneDay)
            }
            db.insert("users", null, cv)
        }

        val sampleItems = listOf(
            WarehouseItem("item-01", "8999999001014", "Kardus Packing Besar 60x40", "Kemasan", "pcs", 145, 30, "Rak A-01", now - oneHour, "dev@gudang.id"),
            WarehouseItem("item-02", "8992761111012", "Lakban Bening Industri 48mm", "Kemasan", "roll", 68, 20, "Rak A-02", now - 2 * oneHour, "staf1@gudang.id"),
            WarehouseItem("item-03", "8996001600238", "Bubble Wrap Roll 125cm x 50m", "Pelindung", "roll", 12, 15, "Rak B-01", now - 5 * oneHour, "staf2@gudang.id"),
            WarehouseItem("item-04", "8998866200318", "Sarung Tangan Safety Nitrile", "APD", "pasang", 85, 25, "Rak C-03", now - oneDay, "staf1@gudang.id"),
            WarehouseItem("item-05", "4902505123456", "Label Thermal Barcode 100x150", "Administrasi", "pack", 9, 10, "Rak D-01", now - 2 * oneDay, "dev@gudang.id"),
            WarehouseItem("item-06", "GDG-ELK-009", "Scanner Barcode Wireless 2D", "Perangkat", "unit", 6, 3, "Lemari E-01", now - 3 * oneDay, "dev@gudang.id")
        )
        for (item in sampleItems) {
            db.insert("items", null, item.toContentValues())
        }

        val sampleMovements = listOf(
            StockMovement("mov-01", "item-01", "8999999001014", "Kardus Packing Besar 60x40", MovementType.IN, 180, 0, 180, "Stok awal masuk supplier", false, "dev@gudang.id", "Developer Utama", now - 5 * oneDay),
            StockMovement("mov-02", "item-01", "8999999001014", "Kardus Packing Besar 60x40", MovementType.OUT, 35, 180, 145, "Pengiriman cabang timur", true, "staf1@gudang.id", "Budi Santoso", now - oneHour),
            StockMovement("mov-03", "item-02", "8992761111012", "Lakban Bening Industri 48mm", MovementType.IN, 80, 0, 80, "Restock bulanan", false, "staf1@gudang.id", "Budi Santoso", now - 4 * oneDay),
            StockMovement("mov-04", "item-02", "8992761111012", "Lakban Bening Industri 48mm", MovementType.OUT, 12, 80, 68, "Pemakaian packing harian", true, "staf2@gudang.id", "Siti Rahma", now - 2 * oneHour),
            StockMovement("mov-05", "item-03", "8996001600238", "Bubble Wrap Roll 125cm x 50m", MovementType.IN, 25, 0, 25, "Pembelian gudang", false, "dev@gudang.id", "Developer Utama", now - 3 * oneDay),
            StockMovement("mov-06", "item-03", "8996001600238", "Bubble Wrap Roll 125cm x 50m", MovementType.OUT, 13, 25, 12, "Packing barang pecah belah", false, "staf2@gudang.id", "Siti Rahma", now - 5 * oneHour),
            StockMovement("mov-07", "item-04", "8998866200318", "Sarung Tangan Safety Nitrile", MovementType.IN, 100, 0, 100, "Stok APD baru", false, "dev@gudang.id", "Developer Utama", now - 2 * oneDay),
            StockMovement("mov-08", "item-04", "8998866200318", "Sarung Tangan Safety Nitrile", MovementType.OUT, 15, 100, 85, "Distribusi tim logistik", false, "staf1@gudang.id", "Budi Santoso", now - oneDay),
            StockMovement("mov-09", "item-05", "4902505123456", "Label Thermal Barcode 100x150", MovementType.IN, 20, 0, 20, "Stok label cetak", false, "dev@gudang.id", "Developer Utama", now - 4 * oneDay),
            StockMovement("mov-10", "item-05", "4902505123456", "Label Thermal Barcode 100x150", MovementType.OUT, 11, 20, 9, "Cetak resi mingguan", true, "staf2@gudang.id", "Siti Rahma", now - 2 * oneDay),
            StockMovement("mov-11", "item-06", "GDG-ELK-009", "Scanner Barcode Wireless 2D", MovementType.IN, 6, 0, 6, "Inventaris perangkat gudang", false, "dev@gudang.id", "Developer Utama", now - 3 * oneDay)
        )
        for (mov in sampleMovements) {
            db.insert("movements", null, mov.toContentValues())
        }
    }

    fun getSavedSessionUser(): AppUser? {
        val uid = prefs.getString("current_uid", null) ?: return null
        return getUserByUid(uid)?.takeIf { it.isActive }
    }

    fun saveSessionUid(uid: String?) {
        prefs.edit().apply {
            if (uid == null) remove("current_uid") else putString("current_uid", uid)
        }.apply()
    }

    fun login(email: String, password: String): Result<AppUser> {
        val normalized = email.trim().lowercase()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM users WHERE LOWER(email) = ?",
            arrayOf(normalized)
        )
        cursor.use {
            if (!it.moveToFirst()) {
                return Result.failure(IllegalArgumentException("Akun tidak ditemukan. Hubungi developer untuk pembuatan akun."))
            }
            val hash = it.getString(it.getColumnIndexOrThrow("password_hash"))
            if (hash != hashPassword(password)) {
                return Result.failure(IllegalArgumentException("Password salah."))
            }
            val isActive = it.getInt(it.getColumnIndexOrThrow("is_active")) == 1
            if (!isActive) {
                return Result.failure(IllegalStateException("Akun dinonaktifkan oleh developer."))
            }
            val user = cursorToUser(it)
            saveSessionUid(user.uid)
            return Result.success(user)
        }
    }

    fun getUserByUid(uid: String): AppUser? {
        val cursor = readableDatabase.rawQuery("SELECT * FROM users WHERE uid = ?", arrayOf(uid))
        cursor.use {
            return if (it.moveToFirst()) cursorToUser(it) else null
        }
    }

    fun getAllUsers(): List<AppUser> {
        val list = mutableListOf<AppUser>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM users ORDER BY created_at DESC", null)
        cursor.use {
            while (it.moveToNext()) list.add(cursorToUser(it))
        }
        return list
    }

    fun createUserAccount(
        email: String,
        password: String,
        fullName: String,
        role: UserRole
    ): Result<AppUser> {
        val normalized = email.trim().lowercase()
        if (normalized.isBlank() || !normalized.contains("@")) {
            return Result.failure(IllegalArgumentException("Format email tidak valid."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password minimal 6 karakter."))
        }
        val existing = readableDatabase.rawQuery(
            "SELECT uid FROM users WHERE LOWER(email) = ?",
            arrayOf(normalized)
        )
        existing.use {
            if (it.moveToFirst()) {
                return Result.failure(IllegalArgumentException("Email sudah terdaftar."))
            }
        }
        val user = AppUser(
            uid = "uid-${UUID.randomUUID().toString().take(8)}",
            email = normalized,
            fullName = fullName.trim().ifBlank { normalized.substringBefore("@") },
            role = role,
            isActive = true,
            createdAt = System.currentTimeMillis()
        )
        val cv = ContentValues().apply {
            put("uid", user.uid)
            put("email", user.email)
            put("password_hash", hashPassword(password))
            put("full_name", user.fullName)
            put("role", user.role.name)
            put("is_active", 1)
            put("created_at", user.createdAt)
        }
        writableDatabase.insertOrThrow("users", null, cv)
        return Result.success(user)
    }

    fun toggleUserActive(uid: String, active: Boolean) {
        val cv = ContentValues().apply { put("is_active", if (active) 1 else 0) }
        writableDatabase.update("users", cv, "uid = ?", arrayOf(uid))
    }

    fun getAllItems(): List<WarehouseItem> {
        val list = mutableListOf<WarehouseItem>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM items ORDER BY updated_at DESC", null)
        cursor.use {
            while (it.moveToNext()) list.add(cursorToItem(it))
        }
        return list
    }

    fun getItemByBarcode(barcode: String): WarehouseItem? {
        val clean = barcode.trim()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM items WHERE LOWER(barcode) = LOWER(?)",
            arrayOf(clean)
        )
        cursor.use {
            return if (it.moveToFirst()) cursorToItem(it) else null
        }
    }

    fun getAllMovements(): List<StockMovement> {
        val list = mutableListOf<StockMovement>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM movements ORDER BY timestamp DESC", null)
        cursor.use {
            while (it.moveToNext()) list.add(cursorToMovement(it))
        }
        return list
    }

    fun upsertItemWithInitialStock(
        barcode: String,
        name: String,
        category: String,
        unit: String,
        initialStock: Int,
        minStock: Int,
        rackLocation: String,
        user: AppUser
    ): Result<WarehouseItem> {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank() || name.isBlank()) {
            return Result.failure(IllegalArgumentException("Kode barang/barcode dan nama barang wajib diisi."))
        }
        val db = writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val existing = getItemByBarcode(cleanBarcode)
            val savedItem = if (existing != null) {
                val updated = existing.copy(
                    name = name.trim(),
                    category = category.trim().ifBlank { "Umum" },
                    unit = unit.trim().ifBlank { "pcs" },
                    minStock = minStock.coerceAtLeast(0),
                    rackLocation = rackLocation.trim().ifBlank { "Gudang Utama" },
                    updatedAt = now,
                    updatedBy = user.email
                )
                db.update("items", updated.toContentValues(), "id = ?", arrayOf(existing.id))
                updated
            } else {
                val safeStock = initialStock.coerceAtLeast(0)
                val newItem = WarehouseItem(
                    id = "itm-${UUID.randomUUID().toString().take(8)}",
                    barcode = cleanBarcode,
                    name = name.trim(),
                    category = category.trim().ifBlank { "Umum" },
                    unit = unit.trim().ifBlank { "pcs" },
                    currentStock = safeStock,
                    minStock = minStock.coerceAtLeast(0),
                    rackLocation = rackLocation.trim().ifBlank { "Gudang Utama" },
                    updatedAt = now,
                    updatedBy = user.email
                )
                db.insertOrThrow("items", null, newItem.toContentValues())
                if (safeStock > 0) {
                    val mov = StockMovement(
                        id = "mov-${UUID.randomUUID().toString().take(8)}",
                        itemId = newItem.id,
                        barcode = newItem.barcode,
                        itemName = newItem.name,
                        type = MovementType.IN,
                        quantity = safeStock,
                        stockBefore = 0,
                        stockAfter = safeStock,
                        note = "Input stok awal barang baru",
                        isAutomatic = false,
                        userEmail = user.email,
                        userName = user.fullName,
                        timestamp = now
                    )
                    db.insertOrThrow("movements", null, mov.toContentValues())
                }
                newItem
            }
            db.setTransactionSuccessful()
            return Result.success(savedItem)
        } finally {
            db.endTransaction()
        }
    }

    fun recordMovement(
        barcode: String,
        type: MovementType,
        quantityOrTargetStock: Int,
        note: String,
        isAutomatic: Boolean,
        user: AppUser
    ): Result<StockMovement> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val item = getItemByBarcode(barcode)
                ?: return Result.failure(IllegalArgumentException("Barang dengan kode '$barcode' belum terdaftar."))
            val before = item.currentStock
            val (after, qty) = when (type) {
                MovementType.IN -> {
                    if (quantityOrTargetStock <= 0) {
                        return Result.failure(IllegalArgumentException("Jumlah masuk harus lebih dari 0."))
                    }
                    (before + quantityOrTargetStock) to quantityOrTargetStock
                }
                MovementType.OUT -> {
                    if (quantityOrTargetStock <= 0) {
                        return Result.failure(IllegalArgumentException("Jumlah keluar harus lebih dari 0."))
                    }
                    if (before < quantityOrTargetStock) {
                        return Result.failure(
                            IllegalStateException("Stok tidak cukup! Tersedia $before ${item.unit}, diminta keluar $quantityOrTargetStock ${item.unit}.")
                        )
                    }
                    (before - quantityOrTargetStock) to quantityOrTargetStock
                }
                MovementType.ADJUST -> {
                    val target = quantityOrTargetStock.coerceAtLeast(0)
                    target to kotlin.math.abs(target - before)
                }
            }

            val updatedItem = item.copy(
                currentStock = after,
                updatedAt = now,
                updatedBy = user.email
            )
            db.update("items", updatedItem.toContentValues(), "id = ?", arrayOf(item.id))

            val movement = StockMovement(
                id = "mov-${UUID.randomUUID().toString().take(8)}",
                itemId = item.id,
                barcode = item.barcode,
                itemName = item.name,
                type = type,
                quantity = qty,
                stockBefore = before,
                stockAfter = after,
                note = note.trim().ifBlank {
                    when (type) {
                        MovementType.IN -> if (isAutomatic) "Scan masuk otomatis" else "Barang masuk manual"
                        MovementType.OUT -> if (isAutomatic) "Scan keluar otomatis" else "Barang keluar manual"
                        MovementType.ADJUST -> "Stock opname fisik gudang"
                    }
                },
                isAutomatic = isAutomatic,
                userEmail = user.email,
                userName = user.fullName,
                timestamp = now
            )
            db.insertOrThrow("movements", null, movement.toContentValues())
            db.setTransactionSuccessful()
            return Result.success(movement)
        } finally {
            db.endTransaction()
        }
    }

    fun deleteItem(barcode: String, user: AppUser): Result<WarehouseItem> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val item = getItemByBarcode(barcode)
                ?: return Result.failure(IllegalArgumentException("Barang dengan kode '$barcode' tidak ditemukan."))
            if (item.currentStock > 0) {
                val mov = StockMovement(
                    id = "mov-${UUID.randomUUID().toString().take(8)}",
                    itemId = item.id,
                    barcode = item.barcode,
                    itemName = item.name,
                    type = MovementType.ADJUST,
                    quantity = item.currentStock,
                    stockBefore = item.currentStock,
                    stockAfter = 0,
                    note = "Barang dibuang / dihapus dari daftar stok",
                    isAutomatic = false,
                    userEmail = user.email,
                    userName = user.fullName,
                    timestamp = now
                )
                db.insertOrThrow("movements", null, mov.toContentValues())
            }
            db.delete("items", "id = ?", arrayOf(item.id))
            db.setTransactionSuccessful()
            return Result.success(item)
        } finally {
            db.endTransaction()
        }
    }

    private fun hashPassword(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun WarehouseItem.toContentValues() = ContentValues().apply {
        put("id", id)
        put("barcode", barcode)
        put("name", name)
        put("category", category)
        put("unit", unit)
        put("current_stock", currentStock)
        put("min_stock", minStock)
        put("rack_location", rackLocation)
        put("updated_at", updatedAt)
        put("updated_by", updatedBy)
    }

    private fun StockMovement.toContentValues() = ContentValues().apply {
        put("id", id)
        put("item_id", itemId)
        put("barcode", barcode)
        put("item_name", itemName)
        put("type", type.name)
        put("quantity", quantity)
        put("stock_before", stockBefore)
        put("stock_after", stockAfter)
        put("note", note)
        put("is_automatic", if (isAutomatic) 1 else 0)
        put("user_email", userEmail)
        put("user_name", userName)
        put("timestamp", timestamp)
    }

    private fun cursorToUser(c: android.database.Cursor) = AppUser(
        uid = c.getString(c.getColumnIndexOrThrow("uid")),
        email = c.getString(c.getColumnIndexOrThrow("email")),
        fullName = c.getString(c.getColumnIndexOrThrow("full_name")),
        role = runCatching { UserRole.valueOf(c.getString(c.getColumnIndexOrThrow("role"))) }
            .getOrDefault(UserRole.STAFF),
        isActive = c.getInt(c.getColumnIndexOrThrow("is_active")) == 1,
        createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"))
    )

    private fun cursorToItem(c: android.database.Cursor) = WarehouseItem(
        id = c.getString(c.getColumnIndexOrThrow("id")),
        barcode = c.getString(c.getColumnIndexOrThrow("barcode")),
        name = c.getString(c.getColumnIndexOrThrow("name")),
        category = c.getString(c.getColumnIndexOrThrow("category")),
        unit = c.getString(c.getColumnIndexOrThrow("unit")),
        currentStock = c.getInt(c.getColumnIndexOrThrow("current_stock")),
        minStock = c.getInt(c.getColumnIndexOrThrow("min_stock")),
        rackLocation = c.getString(c.getColumnIndexOrThrow("rack_location")),
        updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
        updatedBy = c.getString(c.getColumnIndexOrThrow("updated_by"))
    )

    private fun cursorToMovement(c: android.database.Cursor) = StockMovement(
        id = c.getString(c.getColumnIndexOrThrow("id")),
        itemId = c.getString(c.getColumnIndexOrThrow("item_id")),
        barcode = c.getString(c.getColumnIndexOrThrow("barcode")),
        itemName = c.getString(c.getColumnIndexOrThrow("item_name")),
        type = runCatching { MovementType.valueOf(c.getString(c.getColumnIndexOrThrow("type"))) }
            .getOrDefault(MovementType.IN),
        quantity = c.getInt(c.getColumnIndexOrThrow("quantity")),
        stockBefore = c.getInt(c.getColumnIndexOrThrow("stock_before")),
        stockAfter = c.getInt(c.getColumnIndexOrThrow("stock_after")),
        note = c.getString(c.getColumnIndexOrThrow("note")),
        isAutomatic = c.getInt(c.getColumnIndexOrThrow("is_automatic")) == 1,
        userEmail = c.getString(c.getColumnIndexOrThrow("user_email")),
        userName = c.getString(c.getColumnIndexOrThrow("user_name")),
        timestamp = c.getLong(c.getColumnIndexOrThrow("timestamp"))
    )

    companion object {
        private const val DB_NAME = "gudang_nexus.db"
        private const val DB_VERSION = 1
    }
}
