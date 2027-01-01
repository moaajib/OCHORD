package com.music.ochord.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.ui.haptics.Haptic
import com.music.ochord.ui.haptics.rememberHaptics
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlin.math.abs
import kotlin.math.roundToInt

data class BottomTab(
    val label: String,
    val icon: ImageVector,
)

/**
 * The gap between the pill's glass edge and the tabs inside it.
 *
 * Apple's selection sits about 4pt in from its tab bar's edge, measured off
 * the WWDC Liquid Glass frames; it was 8 here, then 6.
 *
 * Shared with [GlassNavBar], which is meant to measure the same as this bar
 * rather than merely near it.
 */
internal val PILL_INSET = 4.dp

/**
 * The tab bar's margin at either side of the screen, sharing [BAR_GUTTER] so
 * the nav bar, mini player, top bar, and page content align along one edge.
 */
internal val NAV_BAR_GUTTER = BAR_GUTTER

/**
 * How far above [floatingBarInsets] the bar sits: on a gesture inset of 15dp
 * this puts its foot 21dp off the screen's edge, where Apple's is.
 */
internal val NAV_BAR_LIFT = 6.dp

/**
 * How far the floating bars stand off the bottom edge: the system navigation
 * bar's inset, but never less than a gesture bar's.
 *
 * With the gesture hint (or the navigation bar itself) switched off that inset
 * is zero, and the tab bar dropped onto the screen's very edge. It keeps the
 * height it has with the hint showing instead. Three-button navigation is
 * taller than the floor, so it still wins there.
 */
internal val floatingBarInsets: WindowInsets
    @Composable get() = WindowInsets.navigationBars.union(WindowInsets(bottom = GESTURE_BAR_FLOOR))

/** A gesture bar's inset — 45px at the test phone's 3x density. */
private val GESTURE_BAR_FLOOR = 15.dp

/**
 * Each tab's own vertical padding, and the counterweight to [PILL_INSET].
 *
 * The pill has no height of its own — it is whatever its contents come to — so
 * taking 2dp off the inset above would have shortened the whole bar by 4. The
 * same 2dp is added back here instead, which leaves the bar's outer height
 * exactly where it was and moves the boundary rather than the bar. The two
 * numbers are a pair: change one and the bar's height moves unless the other
 * moves against it.
 */
internal val TAB_VERTICAL_PADDING = 6.5.dp

/** The gap between a tab's glyph and its label, in both bars. */
internal val TAB_ICON_LABEL_GAP = 1.dp

/**
 * A tab's glyph box. Apple's glyphs stand 21 to 24pt in a bar 61pt tall, a
 * larger share of it than these had at 25dp in 70; at 28 they come out at
 * Apple's sizes, and with the padding above the bar is 62dp.
 */
internal val TAB_ICON_SIZE = 28.dp

/** A tab's label: Apple's 10pt, letter-spaced as SF Pro Text sets it. */
@Composable
internal fun tabLabelStyle(): TextStyle =
    MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp)

/**
 * The spring the selection indicator and the tab glyphs both travel on.
 *
 * Damping 0.72 rather than the 0.5 it was: half-damped overshoots two or three
 * times, and a run of diminishing bounces is what makes a control read as a
 * spring rather than as a material. This settles on the second approach — one
 * soft pass beyond the mark and done — which is the difference between bouncy
 * and alive.
 *
 * Stiffness 320 puts the whole movement at roughly a third of a second, quick
 * enough that the tap and the arrival feel like one event.
 */
internal val GlassSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 320f)

/**
 * How far the indicator elongates along its travel, at full stride.
 *
 * This is the part that reads as liquid rather than as a sliding rectangle. A
 * shape crossing a gap under its own momentum does not stay the shape it was:
 * it draws out along the direction it is going and gathers itself back at the
 * end. Driven off how far there is still to go, so it is widest in the middle
 * of the trip and exactly itself once it arrives — no state to keep, and it
 * falls out of a drag for free, since dragging is nothing but a long way still
 * to go.
 *
 * Sixteen percent is enough to be felt and not enough to be caught at: past
 * about a fifth the pill starts reading as a stretched image of itself.
 */
internal const val STRETCH = 0.16f

/**
 * How much of the stretch is taken back out of the indicator's height.
 *
 * Half, not all. Conserving area exactly is what a drop of water does, and it
 * is too much here — the indicator sits behind a glyph that is not deforming
 * with it, and a full counter-squash reads as the pill being crushed rather
 * than drawn. Half keeps the sense of something with a volume to redistribute
 * while leaving the glyph its ground.
 */
internal const val SQUASH = 0.5f

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun FloatingBottomBar(
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    /** Apple Music–style single-row horizontal tablet pill (used when Navigation Bar is at Top). */
    horizontalPill: Boolean = false,
    /** Uses top status-bar inset instead of bottom navigation-bar inset when docked at top center. */
    atTop: Boolean = false,
    /** Extra clearance on both sides so top pill never overlaps Settings back button on compact screens. */
    extraHorizontalClearance: Dp = 0.dp,
    /** Optional callback adding Apple Music's far-left `≡` sidebar button inside the pill. */
    onOpenSidebar: (() -> Unit)? = null,
    /** Called when the user taps the currently active tab (scroll-to-top). */
    onActiveTabTap: () -> Unit = {},
) {
    val pillShape = RoundedCornerShape(percent = 50)
    val container = MaterialTheme.colorScheme.surface
    val reduceDynamicBlur = AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle().value || AppSettings.disableBlendEffects.collectAsStateWithLifecycle().value
    val barOpacity by AppSettings.barOpacity.collectAsStateWithLifecycle()
    val isLight = MaterialTheme.colorScheme.background.luminance() >= 0.5f
    val tabletMode by AppSettings.tabletMode.collectAsStateWithLifecycle()
    val widthDp by AppSettings.navBarWidthDp.collectAsStateWithLifecycle()
    val heightDeltaDp by AppSettings.navBarHeightDp.collectAsStateWithLifecycle()
    val tabletNavHeightDp by AppSettings.tabletNavBarHeightDp.collectAsStateWithLifecycle()
    val topNavDepth by AppSettings.topNavSizeDepth.collectAsStateWithLifecycle()
    val useGlass = LocalLiquidGlassEnabled.current && isGlassSupported()
    val glassSpec: AnimationSpec<Float> = GlassSpring

    var dragOffset by remember { mutableFloatStateOf(0f) }
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    val gapPx = with(density) { 6.dp.toPx() }
    val n = tabs.size

    // With weight(1f) + spacedBy(gap):
    //   tabWidth = (rowWidth - gap*(n-1)) / n
    //   tab i left edge = i * (tabWidth + gap) = i * (rowWidth + gap) / n
    val tabWidthPx = if (rowSize.width > 0 && n > 0) {
        (rowSize.width - gapPx * (n - 1)) / n
    } else 0f
    val tabStepPx = if (rowSize.width > 0 && n > 0) {
        (rowSize.width + gapPx) / n
    } else 0f

    // The drag below runs in one coroutine for the life of the bar, so it
    // reads everything that can change under it through these. Read plainly,
    // each would stay what it was on the first touch.
    val currentTabStepPx by rememberUpdatedState(tabStepPx)
    val currentLastIndex by rememberUpdatedState(tabs.lastIndex)
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)

    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }

    LaunchedEffect(selectedIndex) {
        dragOffset = 0f
        lastHapticTab = selectedIndex
    }

    val verticalInset = if (tabletMode) 0.dp else (PILL_INSET + (heightDeltaDp / 2f).dp).coerceAtLeast(1.dp)
    BoxWithConstraints(
        contentAlignment = if (atTop) Alignment.TopCenter else Alignment.BottomCenter,
        modifier = modifier.fillMaxWidth(),
    ) {
        val maxBarWidth = (maxWidth - NAV_BAR_GUTTER * 2 - extraHorizontalClearance * 2).coerceAtLeast(0.dp)
        val targetWidth = widthDp.dp.coerceAtMost(maxBarWidth)
        Box(
            modifier = Modifier
                .then(
                    if (atTop) {
                        Modifier
                            .windowInsetsPadding(com.music.ochord.ui.theme.stableStatusBarInsets())
                            .padding(top = 6.dp)
                    } else {
                        Modifier
                            .windowInsetsPadding(floatingBarInsets)
                            .padding(bottom = NAV_BAR_LIFT)
                    },
                )
                .width(targetWidth)
                .then(if (tabletMode) Modifier.height(tabletNavHeightDp.dp) else Modifier)
                .then(if (useGlass && !reduceDynamicBlur) Modifier else Modifier.barFeedback(pillShape))
            .clip(pillShape)
            .then(
                if (reduceDynamicBlur) {
                    Modifier.background(if (isLight && !com.music.ochord.ui.theme.LocalAdaptiveGlass.current) Color.White else container)
                } else if (useGlass) {
                    Modifier.liquidGlass(shape = pillShape)
                } else {
                    Modifier.deepFrostedGlass(
                        shape = pillShape,
                        isLight = isLight,
                        opacity = barOpacity,
                        hazeState = hazeState,
                        fallbackColor = container,
                    )
                },
            )

            .padding(horizontal = PILL_INSET, vertical = verticalInset),
            contentAlignment = Alignment.Center,
    ) {
        val unselectedColor = if (com.music.ochord.ui.theme.LocalAdaptiveGlass.current) MaterialTheme.colorScheme.onSurface else if (isLight) Color.Black else Color.White
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        if (horizontalPill && onOpenSidebar != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(start = 6.dp, end = 2.dp)
                    .size(36.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.play(Haptic.Tap)
                            onOpenSidebar()
                        },
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Open sidebar",
                    tint = unselectedColor,
                    modifier = Modifier.size((18f + 6f * topNavDepth).dp),
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .onSizeChanged { rowSize = it }
                .pointerInput(Unit) {
                    var totalDrag = 0f
                    var dragStartIndex = currentSelectedIndex
                    detectHorizontalDragGestures(
                        onDragStart = {
                            totalDrag = 0f
                            dragStartIndex = currentSelectedIndex
                        },
                        onDragCancel = { dragOffset = 0f },
                        onDragEnd = {
                            val step = currentTabStepPx
                            if (step > 0f) {
                                val absoluteIndexFloat = (dragStartIndex + totalDrag / step)
                                    .coerceIn(0f, currentLastIndex.toFloat())
                                val newIndex = absoluteIndexFloat.roundToInt()
                                if (newIndex != currentSelectedIndex) {
                                    currentOnTabSelected(newIndex)
                                }
                            }
                            dragOffset = 0f
                        },
                        onHorizontalDrag = { _, delta ->
                            val step = currentTabStepPx
                            if (step <= 0f) return@detectHorizontalDragGestures
                            totalDrag += delta
                            val absoluteIndexFloat = (dragStartIndex + totalDrag / step)
                                .coerceIn(0f, currentLastIndex.toFloat())
                            dragOffset = absoluteIndexFloat * step - currentSelectedIndex * step

                            val approxTab = absoluteIndexFloat.roundToInt()
                            if (approxTab != lastHapticTab) {
                                haptics.play(Haptic.Tick)
                                lastHapticTab = approxTab
                            }
                        },
                    )
                },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Pure black icons & labels on light theme (pure white on dark theme),
            // using the current accent on selection, with no pill.
            val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
            val selectedColor = com.music.ochord.ui.theme.LocalAccentColor.current
            val unselectedColor = if (com.music.ochord.ui.theme.LocalAdaptiveGlass.current) MaterialTheme.colorScheme.onSurface else if (isLight) Color.Black else Color.White
            val hoverTint = Color.Transparent
            tabs.forEachIndexed { index, tab ->
                BottomBarItem(
                    tab = tab,
                    selected = index == selectedIndex,
                    glassSpec = glassSpec,
                    horizontalPill = horizontalPill,
                    topNavDepth = topNavDepth,
                    selectedTint = selectedColor,
                    unselectedTint = unselectedColor,
                    hoverTint = hoverTint,
                    onClick = { onTabSelected(index) },
                    onActiveTabTap = onActiveTabTap,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        }
        }
    }
}

@Composable
private fun BottomBarItem(
    tab: BottomTab,
    selected: Boolean,
    glassSpec: AnimationSpec<Float>,
    onClick: () -> Unit,
    onActiveTabTap: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPill: Boolean = false,
    topNavDepth: Float = AppSettings.DEFAULT_TOP_NAV_SIZE_DEPTH,
    /** Overrides the theme's primary/onSurfaceVariant tint. */
    selectedTint: Color? = null,
    unselectedTint: Color? = null,
    hoverTint: Color = Color.Transparent,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = glassSpec,
        label = "tabScale",
    )
    val haptics = rememberHaptics()
    val defaultAccent = com.music.ochord.ui.theme.LocalAccentColor.current
    val tint by animateColorAsState(
        targetValue = if (selected) {
            selectedTint ?: defaultAccent
        } else {
            unselectedTint ?: Color.Black
        },
        animationSpec = tween(160),
        label = "tabTint",
    )

    if (horizontalPill) {
        val isSearchTab = tab.label.equals("Search", ignoreCase = true)
        val labelSp = (12.5f + 5.0f * topNavDepth).sp
        val iconDp = (18.0f + 6.0f * topNavDepth).dp
        val activeWeight = androidx.compose.ui.text.font.FontWeight((500 + 300 * topNavDepth).roundToInt().coerceIn(400, 900))
        val inactiveWeight = androidx.compose.ui.text.font.FontWeight((400 + 250 * topNavDepth).roundToInt().coerceIn(400, 800))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = modifier
                .clip(RoundedCornerShape(percent = 50))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    if (selected) {
                        onActiveTabTap()
                    } else {
                        haptics.play(Haptic.Select)
                    }
                    onClick()
                }
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            if (isSearchTab) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = tint,
                    modifier = Modifier
                        .size(iconDp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
                )
            } else {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = labelSp,
                        fontWeight = if (selected) activeWeight else inactiveWeight,
                    ),
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        return
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (selected) {
                    onActiveTabTap()
                } else {
                    haptics.play(Haptic.Select)
                }
                onClick()
            }
            .padding(vertical = TAB_VERTICAL_PADDING),
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier
                .size(TAB_ICON_SIZE)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        )
        Spacer(Modifier.height(TAB_ICON_LABEL_GAP))
        Text(
            text = tab.label,
            style = tabLabelStyle(),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
