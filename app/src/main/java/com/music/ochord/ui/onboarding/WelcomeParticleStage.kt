package com.music.ochord.ui.onboarding

import kotlin.math.roundToInt
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.R
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.sharedui.resources.Res
import com.music.ochord.sharedui.resources.ochord_vinyl_note
import com.music.ochord.ui.components.ochordButtonFace
import com.music.ochord.ui.performance.PowerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource

private class Ripple {
    var point = Offset.Zero
    var active = false
}

private fun emblemAlpha(time: Float): Float {
    val f = ((time - 9.95f) / .85f).coerceIn(0f, 1f)
    return f * f * (3 - 2 * f)
}

@Composable
internal fun WelcomeParticleStage(welcome: Boolean, onGetStarted: () -> Unit) {
    val preset = welcomePreset
    val context = LocalContext.current
    val saving by PowerState.saving.collectAsStateWithLifecycle()
    val performance by AppSettings.glassPerformance.collectAsStateWithLifecycle()
    val reduce by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val still = reduce || !android.animation.ValueAnimator.areAnimatorsEnabled()
    val count = if (saving || performance) 1200 else 2600
    val fa = context.resources.configuration.locales[0].language == "fa"
    val lines = if (preset == WelcomeParticlePreset.CRIMSON_RESONANCE)
        listOf(stringResource(R.string.onboarding_statement_line1), stringResource(R.string.onboarding_statement_line2))
    else preset.lines
    val ripple = remember { Ripple() }
    var clock by rememberSaveable { mutableFloatStateOf(if (still || !welcome) 11.5f else 0f) }
    val showAction by remember { derivedStateOf { clock >= 10.6f } }
    val hint by remember { derivedStateOf { clock < 6.2f } }
    val fade by animateFloatAsState(if (welcome) 1f else 0f, tween(if (still) 0 else 300))
    val rise by animateFloatAsState(if (welcome && showAction) 1f else 0f,
        tween(if (still) 0 else 560, easing = CubicBezierEasing(.22f,1f,.36f,1f)))
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val dp = LocalDensity.current.density
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val split = maxHeight < 580.dp && maxWidth >= 520.dp
        val center = Offset(width * if (split) .25f else .5f, height * if (split) .5f else .325f)
        val unit = minOf(dp, center.x / 132f, center.y / 138f)
        val engine by produceState<WelcomeParticleEngine?>(null, width,height,count,preset,lines,dp,fa) {
            value = withContext(Dispatchers.Default) {
                val type = ResourcesCompat.getFont(context, if (fa) R.font.vazirmatn_extrabold else R.font.sf_pro_display_heavy)
                WelcomeParticleEngine(width,height,dp,count,preset,lines,type,center.x,center.y,unit)
            }
        }

        var settled by remember { mutableIntStateOf(0) }
        LaunchedEffect(engine, welcome, still) {
            val field = engine ?: return@LaunchedEffect
            if (still) {
                clock = 11.5f
                field.step(0f,clock,if (welcome) 3 else 4,0f,0f,false)
                settled++

                return@LaunchedEffect
            }
            var last = withFrameNanos { it }
            while (true) {
                withFrameNanos { now ->
                    val dt = ((now - last) * 1e-9f).coerceAtLeast(.001f)
                    last = now
                    clock += dt
                    val phase = welcomePhase(clock, welcome)
                    field.step(dt,clock,phase,ripple.point.x,ripple.point.y,welcome && ripple.active)

                }
            }
        }
        val touch = if (!welcome || still) Modifier else Modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var drag = false
                do {
                    val event = awaitPointerEvent()
                    val p = event.changes.firstOrNull { it.id == down.id } ?: break
                    if ((p.position - down.position).getDistance() > viewConfiguration.touchSlop) drag = true
                    ripple.active = drag && p.pressed
                    ripple.point = p.position
                    if (!p.pressed) {
                        if (!drag && clock < 9.6f) clock = 9.9f
                        break
                    }
                } while (true)
                ripple.active = false
            }
        }
        val ambient = remember(width,height,preset) {
            Brush.radialGradient(listOf(preset.bgCenter,preset.bgEdge),Offset(width*.5f,height*.46f),height*.52f)
        }
        val disc = remember(center,unit) {
            Brush.radialGradient(.297f to Color.Transparent,.42f to Color(0xE60A0A0E),1f to Color(0xF5000000),center=center,radius=128*unit)
        }
        val jewel = remember(center,unit,preset) {
            Brush.radialGradient(0f to Color(preset.centerDisc[1]),.77f to Color(preset.centerDisc[0]),
                1f to Color(preset.centerDisc[2]),center=center,radius=52*unit)
        }
        val shadow = remember(center,unit) {
            Brush.radialGradient(listOf(Color.Black.copy(.82f), Color.Transparent),center,41*unit)
        }
        val sheen = remember(center) {
            val light = Color.White.copy(.14f)
            val clear = Color.Transparent
            Brush.sweepGradient(0f to clear,.16f to clear,.20f to light,.27f to clear,
                .66f to clear,.70f to light,.77f to clear,1f to clear,center=center)
        }
        val rim = remember(unit) { Stroke(unit) }
        val tracks = remember(unit) { Stroke(72*unit) }
        Canvas(Modifier.fillMaxSize().graphicsLayer().then(touch)) {
            drawRect(ambient)
            if (still) settled
            val seconds = clock
            val vinyl = (welcome || fade > 0f) && seconds >= 9.6f
            val opacity = fade * emblemAlpha(seconds)
            if (opacity > 0f) {
                drawCircle(disc,128*unit,center,opacity)
                drawCircle(jewel,52*unit,center,opacity)
                drawCircle(Color(preset.labelCore[0]),53*unit,center,.30f*opacity,style=rim)
                drawCircle(shadow,41*unit,center,opacity)
            }
            engine?.draw(drawContext.canvas.nativeCanvas,vinyl)
            if (fade < 1f) drawRect(Color.Black, alpha = .54f * (1f - fade))
            if (opacity > 0f) {
                rotate(clock * 16, center) { drawCircle(sheen,90*unit,center,opacity,style=tracks) }
                drawCircle(Color.White,126*unit,center,.12f*opacity,style=rim)
            }
        }
        val logoFade by remember { derivedStateOf { emblemAlpha(clock) } }
        Image(painterResource(Res.drawable.ochord_vinyl_note),null,
            Modifier.align(androidx.compose.ui.AbsoluteAlignment.TopLeft).absoluteOffset { IntOffset((center.x-32*dp).roundToInt(),(center.y-32*dp).roundToInt()) }
                .size(64.dp).graphicsLayer {
                    alpha = fade * logoFade
                    scaleX = (.86f + .14f * alpha) * unit / dp
                    scaleY = scaleX
                },contentScale=ContentScale.Fit)
        if (welcome && hint) Text(stringResource(R.string.onboarding_hint_ripple),
            Modifier.align(Alignment.BottomCenter).systemBarsPadding().padding(bottom=32.dp)
                .graphicsLayer { alpha = (6.2f-clock).coerceIn(0f,1f) }, color=Color.White.copy(.45f),fontSize=12.sp)
        if (welcome && showAction) {
            Box(Modifier.align(if (split) androidx.compose.ui.AbsoluteAlignment.CenterRight else Alignment.BottomCenter)
                .fillMaxWidth(if (split) .5f else 1f).systemBarsPadding(), contentAlignment=Alignment.BottomCenter) {
                Column(Modifier.widthIn(max=520.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal=28.dp).padding(bottom=if (split) 8.dp else 32.dp)
                    .graphicsLayer { alpha=rise; translationY=(1-rise)*24*dp },
                    horizontalAlignment=Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.onboarding_welcome_eyebrow).uppercase(),fontSize=12.sp,
                        letterSpacing=if (fa) 0.sp else 3.sp,color=Color.White.copy(.62f))
                    Text("OCHORD",fontSize=46.sp,fontWeight=FontWeight.W800,letterSpacing=if (fa) 0.sp else (-1).sp,color=Color.White)
                    Text(if (preset == WelcomeParticlePreset.CRIMSON_RESONANCE) stringResource(R.string.onboarding_welcome_tagline) else preset.tagline,
                        fontSize=14.sp,fontWeight=FontWeight.W500,color=Color.White.copy(.72f),textAlign=TextAlign.Center)
                    Spacer(Modifier.height(32.dp))
                    val source = remember { MutableInteractionSource() }
                    val pressed by source.collectIsPressedAsState()
                    val zoom by animateFloatAsState(if (pressed && !still) .96f else 1f, spring())
                    Box(Modifier.fillMaxWidth().height(54.dp).graphicsLayer { scaleX=zoom; scaleY=zoom }
                        .clip(CircleShape).background(Brush.linearGradient(listOf(preset.ctaTint,preset.ctaEnd)))
                        .ochordButtonFace(preset.ctaTint.copy(alpha=.23f),Color.White,CircleShape)
                        .border(1.dp,preset.ctaBorder,CircleShape)
                        .clickable(source,null,role=Role.Button,onClick=onGetStarted),contentAlignment=Alignment.Center) {
                        Text(stringResource(R.string.onboarding_get_started),fontWeight=FontWeight.Bold,fontSize=16.sp,color=Color.White)
                    }
                }
            }
        }
    }
}
