package com.gudangnexus.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.WarehouseItem
import com.gudangnexus.app.ui.theme.CyberColors

@Composable
fun ItemEditorDialog(
    initialBarcode: String = "",
    existingItem: WarehouseItem? = null,
    onDismiss: () -> Unit,
    onSave: (
        barcode: String,
        name: String,
        category: String,
        unit: String,
        initialStock: Int,
        minStock: Int,
        rackLocation: String
    ) -> Unit
) {
    var barcode by remember { mutableStateOf(existingItem?.barcode ?: initialBarcode) }
    var name by remember { mutableStateOf(existingItem?.name ?: "") }
    var category by remember { mutableStateOf(existingItem?.category ?: "Umum") }
    var unit by remember { mutableStateOf(existingItem?.unit ?: "pcs") }
    var initialStock by remember { mutableStateOf((existingItem?.currentStock ?: 0).toString()) }
    var minStock by remember { mutableStateOf((existingItem?.minStock ?: 10).toString()) }
    var rackLocation by remember { mutableStateOf(existingItem?.rackLocation ?: "Rak A-01") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberColors.DeepSurface,
        title = {
            Text(
                text = if (existingItem == null) "Tambah Barang Baru" else "Edit Detail Barang",
                fontWeight = FontWeight.Bold,
                color = CyberColors.TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CyberTextField(
                    value = barcode,
                    onValueChange = { if (existingItem == null) barcode = it },
                    label = "Kode Barang / Barcode",
                    placeholder = "Scan atau ketik kode unik",
                    leadingIcon = Icons.Rounded.QrCode
                )
                CyberTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nama Barang",
                    placeholder = "contoh: Kardus Packing 40x40",
                    leadingIcon = Icons.Rounded.Inventory2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CyberTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = "Kategori",
                        leadingIcon = Icons.Rounded.Category,
                        modifier = Modifier.weight(1f)
                    )
                    CyberTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = "Satuan",
                        placeholder = "pcs/box/kg",
                        modifier = Modifier.weight(0.85f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (existingItem == null) {
                        CyberTextField(
                            value = initialStock,
                            onValueChange = { initialStock = it.filter(Char::isDigit) },
                            label = "Stok Awal Gudang",
                            leadingIcon = Icons.Rounded.Numbers,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    CyberTextField(
                        value = minStock,
                        onValueChange = { minStock = it.filter(Char::isDigit) },
                        label = "Batas Min. Stok",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                CyberTextField(
                    value = rackLocation,
                    onValueChange = { rackLocation = it },
                    label = "Lokasi Rak Gudang",
                    leadingIcon = Icons.Rounded.LocationOn
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        barcode.trim(),
                        name.trim(),
                        category.trim(),
                        unit.trim(),
                        initialStock.toIntOrNull() ?: 0,
                        minStock.toIntOrNull() ?: 0,
                        rackLocation.trim()
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.NeonCyan,
                    contentColor = CyberColors.ObsidianBg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan Barang", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = CyberColors.TextSecondary)
            }
        }
    )
}

@Composable
fun StockMovementDialog(
    items: List<WarehouseItem>,
    initialItem: WarehouseItem? = null,
    initialType: MovementType = MovementType.IN,
    onDismiss: () -> Unit,
    onSubmit: (barcode: String, type: MovementType, quantity: Int, note: String) -> Unit
) {
    var selectedItem by remember { mutableStateOf(initialItem ?: items.firstOrNull()) }
    var type by remember { mutableStateOf(initialType) }
    var quantityText by remember {
        mutableStateOf(
            if (initialType == MovementType.ADJUST && initialItem != null) {
                initialItem.currentStock.toString()
            } else {
                "1"
            }
        )
    }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberColors.DeepSurface,
        title = {
            Text(
                text = "Catat Mutasi Stok Gudang",
                fontWeight = FontWeight.Bold,
                color = CyberColors.TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (items.isEmpty()) {
                    Text(
                        text = "Belum ada barang di gudang. Tambahkan barang terlebih dahulu.",
                        color = CyberColors.CyberAmber,
                        fontSize = 13.sp
                    )
                } else {
                    Text(
                        text = "Pilih Jenis Transaksi:",
                        fontSize = 12.sp,
                        color = CyberColors.TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MovementType.entries.forEach { mType ->
                            val chipColor = when (mType) {
                                MovementType.IN -> CyberColors.NeonEmerald
                                MovementType.OUT -> CyberColors.CrimsonCoral
                                MovementType.ADJUST -> CyberColors.CyberAmber
                            }
                            FilterChip(
                                selected = type == mType,
                                onClick = {
                                    type = mType
                                    if (mType == MovementType.ADJUST && selectedItem != null) {
                                        quantityText = selectedItem!!.currentStock.toString()
                                    }
                                },
                                label = { Text(mType.shortTag, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor.copy(alpha = 0.2f),
                                    selectedLabelColor = chipColor
                                )
                            )
                        }
                    }

                    if (initialItem == null) {
                        Text(
                            text = "Pilih Barang:",
                            fontSize = 12.sp,
                            color = CyberColors.TextSecondary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items.take(6).forEach { item ->
                                val isSelected = selectedItem?.id == item.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedItem = item
                                        if (type == MovementType.ADJUST) {
                                            quantityText = item.currentStock.toString()
                                        }
                                    },
                                    label = {
                                        Text(
                                            "${item.name} (Stok: ${item.currentStock} ${item.unit})",
                                            fontSize = 12.sp
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberColors.NeonCyanSoft,
                                        selectedLabelColor = CyberColors.NeonCyan
                                    )
                                )
                            }
                        }
                    } else {
                        GlassCard(glowColor = CyberColors.NeonCyan, contentPadding = 12.dp) {
                            Text(
                                text = initialItem.name,
                                fontWeight = FontWeight.Bold,
                                color = CyberColors.TextPrimary,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Kode: ${initialItem.barcode} • Stok Saat Ini: ${initialItem.currentStock} ${initialItem.unit}",
                                color = CyberColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    CyberTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it.filter(Char::isDigit) },
                        label = if (type == MovementType.ADJUST) {
                            "Jumlah Stok Fisik di Gudang (${selectedItem?.unit ?: "pcs"})"
                        } else {
                            "Jumlah ${type.label} (${selectedItem?.unit ?: "pcs"})"
                        },
                        leadingIcon = Icons.Rounded.Numbers,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 5, 10, 25).forEach { preset ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val cur = quantityText.toIntOrNull() ?: 0
                                    quantityText = (cur + preset).toString()
                                },
                                label = { Text("+$preset", fontSize = 11.sp) }
                            )
                        }
                    }

                    CyberTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = "Catatan / Keterangan (opsional)",
                        placeholder = "mis: Kiriman supplier / Order toko",
                        leadingIcon = Icons.Rounded.EditNote
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = selectedItem != null && (quantityText.toIntOrNull() != null),
                onClick = {
                    val item = selectedItem ?: return@Button
                    val qty = quantityText.toIntOrNull() ?: 0
                    onSubmit(item.barcode, type, qty, note)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (type) {
                        MovementType.IN -> CyberColors.NeonEmerald
                        MovementType.OUT -> CyberColors.CrimsonCoral
                        MovementType.ADJUST -> CyberColors.CyberAmber
                    },
                    contentColor = if (CyberColors.IsLight) androidx.compose.ui.graphics.Color.White else CyberColors.ObsidianBg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan Transaksi", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = CyberColors.TextSecondary)
            }
        }
    )
}
