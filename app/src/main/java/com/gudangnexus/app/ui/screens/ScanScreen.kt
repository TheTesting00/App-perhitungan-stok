package com.gudangnexus.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.gudangnexus.app.model.MovementType
import com.gudangnexus.app.model.WarehouseItem
import com.gudangnexus.app.ui.components.CyberTextField
import com.gudangnexus.app.ui.components.GlassCard
import com.gudangnexus.app.ui.components.ItemEditorDialog
import com.gudangnexus.app.ui.components.StatusPill
import com.gudangnexus.app.ui.components.StockMovementDialog
import com.gudangnexus.app.ui.theme.CyberColors
import com.gudangnexus.app.viewmodel.AutoScanAction
import java.util.concurrent.Executors

@Composable
fun ScanScreen(
    autoScanAction: AutoScanAction,
    existingCategories: List<String> = emptyList(),
    onChangeAutoScanAction: (AutoScanAction) -> Unit,
    findItemByBarcode: (String) -> WarehouseItem?,
    onRecordMovement: (barcode: String, type: MovementType, qty: Int, note: String, isAuto: Boolean) -> Unit,
    onSaveNewItem: (
        barcode: String,
        name: String,
        category: String,
        unit: String,
        initialStock: Int,
        minStock: Int,
        rackLocation: String
    ) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    var manualCode by remember { mutableStateOf("") }
    var lastScannedCode by remember { mutableStateOf<String?>(null) }
    var lastScanTime by remember { mutableLongStateOf(0L) }
    var torchEnabled by remember { mutableStateOf(false) }

    var pendingNewBarcode by remember { mutableStateOf<String?>(null) }
    var pendingMoveItem by remember { mutableStateOf<WarehouseItem?>(null) }

    fun handleBarcodeInput(rawCode: String) {
        val code = rawCode.trim()
        if (code.isEmpty()) return
        lastScannedCode = code
        val existing = findItemByBarcode(code)
        if (existing == null) {
            pendingNewBarcode = code
            return
        }
        when (autoScanAction) {
            AutoScanAction.AUTO_IN -> {
                onRecordMovement(code, MovementType.IN, 1, "Scan barcode masuk otomatis (+1)", true)
            }
            AutoScanAction.AUTO_OUT -> {
                onRecordMovement(code, MovementType.OUT, 1, "Scan barcode keluar otomatis (-1)", true)
            }
            AutoScanAction.MANUAL_ASK -> {
                pendingMoveItem = existing
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Scan Barcode & Input Kode",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CyberColors.TextPrimary
        )
        Text(
            text = "Scan barcode kamera atau ketik kode barang. Jika kode baru, barang otomatis bisa didaftarkan.",
            fontSize = 12.sp,
            color = CyberColors.TextSecondary
        )

        GlassCard(glowColor = CyberColors.NeonCyan, contentPadding = 12.dp) {
            Text(
                text = "Mode Pencatatan Saat Scan / Input Kode:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CyberColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AutoScanAction.entries.forEach { mode ->
                    val accent = when (mode) {
                        AutoScanAction.AUTO_IN -> CyberColors.NeonEmerald
                        AutoScanAction.AUTO_OUT -> CyberColors.CrimsonCoral
                        AutoScanAction.MANUAL_ASK -> CyberColors.NeonCyan
                    }
                    FilterChip(
                        selected = autoScanAction == mode,
                        onClick = { onChangeAutoScanAction(mode) },
                        label = {
                            Text(
                                text = when (mode) {
                                    AutoScanAction.AUTO_IN -> "Auto +1"
                                    AutoScanAction.AUTO_OUT -> "Auto -1"
                                    AutoScanAction.MANUAL_ASK -> "Input Jumlah"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = autoScanAction.label,
                fontSize = 11.sp,
                color = CyberColors.NeonCyan
            )
        }

        GlassCard(glowColor = CyberColors.NeonCyan, contentPadding = 12.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = CyberColors.NeonCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kamera Scanner Live", fontWeight = FontWeight.Bold, color = CyberColors.TextPrimary)
                }
                if (hasCameraPermission) {
                    IconButton(onClick = { torchEnabled = !torchEnabled }) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            contentDescription = "Senter",
                            tint = if (torchEnabled) CyberColors.CyberAmber else CyberColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (hasCameraPermission) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, CyberColors.NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    CameraBarcodePreview(
                        torchEnabled = torchEnabled,
                        onBarcodeDetected = { code ->
                            val now = System.currentTimeMillis()
                            if (code != lastScannedCode || now - lastScanTime > 1800L) {
                                lastScanTime = now
                                handleBarcodeInput(code)
                            }
                        }
                    )
                    // Reticle overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(width = 210.dp, height = 110.dp)
                            .border(2.dp, CyberColors.NeonEmerald, RoundedCornerShape(12.dp))
                    )
                    lastScannedCode?.let { code ->
                        StatusPill(
                            label = "Terdeteksi: $code",
                            color = CyberColors.NeonEmerald,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberColors.DeepSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = CyberColors.NeonCyan,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Izinkan kamera untuk scan barcode langsung",
                            fontSize = 12.sp,
                            color = CyberColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberColors.NeonCyan,
                                contentColor = CyberColors.ObsidianBg
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Aktifkan Kamera", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        GlassCard(glowColor = CyberColors.ElectricViolet) {
            Text(
                text = "Input Kode Barang / Barcode Manual",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CyberColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Bisa ketik kode barang atau gunakan alat barcode scanner eksternal (Bluetooth/USB).",
                fontSize = 11.sp,
                color = CyberColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            CyberTextField(
                value = manualCode,
                onValueChange = { manualCode = it },
                label = "Kode Barang / Barcode",
                placeholder = "Contoh: 8999999001014 atau GDG-001",
                leadingIcon = Icons.Rounded.Search,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        handleBarcodeInput(manualCode)
                        manualCode = ""
                    }
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        handleBarcodeInput(manualCode)
                        manualCode = ""
                    },
                    enabled = manualCode.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.NeonCyan,
                        contentColor = CyberColors.ObsidianBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Proses Kode", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { pendingNewBarcode = manualCode.trim() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.NeonEmeraldSoft,
                        contentColor = CyberColors.NeonEmerald
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Baru", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    pendingNewBarcode?.let { barcode ->
        ItemEditorDialog(
            initialBarcode = barcode,
            existingCategories = existingCategories,
            onDismiss = { pendingNewBarcode = null },
            onSave = { code, name, cat, unit, initStock, minStock, rack ->
                onSaveNewItem(code, name, cat, unit, initStock, minStock, rack)
                pendingNewBarcode = null
            }
        )
    }

    pendingMoveItem?.let { item ->
        StockMovementDialog(
            items = listOf(item),
            initialItem = item,
            initialType = MovementType.IN,
            onDismiss = { pendingMoveItem = null },
            onSubmit = { barcode, type, qty, note ->
                onRecordMovement(barcode, type, qty, note, false)
                pendingMoveItem = null
            }
        )
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraBarcodePreview(
    torchEnabled: Boolean,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    boundCamera?.cameraControl?.enableTorch(torchEnabled)

    DisposableEffect(Unit) {
        onDispose {
            runCatching { scanner.close() }
            executor.shutdown()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(1280, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()
                val imageAnalysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage != null) {
                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )
                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                val raw = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                                if (!raw.isNullOrBlank()) {
                                    previewView.post { onBarcodeDetected(raw) }
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    } else {
                        imageProxy.close()
                    }
                }

                runCatching {
                    cameraProvider.unbindAll()
                    boundCamera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}
