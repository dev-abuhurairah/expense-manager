package com.hurairah.dailyexpense.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hurairah.dailyexpense.R

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold)
)

private val PureBlack = Color(0xFF000000)
private val PureWhite = Color(0xFFFFFFFF)

private val LightGreyCard = Color(0xFFF4F4F5)
private val LightGreySurface = Color(0xFFFAFAFA)
private val LightGreyBorder = Color(0xFFE4E4E7)
private val LightGreyMuted = Color(0xFF52525B)

private val DarkGreyCard = Color(0xFF18181B)
private val DarkGreySurface = Color(0xFF0E0E10)
private val DarkGreyBorder = Color(0xFF27272A)
private val DarkGreyMuted = Color(0xFFA1A1AA)

private val LightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = LightGreyCard,
    onPrimaryContainer = PureBlack,
    secondary = Color(0xFF27272A),
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFE4E4E7),
    onSecondaryContainer = PureBlack,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = LightGreySurface,
    onSurfaceVariant = LightGreyMuted,
    outline = LightGreyBorder,
    inverseSurface = Color(0xFF18181B),
    inverseOnSurface = PureWhite,
    error = Color(0xFF27272A),
    onError = PureWhite,
    errorContainer = Color(0xFFE4E4E7),
    onErrorContainer = PureBlack
)

private val DarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = DarkGreyCard,
    onPrimaryContainer = PureWhite,
    secondary = Color(0xFFD4D4D8),
    onSecondary = PureBlack,
    secondaryContainer = Color(0xFF27272A),
    onSecondaryContainer = PureWhite,
    background = PureBlack,
    onBackground = PureWhite,
    surface = DarkGreySurface,
    onSurface = PureWhite,
    surfaceVariant = DarkGreyCard,
    onSurfaceVariant = DarkGreyMuted,
    outline = DarkGreyBorder,
    inverseSurface = Color(0xFFF4F4F5),
    inverseOnSurface = PureBlack,
    error = Color(0xFFD4D4D8),
    onError = PureBlack,
    errorContainer = Color(0xFF27272A),
    onErrorContainer = PureWhite
)

private val DailyExpenseTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 40.sp,
        lineHeight = 46.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun DailyExpenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DailyExpenseTypography,
        content = content
    )
}
