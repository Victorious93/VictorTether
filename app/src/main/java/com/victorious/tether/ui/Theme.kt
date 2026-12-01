package com.victorious.tether.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal val BrandBackground = Color(0xFF0B0F1A)
internal val BrandPrimary = Color(0xFF00E5FF)
internal val BrandSecondary = Color(0xFFFF2BD6)
internal val BrandOnDark = Color(0xFFD7F6FF)
internal val ConnectionHighlight = Color(0xFF123044)
internal val ConnectionWarning = Color(0xFFFFC14D)

private val brandColors = darkColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandBackground,
    primaryContainer = Color(0xFF11323C),
    onPrimaryContainer = BrandPrimary,
    secondary = BrandSecondary,
    onSecondary = BrandBackground,
    secondaryContainer = Color(0xFF3A1030),
    onSecondaryContainer = Color(0xFFFFB6EC),
    background = BrandBackground,
    onBackground = BrandOnDark,
    surface = Color(0xFF121826),
    onSurface = BrandOnDark,
    surfaceVariant = Color(0xFF182033),
    onSurfaceVariant = Color(0xFF9ED8E6),
    outline = Color(0xFF2A3A55),
    outlineVariant = Color(0xFF243149),
    error = Color(0xFFFF6B9A),
    onError = BrandBackground,
    errorContainer = Color(0xFF3A1224),
    onErrorContainer = Color(0xFFFFB3C8),
)

// Controls supply the foreground color appropriate to each container.
private val typography = Typography(
    headlineSmall = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun VictoriousTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = brandColors, typography = typography, content = content)
}
