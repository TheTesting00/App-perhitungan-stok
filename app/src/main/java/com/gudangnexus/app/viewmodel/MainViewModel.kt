package com.gudangnexus.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gudangnexus.app.data.WarehouseRepository
import com.gudangnexus.app.model.AppUser
import com.gudangnexus.app.model.BackendMode
import com.gudangnexus.app.model.MonthlyItemSummary
import com.gudangnexus.app.model.MonthlyTotals
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.StockMovement
import com.gudangnexus.app.model.UserRole
import com.gudangnexus.app.model.WarehouseItem
import com.gudangnexus.app.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppTab(val label: String) {
    DASHBOARD("Beranda"),
    INVENTORY("Stok"),
    SCAN("Scan"),
    MONTHLY("Bulanan"),
    ACCOUNTS("Akun")
}

enum class AutoScanAction(val label: String) {
    AUTO_IN("Otomatis +1 Masuk"),
    AUTO_OUT("Otomatis -1 Keluar"),
    MANUAL_ASK("Konfirmasi Jumlah")
}

data class FeedbackBanner(
    val message: String,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WarehouseRepository(application)
    private val themePrefs = application.getSharedPreferences("gudang_theme", Context.MODE_PRIVATE)

    val backendMode: BackendMode = repository.backendMode
    val currentUser: StateFlow<AppUser?> = repository.currentUser
    val items: StateFlow<List<WarehouseItem>> = repository.items
    val movements: StateFlow<List<StockMovement>> = repository.movements
    val users: StateFlow<List<AppUser>> = repository.users

    private val _themeMode = MutableStateFlow(
        runCatching {
            AppThemeMode.valueOf(
                themePrefs.getString("theme_mode", AppThemeMode.NORDIC_BLUSH.name)
                    ?: AppThemeMode.NORDIC_BLUSH.name
            )
        }.getOrDefault(AppThemeMode.NORDIC_BLUSH)
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedTab = MutableStateFlow(AppTab.DASHBOARD)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _feedback = MutableStateFlow<FeedbackBanner?>(null)
    val feedback: StateFlow<FeedbackBanner?> = _feedback.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _autoScanAction = MutableStateFlow(AutoScanAction.MANUAL_ASK)
    val autoScanAction: StateFlow<AutoScanAction> = _autoScanAction.asStateFlow()

    private val nowCal = Calendar.getInstance()
    private val _reportYear = MutableStateFlow(nowCal.get(Calendar.YEAR))
    val reportYear: StateFlow<Int> = _reportYear.asStateFlow()

    private val _reportMonth = MutableStateFlow(nowCal.get(Calendar.MONTH))
    val reportMonth: StateFlow<Int> = _reportMonth.asStateFlow()

    val filteredItems: StateFlow<List<WarehouseItem>> = combine(
        items,
        searchQuery,
        selectedCategory
    ) { allItems, query, category ->
        allItems.filter { item ->
            val matchesCategory = category == "Semua" || item.category.equals(category, ignoreCase = true)
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.barcode.contains(q, ignoreCase = true) ||
                item.rackLocation.contains(q, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyReport: StateFlow<Pair<List<MonthlyItemSummary>, MonthlyTotals>> = combine(
        items,
        movements,
        reportYear,
        reportMonth
    ) { _, _, year, month ->
        repository.calculateMonthlyReport(year, month)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList<MonthlyItemSummary>() to MonthlyTotals(0, 0, 0, 0, 0)
    )

    init {
        viewModelScope.launch {
            _isLoading.value = true
            withContext(Dispatchers.IO) {
                repository.restoreSession()
            }
            _isLoading.value = false
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        themePrefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun toggleThemeMode() {
        val next = if (_themeMode.value == AppThemeMode.NORDIC_BLUSH) {
            AppThemeMode.TWILIGHT_DUSK
        } else {
            AppThemeMode.NORDIC_BLUSH
        }
        setThemeMode(next)
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setSelectedCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setAutoScanAction(action: AutoScanAction) {
        _autoScanAction.value = action
    }

    fun shiftReportMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _reportYear.value)
            set(Calendar.MONTH, _reportMonth.value)
            add(Calendar.MONTH, delta)
        }
        _reportYear.value = cal.get(Calendar.YEAR)
        _reportMonth.value = cal.get(Calendar.MONTH)
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _feedback.value = FeedbackBanner("Email dan password wajib diisi.", isError = true)
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val res = withContext(Dispatchers.IO) {
                repository.login(email, password)
            }
            _isLoading.value = false
            res.onSuccess { user ->
                _feedback.value = FeedbackBanner("Selamat datang, ${user.fullName}!")
                _selectedTab.value = AppTab.DASHBOARD
            }.onFailure { err ->
                _feedback.value = FeedbackBanner(
                    err.message ?: "Login gagal. Periksa kembali akun dari developer.",
                    isError = true
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _selectedTab.value = AppTab.DASHBOARD
        _feedback.value = FeedbackBanner("Anda telah keluar dari akun.")
    }

    fun findItemByBarcode(barcode: String): WarehouseItem? = repository.findItemByBarcode(barcode)

    fun upsertItem(
        barcode: String,
        name: String,
        category: String,
        unit: String,
        initialStock: Int,
        minStock: Int,
        rackLocation: String,
        onSuccess: (WarehouseItem) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = withContext(Dispatchers.IO) {
                repository.upsertItemWithInitialStock(
                    barcode = barcode,
                    name = name,
                    category = category,
                    unit = unit,
                    initialStock = initialStock,
                    minStock = minStock,
                    rackLocation = rackLocation
                )
            }
            _isLoading.value = false
            res.onSuccess { saved ->
                _feedback.value = FeedbackBanner("Barang '${saved.name}' tersimpan (Stok: ${saved.currentStock} ${saved.unit}).")
                onSuccess(saved)
            }.onFailure { err ->
                _feedback.value = FeedbackBanner(err.message ?: "Gagal menyimpan barang.", isError = true)
            }
        }
    }

    fun deleteItem(
        barcode: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = withContext(Dispatchers.IO) {
                repository.deleteItem(barcode)
            }
            _isLoading.value = false
            res.onSuccess { deleted ->
                _feedback.value = FeedbackBanner(
                    "Barang '${deleted.name}' dihapus dan tidak dihitung dalam stok."
                )
                onSuccess()
            }.onFailure { err ->
                _feedback.value = FeedbackBanner(
                    err.message ?: "Gagal menghapus barang.",
                    isError = true
                )
            }
        }
    }

    fun recordMovement(
        barcode: String,
        type: MovementType,
        quantityOrTargetStock: Int,
        note: String,
        isAutomatic: Boolean,
        onSuccess: (StockMovement) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = withContext(Dispatchers.IO) {
                repository.recordMovement(barcode, type, quantityOrTargetStock, note, isAutomatic)
            }
            _isLoading.value = false
            res.onSuccess { mov ->
                val actionText = when (mov.type) {
                    MovementType.IN -> "+${mov.quantity} masuk"
                    MovementType.OUT -> "-${mov.quantity} keluar"
                    MovementType.ADJUST -> "Opname -> ${mov.stockAfter}"
                }
                _feedback.value = FeedbackBanner(
                    "${mov.itemName}: $actionText (Total sekarang: ${mov.stockAfter})"
                )
                onSuccess(mov)
            }.onFailure { err ->
                _feedback.value = FeedbackBanner(err.message ?: "Gagal mencatat mutasi.", isError = true)
            }
        }
    }

    fun createStaffAccount(
        email: String,
        password: String,
        fullName: String,
        role: UserRole,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = withContext(Dispatchers.IO) {
                repository.createUserAccount(email, password, fullName, role)
            }
            _isLoading.value = false
            res.onSuccess { created ->
                _feedback.value = FeedbackBanner("Akun '${created.email}' (${created.role.label}) berhasil dibuat.")
                onSuccess()
            }.onFailure { err ->
                _feedback.value = FeedbackBanner(err.message ?: "Gagal membuat akun.", isError = true)
            }
        }
    }

    fun toggleUserActive(uid: String, active: Boolean) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                repository.toggleUserActive(uid, active)
            }
            res.onSuccess {
                _feedback.value = FeedbackBanner(
                    if (active) "Akun diaktifkan kembali." else "Akun dinonaktifkan."
                )
            }.onFailure { err ->
                _feedback.value = FeedbackBanner(err.message ?: "Gagal mengubah status akun.", isError = true)
            }
        }
    }

    fun buildMonthlyCsvExport(): String {
        val (summaries, totals) = monthlyReport.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _reportYear.value)
            set(Calendar.MONTH, _reportMonth.value)
        }
        val monthTitle = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(cal.time)
        val generatedAt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(Date())

        val sb = StringBuilder()
        sb.appendLine("LAPORAN STOK GUDANG BULANAN - $monthTitle")
        sb.appendLine("Dicetak: $generatedAt | Mode: ${backendMode.label}")
        sb.appendLine("Kode Barcode,Nama Barang,Kategori,Lokasi Rak,Satuan,Stok Awal,Masuk,Keluar,Opname,Stok Akhir")
        for (row in summaries) {
            val safeName = row.item.name.replace(",", " ")
            sb.appendLine(
                "${row.item.barcode},$safeName,${row.item.category},${row.item.rackLocation},${row.item.unit},${row.openingStock},${row.totalIn},${row.totalOut},${row.netAdjustment},${row.closingStock}"
            )
        }
        sb.appendLine()
        sb.appendLine("TOTAL,,,,,${totals.totalOpening},${totals.totalIn},${totals.totalOut},,${totals.totalClosing}")
        return sb.toString()
    }
}
