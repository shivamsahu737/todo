package com.shivamsahu.plan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shivamsahu.plan.domain.ThemeMode

@Immutable
data class PlanColors(
    val bg: Color,
    val surface: Color,
    val fg: Color,
    val muted: Color,
    val line: Color,
    val accent: Color
)

private val LightPlanColors = PlanColors(
    bg = Color(0xFFFAFAFA),
    surface = Color(0xFFFFFFFF),
    fg = Color(0xFF1A1A1A),
    muted = Color(0xFF8A8A8A),
    line = Color(0xFFE6E6E6),
    accent = Color(0xFF3B6EF5)
)

private val DarkPlanColors = PlanColors(
    bg = Color(0xFF111111),
    surface = Color(0xFF181818),
    fg = Color(0xFFEEEEEE),
    muted = Color(0xFF888888),
    line = Color(0xFF262626),
    accent = Color(0xFF3B6EF5)
)

val LocalPlanColors = staticCompositionLocalOf { LightPlanColors }

val PlanRadius = 12.dp
val PlanTapSize = 48.dp

private val PlanTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun PlanTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val planColors = if (isDark) DarkPlanColors else LightPlanColors
    val materialScheme = if (isDark) {
        darkColorScheme(
            primary = planColors.accent,
            onPrimary = Color.White,
            background = planColors.bg,
            onBackground = planColors.fg,
            surface = planColors.bg,
            onSurface = planColors.fg,
            surfaceVariant = planColors.surface,
            onSurfaceVariant = planColors.muted,
            outline = planColors.line,
            outlineVariant = planColors.line,
            error = planColors.muted // No red anywhere
        )
    } else {
        lightColorScheme(
            primary = planColors.accent,
            onPrimary = Color.White,
            background = planColors.bg,
            onBackground = planColors.fg,
            surface = planColors.bg,
            onSurface = planColors.fg,
            surfaceVariant = planColors.surface,
            onSurfaceVariant = planColors.muted,
            outline = planColors.line,
            outlineVariant = planColors.line,
            error = planColors.muted // No red anywhere
        )
    }

    CompositionLocalProvider(LocalPlanColors provides planColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = PlanTypography,
            content = content
        )
    }
}
