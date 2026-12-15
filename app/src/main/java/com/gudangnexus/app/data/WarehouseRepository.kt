package com.gudangnexus.app.data

import android.content.Context
import com.google.firebase.firestore.ListenerRegistration
import com.gudangnexus.app.model.AppUser
import com.gudangnexus.app.model.BackendMode
import com.gudangnexus.app.model.MonthlyItemSummary
import com.gudangnexus.app.model.MonthlyTotals
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.StockMovement
import com.gudangnexus.app.model.UserRole
import com.gudangnexus.app.model.WarehouseItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

class WarehouseRepository(context: Context) {

    private val localDb = LocalWarehouseDb(context)
    private val firebaseService = FirebaseWarehouseService(context)

    val backendMode: BackendMode = if (firebaseService.isConfigured()) {
        BackendMode.FIREBASE
    } else {
        BackendMode.LOCAL_DEMO
    }

    private val _currentUser = MutableStateFlow<AppUser?>(null)
    val currentUser: StateFlow<AppUser?> = _currentUser.asStateFlow()

    private val _items = MutableStateFlow<List<WarehouseItem>>(emptyList())
    val items: StateFlow<List<WarehouseItem>> = _items.asStateFlow()

    private val _movements = MutableStateFlow<List<StockMovement>>(emptyList())
    val movements: StateFlow<List<StockMovement>> = _movements.asStateFlow()

    private val _users = MutableStateFlow<List<AppUser>>(emptyList())
    val users: StateFlow<List<AppUser>> = _users.asStateFlow()

    private var itemsReg: ListenerRegistration? = null
    private var movementsReg: ListenerRegistration? = null
    private var usersReg: ListenerRegistration? = null

    suspend fun restoreSession() {
        if (backendMode == BackendMode.FIREBASE) {
            val user = runCatching { firebaseService.getCurrentUser() }.getOrNull()
            _currentUser.value = user
            if (user != null) {
                startFirebaseListeners(user.role == UserRole.DEVELOPER)
            }
        } else {
            val user = localDb.getSavedSessionUser()
            _currentUser.value = user
            if (user != null) {
                refreshLocalData()
            }
        }
    }

    suspend fun login(email: String, password: String): Result<AppUser> {
        return if (backendMode == BackendMode.FIREBASE) {
            val res = firebaseService.signIn(email, password)
            res.onSuccess { user ->
                _currentUser.value = user
                startFirebaseListeners(user.role == UserRole.DEVELOPER)
            }
            res
        } else {
            val res = localDb.login(email, password)
            res.onSuccess { user ->
                _currentUser.value = user
                refreshLocalData()
            }
            res
        }
    }

    fun logout() {
        stopFirebaseListeners()
        if (backendMode == BackendMode.FIREBASE) {
            firebaseService.signOut()
        } else {
            localDb.saveSessionUid(null)
        }
        _currentUser.value = null
    }

    suspend fun createUserAccount(
        email: String,
        password: String,
        fullName: String,
        role: UserRole
    ): Result<AppUser> {
        val current = _currentUser.value
            ?: return Result.failure(IllegalStateException("Sesi login tidak ditemukan."))
        if (current.role != UserRole.DEVELOPER) {
            return Result.failure(IllegalAccessException("Hanya Developer/Admin yang dapat membuat akun."))
        }
        return if (backendMode == BackendMode.FIREBASE) {
            firebaseService.createStaffAccount(email, password, fullName, role)
        } else {
            localDb.createUserAccount(email, password, fullName, role).also {
                if (it.isSuccess) refreshLocalData()
            }
        }
    }

    suspend fun toggleUserActive(uid: String, active: Boolean): Result<Unit> {
        return if (backendMode == BackendMode.FIREBASE) {
            firebaseService.toggleUserActive(uid, active)
        } else {
            localDb.toggleUserActive(uid, active)
            refreshLocalData()
            Result.success(Unit)
        }
    }

    suspend fun upsertItemWithInitialStock(
        barcode: String,
        name: String,
        category: String,
        unit: String,
        initialStock: Int,
        minStock: Int,
        rackLocation: String
    ): Result<WarehouseItem> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Harus login terlebih dahulu."))
        return if (backendMode == BackendMode.FIREBASE) {
            firebaseService.upsertItemWithInitialStock(
                barcode, name, category, unit, initialStock, minStock, rackLocation, user
            )
        } else {
            localDb.upsertItemWithInitialStock(
                barcode, name, category, unit, initialStock, minStock, rackLocation, user
            ).also {
                if (it.isSuccess) refreshLocalData()
            }
        }
    }

    suspend fun recordMovement(
        barcode: String,
        type: MovementType,
        quantityOrTargetStock: Int,
        note: String,
        isAutomatic: Boolean
    ): Result<StockMovement> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Harus login terlebih dahulu."))
        return if (backendMode == BackendMode.FIREBASE) {
            firebaseService.recordMovement(
                barcode, type, quantityOrTargetStock, note, isAutomatic, user
            )
        } else {
            localDb.recordMovement(
                barcode, type, quantityOrTargetStock, note, isAutomatic, user
            ).also {
                if (it.isSuccess) refreshLocalData()
            }
        }
    }

    suspend fun deleteItem(barcode: String): Result<WarehouseItem> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Harus login terlebih dahulu."))
        return if (backendMode == BackendMode.FIREBASE) {
            firebaseService.deleteItem(barcode, user)
        } else {
            localDb.deleteItem(barcode, user).also {
                if (it.isSuccess) refreshLocalData()
            }
        }
    }

    fun findItemByBarcode(barcode: String): WarehouseItem? {
        val clean = barcode.trim()
        return _items.value.firstOrNull { it.barcode.equals(clean, ignoreCase = true) }
    }

    fun calculateMonthlyReport(year: Int, monthZeroBased: Int): Pair<List<MonthlyItemSummary>, MonthlyTotals> {
        val startCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val monthStart = startCal.timeInMillis
        val endCal = (startCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
        val monthEnd = endCal.timeInMillis

        val allMovements = _movements.value
        val summaries = _items.value.map { item ->
            val itemMoves = allMovements.filter {
                it.itemId == item.id || it.barcode.equals(item.barcode, ignoreCase = true)
            }
            val afterMonthDelta = itemMoves
                .filter { it.timestamp >= monthEnd }
                .sumOf { it.stockAfter - it.stockBefore }
            val closing = (item.currentStock - afterMonthDelta).coerceAtLeast(0)

            val inMonth = itemMoves.filter { it.timestamp in monthStart until monthEnd }
            val totalIn = inMonth.filter { it.type == MovementType.IN }.sumOf { it.quantity }
            val totalOut = inMonth.filter { it.type == MovementType.OUT }.sumOf { it.quantity }
            val netAdjust = inMonth
                .filter { it.type == MovementType.ADJUST }
                .sumOf { it.stockAfter - it.stockBefore }
            val opening = (closing - (totalIn - totalOut + netAdjust)).coerceAtLeast(0)

            MonthlyItemSummary(
                item = item,
                openingStock = opening,
                totalIn = totalIn,
                totalOut = totalOut,
                netAdjustment = netAdjust,
                closingStock = closing
            )
        }.sortedBy { it.item.name.lowercase() }

        val monthMovementsCount = allMovements.count { it.timestamp in monthStart until monthEnd }
        val totals = MonthlyTotals(
            totalOpening = summaries.sumOf { it.openingStock },
            totalIn = summaries.sumOf { it.totalIn },
            totalOut = summaries.sumOf { it.totalOut },
            totalClosing = summaries.sumOf { it.closingStock },
            movementCount = monthMovementsCount
        )
        return summaries to totals
    }

    private fun refreshLocalData() {
        _items.value = localDb.getAllItems()
        _movements.value = localDb.getAllMovements()
        _users.value = localDb.getAllUsers()
    }

    private fun startFirebaseListeners(isDeveloper: Boolean) {
        stopFirebaseListeners()
        itemsReg = firebaseService.listenItems { _items.value = it }
        movementsReg = firebaseService.listenMovements { _movements.value = it }
        if (isDeveloper) {
            usersReg = firebaseService.listenUsers { _users.value = it }
        }
    }

    private fun stopFirebaseListeners() {
        itemsReg?.remove()
        movementsReg?.remove()
        usersReg?.remove()
        itemsReg = null
        movementsReg = null
        usersReg = null
    }
}
