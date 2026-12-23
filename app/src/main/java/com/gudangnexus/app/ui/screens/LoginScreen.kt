package com.gudangnexus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.model.BackendMode
import com.gudangnexus.app.ui.components.CyberTextField
import com.gudangnexus.app.ui.components.GlassCard
import com.gudangnexus.app.ui.components.NeonPulseSpinner
import com.gudangnexus.app.ui.components.NordicLandscapeCanvas
import com.gudangnexus.app.ui.components.StatusPill
import com.gudangnexus.app.ui.theme.AppThemeMode
import com.gudangnexus.app.ui.theme.CyberColors

@Composable
fun LoginScreen(
    backendMode: BackendMode,
    themeMode: AppThemeMode,
    isLoading: Boolean,
    onToggleTheme: () -> Unit,
    onLogin: (String, String) -> Unit,
    onExitApp: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val isLight = CyberColors.IsLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tombol switch tema & tombol keluar aplikasi di baris atas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CyberColors.CrimsonCoralSoft)
                    .border(1.dp, CyberColors.CrimsonCoral.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .clickable(onClick = onExitApp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = "Keluar Aplikasi",
                    tint = CyberColors.CrimsonCoral,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Exit",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberColors.CrimsonCoral
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CyberColors.GlassCard)
                    .border(1.dp, CyberColors.BorderGlow, RoundedCornerShape(50))
                    .clickable(onClick = onToggleTheme)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (themeMode == AppThemeMode.NORDIC_BLUSH) {
                        Icons.Rounded.DarkMode
                    } else {
                        Icons.Rounded.LightMode
                    },
                    contentDescription = "Ganti Tema",
                    tint = CyberColors.TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = themeMode.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CyberColors.TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Kartu ilustrasi Nordic di atas form login (seperti Mockup #4)
        val bannerShape = RoundedCornerShape(24.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .then(
                    if (isLight) Modifier.shadow(8.dp, bannerShape, ambientColor = Color(0x22B48A78))
                    else Modifier
                )
                .clip(bannerShape)
                .border(1.dp, CyberColors.BorderGlow, bannerShape)
        ) {
            NordicLandscapeCanvas(
                modifier = Modifier.fillMaxSize(),
                darkMode = !isLight
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "HitStok",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "Stok Gudang, Barcode & Rekap Bulanan",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        StatusPill(
            label = backendMode.label.uppercase(),
            color = if (backendMode == BackendMode.FIREBASE) CyberColors.NeonEmerald else CyberColors.CyberAmber,
            showDot = true
        )

        Spacer(modifier = Modifier.height(18.dp))

        GlassCard(glowColor = CyberColors.NeonCyan, contentPadding = 20.dp) {
            Text(
                text = "Masuk Akun Gudang",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = CyberColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Gunakan akun yang telah dibuatkan oleh developer / admin gudang.",
                fontSize = 12.sp,
                color = CyberColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            CyberTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email Akun",
                placeholder = "contoh: staf1@gudang.id",
                leadingIcon = Icons.Rounded.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            CyberTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "Masukkan password akun",
                leadingIcon = Icons.Rounded.Lock,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Tampilkan password",
                            tint = CyberColors.TextSecondary
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onLogin(email, password) })
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { onLogin(email, password) },
                enabled = !isLoading,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.NeonCyan,
                    contentColor = if (isLight) Color.White else CyberColors.ObsidianBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isLoading) {
                    NeonPulseSpinner(
                        size = 26.dp,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(Icons.Rounded.VpnKey, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("MASUK KE GUDANG", fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                }
            }
        }

        if (backendMode == BackendMode.LOCAL_DEMO) {
            Spacer(modifier = Modifier.height(16.dp))
            GlassCard(glowColor = CyberColors.CyberAmber, contentPadding = 14.dp) {
                Text(
                    text = "Akun Bawaan Developer (Ketuk untuk isi cepat):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CyberColors.CyberAmber
                )
                Spacer(modifier = Modifier.height(10.dp))
                QuickAccountRow(
                    role = "Developer / Admin",
                    email = "dev@gudang.id",
                    pass = "admin123",
                    onPick = { e, p -> email = e; password = p }
                )
                Spacer(modifier = Modifier.height(8.dp))
                QuickAccountRow(
                    role = "Staf Gudang 1",
                    email = "staf1@gudang.id",
                    pass = "staf123",
                    onPick = { e, p -> email = e; password = p }
                )
            }
        }
    }
}

@Composable
private fun QuickAccountRow(
    role: String,
    email: String,
    pass: String,
    onPick: (String, String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CyberColors.DeepVioletSurface.copy(alpha = 0.72f))
            .border(1.dp, CyberColors.BorderGlow, RoundedCornerShape(14.dp))
            .clickable { onPick(email, pass) }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(role, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberColors.TextPrimary)
            Text("$email • $pass", fontSize = 11.sp, color = CyberColors.TextSecondary)
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(CyberColors.NeonEmeraldSoft)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text("Pakai", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberColors.NeonEmerald)
        }
    }
}
