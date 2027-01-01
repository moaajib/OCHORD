package com.music.ochord.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.music.ochord.R
import com.music.ochord.data.settings.AppFont

val AccentRed = Color(0xFFFA2D48)

// Use a deeper tone against white and a lighter one against dark surfaces.
private val LightAccent = Color(0xFF0075E8)
private val DarkAccent = Color(0xFF2997FF)
val LocalAccentColor = androidx.compose.runtime.compositionLocalOf { LightAccent }
internal val LocalArtworkAccent = androidx.compose.runtime.compositionLocalOf<Color?> { null }

internal val LocalAdaptiveGlass = androidx.compose.runtime.compositionLocalOf { false }

private data class GlassTarget(
    val scheme: androidx.compose.material3.ColorScheme,
    val accent: Color,
    val adaptive: Boolean,
)

// All channels use the same frame clock. An interrupted transition starts
// from the exact last published frame, including the in-flight accent.
private fun GlassTarget.blendTo(end: GlassTarget, fraction: Float): GlassTarget {
    if (fraction <= 0f) return this
    if (fraction >= 1f) return end
    val b = end.scheme
    fun mix(from: Color, to: Color) = if (from == to) from else lerp(from, to, fraction)
    val colors = scheme.copy(
        surface = mix(scheme.surface, b.surface),
        background = mix(scheme.background, b.background),
        surfaceVariant = mix(scheme.surfaceVariant, b.surfaceVariant),
        surfaceContainer = mix(scheme.surfaceContainer, b.surfaceContainer),
        surfaceContainerHigh = mix(scheme.surfaceContainerHigh, b.surfaceContainerHigh),
        surfaceContainerHighest = mix(scheme.surfaceContainerHighest, b.surfaceContainerHighest),
        onSurface = mix(scheme.onSurface, b.onSurface),
        onBackground = mix(scheme.onBackground, b.onBackground),
        onSurfaceVariant = mix(scheme.onSurfaceVariant, b.onSurfaceVariant),
        primary = mix(scheme.primary, b.primary),
        primaryContainer = mix(scheme.primaryContainer, b.primaryContainer),
        onPrimaryContainer = mix(scheme.onPrimaryContainer, b.onPrimaryContainer),
        onPrimary = mix(scheme.onPrimary, b.onPrimary),
        secondary = mix(scheme.secondary, b.secondary),
        outline = mix(scheme.outline, b.outline),
    )
    return GlassTarget(colors, mix(accent, end.accent), adaptive || end.adaptive)
}

private val LocalGlassFrame = androidx.compose.runtime.compositionLocalOf<androidx.compose.runtime.State<GlassTarget>?> { null }

@Composable
internal fun animatedMenuScheme() = LocalGlassFrame.current?.value?.takeIf { it.adaptive }?.scheme

// Keep the clock above the player so dismissing it reveals the album's last
// frame. Only the persistent bars subscribe to frame-by-frame changes.
@Composable
internal fun AnimatedGlassBars(content: @Composable () -> Unit) {
    val frame = LocalGlassFrame.current?.value
    if (frame == null) {
        content()
        return
    }
    CompositionLocalProvider(
        LocalAdaptiveGlass provides frame.adaptive,
        LocalAccentColor provides frame.accent,
        androidx.compose.material3.LocalContentColor provides frame.scheme.onSurface,
    ) {
        MaterialTheme(colorScheme = frame.scheme, content = content)
    }
}

@Composable
internal fun PageGlass(palette: ArtworkPalette?, content: @Composable () -> Unit) {
    val original = MaterialTheme.colorScheme
    val accent = LocalAccentColor.current
    // Resolve contrast at the destination only. Interpolate the complete
    // surface and foreground pair, never a thresholded intermediate tint.
    val target = remember(palette?.background, original, accent) {
        if (palette == null) original else {
            val tintColor = palette.background
            val light = tintColor.luminance() > .179f
            val base = if (light) LightColors else DarkColors
            fun tint(color: Color) = androidx.compose.ui.graphics.lerp(color, tintColor, .22f)
            val face = tint(base.surface)
            fun contrast(color: Color): Float {
                val a = face.luminance() + .05f
                val b = color.luminance() + .05f
                return maxOf(a, b) / minOf(a, b)
            }
            val active = (0..10).map {
                androidx.compose.ui.graphics.lerp(accent, base.onSurface, it / 10f)
            }.firstOrNull { contrast(it) >= 4.5f } ?: base.onSurface
            base.copy(
                background = tint(base.background), surface = face,
                surfaceVariant = tint(base.surfaceVariant),
                surfaceContainer = face, surfaceContainerHigh = tint(base.surfaceContainerHigh),
                surfaceContainerHighest = tint(base.surfaceContainerHighest),
                primary = active, secondary = active,
                onPrimary = if (active.luminance() > .179f) Color.Black else Color.White,
                primaryContainer = active.copy(alpha = if (light) .16f else .24f),
                onPrimaryContainer = active, surfaceTint = Color.Transparent,
            )
        }
    }
    val destination = remember(target, accent, palette == null) {
        GlassTarget(target, if (palette == null) accent else target.primary, palette != null)
    }
    val frame = remember { mutableStateOf(destination) }
    LaunchedEffect(destination) {
        val start = frame.value
        if (start == destination) return@LaunchedEffect
        if (start.adaptive || destination.adaptive) {
            animate(0f, 1f, animationSpec = tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { fraction, _ ->
                frame.value = start.blendTo(destination, fraction)
            }
        }
        frame.value = destination
    }
    val current = destination
    val adaptive = current.adaptive
    val colors = if (adaptive) current.scheme else original
    val active = current.accent
    val ink = colors.onSurface
    CompositionLocalProvider(
        LocalGlassFrame provides frame,
        LocalAdaptiveGlass provides adaptive,
        LocalAccentColor provides if (adaptive) active else accent,
        androidx.compose.material3.LocalContentColor provides if (adaptive) ink else
            androidx.compose.material3.LocalContentColor.current,
    ) {
        MaterialTheme(colorScheme = colors) {
            CompositionLocalProvider(
                com.music.ochord.ui.components.LocalControlGlass provides
                    com.music.ochord.ui.components.rememberControlFinish(),
                content = content,
            )
        }
    }
}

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
    background = Color(0xFFFFFFFF),
    onBackground = Color.Black,
    surface = Color(0xFFF9F9FB),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF2F2F7),
    onSurfaceVariant = Color(0xFF6E6E73),
    outline = Color(0xFFE5E5EA),
)

/**
 * SF Pro Display, the face Apple Music itself is set in, drawn one weight
 * lighter than it is asked for.
 *
 * Measured against Apple Music's own screens, every weight here came out a
 * cut heavier than the same text there: its titles are Semibold where these
 * asked for Bold, its metadata Medium where these asked for Semibold. The
 * shift is made once, in the family, so it reaches the type scale and every
 * weight set in place alike and keeps the steps between them: Heavy draws
 * Bold, Bold draws Semibold, Semibold draws Medium, Medium draws Regular.
 * Regular stays Regular — no lighter cut is bundled, and Apple's body text is
 * Regular too. A FontWeight in this app therefore names the step it sits at in
 * the scale, not the cut it draws.
 *
 * Compose synthesises nothing, so a weight outside these falls back to the
 * nearest one listed.
 */
val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_regular, FontWeight.W500),
    Font(R.font.sf_pro_display_medium, FontWeight.W600),
    Font(R.font.sf_pro_display_semibold, FontWeight.W700),
    Font(R.font.sf_pro_display_bold, FontWeight.W800),
)

/*
 * Letter spacing measured off Apple Music's own screens: the spacing the
 * bundled Display cut needs, at the weight it draws, to set a line to the
 * width Apple sets it. Apple sets text under 20pt in SF Pro Text, which is
 * spaced looser than Display, so the small sizes open up — about +0.25 to
 * +0.4 at 12 to 14 — and the spacing closes as the size grows, to just under
 * nothing for semibold titles at 18 to 24. The large titles had nothing to
 * measure against and follow the same trend.
 */
private val OchordTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = 0.05.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, letterSpacing = 0.3.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp, letterSpacing = 0.25.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp, letterSpacing = 0.3.sp),
).withFamily(SFProDisplay)

/**
 * SF Pro Display as the app first shipped it, before [SFProDisplay] moved every
 * weight a cut lighter: each weight draws its own cut, Heavy included. Kept for
 * [AppFont.LEGACY].
 */
val SFProDisplayLegacy = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_medium, FontWeight.W500),
    Font(R.font.sf_pro_display_semibold, FontWeight.W600),
    Font(R.font.sf_pro_display_bold, FontWeight.W700),
    Font(R.font.sf_pro_display_heavy, FontWeight.W800),
)

// Heavy, tight typography — the original scale [AppFont.LEGACY] restores.
private val LegacyTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(SFProDisplayLegacy)

/**
 * Vazirmatn for Persian UI, where SF Pro Display lacks Arabic-script glyphs.
 * Letter spacing stays at 0 so cursive Persian letters stay joined cleanly.
 */
val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.W400),
    Font(R.font.vazirmatn_medium, FontWeight.W500),
    Font(R.font.vazirmatn_semibold, FontWeight.W600),
    Font(R.font.vazirmatn_bold, FontWeight.W700),
    Font(R.font.vazirmatn_extrabold, FontWeight.W800),
)

private val VazirmatnTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(Vazirmatn)

/** Applies [family] to every style in the scale, so nothing is left on Roboto. */
private val SystemTypography = OchordTypography.withFamily(FontFamily.Default)
private val SerifTypography = OchordTypography.withFamily(FontFamily.Serif)
private val MonoTypography = OchordTypography.withFamily(FontFamily.Monospace)

internal fun AppFont.typography(persian: Boolean = false): Typography = when (this) {
    AppFont.DEFAULT -> if (persian) VazirmatnTypography else OchordTypography
    AppFont.LEGACY -> if (persian) VazirmatnTypography else LegacyTypography
    AppFont.SYSTEM -> SystemTypography
    AppFont.SERIF -> SerifTypography
    AppFont.MONOSPACE -> MonoTypography
    AppFont.VAZIRMATN -> VazirmatnTypography
}

private fun Typography.withFamily(family: FontFamily) = Typography(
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

@Composable
fun OchordTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoled: Boolean = false,
    font: AppFont = AppFont.DEFAULT,
    accentColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    LaunchedEffect(appContext) { TitleStudio.load(appContext) }
    val studio = TitleStudio.state
    val isPersian = LocalConfiguration.current.locales.get(0)?.language == "fa"
    val baseScheme = when {
        darkTheme && amoled -> AmoledColors
        darkTheme -> DarkColors
        else -> LightColors
    }
    val resolvedAccent = when {
        accentColor == null -> if (darkTheme) DarkAccent else LightAccent
        darkTheme && accentColor.luminance() < .30f -> androidx.compose.ui.graphics.lerp(accentColor, Color.White, .42f)
        !darkTheme && accentColor.luminance() > .45f -> androidx.compose.ui.graphics.lerp(accentColor, Color.Black, .34f)
        else -> accentColor
    }
    val colorScheme = androidx.compose.runtime.remember(baseScheme, resolvedAccent, darkTheme) {
        val onAccent = if (resolvedAccent.luminance() > 0.50f) Color.Black else Color.White
        baseScheme.copy(
            primary = resolvedAccent,
            onPrimary = onAccent,
            primaryContainer = resolvedAccent.copy(alpha = if (darkTheme) 0.24f else 0.16f),
            onPrimaryContainer = resolvedAccent,
            secondary = resolvedAccent,
            surfaceTint = Color.Transparent,
        )
    }
    CompositionLocalProvider(
        com.music.ochord.ui.player.LocalPlayerTitleFont provides studio.family(Area.PLAYER),
        com.music.ochord.ui.player.LocalLyricFont provides studio.family(Area.LYRICS),
        LocalAccentColor provides resolvedAccent,
        LocalArtworkAccent provides accentColor,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = remember(font,isPersian,studio.family(Area.UI)) {
                val base = font.typography(isPersian)
                studio.family(Area.UI)?.let { base.withFamily(it) } ?: base
            },
            content = content,
        )
    }
}

/**
 * Draws the status and navigation bar glyphs dark or light.
 *
 * `enableEdgeToEdge()` decides this from the *system* dark-mode setting, which
 * is the wrong input the moment the in-app theme disagrees with it: Light theme
 * on a phone in dark mode left white icons on a white bar, invisible. The bars
 * have to follow the content the app is actually painting. The player supplies
 * its own stable light-icon value and paints contrast behind it; every other
 * surface follows the theme. Hence a parameter rather than reading it here.
 */
@Composable
fun SystemBarIcons(dark: Boolean, darkStatus: Boolean = dark) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = findWindow(view) ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = darkStatus
            isAppearanceLightNavigationBars = dark
        }
    }
}

