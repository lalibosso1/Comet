package br.com.concierge.viagens.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OceanNavy = Color(0xFF0C2340)
private val OceanHarbor = Color(0xFF1A4A6E)
private val OceanTeal = Color(0xFF2D8A9E)
private val OceanLagoon = Color(0xFF5CBDB9)
private val OceanLagoonSoft = Color(0xFFE5F3F1)
private val OceanBackground = Color(0xFFF4F7F9)
private val OceanMuted = Color(0xFF617486)
private val OceanBorder = Color(0xFFDCE4EA)

@Composable fun ConciergeTheme(content: @Composable () -> Unit) {
    val typography =
        Typography(
            displayLarge =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 57.sp,
                    lineHeight = 64.sp,
                    letterSpacing = (-1.2).sp,
                ),
            displayMedium =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 45.sp,
                    lineHeight = 52.sp,
                    letterSpacing = (-0.8).sp,
                ),
            displaySmall =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 36.sp,
                    lineHeight = 44.sp,
                    letterSpacing = (-0.5).sp,
                ),
            headlineLarge =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 32.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.5).sp,
                ),
            headlineMedium =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.35).sp,
                ),
            headlineSmall =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    letterSpacing = (-0.25).sp,
                ),
            titleLarge =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                ),
            titleMedium =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.1.sp,
                ),
            titleSmall =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.1.sp,
                ),
            bodyLarge =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.15.sp,
                ),
            bodyMedium =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.2.sp,
                ),
            bodySmall =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.25.sp,
                ),
            labelLarge =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.1.sp,
                ),
            labelMedium =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.3.sp,
                ),
            labelSmall =
                TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.35.sp,
                ),
        )
    MaterialTheme(
        colorScheme =
            lightColorScheme(
                primary = OceanNavy,
                onPrimary = Color(0xFFF4F7FA),
                primaryContainer = Color(0xFFDCE8EF),
                onPrimaryContainer = OceanNavy,
                secondary = OceanTeal,
                onSecondary = Color.White,
                secondaryContainer = OceanLagoonSoft,
                onSecondaryContainer = OceanHarbor,
                tertiary = OceanLagoon,
                onTertiary = OceanNavy,
                background = OceanBackground,
                onBackground = OceanNavy,
                surface = Color.White,
                onSurface = OceanNavy,
                surfaceVariant = Color(0xFFEDF2F5),
                onSurfaceVariant = OceanMuted,
                outline = OceanBorder,
                outlineVariant = Color(0xFFE8EDF1),
                error = Color(0xFFB3261E),
                onError = Color.White,
            ),
        typography = typography,
        shapes =
            Shapes(
                extraSmall = RoundedCornerShape(8.dp),
                small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(16.dp),
                large = RoundedCornerShape(24.dp),
                extraLarge = RoundedCornerShape(32.dp),
            ),
        content = content,
    )
}
