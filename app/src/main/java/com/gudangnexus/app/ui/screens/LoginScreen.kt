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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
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
import com.gudangnexus.app.ui.components.StatusPill
import com.gudangnexus.app.ui.theme.CyberColors

@Composable
fun LoginScreen(
    backendMode: BackendMode,
    isLoading: Boolean,
    onLogin: (String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        CyberColors.NeonCyan.copy(alpha = 0.14f),
                        CyberColors.ObsidianBg
                    ),
                    radius = 1100f
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 40.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(CyberColors.NeonCyan, CyberColors.NeonEmerald)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Inventory2,
                    contentDescription = "GudangNexus Logo",
                    tint = CyberColors.ObsidianBg,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "GUDANG NEXUS",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp,
                color = CyberColors.TextPrimary
            )
            Text(
                text = "Sistem Stok Gudang, Barcode & Rekap Bulanan",
                fontSize = 13.sp,
                color = CyberColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatusPill(
                label = backendMode.label.uppercase(),
                color = if (backendMode == BackendMode.FIREBASE) CyberColors.NeonEmerald else CyberColors.NeonCyan,
                showDot = true
            )

            Spacer(modifier = Modifier.height(26.dp))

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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.NeonCyan,
                        contentColor = CyberColors.ObsidianBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = CyberColors.ObsidianBg,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(Icons.Rounded.VpnKey, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("MASUK KE GUDANG", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                    }
                }
            }

            if (backendMode == BackendMode.LOCAL_DEMO) {
                Spacer(modifier = Modifier.height(18.dp))
                GlassCard(glowColor = CyberColors.ElectricViolet, contentPadding = 14.dp) {
                    Text(
                        text = "Akun Bawaan Developer (Ketuk untuk isi cepat):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberColors.NeonCyan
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
            .clip(RoundedCornerShape(10.dp))
            .background(CyberColors.DeepSurface.copy(alpha = 0.8f))
            .border(1.dp, CyberColors.BorderSubtle, RoundedCornerShape(10.dp))
            .clickable { onPick(email, pass) }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(role, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberColors.TextPrimary)
            Text("$email • $pass", fontSize = 11.sp, color = CyberColors.TextSecondary)
        }
        Text("Pakai", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberColors.NeonEmerald)
    }
}
