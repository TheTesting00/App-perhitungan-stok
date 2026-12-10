package com.gudangnexus.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.model.AppUser
import com.gudangnexus.app.model.BackendMode
import com.gudangnexus.app.model.MonthlyTotals
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.StockMovement
import com.gudangnexus.app.model.WarehouseItem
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
    onOpenMonthly: () -> Unit,
    onOpenAccounts: () -> Unit = {}
) {
    val totalUnits = items.sumOf { it.currentStock }
    val lowStockItems = items.filter { it.isLowStock || it.isOutOfStock }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Brand Header + Settings Circle (seperti header Dusk)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = Color(0xFFE9D5FF),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GudangNexus",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(
                        label = if (backendMode == BackendMode.FIREBASE) "CLOUD" else "LOKAL",
                        color = if (backendMode == BackendMode.FIREBASE) CyberColors.NeonEmerald else CyberColors.NeonCyan,
                        showDot = true
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .clickable(onClick = onOpenAccounts),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Pengaturan Akun",
                        tint = CyberColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Greeting Hero
        item {
            Text(
                text = "Halo, ${user.fullName}\nStok Terkendali ✨",
                fontSize = 27.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                color = CyberColors.TextPrimary
            )
        }

        // Centerpiece Luminous Orb (Total Stok + Quick Scan Button)
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                WarehouseHeroOrb(
                    totalUnits = totalUnits,
                    skuCount = items.size,
                    onScanClick = onQuickScanClick
                )
            }
        }

        // 4 Quick Action Glass Tiles (seperti Rain | Ocean | Forest | Stories)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickDockTile(
                    icon = Icons.Rounded.AddCircleOutline,
                    label = "Masuk",
                    iconTint = CyberColors.NeonCyan,
                    onClick = onQuickManualIn,
                    modifier = Modifier.weight(1f)
                )
                QuickDockTile(
                    icon = Icons.Rounded.RemoveCircleOutline,
                    label = "Keluar",
                    iconTint = CyberColors.SkyMist,
                    onClick = onQuickManualOut,
                    modifier = Modifier.weight(1f)
                )
                QuickDockTile(
                    icon = Icons.Rounded.QrCodeScanner,
                    label = "Scan",
                    iconTint = CyberColors.NeonEmerald,
                    onClick = onQuickScanClick,
                    modifier = Modifier.weight(1f)
                )
                QuickDockTile(
                    icon = Icons.Rounded.FactCheck,
                    label = "Opname",
                    iconTint = CyberColors.CyberAmber,
                    onClick = onOpenMonthly,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Illustrated Monthly Summary Cards (seperti Sleep Stories)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rekap Bulan Ini",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.TextPrimary
                    )
                    Text(
                        text = "Lihat semua →",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberColors.TextSecondary,
                        modifier = Modifier.clickable(onClick = onOpenMonthly)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TwilightSummaryCard(
                        title = "Barang Masuk\n& Stok Awal",
                        metric = "+${monthlyTotals.totalIn} unit • Awal ${monthlyTotals.totalOpening}",
                        topColor = Color(0xFF9D7DF5),
                        bottomColor = Color(0xFF281C59),
                        moonColor = Color(0xFFFDE6D2),
                        onClick = onOpenMonthly,
                        modifier = Modifier.weight(1f)
                    )
                    TwilightSummaryCard(
                        title = "Barang Keluar\n& Sisa Akhir",
                        metric = "-${monthlyTotals.totalOut} unit • Sisa ${monthlyTotals.totalClosing}",
                        topColor = Color(0xFF6A7BE8),
                        bottomColor = Color(0xFF1A194D),
                        moonColor = Color(0xFFC4B5FD),
                        onClick = onOpenMonthly,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (lowStockItems.isNotEmpty()) {
            item {
                GlassCard(glowColor = CyberColors.CyberAmber) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = CyberColors.CyberAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Peringatan Stok Menipis (${lowStockItems.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberColors.CyberAmber
                        )
                    }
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
                    text = "Aktivitas Terbaru",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.TextPrimary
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
            items(movements.take(10), key = { it.id }) { mov ->
                MovementRowCard(mov)
            }
        }
    }
}

@Composable
private fun WarehouseHeroOrb(
    totalUnits: Int,
    skuCount: Int,
    onScanClick: () -> Unit
) {
    Box(
        modifier = Modifier.size(238.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer luminous atmospheric halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x66C4B5FD),
                        Color(0x33F9C89B),
                        Color.Transparent
                    ),
                    radius = size.minDimension * 0.56f
                ),
                radius = size.minDimension * 0.56f
            )
        }

        // Main spherical glass orb with dusk hill silhouette
        Box(
            modifier = Modifier
                .size(214.dp)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFDE6D2).copy(alpha = 0.85f),
                            Color(0xFFB6A6FF).copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.25f)
                        )
                    ),
                    shape = CircleShape
                )
                .clickable(onClick = onScanClick),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Warm peach-to-lavender sky gradient inside the orb
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFCD9B8),
                            Color(0xFFB5A4FA),
                            Color(0xFF6B5CE7),
                            Color(0xFF392B85)
                        ),
                        start = Offset(w * 0.15f, 0f),
                        end = Offset(w * 0.85f, h)
                    )
                )

                // Back misty ridge silhouette
                val backHill = Path().apply {
                    moveTo(0f, h * 0.68f)
                    cubicTo(w * 0.25f, h * 0.54f, w * 0.48f, h * 0.72f, w * 0.75f, h * 0.58f)
                    lineTo(w, h * 0.66f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(backHill, color = Color(0xFF3B2E86).copy(alpha = 0.55f))

                // Foreground ridge silhouette
                val frontHill = Path().apply {
                    moveTo(0f, h * 0.78f)
                    cubicTo(w * 0.30f, h * 0.66f, w * 0.65f, h * 0.84f, w, h * 0.72f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(frontHill, color = Color(0xFF261D63).copy(alpha = 0.78f))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Total Stok Gudang",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.90f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "%,d Unit".format(totalUnits),
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFeatureSettings = "tnum"
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$skuCount jenis barang",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Frosted circular CTA button inside orb (seperti tombol Play di referensi)
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.38f),
                                    Color(0xFF8B5CF6).copy(alpha = 0.55f)
                                )
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = "Scan Barcode",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDockTile(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CyberColors.GlassCard)
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = CyberColors.TextPrimary
        )
    }
}

@Composable
private fun TwilightSummaryCard(
    title: String,
    metric: String,
    topColor: Color,
    bottomColor: Color,
    moonColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(128.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(listOf(topColor, bottomColor))
            )
            // Soft glowing moon
            drawCircle(
                color = moonColor.copy(alpha = 0.85f),
                radius = w * 0.085f,
                center = Offset(w * 0.78f, h * 0.26f)
            )
            // Layered misty mountains
            val hill1 = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.35f, h * 0.45f, w * 0.65f, h * 0.70f, w, h * 0.52f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hill1, color = bottomColor.copy(alpha = 0.55f))

            val hill2 = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.30f, h * 0.65f, w * 0.70f, h * 0.85f, w, h * 0.70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hill2, color = Color(0xFF141036).copy(alpha = 0.82f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Inventory2,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = metric,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.90f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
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
                    .background(accent.copy(alpha = 0.16f)),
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
