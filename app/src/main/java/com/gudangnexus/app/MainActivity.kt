package com.gudangnexus.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.ui.components.CosmicTwilightBackground
import com.gudangnexus.app.ui.components.NeonLoadingOverlay
import com.gudangnexus.app.ui.components.StockMovementDialog
import com.gudangnexus.app.ui.screens.AccountsScreen
import com.gudangnexus.app.ui.screens.DashboardScreen
import com.gudangnexus.app.ui.screens.InventoryScreen
import com.gudangnexus.app.ui.screens.LoginScreen
import com.gudangnexus.app.ui.screens.MonthlyReportScreen
import com.gudangnexus.app.ui.screens.ScanScreen
import com.gudangnexus.app.ui.theme.AppThemeMode
import com.gudangnexus.app.ui.theme.CyberColors
import com.gudangnexus.app.ui.theme.GudangNexusTheme
import com.gudangnexus.app.viewmodel.AppTab
import com.gudangnexus.app.viewmodel.FeedbackBanner
import com.gudangnexus.app.viewmodel.MainViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GudangNexusAppEntry()
        }
    }
}

@Composable
private fun GudangNexusAppEntry(vm: MainViewModel = viewModel()) {
    val themeMode by vm.themeMode.collectAsState()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            val isLight = themeMode == AppThemeMode.NORDIC_BLUSH
            controller.isAppearanceLightStatusBars = isLight
            controller.isAppearanceLightNavigationBars = isLight
        }
    }

    GudangNexusTheme(themeMode = themeMode) {
        GudangNexusRoot(vm = vm, themeMode = themeMode)
    }
}

@Composable
private fun GudangNexusRoot(vm: MainViewModel, themeMode: AppThemeMode) {
    val user by vm.currentUser.collectAsState()
    val items by vm.items.collectAsState()
    val filteredItems by vm.filteredItems.collectAsState()
    val movements by vm.movements.collectAsState()
    val users by vm.users.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val selectedTab by vm.selectedTab.collectAsState()
    val feedback by vm.feedback.collectAsState()
    val searchQuery by vm.searchQuery.collectAsState()
    val selectedCategory by vm.selectedCategory.collectAsState()
    val autoScanAction by vm.autoScanAction.collectAsState()
    val reportYear by vm.reportYear.collectAsState()
    val reportMonth by vm.reportMonth.collectAsState()
    val monthlyReport by vm.monthlyReport.collectAsState()

    val context = LocalContext.current
    var quickManualMoveType by remember { mutableStateOf<MovementType?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }
    var isStartupLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1150L)
        isStartupLoading = false
    }

    LaunchedEffect(feedback?.timestamp) {
        if (feedback != null) {
            delay(3600L)
            vm.clearFeedback()
        }
    }

    BackHandler {
        if (user != null && selectedTab != AppTab.DASHBOARD) {
            vm.selectTab(AppTab.DASHBOARD)
        } else {
            showExitDialog = true
        }
    }

    CosmicTwilightBackground {
        if (user == null) {
            LoginScreen(
                backendMode = vm.backendMode,
                themeMode = themeMode,
                isLoading = isLoading,
                onToggleTheme = vm::toggleThemeMode,
                onLogin = vm::login,
                onExitApp = { showExitDialog = true }
            )
        } else {
            val activeUser = user!!
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    AdaptiveBottomBar(
                        selectedTab = selectedTab,
                        onSelectTab = vm::selectTab
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        AppTab.DASHBOARD -> DashboardScreen(
                            user = activeUser,
                            backendMode = vm.backendMode,
                            themeMode = themeMode,
                            items = items,
                            movements = movements,
                            monthlyTotals = monthlyReport.second,
                            onToggleTheme = vm::toggleThemeMode,
                            onQuickScanClick = { vm.selectTab(AppTab.SCAN) },
                            onQuickManualIn = { quickManualMoveType = MovementType.IN },
                            onQuickManualOut = { quickManualMoveType = MovementType.OUT },
                            onOpenMonthly = { vm.selectTab(AppTab.MONTHLY) },
                            onOpenInventory = { vm.selectTab(AppTab.INVENTORY) },
                            onOpenAccounts = { vm.selectTab(AppTab.ACCOUNTS) },
                            onExitApp = { showExitDialog = true }
                        )

                        AppTab.INVENTORY -> InventoryScreen(
                            allItems = items,
                            filteredItems = filteredItems,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            onSearchChange = vm::setSearchQuery,
                            onCategoryChange = vm::setSelectedCategory,
                            onSaveItem = { code, name, cat, unit, initStock, minStock, rack ->
                                vm.upsertItem(code, name, cat, unit, initStock, minStock, rack)
                            },
                            onRecordMovement = { code, type, qty, note ->
                                vm.recordMovement(code, type, qty, note, isAutomatic = false)
                            },
                            onDeleteItem = { code ->
                                vm.deleteItem(code)
                            }
                        )

                        AppTab.SCAN -> ScanScreen(
                            autoScanAction = autoScanAction,
                            existingCategories = items.map { it.category },
                            onChangeAutoScanAction = vm::setAutoScanAction,
                            findItemByBarcode = vm::findItemByBarcode,
                            onRecordMovement = { code, type, qty, note, isAuto ->
                                vm.recordMovement(code, type, qty, note, isAuto)
                            },
                            onSaveNewItem = { code, name, cat, unit, initStock, minStock, rack ->
                                vm.upsertItem(code, name, cat, unit, initStock, minStock, rack)
                            }
                        )

                        AppTab.MONTHLY -> MonthlyReportScreen(
                            year = reportYear,
                            monthZeroBased = reportMonth,
                            summaries = monthlyReport.first,
                            totals = monthlyReport.second,
                            onShiftMonth = vm::shiftReportMonth,
                            onBuildCsv = vm::buildMonthlyCsvExport,
                            onSubmitOpname = { barcode, physicalCount, note ->
                                vm.recordMovement(
                                    barcode = barcode,
                                    type = MovementType.ADJUST,
                                    quantityOrTargetStock = physicalCount,
                                    note = note,
                                    isAutomatic = false
                                )
                            }
                        )

                        AppTab.ACCOUNTS -> AccountsScreen(
                            currentUser = activeUser,
                            backendMode = vm.backendMode,
                            themeMode = themeMode,
                            allUsers = users,
                            onSelectTheme = vm::setThemeMode,
                            onCreateAccount = vm::createStaffAccount,
                            onToggleActive = vm::toggleUserActive,
                            onLogout = vm::logout,
                            onExitApp = { showExitDialog = true }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = feedback != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            feedback?.let { banner ->
                FeedbackToast(banner)
            }
        }

        NeonLoadingOverlay(
            visible = isStartupLoading || isLoading,
            label = if (isStartupLoading) "Menyiapkan Gudang..." else "Memproses Data..."
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = CyberColors.DeepSurface,
            title = {
                Text(
                    text = "Keluar dari HitStok?",
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Data stok gudang tetap tersimpan aman. Anda yakin ingin menutup aplikasi sekarang?",
                    fontSize = 13.sp,
                    color = CyberColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        (context as? Activity)?.finishAndRemoveTask()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.CrimsonCoral,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Batal", color = CyberColors.TextSecondary)
                }
            }
        )
    }

    quickManualMoveType?.let { type ->
        StockMovementDialog(
            items = items,
            initialType = type,
            onDismiss = { quickManualMoveType = null },
            onSubmit = { barcode, mType, qty, note ->
                vm.recordMovement(barcode, mType, qty, note, isAutomatic = false)
                quickManualMoveType = null
            }
        )
    }
}

@Composable
private fun AdaptiveBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val isLight = CyberColors.IsLight
    val shape = RoundedCornerShape(32.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isLight) {
                        Modifier.shadow(10.dp, shape, ambientColor = Color(0x28B48A78))
                    } else Modifier
                )
                .clip(shape)
                .background(
                    if (isLight) {
                        Brush.horizontalGradient(listOf(Color.White, Color(0xFFFFFAF7)))
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xD9241C54),
                                Color(0xE62B2263),
                                Color(0xD9241C54)
                            )
                        )
                    }
                )
                .border(
                    1.dp,
                    if (isLight) CyberColors.BorderGlow else Color.White.copy(alpha = 0.16f),
                    shape
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val icon = when (tab) {
                    AppTab.DASHBOARD -> Icons.Rounded.Home
                    AppTab.INVENTORY -> Icons.Rounded.Inventory2
                    AppTab.SCAN -> Icons.Rounded.QrCodeScanner
                    AppTab.MONTHLY -> Icons.Rounded.Assessment
                    AppTab.ACCOUNTS -> Icons.Rounded.Person
                }
                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelectTab(tab) }
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected) {
                                    if (isLight) {
                                        Modifier.background(Color(0xFFFCE4DA))
                                    } else {
                                        Modifier.background(
                                            Brush.radialGradient(
                                                listOf(
                                                    Color(0xFFA78BFA).copy(alpha = 0.72f),
                                                    Color(0xFF7C5CFF).copy(alpha = 0.35f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                    }
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = when {
                                isSelected && isLight -> Color(0xFF1F293D)
                                isSelected -> Color.White
                                else -> CyberColors.TextMuted
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) CyberColors.TextPrimary else CyberColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedbackToast(banner: FeedbackBanner) {
    val accent = if (banner.isError) CyberColors.CrimsonCoral else CyberColors.NeonEmerald
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (CyberColors.IsLight) Color.White else CyberColors.DeepVioletSurface.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (banner.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = banner.message,
                color = CyberColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
