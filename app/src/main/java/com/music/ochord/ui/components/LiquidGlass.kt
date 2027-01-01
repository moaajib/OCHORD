/*
 * The glass rendering itself is Kyant0/backdrop (Apache-2.0), vendored at
 * [com.music.ochord.ui.components.backdrop] — see that package for the
 * upstream attribution. This file is the integration glue, adapted from
 * EchoMusicApp/Echo-Music's GlassEffectConfig/Modifier.liquidGlass
 * (GPL-3.0), cut down from Echo's full per-component/vibrancy-slider config
 * to the single on/off switch BitChord exposes in Settings. It is used by the
 * floating nav bar and, while enabled, the app-wide floating top controls.
 */
package com.music.ochord.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.ui.components.backdrop.Backdrop
import com.music.ochord.ui.components.backdrop.backdrops.LayerBackdrop
import com.music.ochord.ui.components.backdrop.drawBackdrop
import com.music.ochord.ui.components.backdrop.effects.blur
import com.music.ochord.ui.components.backdrop.effects.colorControls
import com.music.ochord.ui.components.backdrop.effects.lens
import androidx.compose.ui.unit.dp

/** Whether the liquid glass nav bar is turned on — see [AppSettings.liquidGlass]. */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }

/** The backdrop content (app UI) that a liquid glass surface samples from. */
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { error("No AppBackdrop provided") }

/**
 * Where a [liquidGlass] surface composed under it also records the glass it
 * draws — the sampled, blurred and tinted backdrop, without its rim or shadow —
 * so a lens above it can refract that surface rather than the page behind it.
 * The tab bar's travelling selection pill is the one reader; see
 * [com.music.ochord.ui.components.floatingtabbar.GlassSelectionPill].
 */
internal val LocalGlassExport = compositionLocalOf<LayerBackdrop?> { null }

/**
 * The backdrop blur pipeline requires [android.graphics.RenderEffect] on a
 * [android.graphics.RenderNode], available from Android 12 (API 31).
 */
fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = sdkInt >= Build.VERSION_CODES.S

/** Apple-matched defaults (Echo's GlassEffectConfig()), fixed rather than user sliders. */
private const val VIBRANCY = 0.72f
private const val BLUR_RADIUS_DP = 11f
private const val LENS_HEIGHT = 0.5f
private const val LENS_AMOUNT = 0.34f
private const val LENS_MAX_DP = 48f
private const val SURFACE_OPACITY = 0.4f

/**
 * Resolution fraction the glass surface records and processes its backdrop at.
 *
 * A third, which is what Echo's `glassResolutionScale` comes to at this blur
 * radius. It was briefly raised to a half while the sharp-text bug was being
 * chased — wrongly, as it turned out: the cause was a transparent backdrop, not
 * the resample (see MainActivity's `paintBackdrop`). A third is nine times fewer
 * pixels than full resolution through the colour matrix, the blur and the lens
 * shader, on as many as six surfaces at once in the middle of a fold, and the
 * blur is what hides the upscale.
 */
private const val GLASS_RESOLUTION_SCALE = 0.33f

/**
 * The blur and resolution under [AppSettings.glassPerformance]. With no lens to
 * bend what is behind it, the frost alone has to break up a page's text, so it
 * is twice the radius — and that wider blur hides a smaller recording, which
 * takes the surface from about 11% of its pixels to about 6%.
 */
private const val FROST_BLUR_RADIUS_DP = 16f
private const val FROST_RESOLUTION_SCALE = 0.25f


/**
 * Icon and label colour for content sitting on a glass surface.
 *
 * Glass shows whatever is behind it rather than the theme's surface colour, so
 * the usual onSurface greys have nothing dependable to sit against. Pure black
 * or white off the theme's luminance is the only tint that holds against
 * arbitrary artwork, and it is what Echo's own glass nav bar uses.
 */
@Composable
fun glassContentColor(): Color =
    if (com.music.ochord.ui.theme.LocalAdaptiveGlass.current) MaterialTheme.colorScheme.onSurface
    else if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color.Black else Color.White

/**
 * Selected-tab indicator colour for a glass surface: white in both themes.
 *
 * In light theme that is the inverse of [glassContentColor], a bright lift
 * behind a dark glyph. In dark theme it is a faint white lift over the bar's
 * dark glass rather than a black scrim pressed into it — the selected tab is
 * raised out of the bar, as on iOS, not sunk.
 */
@Composable
fun glassIndicatorColor(): Color =
    if (com.music.ochord.ui.theme.LocalAdaptiveGlass.current) {
        Color.White.copy(alpha = 0.5f + (DARK_INDICATOR_OPACITY - 0.5f) * MaterialTheme.colorScheme.onSurface.luminance())
    } else if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color.White.copy(alpha = 0.5f)
    } else {
        Color.White.copy(alpha = DARK_INDICATOR_OPACITY)
    }

/** The selected tab's pill in dark theme, a step whiter than the bar. */
private const val DARK_INDICATOR_OPACITY = 0.14f

/** A neutral, rimless surface for controls drawn inside the captured scene. */
@Composable
fun Modifier.lightweightLiquidGlass(shape: CornerBasedShape, fallbackColor: Color): Modifier {
    val solid by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val light = MaterialTheme.colorScheme.surface.luminance() > .5f
    val face = if (com.music.ochord.ui.theme.LocalAdaptiveGlass.current) MaterialTheme.colorScheme.surface else if (light) Color.White else Color(0xFF1C1C1E)
    return clip(shape).background(if (solid) face else face.copy(alpha = fallbackColor.alpha.coerceIn(.35f, .72f)))
}

/** Blur the captured scene, adding refraction only for supported floating bars. */
@Composable
fun Modifier.liquidGlass(
    shape: CornerBasedShape,
    /** Drawn over the glass in place of the theme's default tint, when set. */
    surfaceTint: Color? = null,
): Modifier {
    if (!isGlassSupported()) return this
    // The album toolbar can override the app theme to contrast with its own artwork.
    val solid by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val reduce by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val manual by AppSettings.glassPerformance.collectAsStateWithLifecycle()
    val saver by com.music.ochord.ui.performance.PowerState.saving.collectAsStateWithLifecycle()
    val glassPerformance = manual || saver
    val opacity by AppSettings.barOpacity.collectAsStateWithLifecycle()
    val face = if (com.music.ochord.ui.theme.LocalAdaptiveGlass.current) MaterialTheme.colorScheme.surface else if (MaterialTheme.colorScheme.surface.luminance() > .5f) Color.White else Color(0xFF1C1C1E)
    if (solid || reduce) return background(face, shape)
    val surfaceTintColor = surfaceTint ?: face.copy(alpha = opacity.coerceIn(0f, 1f))
    val backdrop = LocalAppBackdrop.current
    val exportedBackdrop = LocalGlassExport.current
    val density = LocalDensity.current
    val resolutionScale = if (glassPerformance) FROST_RESOLUTION_SCALE else GLASS_RESOLUTION_SCALE
    val blurRadiusDp = if (glassPerformance) FROST_BLUR_RADIUS_DP else BLUR_RADIUS_DP
    val blurPx = with(density) { blurRadiusDp.dp.toPx() } * resolutionScale
    val lensHeightPx = with(density) { (LENS_HEIGHT * LENS_MAX_DP).dp.toPx() } * resolutionScale
    val lensAmountPx = with(density) { (LENS_AMOUNT * LENS_MAX_DP).dp.toPx() } * resolutionScale

    return barFeedback(shape).drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = 1f + 0.5f * VIBRANCY)
            blur(blurPx)
            if (!glassPerformance && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = true,
                    chromaticAberration = false,
                )
            }
        },
        highlight = null,
        shadow = null,
        onDrawSurface = { drawRect(color = surfaceTintColor, size = size) },
        exportedBackdrop = exportedBackdrop,
        backdropScale = resolutionScale,
    )
}

@Composable
internal fun settingsGlass(shape: CornerBasedShape, base: Color = MaterialTheme.colorScheme.surfaceVariant): Modifier {
    return Modifier.clip(shape).background(base)
}

@Composable
internal fun panelGlass(shape: CornerBasedShape, base: Color = MaterialTheme.colorScheme.surface): Modifier {
    val solid by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val face = if (com.music.ochord.ui.theme.LocalAdaptiveGlass.current) MaterialTheme.colorScheme.surface else if (MaterialTheme.colorScheme.surface.luminance() > .5f) Color.White else Color(0xFF1C1C1E)
    return Modifier.clip(shape).background(if (solid) face else base.copy(alpha = .92f))
}

@Composable internal fun modalGlass(sheet: Boolean = false): Modifier {
    val shape = if (sheet) androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        else androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
    return panelGlass(shape)
}

@Composable
internal fun rememberControlFinish(): (Shape, Color, Color) -> Modifier {
    val solid by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val light = MaterialTheme.colorScheme.surface.luminance() > .5f
    val adaptive = MaterialTheme.colorScheme.surfaceVariant.takeIf { com.music.ochord.ui.theme.LocalAdaptiveGlass.current }
    return remember(solid, light, adaptive) {
        { shape: Shape, face: Color, ink: Color ->
            // White player glyphs over artwork need a dark neutral backing.
            val overlay = face.alpha < 1f
            val dark = if (overlay) ink.luminance() > .5f else !light
            val base = adaptive?.takeIf { dark == !light } ?: if (dark) Color(0xFF262629) else if (solid) Color.White else Color(0xFFF2F2F7)
            val alpha = if (solid) 1f else if (overlay) face.alpha else .78f
            Modifier.clip(shape).background(base.copy(alpha = alpha))
        }
    }
}

/** Observe taps without consuming drags, child clicks or playback gestures. */
@Composable
internal fun Modifier.barFeedback(shape: Shape): Modifier {
    val animate by AppSettings.liquidGlassAnimation.collectAsStateWithLifecycle()
    val brightness by AppSettings.rimBrightness.collectAsStateWithLifecycle()
    val rim by AppSettings.rimColor.collectAsStateWithLifecycle()
    val plain by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val light = MaterialTheme.colorScheme.surface.luminance() > .5f
    val frame = if (plain || brightness <= 0f) this else border(.8.dp, rim.resolve(light, brightness), shape)
    if (!animate) return frame
    val pressed = remember { androidx.compose.runtime.mutableStateOf(false) }
    val scale = androidx.compose.animation.core.animateFloatAsState(
        if (pressed.value) .96f else 1f,
        androidx.compose.animation.core.spring(dampingRatio = .52f, stiffness = 550f),
        label = "Bar press",
    )
    return Modifier.graphicsLayer {
        scaleX = scale.value
        scaleY = 1f + (1f - scale.value) * 1.5f
    }.pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
            pressed.value = true
            try {
                while (awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.any { it.pressed }) Unit
            } finally {
                pressed.value = false
            }
        }
    }.then(frame)
}
