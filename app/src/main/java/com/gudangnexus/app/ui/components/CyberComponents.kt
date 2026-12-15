package com.gudangnexus.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.ui.theme.CyberColors

/**
 * Latar belakang adaptif:
 * - Mode Nordic Blush: Blush hangat & krem pastel dengan aksen lingkaran lembut (referensi terbaru)
 * - Mode Twilight Dusk: Langit cosmic indigo-violet dengan bintang & planet bercahaya
 */
@Composable
fun CosmicTwilightBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isLight = CyberColors.IsLight
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isLight) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFDF3EF),
                            Color(0xFFFBE7DF),
                            Color(0xFFFDF6F2)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0E0B2A),
                            Color(0xFF1A1447),
                            Color(0xFF23195A),
                            Color(0xFF120E33)
                        )
                    )
                }
            )
    ) {
        if (isLight) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = Color(0xFFF6D3C4).copy(alpha = 0.35f),
                    radius = w * 0.42f,
                    center = Offset(w * 0.92f, h * 0.08f)
                )
                drawCircle(
                    color = Color(0xFFDCE7EB).copy(alpha = 0.42f),
                    radius = w * 0.36f,
                    center = Offset(w * 0.05f, h * 0.52f)
                )
                drawCircle(
                    color = Color(0xFFFBE1D6).copy(alpha = 0.48f),
                    radius = w * 0.40f,
                    center = Offset(w * 0.88f, h * 0.88f)
                )
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x557C5CFF), Color(0x224F46E5), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.30f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.5f, h * 0.30f)
                )
                val topRightCenter = Offset(w * 0.94f, h * 0.19f)
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFEEC5A9), Color(0xFF6B53A8), Color(0xFF231B4B)),
                        start = Offset(topRightCenter.x - w * 0.14f, topRightCenter.y - w * 0.14f),
                        end = Offset(topRightCenter.x + w * 0.12f, topRightCenter.y + w * 0.12f)
                    ),
                    radius = w * 0.17f,
                    center = topRightCenter
                )
                listOf(
                    Offset(0.18f, 0.08f) to 2.2f,
                    Offset(0.45f, 0.06f) to 1.8f,
                    Offset(0.73f, 0.11f) to 2.4f,
                    Offset(0.68f, 0.21f) to 3.2f,
                    Offset(0.28f, 0.18f) to 1.7f,
                    Offset(0.84f, 0.34f) to 2.0f,
                    Offset(0.09f, 0.42f) to 2.0f
                ).forEach { (norm, rad) ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f),
                        radius = rad,
                        center = Offset(w * norm.x, h * norm.y)
                    )
                }
            }
        }
        content()
    }
}

/**
 * Ilustrasi pegunungan & pohon pinus minimalis bergaya Nordic Pastel (untuk Dashboard & Login).
 */
@Composable
fun NordicLandscapeCanvas(
    modifier: Modifier = Modifier,
    darkMode: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Langit pastel hangat / senja
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (darkMode) {
                    listOf(Color(0xFF9D7DF5), Color(0xFF4C3C94), Color(0xFF21184B))
                } else {
                    listOf(Color(0xFFFDF0E8), Color(0xFFFAD8C7), Color(0xFFF7C9B6))
                }
            )
        )

        // Matahari / bulan pastel lembut
        drawCircle(
            color = if (darkMode) Color(0xFFFDE6D2).copy(alpha = 0.9f) else Color(0xFFFFF8F2),
            radius = w * 0.105f,
            center = Offset(w * 0.78f, h * 0.24f)
        )

        // Awan / bintang halus
        drawCircle(
            color = Color.White.copy(alpha = if (darkMode) 0.35f else 0.7f),
            radius = 5f,
            center = Offset(w * 0.20f, h * 0.22f)
        )
        drawCircle(
            color = Color.White.copy(alpha = if (darkMode) 0.28f else 0.6f),
            radius = 3.5f,
            center = Offset(w * 0.48f, h * 0.16f)
        )

        // Gunung belakang Slate Teal
        val backMountain = Path().apply {
            moveTo(0f, h * 0.66f)
            lineTo(w * 0.22f, h * 0.42f)
            quadraticTo(w * 0.32f, h * 0.33f, w * 0.42f, h * 0.44f)
            lineTo(w * 0.62f, h * 0.62f)
            lineTo(w * 0.82f, h * 0.46f)
            lineTo(w, h * 0.60f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            backMountain,
            color = if (darkMode) Color(0xFF473A8D) else Color(0xFFAEC3CB)
        )

        // Bukit tengah Coral Peach
        val midHill = Path().apply {
            moveTo(w * 0.18f, h * 0.74f)
            quadraticTo(w * 0.52f, h * 0.34f, w * 0.85f, h * 0.74f)
            lineTo(w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            midHill,
            color = if (darkMode) Color(0xFF7C5CE6).copy(alpha = 0.72f) else Color(0xFFF39D8B)
        )

        // Bukit depan Ink Navy gelap
        val frontRidge = Path().apply {
            moveTo(0f, h * 0.68f)
            cubicTo(w * 0.25f, h * 0.56f, w * 0.55f, h * 0.78f, w, h * 0.64f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            frontRidge,
            color = if (darkMode) Color(0xFF1A1447) else Color(0xFF232F46)
        )

        // Pohon pinus minimalis kiri & kanan
        fun drawPine(cx: Float, baseY: Float, treeH: Float, treeW: Float, color: Color) {
            val tree = Path().apply {
                moveTo(cx, baseY - treeH)
                lineTo(cx - treeW * 0.5f, baseY)
                lineTo(cx + treeW * 0.5f, baseY)
                close()
            }
            drawPath(tree, color = color)
        }
        val treeColor = if (darkMode) Color(0xFF2D2266) else Color(0xFF2D4059)
        drawPine(w * 0.14f, h * 0.72f, h * 0.24f, w * 0.06f, treeColor)
        drawPine(w * 0.20f, h * 0.70f, h * 0.18f, w * 0.045f, treeColor)
        drawPine(w * 0.84f, h * 0.69f, h * 0.22f, w * 0.055f, treeColor)
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color = CyberColors.NeonCyan,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isLight = CyberColors.IsLight
    val shape = RoundedCornerShape(24.dp)
    val borderColor = if (isLight) {
        CyberColors.BorderGlow
    } else {
        Color.White.copy(alpha = 0.20f)
    }

    Column(
        modifier = modifier
            .then(
                if (isLight) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = shape,
                        ambientColor = Color(0x22B48A78),
                        spotColor = Color(0x22B48A78)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(
                if (isLight) CyberColors.GlassCard
                else CyberColors.GlassCardElevated
            )
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun CyberStatTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        glowColor = accent,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = CyberColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberColors.TextPrimary,
                fontFeatureSettings = "tnum"
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun StatusPill(
    label: String,
    color: Color,
    showDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = if (CyberColors.IsLight) 0.13f else 0.18f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            )
        }
    }
}

@Composable
fun CyberTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    placeholder: String = "",
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    keyboardActions: androidx.compose.foundation.text.KeyboardActions = androidx.compose.foundation.text.KeyboardActions.Default
) {
    val isLight = CyberColors.IsLight
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, color = CyberColors.TextMuted, fontSize = 13.sp) }
        } else null,
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = CyberColors.NeonCyan
                )
            }
        },
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberColors.NeonCyan,
            unfocusedBorderColor = CyberColors.BorderGlow,
            focusedLabelColor = CyberColors.NeonCyan,
            unfocusedLabelColor = CyberColors.TextSecondary,
            cursorColor = CyberColors.NeonCyan,
            focusedTextColor = CyberColors.TextPrimary,
            unfocusedTextColor = CyberColors.TextPrimary,
            focusedContainerColor = if (isLight) Color.White else CyberColors.DeepVioletSurface.copy(alpha = 0.65f),
            unfocusedContainerColor = if (isLight) Color(0xFFFFFAF7) else CyberColors.DeepSurface.copy(alpha = 0.55f)
        ),
        modifier = modifier.fillMaxWidth()
    )
}
