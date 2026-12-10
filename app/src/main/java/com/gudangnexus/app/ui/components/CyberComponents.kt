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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gudangnexus.app.ui.theme.CyberColors

/**
 * Latar belakang Cosmic Twilight lengkap dengan planet bercahaya lembut & taburan bintang.
 */
@Composable
fun CosmicTwilightBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E0B2A),
                        Color(0xFF1A1447),
                        Color(0xFF23195A),
                        Color(0xFF120E33)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft cosmic nebula glow behind hero
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x557C5CFF),
                        Color(0x224F46E5),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.30f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.5f, h * 0.30f)
            )

            // Planet besar di kanan atas (warm peach -> deep indigo)
            val topRightCenter = Offset(w * 0.94f, h * 0.19f)
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFEEC5A9),
                        Color(0xFF6B53A8),
                        Color(0xFF231B4B)
                    ),
                    start = Offset(topRightCenter.x - w * 0.14f, topRightCenter.y - w * 0.14f),
                    end = Offset(topRightCenter.x + w * 0.12f, topRightCenter.y + w * 0.12f)
                ),
                radius = w * 0.17f,
                center = topRightCenter
            )

            // Bulan kecil kiri atas orb
            val smallOrbLeft = Offset(w * 0.12f, h * 0.28f)
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFF6C8B6), Color(0xFF473B7B)),
                    start = Offset(smallOrbLeft.x - 18f, smallOrbLeft.y - 18f),
                    end = Offset(smallOrbLeft.x + 18f, smallOrbLeft.y + 18f)
                ),
                radius = 16f,
                center = smallOrbLeft
            )

            // Bulan kecil kanan bawah orb
            val smallOrbRight = Offset(w * 0.87f, h * 0.42f)
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFAD0A9), Color(0xFF53408C)),
                    start = Offset(smallOrbRight.x - 24f, smallOrbRight.y - 24f),
                    end = Offset(smallOrbRight.x + 24f, smallOrbRight.y + 24f)
                ),
                radius = 24f,
                center = smallOrbRight
            )

            // Bintang-bintang halus
            val stars = listOf(
                Offset(0.18f, 0.08f) to 2.2f,
                Offset(0.45f, 0.06f) to 1.8f,
                Offset(0.73f, 0.11f) to 2.4f,
                Offset(0.68f, 0.21f) to 3.2f,
                Offset(0.28f, 0.18f) to 1.7f,
                Offset(0.84f, 0.34f) to 2.0f,
                Offset(0.09f, 0.42f) to 2.0f,
                Offset(0.22f, 0.57f) to 1.8f,
                Offset(0.78f, 0.63f) to 2.1f,
                Offset(0.92f, 0.78f) to 1.9f
            )
            stars.forEach { (norm, rad) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = rad,
                    center = Offset(w * norm.x, h * norm.y)
                )
            }
        }
        content()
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
    val shape = RoundedCornerShape(22.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.26f),
            glowColor.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.08f)
        )
    )
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            CyberColors.GlassCardElevated,
            CyberColors.GlassCard
        )
    )

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderBrush, shape)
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
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.18f)),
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
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f))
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
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberColors.NeonCyan,
            unfocusedBorderColor = CyberColors.BorderSubtle,
            focusedLabelColor = CyberColors.NeonCyan,
            unfocusedLabelColor = CyberColors.TextSecondary,
            cursorColor = CyberColors.NeonCyan,
            focusedTextColor = CyberColors.TextPrimary,
            unfocusedTextColor = CyberColors.TextPrimary,
            focusedContainerColor = CyberColors.DeepVioletSurface.copy(alpha = 0.65f),
            unfocusedContainerColor = CyberColors.DeepSurface.copy(alpha = 0.55f)
        ),
        modifier = modifier.fillMaxWidth()
    )
}
