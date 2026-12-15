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
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import com.gudangnexus.app.ui.components.NordicLandscapeCanvas
import com.gudangnexus.app.ui.components.StatusPill
import com.gudangnexus.app.ui.theme.AppThemeMode
import com.gudangnexus.app.ui.theme.CyberColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DashboardScreen(
    user: AppUser,
    backendMode: BackendMode,
    themeMode: AppThemeMode,
    items: List<WarehouseItem>,
    movements: List<StockMovement>,
    monthlyTotals: MonthlyTotals,
    onToggleTheme: () -> Unit,
    onQuickScanClick: () -> Unit,
    onQuickManualIn: () -> Unit,
    onQuickManualOut: () -> Unit,
    onOpenMonthly: () -> Unit,
    onOpenAccounts: () -> Unit = {}
) {
    val totalUnits = items.sumOf { it.currentStock }
    val lowStockItems = items.filter { it.isLowStock || it.isOutOfStock }
    val isLight = CyberColors.IsLight

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header minimalis (seperti mockup referensi atas)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberColors.NeonCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            tint = if (isLight) Color.White else CyberColors.ObsidianBg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GudangNexus",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberColors.TextPrimary
                        )
                        Text(
                            text = if (backendMode == BackendMode.FIREBASE) "Cloud Sync Aktif" else "Mode Demo Lokal",
                            fontSize = 11.sp,
                            color = CyberColors.TextSecondary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Tombol switch tema (Nordic Blush <-> Twilight Dusk)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CyberColors.GlassCard)
                            .border(1.dp, CyberColors.BorderGlow, CircleShape)
                            .clickable(onClick = onToggleTheme),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (themeMode == AppThemeMode.NORDIC_BLUSH) {
                                Icons.Rounded.DarkMode
                            } else {
                                Icons.Rounded.LightMode
                            },
                            contentDescription = "Ganti Tema",
                            tint = CyberColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CyberColors.GlassCard)
                            .border(1.dp, CyberColors.BorderGlow, CircleShape)
                            .clickable(onClick = onOpenAccounts),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Akun & Pengaturan",
                            tint = CyberColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Baris Sun Dial + Sapaan + Badge Slate Teal (terinspirasi Mockup #1)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    NordicSunDialBadge(
                        valueText = "%,d".format(totalUnits),
                        isLight = isLight
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Halo, ${user.fullName}",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Total stok gudang siap dipantau",
                            fontSize = 12.sp,
                            color = CyberColors.TextSecondary
                        )
                    }
                }

                // Badge lingkaran Slate Teal kanan atas (Mockup #1)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (isLight) Color(0xFFB5C7CE) else CyberColors.NeonCyanSoft)
                        .border(1.dp, CyberColors.BorderGlow, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${items.size}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isLight) Color(0xFF1F293D) else CyberColors.TextPrimary
                        )
                        Text(
                            text = "SKU",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLight) Color(0xFF334155) else CyberColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Kartu Ilustrasi Gunung & Pinus Nordic + Tombol Scan Barcode (Mockup #1, #4, #5)
        item {
            val cardShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .then(
                        if (isLight) {
                            Modifier.shadow(
                                elevation = 8.dp,
                                shape = cardShape,
                                ambientColor = Color(0x28A77E6C),
                                spotColor = Color(0x28A77E6C)
                            )
                        } else Modifier
                    )
                    .clip(cardShape)
                    .border(1.dp, CyberColors.BorderGlow, cardShape)
                    .clickable(onClick = onQuickScanClick)
            ) {
                NordicLandscapeCanvas(
                    modifier = Modifier.fillMaxSize(),
                    darkMode = !isLight
                )

                // Label kecil di langit atas kartu
                StatusPill(
                    label = "${monthlyTotals.movementCount} MUTASI BULAN INI",
                    color = if (isLight) Color(0xFF232F46) else Color(0xFFFDE6D2),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                )

                // Konten di atas bukit Ink Navy bagian bawah kartu
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Stok Gudang",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                        Text(
                            text = "%,d Unit".format(totalUnits),
                            style = TextStyle(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = "Ketuk untuk Scan Barcode / Kode",
                            fontSize = 11.sp,
                            color = Color(0xFFFAD8C7)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(2.dp, Color(0xFFF6B092), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = "Scan Barcode",
                            tint = Color(0xFF1F293D),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        // Kartu Pill Putih Minimalis (terinspirasi Mockup #2 & #3)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NordicPillActionCard(
                        title = "Masuk",
                        subtitle = "Tambah manual",
                        icon = Icons.Rounded.Add,
                        circleBg = if (isLight) Color(0xFF232F46) else CyberColors.NeonEmerald,
                        iconTint = if (isLight) Color.White else CyberColors.ObsidianBg,
                        onClick = onQuickManualIn,
                        modifier = Modifier.weight(1f)
                    )
                    NordicPillActionCard(
                        title = "Keluar",
                        subtitle = "Catat keluar",
                        icon = Icons.Rounded.Remove,
                        circleBg = if (isLight) Color(0xFFE3826B) else CyberColors.CrimsonCoral,
                        iconTint = Color.White,
                        onClick = onQuickManualOut,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NordicPillActionCard(
                        title = "Scan Kode",
                        subtitle = "Auto +1 / -1",
                        icon = Icons.Rounded.QrCodeScanner,
                        circleBg = if (isLight) Color(0xFF95B2BD) else CyberColors.NeonCyan,
                        iconTint = Color(0xFF1F293D),
                        onClick = onQuickScanClick,
                        modifier = Modifier.weight(1f)
                    )
                    NordicPillActionCard(
                        title = "Opname",
                        subtitle = "Rekap bulanan",
                        icon = Icons.AutoMirrored.Rounded.FactCheck,
                        circleBg = if (isLight) Color(0xFFF7C9B6) else CyberColors.CyberAmber,
                        iconTint = Color(0xFF1F293D),
                        onClick = onOpenMonthly,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Ringkasan Perhitungan Bulanan (Mockup #2 style card)
        item {
            GlassCard(glowColor = CyberColors.ElectricViolet, onClick = onOpenMonthly) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ringkasan Bulanan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.TextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Detail",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CyberColors.TextSecondary
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = CyberColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniMetric("Awal", "${monthlyTotals.totalOpening}", CyberColors.TextSecondary)
                    MiniMetric("Masuk", "+${monthlyTotals.totalIn}", CyberColors.NeonEmerald)
                    MiniMetric("Keluar", "-${monthlyTotals.totalOut}", CyberColors.CrimsonCoral)
                    MiniMetric("Akhir", "${monthlyTotals.totalClosing}", CyberColors.NeonCyan)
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
                            text = "Stok Menipis (${lowStockItems.size} Barang)",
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
                    text = "Aktivitas Keluar Masuk",
                    fontSize = 16.sp,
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
private fun NordicSunDialBadge(
    valueText: String,
    isLight: Boolean
) {
    val bgColor = if (isLight) Color.White else CyberColors.GlassCardElevated
    val sunColor = if (isLight) Color(0xFFF6C29F) else Color(0xFFF9C89B)
    val dotColor = if (isLight) Color(0xFFE09F7D) else Color(0xFFC4B5FD)

    Box(
        modifier = Modifier
            .size(78.dp)
            .then(
                if (isLight) {
                    Modifier.shadow(6.dp, CircleShape, ambientColor = Color(0x22B48A78))
                } else Modifier
            )
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, CyberColors.BorderGlow, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = sunColor.copy(alpha = 0.48f),
                radius = size.minDimension * 0.30f,
                center = c
            )
            // Titik-titik melingkar di bagian atas seperti dial di referensi #1
            for (deg in -150..-30 step 24) {
                val rad = Math.toRadians(deg.toDouble())
                val r = size.minDimension * 0.40f
                drawCircle(
                    color = dotColor,
                    radius = 3.2f,
                    center = Offset(
                        x = c.x + (r * cos(rad)).toFloat(),
                        y = c.y + (r * sin(rad)).toFloat()
                    )
                )
            }
        }
        Text(
            text = valueText,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberColors.TextPrimary,
                fontFeatureSettings = "tnum"
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NordicPillActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    circleBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(circleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = CyberColors.TextSecondary
                )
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
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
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
                            tint = CyberColors.ElectricViolet,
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
