package com.gudangnexus.app.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.WarehouseItem
import com.gudangnexus.app.ui.components.CyberTextField
import com.gudangnexus.app.ui.components.GlassCard
import com.gudangnexus.app.ui.components.ItemEditorDialog
import com.gudangnexus.app.ui.components.StatusPill
import com.gudangnexus.app.ui.components.StockMovementDialog
import com.gudangnexus.app.ui.theme.CyberColors

@Composable
fun InventoryScreen(
    allItems: List<WarehouseItem>,
    filteredItems: List<WarehouseItem>,
    searchQuery: String,
    selectedCategory: String,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSaveItem: (
        barcode: String,
        name: String,
        category: String,
        unit: String,
        initialStock: Int,
        minStock: Int,
        rackLocation: String
    ) -> Unit,
    onRecordMovement: (barcode: String, type: MovementType, qty: Int, note: String) -> Unit,
    onDeleteItem: (barcode: String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WarehouseItem?>(null) }
    var deletingItem by remember { mutableStateOf<WarehouseItem?>(null) }
    var moveRequest by remember { mutableStateOf<Pair<WarehouseItem, MovementType>?>(null) }

    val categories = remember(allItems) {
        listOf("Semua") + allItems.map { it.category }.distinct().sorted()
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
                Column {
                    Text(
                        text = "Stok Barang Gudang",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberColors.TextPrimary
                    )
                    Text(
                        text = "${allItems.size} barang • Total ${allItems.sumOf { it.currentStock }} unit",
                        fontSize = 12.sp,
                        color = CyberColors.TextSecondary
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.NeonCyan,
                        contentColor = if (CyberColors.IsLight) androidx.compose.ui.graphics.Color.White else CyberColors.ObsidianBg
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            CyberTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = "Cari Nama, Kode Barcode, atau Rak",
                leadingIcon = Icons.Rounded.Search
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val count = if (cat == "Semua") {
                        allItems.size
                    } else {
                        allItems.count { it.category.equals(cat, ignoreCase = true) }
                    }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategoryChange(cat) },
                        label = { Text("$cat ($count)", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberColors.NeonCyanSoft,
                            selectedLabelColor = CyberColors.NeonCyan
                        )
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "Tidak ada barang yang cocok dengan pencarian.",
                        color = CyberColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                InventoryItemCard(
                    item = item,
                    onInClick = { moveRequest = item to MovementType.IN },
                    onOutClick = { moveRequest = item to MovementType.OUT },
                    onOpnameClick = { moveRequest = item to MovementType.ADJUST },
                    onEditClick = { editingItem = item },
                    onDeleteClick = { deletingItem = item }
                )
            }
        }
    }

    if (showAddDialog) {
        ItemEditorDialog(
            existingCategories = allItems.map { it.category },
            onDismiss = { showAddDialog = false },
            onSave = { code, name, cat, unit, initStock, minStock, rack ->
                onSaveItem(code, name, cat, unit, initStock, minStock, rack)
                showAddDialog = false
            }
        )
    }

    editingItem?.let { item ->
        ItemEditorDialog(
            existingItem = item,
            existingCategories = allItems.map { it.category },
            onDismiss = { editingItem = null },
            onSave = { code, name, cat, unit, initStock, minStock, rack ->
                onSaveItem(code, name, cat, unit, initStock, minStock, rack)
                editingItem = null
            }
        )
    }

    moveRequest?.let { (item, type) ->
        StockMovementDialog(
            items = listOf(item),
            initialItem = item,
            initialType = type,
            onDismiss = { moveRequest = null },
            onSubmit = { barcode, mType, qty, note ->
                onRecordMovement(barcode, mType, qty, note)
                moveRequest = null
            }
        )
    }

    deletingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            containerColor = CyberColors.DeepSurface,
            title = {
                Text(
                    text = "Hapus Barang dari Stok?",
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${item.name} (${item.barcode})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.CrimsonCoral
                    )
                    Text(
                        text = "Sisa stok saat ini: ${item.currentStock} ${item.unit}.",
                        fontSize = 13.sp,
                        color = CyberColors.TextPrimary
                    )
                    Text(
                        text = "Barang yang dihapus akan dikeluarkan dari daftar gudang dan tidak dimasukkan lagi ke dalam total hitungan stok maupun rekap bulanan.",
                        fontSize = 12.sp,
                        color = CyberColors.TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem(item.barcode)
                        deletingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.CrimsonCoral,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Hapus Barang", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) {
                    Text("Batal", color = CyberColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun InventoryItemCard(
    item: WarehouseItem,
    onInClick: () -> Unit,
    onOutClick: () -> Unit,
    onOpnameClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val stockColor = when {
        item.isOutOfStock -> CyberColors.CrimsonCoral
        item.isLowStock -> CyberColors.CyberAmber
        else -> CyberColors.NeonEmerald
    }
    val statusLabel = when {
        item.isOutOfStock -> "HABIS"
        item.isLowStock -> "MENIPIS"
        else -> "AMAN"
    }

    GlassCard(glowColor = stockColor, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(label = item.category, color = CyberColors.NeonCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPill(label = statusLabel, color = stockColor)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.TextPrimary
                )
                Text(
                    text = "Kode: ${item.barcode} • ${item.rackLocation}",
                    fontSize = 12.sp,
                    color = CyberColors.TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${item.currentStock}",
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = stockColor,
                        fontFeatureSettings = "tnum"
                    )
                )
                Text(
                    text = "${item.unit} (min ${item.minStock})",
                    fontSize = 11.sp,
                    color = CyberColors.TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onInClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.NeonEmeraldSoft,
                    contentColor = CyberColors.NeonEmerald
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Masuk", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onOutClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.CrimsonCoralSoft,
                    contentColor = CyberColors.CrimsonCoral
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Keluar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onOpnameClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.CyberAmberSoft,
                    contentColor = CyberColors.CyberAmber
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Opname", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onEditClick, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = "Edit Barang",
                    tint = CyberColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus Barang",
                    tint = CyberColors.CrimsonCoral,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
