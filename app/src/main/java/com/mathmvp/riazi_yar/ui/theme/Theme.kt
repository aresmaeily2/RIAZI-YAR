package com.mathmvp.riazi_yar.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mathmvp.riazi_yar.R

val RiaziBlue = Color(0xFF1E88E5)
val RiaziOrange = Color(0xFFFB8C00)
val RiaziGreen = Color(0xFF2E7D32)
val RiaziHintYellow = Color(0xFFF9A825)
val RiaziCreamSurface = Color(0xFFFAF9F6)

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold)
)

private val BaseTypography = Typography()

/**
 * Every text style uses Vazirmatn (before 12-25 only five styles did, so bodyMedium/labelMedium/bodySmall text —
 * most of the app — fell back to the phone's default font and looked inconsistent).
 */
private val ChildTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = VazirmatnFamily),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = VazirmatnFamily),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = VazirmatnFamily),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = VazirmatnFamily, fontWeight = FontWeight.ExtraBold),
    headlineMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp),
    headlineSmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 28.sp),
    bodyMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp),
    bodySmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = VazirmatnFamily, fontSize = 14.sp),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = VazirmatnFamily, fontSize = 12.sp)
)

private val ChildColorScheme = lightColorScheme(
    primary = RiaziBlue,
    secondary = RiaziOrange,
    tertiary = RiaziGreen,
    background = RiaziCreamSurface,
    surface = RiaziCreamSurface
)

@Composable
fun RiaziYarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ChildColorScheme, typography = ChildTypography, content = content)
}
