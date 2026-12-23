package com.gudangnexus.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.model.AppUser
import com.gudangnexus.app.model.BackendMode
import com.gudangnexus.app.model.UserRole
import com.gudangnexus.app.ui.components.CyberTextField
import com.gudangnexus.app.ui.components.GlassCard
import com.gudangnexus.app.ui.components.StatusPill
import com.gudangnexus.app.ui.theme.AppThemeMode
import com.gudangnexus.app.ui.theme.CyberColors

@Composable
fun AccountsScreen(
    currentUser: AppUser,
    backendMode: BackendMode,
    themeMode: AppThemeMode,
    allUsers: List<AppUser>,
    onSelectTheme: (AppThemeMode) -> Unit,
    onCreateAccount: (email: String, password: String, fullName: String, role: UserRole, onDone: () -> Unit) -> Unit,
    onToggleActive: (uid: String, active: Boolean) -> Unit,
    onLogout: () -> Unit,
    onExitApp: () -> Unit = {}
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Akun & Tema Tampilan",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberColors.TextPrimary
            )
            Text(
                text = "Setiap staf masuk memakai akun yang dibuat oleh developer agar seluruh data stok gudang terhubung aman.",
                fontSize = 12.sp,
                color = CyberColors.TextSecondary
            )
        }

        // Pemilih Tema (Nordic Blush vs Twilight Dusk)
        item {
            GlassCard(glowColor = CyberColors.CyberAmber) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = CyberColors.CyberAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tema Tampilan Aplikasi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTheme(mode) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (mode == AppThemeMode.NORDIC_BLUSH) {
                                        Icons.Rounded.LightMode
                                    } else {
                                        Icons.Rounded.DarkMode
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = mode.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberColors.CyberAmberSoft,
                                selectedLabelColor = CyberColors.TextPrimary,
                                selectedLeadingIconColor = CyberColors.CyberAmber
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            GlassCard(glowColor = CyberColors.NeonCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentUser.fullName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberColors.TextPrimary
                        )
                        Text(
                            text = currentUser.email,
                            fontSize = 13.sp,
                            color = CyberColors.TextSecondary
                        )
                    }
                    StatusPill(
                        label = currentUser.role.label,
                        color = if (currentUser.role == UserRole.DEVELOPER) CyberColors.ElectricViolet else CyberColors.NeonCyan
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Mode Database: ${backendMode.label}",
                    fontSize = 12.sp,
                    color = CyberColors.NeonEmerald
                )
                if (backendMode == BackendMode.LOCAL_DEMO) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tip: Tambahkan file app/google-services.json dari Firebase Console untuk mengaktifkan sinkronisasi cloud real-time antar semua HP.",
                        fontSize = 11.sp,
                        color = CyberColors.TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onLogout,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.CrimsonCoralSoft,
                        contentColor = CyberColors.CrimsonCoral
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("KELUAR DARI AKUN", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onExitApp,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberColors.CrimsonCoral,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("KELUAR APLIKASI (EXIT)", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (currentUser.role == UserRole.DEVELOPER) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = CyberColors.ElectricViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Manajemen Akun (Developer)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberColors.TextPrimary
                        )
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberColors.NeonEmerald,
                            contentColor = if (CyberColors.IsLight) Color.White else CyberColors.ObsidianBg
                        )
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buat Akun", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            items(allUsers, key = { it.uid }) { account ->
                GlassCard(
                    glowColor = if (account.isActive) CyberColors.NeonCyan else CyberColors.TextMuted,
                    contentPadding = 12.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account.fullName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberColors.TextPrimary
                            )
                            Text(
                                text = "${account.email} • ${account.role.label}",
                                fontSize = 12.sp,
                                color = CyberColors.TextSecondary
                            )
                        }
                        if (account.uid != currentUser.uid) {
                            Switch(
                                checked = account.isActive,
                                onCheckedChange = { onToggleActive(account.uid, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = CyberColors.NeonEmerald
                                )
                            )
                        } else {
                            StatusPill(label = "Aktif (Anda)", color = CyberColors.NeonEmerald)
                        }
                    }
                }
            }
        } else {
            item {
                GlassCard(glowColor = CyberColors.BorderSubtle) {
                    Text(
                        text = "Pembuatan & penonaktifan akun hanya dapat dilakukan oleh akun Developer / Admin.",
                        fontSize = 12.sp,
                        color = CyberColors.TextSecondary
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateUserDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { email, password, name, role ->
                onCreateAccount(email, password, name, role) {
                    showCreateDialog = false
                }
            }
        )
    }
}

@Composable
private fun CreateUserDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, UserRole) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.STAFF) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberColors.DeepSurface,
        title = {
            Text("Buat Akun Staf Baru", fontWeight = FontWeight.Bold, color = CyberColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CyberTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Nama Lengkap",
                    leadingIcon = Icons.Rounded.Person
                )
                CyberTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Login",
                    leadingIcon = Icons.Rounded.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                CyberTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password (min. 6 karakter)",
                    leadingIcon = Icons.Rounded.Lock,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberColors.NeonCyanSoft,
                                selectedLabelColor = CyberColors.NeonCyan
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(email, password, fullName, role) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberColors.NeonCyan,
                    contentColor = if (CyberColors.IsLight) Color.White else CyberColors.ObsidianBg
                )
            ) {
                Text("Simpan Akun", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = CyberColors.TextSecondary)
            }
        }
    )
}
