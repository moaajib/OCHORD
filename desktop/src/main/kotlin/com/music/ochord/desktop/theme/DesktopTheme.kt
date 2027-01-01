package com.music.ochord.desktop.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.ochord.desktop.settings.AppearanceMode
import com.music.ochord.ui.components.LocalControlGlass
import com.music.ochord.ui.player.LocalPlayerPanel

val OchordAccentRed = Color(0xFFFA2D48)
private val LightAccent = Color(0xFF0075E8)
private val DarkAccent = Color(0xFF2997FF)

val LocalDesktopAccent = compositionLocalOf { DarkAccent }

private val DarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color(0xFF121214),
    onBackground = Color.White,
    surface = Color(0xFF1C1C1E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF262629),
    onSurfaceVariant = Color(0xFF98989F),
    outline = Color(0xFF38383A),
)

private val AmoledColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF111113),
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFF222224),
)

private val LightColors = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    background = Color(0xFFF7FAFF),
    onBackground = Color.Black,
    surface = Color(0xFFE9EDF4),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE7E9EF),
    onSurfaceVariant = Color(0xFF6E6E73),
    outline = Color(0xFFE5E5EA),
)

/**
 * SF Pro Display loaded identically to Android OCHORD v2.0 (shifted one weight
 * lighter so Heavy->Bold, Bold->Semibold, Semibold->Medium, Medium->Regular).
 */
val DesktopSFProDisplay: FontFamily = FontFamily(
    Font(resource = "font/sf_pro_display_regular.otf", weight = FontWeight.W400),
    Font(resource = "font/sf_pro_display_regular.otf", weight = FontWeight.W500),
    Font(resource = "font/sf_pro_display_medium.otf", weight = FontWeight.W600),
    Font(resource = "font/sf_pro_display_semibold.otf", weight = FontWeight.W700),
    Font(resource = "font/sf_pro_display_bold.otf", weight = FontWeight.W800),
)

private fun Typography.withFamily(family: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

val DesktopTypography: Typography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = 0.05.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, letterSpacing = 0.3.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp, letterSpacing = 0.25.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp, letterSpacing = 0.3.sp),
).withFamily(DesktopSFProDisplay)

/** Blends the artwork accent softly (4%) into glass fills, matching OCHORD v2.0. */
fun adaptiveGlassFill(base: Color, artworkAccent: Color?, enabled: Boolean, alpha: Float): Color {
    val tinted = if (enabled && artworkAccent != null) lerp(base, artworkAccent, 0.04f) else base
    return tinted.copy(alpha = alpha)
}

@Composable
fun OchordDesktopTheme(
    appearance: AppearanceMode,
    artworkAccent: Color? = null,
    adaptiveGlassTint: Boolean = true,
    liquidGlass: Boolean = true,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val scheme = when (appearance) {
        AppearanceMode.SYSTEM -> if (systemDark) DarkColors else LightColors
        AppearanceMode.LIGHT -> LightColors
        AppearanceMode.DARK -> DarkColors
        AppearanceMode.AMOLED -> AmoledColors
    }
    val dark = scheme.background.luminance() < 0.5f
    val accent = if (dark) DarkAccent else LightAccent

    val controlGlass: (Shape, Color, Color) -> Modifier = { shape, face, _ ->
        val fillAlpha = if (liquidGlass) 0.72f else 0.90f
        val fill = adaptiveGlassFill(face, artworkAccent, adaptiveGlassTint, fillAlpha)
        val borderColor = if (dark) Color.White.copy(alpha = if (liquidGlass) 0.14f else 0.09f)
        else Color.Black.copy(alpha = if (liquidGlass) 0.10f else 0.08f)
        Modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerp(fill, Color.White, if (dark && liquidGlass) 0.06f else 0.0f),
                        fill,
                    ),
                ),
                shape,
            )
            .border(0.75.dp, borderColor, shape)
    }

    val panelModifier: @Composable (androidx.compose.ui.unit.Dp, Color) -> Modifier = { radius, fill ->
        val shape = RoundedCornerShape(radius)
        val tinted = adaptiveGlassFill(fill, artworkAccent, adaptiveGlassTint, fill.alpha)
        Modifier
            .clip(shape)
            .background(tinted, shape)
            .border(0.75.dp, Color.White.copy(alpha = if (dark) 0.12f else 0.18f), shape)
    }

    CompositionLocalProvider(
        LocalDesktopAccent provides accent,
        LocalControlGlass provides controlGlass,
        LocalPlayerPanel provides panelModifier,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = DesktopTypography,
            content = content,
        )
    }
}
