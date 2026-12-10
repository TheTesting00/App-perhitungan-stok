package com.gudangnexus.app.model

enum class UserRole(val label: String) {
    DEVELOPER("Developer / Admin"),
    STAFF("Staf Gudang")
}

enum class MovementType(val label: String, val shortTag: String) {
    IN("Barang Masuk", "MASUK"),
    OUT("Barang Keluar", "KELUAR"),
    ADJUST("Opname / Penyesuaian", "OPNAME")
}

enum class BackendMode(val label: String) {
    FIREBASE("Firebase Cloud Sync"),
    LOCAL_DEMO("Mode Demo Lokal")
}

data class AppUser(
    val uid: String,
    val email: String,
    val fullName: String,
    val role: UserRole,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class WarehouseItem(
    val id: String,
    val barcode: String,
    val name: String,
    val category: String,
    val unit: String,
    val currentStock: Int,
    val minStock: Int,
    val rackLocation: String,
    val updatedAt: Long,
    val updatedBy: String
) {
    val isLowStock: Boolean get() = currentStock in 1..minStock
    val isOutOfStock: Boolean get() = currentStock <= 0
}

data class StockMovement(
    val id: String,
    val itemId: String,
    val barcode: String,
    val itemName: String,
    val type: MovementType,
    val quantity: Int,
    val stockBefore: Int,
    val stockAfter: Int,
    val note: String,
    val isAutomatic: Boolean,
    val userEmail: String,
    val userName: String,
    val timestamp: Long
)

data class MonthlyItemSummary(
    val item: WarehouseItem,
    val openingStock: Int,
    val totalIn: Int,
    val totalOut: Int,
    val netAdjustment: Int,
    val closingStock: Int
)

data class MonthlyTotals(
    val totalOpening: Int,
    val totalIn: Int,
    val totalOut: Int,
    val totalClosing: Int,
    val movementCount: Int
)
