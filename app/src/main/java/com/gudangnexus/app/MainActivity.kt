package com.gudangnexus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.ui.components.StockMovementDialog
import com.gudangnexus.app.ui.screens.AccountsScreen
import com.gudangnexus.app.ui.screens.DashboardScreen
import com.gudangnexus.app.ui.screens.InventoryScreen
import com.gudangnexus.app.ui.screens.LoginScreen
import com.gudangnexus.app.ui.screens.MonthlyReportScreen
import com.gudangnexus.app.ui.screens.ScanScreen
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
            GudangNexusTheme {
                GudangNexusRoot()
            }
        }
    }
}

@Composable
private fun GudangNexusRoot(vm: MainViewModel = viewModel()) {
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

    var quickManualMoveType by remember { mutableStateOf<MovementType?>(null) }

    LaunchedEffect(feedback?.timestamp) {
        if (feedback != null) {
            delay(3600L)
            vm.clearFeedback()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(CyberColors.ObsidianBg, CyberColors.DeepSurface, CyberColors.ObsidianBg)
                )
            )
    ) {
        if (user == null) {
            LoginScreen(
                backendMode = vm.backendMode,
                isLoading = isLoading,
                onLogin = vm::login
            )
        } else {
            val activeUser = user!!
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                bottomBar = {
                    CyberBottomBar(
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
                            items = items,
                            movements = movements,
                            monthlyTotals = monthlyReport.second,
                            onQuickScanClick = { vm.selectTab(AppTab.SCAN) },
                            onQuickManualIn = { quickManualMoveType = MovementType.IN },
                            onQuickManualOut = { quickManualMoveType = MovementType.OUT },
                            onOpenMonthly = { vm.selectTab(AppTab.MONTHLY) }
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
                            }
                        )

                        AppTab.SCAN -> ScanScreen(
                            autoScanAction = autoScanAction,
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
                            allUsers = users,
                            onCreateAccount = vm::createStaffAccount,
                            onToggleActive = vm::toggleUserActive,
                            onLogout = vm::logout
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
private fun CyberBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        NavigationBar(
            containerColor = CyberColors.GlassCardElevated,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, CyberColors.BorderGlow, RoundedCornerShape(24.dp))
        ) {
            AppTab.entries.forEach { tab ->
                val icon = when (tab) {
                    AppTab.DASHBOARD -> Icons.Rounded.Dashboard
                    AppTab.INVENTORY -> Icons.Rounded.Inventory2
                    AppTab.SCAN -> Icons.Rounded.QrCodeScanner
                    AppTab.MONTHLY -> Icons.Rounded.Assessment
                    AppTab.ACCOUNTS -> Icons.Rounded.ManageAccounts
                }
                NavigationBarItem(
                    selected = selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    icon = { Icon(icon, contentDescription = tab.label) },
                    label = {
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberColors.NeonCyan,
                        selectedTextColor = CyberColors.NeonCyan,
                        indicatorColor = CyberColors.NeonCyanSoft,
                        unselectedIconColor = CyberColors.TextMuted,
                        unselectedTextColor = CyberColors.TextMuted
                    )
                )
            }
        }
    }
}

@Composable
private fun FeedbackToast(banner: FeedbackBanner) {
    val accent = if (banner.isError) CyberColors.CrimsonCoral else CyberColors.NeonEmerald
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CyberColors.DeepSurface.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        shadowElevation = 8.dp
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
