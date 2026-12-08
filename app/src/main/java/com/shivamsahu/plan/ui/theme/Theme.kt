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
import com.shivamsahu.plan.domain.CheckboxStyle
import com.shivamsahu.plan.domain.ListDensity
import com.shivamsahu.plan.domain.Settings
import com.shivamsahu.plan.domain.TextSize
import com.shivamsahu.plan.domain.ThemeMode

@Immutable
data class PlanColors(
    val bg: Color,
    val card: Color,
    val fg: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,
    val accentSoft: Color
)

@Immutable
data class PlanStyle(
    val colors: PlanColors,
    val isDark: Boolean,
    val checkboxStyle: CheckboxStyle,
    val density: ListDensity,
    val textSize: TextSize,
    val strikethroughDone: Boolean
)

val LocalPlanStyle = staticCompositionLocalOf {
    PlanStyle(
        colors = PlanColors(
            bg = Color(0xFFF4F5F7),
            card = Color(0xFFFFFFFF),
            fg = Color(0xFF111827),
            muted = Color(0xFF6B7280),
            line = Color(0xFFE5E7EB),
            accent = Color(0xFF3B6EF5),
            accentSoft = Color(0x223B6EF5)
        ),
        isDark = false,
        checkboxStyle = CheckboxStyle.CIRCLE,
        density = ListDensity.COMFORTABLE,
        textSize = TextSize.MEDIUM,
        strikethroughDone = true
    )
}

val PlanCardRadius = 16.dp
val PlanTapSize = 48.dp

fun parseAccentColor(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }
        .getOrDefault(Color(0xFF3B6EF5))

@Composable
fun PlanTheme(
    settings: Settings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.theme) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.BLACK -> true
    }

    val accent = parseAccentColor(settings.accentHex)
    val accentSoft = accent.copy(alpha = if (isDark) 0.22f else 0.13f)

    val colors = when {
        settings.theme == ThemeMode.BLACK -> PlanColors(
            bg = Color(0xFF000000),
            card = Color(0xFF121316),
            fg = Color(0xFFF9FAFB),
            muted = Color(0xFF9CA3AF),
            line = Color(0xFF23252A),
            accent = accent,
            accentSoft = accentSoft
        )
        isDark -> PlanColors(
            bg = Color(0xFF121316),
            card = Color(0xFF1C1E22),
            fg = Color(0xFFF3F4F6),
            muted = Color(0xFF9CA3AF),
            line = Color(0xFF2A2D33),
            accent = accent,
            accentSoft = accentSoft
        )
        else -> PlanColors(
            bg = Color(0xFFF4F5F7),
            card = Color(0xFFFFFFFF),
            fg = Color(0xFF111827),
            muted = Color(0xFF6B7280),
            line = Color(0xFFE5E7EB),
            accent = accent,
            accentSoft = accentSoft
        )
    }

    val itemFontSp = when (settings.textSize) {
        TextSize.SMALL -> 15.sp
        TextSize.MEDIUM -> 17.sp
        TextSize.LARGE -> 19.sp
    }

    val typography = Typography(
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 34.sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = itemFontSp,
            lineHeight = (itemFontSp.value + 6f).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    )

    val materialScheme = if (isDark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            background = colors.bg,
            onBackground = colors.fg,
            surface = colors.card,
            onSurface = colors.fg,
            surfaceVariant = colors.card,
            onSurfaceVariant = colors.muted,
            outline = colors.line,
            outlineVariant = colors.line
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            background = colors.bg,
            onBackground = colors.fg,
            surface = colors.card,
            onSurface = colors.fg,
            surfaceVariant = colors.card,
            onSurfaceVariant = colors.muted,
            outline = colors.line,
            outlineVariant = colors.line
        )
    }

    val style = PlanStyle(
        colors = colors,
        isDark = isDark,
        checkboxStyle = settings.checkboxStyle,
        density = settings.density,
        textSize = settings.textSize,
        strikethroughDone = settings.strikethroughDone
    )

    CompositionLocalProvider(LocalPlanStyle provides style) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = typography,
            content = content
        )
    }
}
