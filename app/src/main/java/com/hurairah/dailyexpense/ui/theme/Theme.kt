package com.hurairah.dailyexpense.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BluePrimary = Color(0xFF1565C0)
val BluePrimaryDark = Color(0xFF0D47A1)
val BlueSecondary = Color(0xFF1E88E5)
val BlueContainer = Color(0xFFE3F2FD)
val BlueBorder = Color(0xFFBBDEFB)
val PureWhite = Color(0xFFFFFFFF)
val SoftBackground = Color(0xFFF8FAFC)
val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF475569)
val CardBorder = Color(0xFFE2E8F0)
val DeleteRed = Color(0xFFD32F2F)
val DeleteRedLight = Color(0xFFFFEBEE)

private val DailyExpenseColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = PureWhite,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BluePrimaryDark,
    secondary = BlueSecondary,
    onSecondary = PureWhite,
    secondaryContainer = BlueContainer,
    onSecondaryContainer = BluePrimaryDark,
    background = SoftBackground,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = BlueContainer,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    error = DeleteRed,
    onError = PureWhite,
    errorContainer = DeleteRedLight,
    onErrorContainer = DeleteRed
)

private val DailyExpenseTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun DailyExpenseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DailyExpenseColorScheme,
        typography = DailyExpenseTypography,
        content = content
    )
}
