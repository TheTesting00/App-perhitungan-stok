package com.gudangnexus.app.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.gudangnexus.app.model.AppUser
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.StockMovement
import com.gudangnexus.app.model.UserRole
import com.gudangnexus.app.model.WarehouseItem
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseWarehouseService(private val context: Context) {

    fun isConfigured(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    }.getOrDefault(false)

    private val auth: FirebaseAuth get() = Firebase.auth
    private val db get() = Firebase.firestore

    suspend fun getCurrentUser(): AppUser? {
        if (!isConfigured()) return null
        val fbUser = auth.currentUser ?: return null
        return fetchOrProvisionProfile(fbUser.uid, fbUser.email ?: "")
    }

    suspend fun signIn(email: String, password: String): Result<AppUser> = runCatching {
        val res = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val fbUser = res.user ?: error("Autentikasi Firebase gagal.")
        val profile = fetchOrProvisionProfile(fbUser.uid, fbUser.email ?: email.trim())
        if (!profile.isActive) {
            auth.signOut()
            error("Akun ini telah dinonaktifkan oleh developer.")
        }
        profile
    }

    fun signOut() {
        if (isConfigured()) {
            auth.signOut()
        }
    }

    private suspend fun fetchOrProvisionProfile(uid: String, email: String): AppUser {
        val doc = db.collection("users").document(uid).get().await()
        if (doc.exists()) {
            return AppUser(
                uid = uid,
                email = doc.getString("email") ?: email,
                fullName = doc.getString("fullName") ?: email.substringBefore("@"),
                role = runCatching {
                    UserRole.valueOf(doc.getString("role") ?: UserRole.STAFF.name)
                }.getOrDefault(UserRole.STAFF),
                isActive = doc.getBoolean("isActive") ?: true,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
        // Jika baru pertama kali login setelah dibuat di Firebase Console, default sebagai STAFF
        // (Untuk akun Developer pertama, buat dokumen users/{uid} dengan role="DEVELOPER" di Firebase Console)
        val newProfile = AppUser(
            uid = uid,
            email = email.lowercase(),
            fullName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
            role = UserRole.STAFF,
            isActive = true,
            createdAt = System.currentTimeMillis()
        )
        db.collection("users").document(uid).set(
            mapOf(
                "email" to newProfile.email,
                "fullName" to newProfile.fullName,
                "role" to newProfile.role.name,
                "isActive" to newProfile.isActive,
                "createdAt" to newProfile.createdAt
            )
        ).await()
        return newProfile
    }

    suspend fun createStaffAccount(
        email: String,
        password: String,
        fullName: String,
        role: UserRole
    ): Result<AppUser> = runCatching {
        val defaultOptions = FirebaseApp.getInstance().options
        val secondaryName = "AccountCreator-${System.currentTimeMillis()}"
        val secondaryApp = FirebaseApp.initializeApp(context, defaultOptions, secondaryName)
        try {
            val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)
            val created = secondaryAuth.createUserWithEmailAndPassword(email.trim(), password).await()
            val newUid = created.user?.uid ?: error("Gagal membuat UID akun baru.")
            val appUser = AppUser(
                uid = newUid,
                email = email.trim().lowercase(),
                fullName = fullName.trim().ifBlank { email.substringBefore("@") },
                role = role,
                isActive = true,
                createdAt = System.currentTimeMillis()
            )
            db.collection("users").document(newUid).set(
                mapOf(
                    "email" to appUser.email,
                    "fullName" to appUser.fullName,
                    "role" to appUser.role.name,
                    "isActive" to appUser.isActive,
                    "createdAt" to appUser.createdAt
                )
            ).await()
            secondaryAuth.signOut()
            appUser
        } finally {
            runCatching { secondaryApp.delete() }
        }
    }

    suspend fun toggleUserActive(uid: String, active: Boolean): Result<Unit> = runCatching {
        db.collection("users").document(uid).update("isActive", active).await()
        Unit
    }

    fun listenUsers(onUpdate: (List<AppUser>) -> Unit): ListenerRegistration {
        return db.collection("users")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val users = snap.documents.map { d ->
                        AppUser(
                            uid = d.id,
                            email = d.getString("email") ?: "",
                            fullName = d.getString("fullName") ?: "",
                            role = runCatching {
                                UserRole.valueOf(d.getString("role") ?: UserRole.STAFF.name)
                            }.getOrDefault(UserRole.STAFF),
                            isActive = d.getBoolean("isActive") ?: true,
                            createdAt = d.getLong("createdAt") ?: 0L
                        )
                    }
                    onUpdate(users)
                }
            }
    }

    fun listenItems(onUpdate: (List<WarehouseItem>) -> Unit): ListenerRegistration {
        return db.collection("items")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val items = snap.documents.map { d ->
                        WarehouseItem(
                            id = d.id,
                            barcode = d.getString("barcode") ?: d.id,
                            name = d.getString("name") ?: "",
                            category = d.getString("category") ?: "Umum",
                            unit = d.getString("unit") ?: "pcs",
                            currentStock = (d.getLong("currentStock") ?: 0L).toInt(),
                            minStock = (d.getLong("minStock") ?: 0L).toInt(),
                            rackLocation = d.getString("rackLocation") ?: "Gudang Utama",
                            updatedAt = d.getLong("updatedAt") ?: 0L,
                            updatedBy = d.getString("updatedBy") ?: ""
                        )
                    }
                    onUpdate(items)
                }
            }
    }

    fun listenMovements(onUpdate: (List<StockMovement>) -> Unit): ListenerRegistration {
        return db.collection("movements")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(500)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val list = snap.documents.map { d ->
                        StockMovement(
                            id = d.id,
                            itemId = d.getString("itemId") ?: "",
                            barcode = d.getString("barcode") ?: "",
                            itemName = d.getString("itemName") ?: "",
                            type = runCatching {
                                MovementType.valueOf(d.getString("type") ?: MovementType.IN.name)
                            }.getOrDefault(MovementType.IN),
                            quantity = (d.getLong("quantity") ?: 0L).toInt(),
                            stockBefore = (d.getLong("stockBefore") ?: 0L).toInt(),
                            stockAfter = (d.getLong("stockAfter") ?: 0L).toInt(),
                            note = d.getString("note") ?: "",
                            isAutomatic = d.getBoolean("isAutomatic") ?: false,
                            userEmail = d.getString("userEmail") ?: "",
                            userName = d.getString("userName") ?: "",
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                    onUpdate(list)
                }
            }
    }

    suspend fun upsertItemWithInitialStock(
        barcode: String,
        name: String,
        category: String,
        unit: String,
        initialStock: Int,
        minStock: Int,
        rackLocation: String,
        user: AppUser
    ): Result<WarehouseItem> = runCatching {
        val docId = sanitizeBarcodeId(barcode)
        val itemRef = db.collection("items").document(docId)
        val now = System.currentTimeMillis()
        val safeStock = initialStock.coerceAtLeast(0)

        db.runTransaction { tx ->
            val snap = tx.get(itemRef)
            if (snap.exists()) {
                tx.update(
                    itemRef,
                    mapOf(
                        "name" to name.trim(),
                        "category" to category.trim().ifBlank { "Umum" },
                        "unit" to unit.trim().ifBlank { "pcs" },
                        "minStock" to minStock.coerceAtLeast(0),
                        "rackLocation" to rackLocation.trim().ifBlank { "Gudang Utama" },
                        "updatedAt" to now,
                        "updatedBy" to user.email
                    )
                )
                WarehouseItem(
                    id = docId,
                    barcode = barcode.trim(),
                    name = name.trim(),
                    category = category.trim().ifBlank { "Umum" },
                    unit = unit.trim().ifBlank { "pcs" },
                    currentStock = (snap.getLong("currentStock") ?: 0L).toInt(),
                    minStock = minStock.coerceAtLeast(0),
                    rackLocation = rackLocation.trim().ifBlank { "Gudang Utama" },
                    updatedAt = now,
                    updatedBy = user.email
                )
            } else {
                val item = WarehouseItem(
                    id = docId,
                    barcode = barcode.trim(),
                    name = name.trim(),
                    category = category.trim().ifBlank { "Umum" },
                    unit = unit.trim().ifBlank { "pcs" },
                    currentStock = safeStock,
                    minStock = minStock.coerceAtLeast(0),
                    rackLocation = rackLocation.trim().ifBlank { "Gudang Utama" },
                    updatedAt = now,
                    updatedBy = user.email
                )
                tx.set(
                    itemRef,
                    mapOf(
                        "barcode" to item.barcode,
                        "name" to item.name,
                        "category" to item.category,
                        "unit" to item.unit,
                        "currentStock" to item.currentStock,
                        "minStock" to item.minStock,
                        "rackLocation" to item.rackLocation,
                        "updatedAt" to item.updatedAt,
                        "updatedBy" to item.updatedBy
                    )
                )
                if (safeStock > 0) {
                    val movRef = db.collection("movements").document("mov-${UUID.randomUUID().toString().take(8)}")
                    tx.set(
                        movRef,
                        mapOf(
                            "itemId" to item.id,
                            "barcode" to item.barcode,
                            "itemName" to item.name,
                            "type" to MovementType.IN.name,
                            "quantity" to safeStock,
                            "stockBefore" to 0,
                            "stockAfter" to safeStock,
                            "note" to "Input stok awal barang baru",
                            "isAutomatic" to false,
                            "userEmail" to user.email,
                            "userName" to user.fullName,
                            "timestamp" to now
                        )
                    )
                }
                item
            }
        }.await()
    }

    suspend fun recordMovement(
        barcode: String,
        type: MovementType,
        quantityOrTargetStock: Int,
        note: String,
        isAutomatic: Boolean,
        user: AppUser
    ): Result<StockMovement> = runCatching {
        val docId = sanitizeBarcodeId(barcode)
        val itemRef = db.collection("items").document(docId)
        val now = System.currentTimeMillis()
        val movId = "mov-${UUID.randomUUID().toString().take(8)}"
        val movRef = db.collection("movements").document(movId)

        db.runTransaction { tx ->
            val snap = tx.get(itemRef)
            if (!snap.exists()) {
                throw IllegalArgumentException("Barang dengan kode '$barcode' belum terdaftar.")
            }
            val itemName = snap.getString("name") ?: barcode
            val unit = snap.getString("unit") ?: "pcs"
            val rawBarcode = snap.getString("barcode") ?: barcode
            val before = (snap.getLong("currentStock") ?: 0L).toInt()

            val (after, qty) = when (type) {
                MovementType.IN -> {
                    require(quantityOrTargetStock > 0) { "Jumlah masuk harus lebih dari 0." }
                    (before + quantityOrTargetStock) to quantityOrTargetStock
                }
                MovementType.OUT -> {
                    require(quantityOrTargetStock > 0) { "Jumlah keluar harus lebih dari 0." }
                    check(before >= quantityOrTargetStock) {
                        "Stok tidak cukup! Tersedia $before $unit, diminta keluar $quantityOrTargetStock $unit."
                    }
                    (before - quantityOrTargetStock) to quantityOrTargetStock
                }
                MovementType.ADJUST -> {
                    val target = quantityOrTargetStock.coerceAtLeast(0)
                    target to kotlin.math.abs(target - before)
                }
            }

            tx.update(
                itemRef,
                mapOf(
                    "currentStock" to after,
                    "updatedAt" to now,
                    "updatedBy" to user.email
                )
            )
            val resolvedNote = note.trim().ifBlank {
                when (type) {
                    MovementType.IN -> if (isAutomatic) "Scan masuk otomatis" else "Barang masuk manual"
                    MovementType.OUT -> if (isAutomatic) "Scan keluar otomatis" else "Barang keluar manual"
                    MovementType.ADJUST -> "Stock opname fisik gudang"
                }
            }
            tx.set(
                movRef,
                mapOf(
                    "itemId" to docId,
                    "barcode" to rawBarcode,
                    "itemName" to itemName,
                    "type" to type.name,
                    "quantity" to qty,
                    "stockBefore" to before,
                    "stockAfter" to after,
                    "note" to resolvedNote,
                    "isAutomatic" to isAutomatic,
                    "userEmail" to user.email,
                    "userName" to user.fullName,
                    "timestamp" to now
                )
            )
            StockMovement(
                id = movId,
                itemId = docId,
                barcode = rawBarcode,
                itemName = itemName,
                type = type,
                quantity = qty,
                stockBefore = before,
                stockAfter = after,
                note = resolvedNote,
                isAutomatic = isAutomatic,
                userEmail = user.email,
                userName = user.fullName,
                timestamp = now
            )
        }.await()
    }

    suspend fun deleteItem(barcode: String, user: AppUser): Result<WarehouseItem> = runCatching {
        val docId = sanitizeBarcodeId(barcode)
        val itemRef = db.collection("items").document(docId)
        val now = System.currentTimeMillis()

        db.runTransaction { tx ->
            val snap = tx.get(itemRef)
            if (!snap.exists()) {
                throw IllegalArgumentException("Barang dengan kode '$barcode' tidak ditemukan.")
            }
            val rawBarcode = snap.getString("barcode") ?: barcode
            val itemName = snap.getString("name") ?: barcode
            val before = (snap.getLong("currentStock") ?: 0L).toInt()
            val deleted = WarehouseItem(
                id = docId,
                barcode = rawBarcode,
                name = itemName,
                category = snap.getString("category") ?: "Umum",
                unit = snap.getString("unit") ?: "pcs",
                currentStock = before,
                minStock = (snap.getLong("minStock") ?: 0L).toInt(),
                rackLocation = snap.getString("rackLocation") ?: "Gudang Utama",
                updatedAt = now,
                updatedBy = user.email
            )
            if (before > 0) {
                val movRef = db.collection("movements").document("mov-${UUID.randomUUID().toString().take(8)}")
                tx.set(
                    movRef,
                    mapOf(
                        "itemId" to docId,
                        "barcode" to rawBarcode,
                        "itemName" to itemName,
                        "type" to MovementType.ADJUST.name,
                        "quantity" to before,
                        "stockBefore" to before,
                        "stockAfter" to 0,
                        "note" to "Barang dibuang / dihapus dari daftar stok",
                        "isAutomatic" to false,
                        "userEmail" to user.email,
                        "userName" to user.fullName,
                        "timestamp" to now
                    )
                )
            }
            tx.delete(itemRef)
            deleted
        }.await()
    }

    private fun sanitizeBarcodeId(barcode: String): String =
        barcode.trim().replace("/", "_").replace(".", "_")
}
