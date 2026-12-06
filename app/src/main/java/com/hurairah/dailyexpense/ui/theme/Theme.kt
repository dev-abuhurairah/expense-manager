package com.hurairah.dailyexpense.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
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

val PureWhite = Color(0xFFFFFFFF)
val SoftCardGrey = Color(0xFFF5F5F5)
val SubtleBorderGrey = Color(0xFFE5E5E5)
val SelectedPillGrey = Color(0xFFEBEBEB)
val MainBlack = Color(0xFF111111)
val MutedGrey = Color(0xFF6B6B6B)

private val LightMonochromeColorScheme = lightColorScheme(
    primary = MainBlack,
    onPrimary = PureWhite,
    primaryContainer = SoftCardGrey,
    onPrimaryContainer = MainBlack,
    secondary = MainBlack,
    onSecondary = PureWhite,
    secondaryContainer = SelectedPillGrey,
    onSecondaryContainer = MainBlack,
    background = PureWhite,
    onBackground = MainBlack,
    surface = PureWhite,
    onSurface = MainBlack,
    surfaceVariant = SoftCardGrey,
    onSurfaceVariant = MutedGrey,
    outline = SubtleBorderGrey,
    outlineVariant = SubtleBorderGrey,
    inverseSurface = SelectedPillGrey,
    inverseOnSurface = MainBlack,
    error = MainBlack,
    onError = PureWhite,
    errorContainer = SelectedPillGrey,
    onErrorContainer = MainBlack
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
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightMonochromeColorScheme,
        typography = DailyExpenseTypography,
        content = content
    )
}
