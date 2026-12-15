package com.gudangnexus.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.model.MonthlyItemSummary
import com.gudangnexus.app.model.MonthlyTotals
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.ui.components.CyberTextField
import com.gudangnexus.app.ui.components.GlassCard
import com.gudangnexus.app.ui.theme.CyberColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MonthlyReportScreen(
    year: Int,
    monthZeroBased: Int,
    summaries: List<MonthlyItemSummary>,
    totals: MonthlyTotals,
    onShiftMonth: (Int) -> Unit,
    onBuildCsv: () -> String,
    onSubmitOpname: (barcode: String, physicalCount: Int, note: String) -> Unit
) {
    val context = LocalContext.current
    var opnameTarget by remember { mutableStateOf<MonthlyItemSummary?>(null) }

    val monthTitle = remember(year, monthZeroBased) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
        }
        SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(cal.time)
            .replaceFirstChar { it.uppercase() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rekap Bulanan & Opname",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberColors.TextPrimary
                    )
                    Text(
                        text = "Otomatis hitung stok awal, keluar-masuk, & sisa akhir tiap bulan.",
                        fontSize = 12.sp,
                        color = CyberColors.TextSecondary
                    )
                }
                Button(
                    onClick = {
                        val csv = onBuildCsv()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Rekap Stok Gudang - $monthTitle")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(intent, "Bagikan Laporan Bulanan"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.NeonEmeraldSoft,
                        contentColor = CyberColors.NeonEmerald
                    )
                ) {
                    Icon(Icons.Rounded.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ekspor", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            GlassCard(glowColor = CyberColors.NeonCyan, contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onShiftMonth(-1) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Bulan Lalu", tint = CyberColors.NeonCyan)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = monthTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberColors.TextPrimary
                        )
                        Text(
                            text = "${totals.movementCount} transaksi tercatat bulan ini",
                            fontSize = 11.sp,
                            color = CyberColors.TextSecondary
                        )
                    }
                    IconButton(onClick = { onShiftMonth(1) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Bulan Berikutnya", tint = CyberColors.NeonCyan)
                    }
                }
            }
        }

        item {
            GlassCard(glowColor = CyberColors.ElectricViolet) {
                Text(
                    text = "Total Akumulasi Seluruh Gudang",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryColumn("Stok Awal", totals.totalOpening.toString(), CyberColors.TextSecondary)
                    SummaryColumn("Total Masuk", "+${totals.totalIn}", CyberColors.NeonEmerald)
                    SummaryColumn("Total Keluar", "-${totals.totalOut}", CyberColors.CrimsonCoral)
                    SummaryColumn("Stok Akhir", totals.totalClosing.toString(), CyberColors.NeonCyan)
                }
            }
        }

        if (summaries.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "Belum ada barang di gudang.",
                        color = CyberColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(summaries, key = { it.item.id }) { row ->
                GlassCard(glowColor = CyberColors.BorderSubtle, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.item.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberColors.TextPrimary
                            )
                            Text(
                                text = "${row.item.barcode} • ${row.item.rackLocation}",
                                fontSize = 11.sp,
                                color = CyberColors.TextMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${row.closingStock} ${row.item.unit}",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberColors.NeonCyan,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            Text("Stok Akhir", fontSize = 10.sp, color = CyberColors.TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Awal: ${row.openingStock}", fontSize = 12.sp, color = CyberColors.TextSecondary)
                        Text("Masuk: +${row.totalIn}", fontSize = 12.sp, color = CyberColors.NeonEmerald)
                        Text("Keluar: -${row.totalOut}", fontSize = 12.sp, color = CyberColors.CrimsonCoral)
                        Text(
                            "Opname: ${if (row.netAdjustment >= 0) "+${row.netAdjustment}" else "${row.netAdjustment}"}",
                            fontSize = 12.sp,
                            color = CyberColors.CyberAmber
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { opnameTarget = row },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberColors.CyberAmberSoft,
                            contentColor = CyberColors.CyberAmber
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Input Jumlah Fisik (Stock Opname)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    opnameTarget?.let { target ->
        OpnameDialog(
            summary = target,
            onDismiss = { opnameTarget = null },
            onSave = { physicalCount, note ->
                onSubmitOpname(target.item.barcode, physicalCount, note)
                opnameTarget = null
            }
        )
    }
}

@Composable
private fun SummaryColumn(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, fontSize = 11.sp, color = CyberColors.TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TextStyle(
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
private fun OpnameDialog(
    summary: MonthlyItemSummary,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    var countText by remember { mutableStateOf(summary.item.currentStock.toString()) }
    var note by remember { mutableStateOf("Stock opname fisik gudang") }
    val physical = countText.toIntOrNull() ?: summary.item.currentStock
    val diff = physical - summary.item.currentStock

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberColors.DeepSurface,
        title = {
            Text("Input Stok Fisik Gudang", fontWeight = FontWeight.Bold, color = CyberColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${summary.item.name} (${summary.item.barcode})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CyberColors.NeonCyan
                )
                Text(
                    text = "Stok di sistem saat ini: ${summary.item.currentStock} ${summary.item.unit}",
                    fontSize = 12.sp,
                    color = CyberColors.TextSecondary
                )
                CyberTextField(
                    value = countText,
                    onValueChange = { countText = it.filter(Char::isDigit) },
                    label = "Jumlah Stok Nyata di Gudang (${summary.item.unit})",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text(
                    text = "Selisih penyesuaian: ${if (diff >= 0) "+$diff" else "$diff"} ${summary.item.unit}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        diff > 0 -> CyberColors.NeonEmerald
                        diff < 0 -> CyberColors.CrimsonCoral
                        else -> CyberColors.TextSecondary
                    }
                )
                CyberTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Catatan Opname"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(physical, note) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.CyberAmber,
                    contentColor = if (CyberColors.IsLight) androidx.compose.ui.graphics.Color.White else CyberColors.ObsidianBg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Sesuaikan Stok", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = CyberColors.TextSecondary)
            }
        }
    )
}
