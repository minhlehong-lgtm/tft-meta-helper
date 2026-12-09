package com.tfthelper.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Bảng màu OP.GG TFT Dark
val TftBgDark = Color(0xFF1C1C1F)
val TftSurface = Color(0xFF282830)
val TftSurfaceAlt = Color(0xFF31313C)
val TftBorder = Color(0xFF3A3A47)
val TftGold = Color(0xFFF59E0B)
val TftGoldBright = Color(0xFFFBBF24)
val TftTeal = Color(0xFF2DD4BF)
val TftTealBg = Color(0xFF134E4A)
val TftGreen = Color(0xFF22C55E)
val TftRed = Color(0xFFEF4444)
val TftTextPrimary = Color(0xFFF3F4F6)
val TftTextSecondary = Color(0xFF9CA3AF)

val TierSColor = Color(0xFF8B5CF6)
val TierAColor = Color(0xFFF59E0B)
val TierBColor = Color(0xFF3B82F6)

val AugmentSilver = Color(0xFF94A3B8)
val AugmentGold = Color(0xFFEAB308)
val AugmentPrismatic = Color(0xFFC084FC)

fun costColor(cost: Int): Color = when (cost) {
    1 -> Color(0xFF6B7280)
    2 -> Color(0xFF10B981)
    3 -> Color(0xFF3B82F6)
    4 -> Color(0xFFA855F7)
    5, 7 -> Color(0xFFF59E0B)
    else -> Color(0xFF6B7280)
}

private val TftColorScheme = darkColorScheme(
    primary = TftGold,
    onPrimary = Color(0xFF111827),
    secondary = TftTeal,
    onSecondary = Color(0xFF042F2E),
    background = TftBgDark,
    onBackground = TftTextPrimary,
    surface = TftSurface,
    onSurface = TftTextPrimary,
    surfaceVariant = TftSurfaceAlt,
    onSurfaceVariant = TftTextSecondary
)

@Composable
fun TftHelperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TftColorScheme,
        content = content
    )
}
