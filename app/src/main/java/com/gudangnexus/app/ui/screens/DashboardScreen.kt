package com.gudangnexus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.model.AppUser
import com.gudangnexus.app.model.BackendMode
import com.gudangnexus.app.model.MonthlyTotals
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.StockMovement
import com.gudangnexus.app.model.WarehouseItem
import com.gudangnexus.app.ui.components.CyberStatTile
import com.gudangnexus.app.ui.components.GlassCard
import com.gudangnexus.app.ui.components.StatusPill
import com.gudangnexus.app.ui.theme.CyberColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    user: AppUser,
    backendMode: BackendMode,
    items: List<WarehouseItem>,
    movements: List<StockMovement>,
    monthlyTotals: MonthlyTotals,
    onQuickScanClick: () -> Unit,
    onQuickManualIn: () -> Unit,
    onQuickManualOut: () -> Unit,
    onOpenMonthly: () -> Unit
) {
    val totalUnits = items.sumOf { it.currentStock }
    val lowStockItems = items.filter { it.isLowStock || it.isOutOfStock }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${user.fullName}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberColors.TextPrimary
                    )
                    Text(
                        text = "${user.role.label} • ${user.email}",
                        fontSize = 12.sp,
                        color = CyberColors.TextSecondary
                    )
                }
                StatusPill(
                    label = if (backendMode == BackendMode.FIREBASE) "CLOUD SYNC" else "DEMO LOKAL",
                    color = if (backendMode == BackendMode.FIREBASE) CyberColors.NeonEmerald else CyberColors.NeonCyan,
                    showDot = true
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CyberStatTile(
                    title = "Total Unit Gudang",
                    value = "%,d".format(totalUnits),
                    subtitle = "${items.size} jenis barang (SKU)",
                    icon = Icons.Rounded.Inventory,
                    accent = CyberColors.NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                CyberStatTile(
                    title = "Stok Menipis",
                    value = "${lowStockItems.size}",
                    subtitle = if (lowStockItems.isEmpty()) "Semua stok aman" else "Perlu restock segera",
                    icon = Icons.Rounded.WarningAmber,
                    accent = if (lowStockItems.isEmpty()) CyberColors.NeonEmerald else CyberColors.CyberAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            GlassCard(glowColor = CyberColors.ElectricViolet, onClick = onOpenMonthly) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = CyberColors.ElectricViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ringkasan Perhitungan Bulan Ini",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CyberColors.TextPrimary
                        )
                    }
                    Text(
                        text = "Detail →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.NeonCyan
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniMetric("Stok Awal", "${monthlyTotals.totalOpening}", CyberColors.TextSecondary)
                    MiniMetric("Masuk", "+${monthlyTotals.totalIn}", CyberColors.NeonEmerald)
                    MiniMetric("Keluar", "-${monthlyTotals.totalOut}", CyberColors.CrimsonCoral)
                    MiniMetric("Stok Akhir", "${monthlyTotals.totalClosing}", CyberColors.NeonCyan)
                }
            }
        }

        item {
            Text(
                text = "Aksi Cepat Gudang",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CyberColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onQuickScanClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.NeonCyan,
                    contentColor = CyberColors.ObsidianBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SCAN BARCODE / INPUT KODE OTOMATIS",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onQuickManualIn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.NeonEmeraldSoft,
                        contentColor = CyberColors.NeonEmerald
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Masuk Manual", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Button(
                    onClick = onQuickManualOut,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.CrimsonCoralSoft,
                        contentColor = CyberColors.CrimsonCoral
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.RemoveCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Keluar Manual", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        if (lowStockItems.isNotEmpty()) {
            item {
                GlassCard(glowColor = CyberColors.CyberAmber) {
                    Text(
                        text = "Peringatan Stok Menipis / Habis",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.CyberAmber
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    lowStockItems.take(4).forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.name} (${item.rackLocation})",
                                fontSize = 13.sp,
                                color = CyberColors.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${item.currentStock} / min ${item.minStock} ${item.unit}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isOutOfStock) CyberColors.CrimsonCoral else CyberColors.CyberAmber
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aktivitas Keluar Masuk Terbaru",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.TextSecondary
                )
                Text(
                    text = "${movements.size} catatan",
                    fontSize = 12.sp,
                    color = CyberColors.TextMuted
                )
            }
        }

        if (movements.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "Belum ada catatan keluar masuk barang.",
                        color = CyberColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(movements.take(12), key = { it.id }) { mov ->
                MovementRowCard(mov)
            }
        }
    }
}

@Composable
private fun MiniMetric(label: String, value: String, color: Color) {
    Column {
        Text(label, fontSize = 11.sp, color = CyberColors.TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
fun MovementRowCard(mov: StockMovement) {
    val accent = when (mov.type) {
        MovementType.IN -> CyberColors.NeonEmerald
        MovementType.OUT -> CyberColors.CrimsonCoral
        MovementType.ADJUST -> CyberColors.CyberAmber
    }
    val icon = when (mov.type) {
        MovementType.IN -> Icons.Rounded.ArrowDownward
        MovementType.OUT -> Icons.Rounded.ArrowUpward
        MovementType.ADJUST -> Icons.Rounded.Tune
    }
    val qtySign = when (mov.type) {
        MovementType.IN -> "+${mov.quantity}"
        MovementType.OUT -> "-${mov.quantity}"
        MovementType.ADJUST -> "=${mov.stockAfter}"
    }
    val timeText = SimpleDateFormat("dd MMM HH:mm", Locale("id", "ID")).format(Date(mov.timestamp))

    GlassCard(glowColor = accent, contentPadding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mov.itemName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.TextPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (mov.isAutomatic) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.AutoMode,
                            contentDescription = "Otomatis",
                            tint = CyberColors.NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "${mov.note} • ${mov.userName}",
                    fontSize = 11.sp,
                    color = CyberColors.TextSecondary
                )
                Text(
                    text = "${mov.barcode} • $timeText",
                    fontSize = 11.sp,
                    color = CyberColors.TextMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = qtySign,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        fontFeatureSettings = "tnum"
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SyncAlt,
                        contentDescription = null,
                        tint = CyberColors.TextMuted,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${mov.stockBefore}→${mov.stockAfter}",
                        fontSize = 11.sp,
                        color = CyberColors.TextSecondary
                    )
                }
            }
        }
    }
}
