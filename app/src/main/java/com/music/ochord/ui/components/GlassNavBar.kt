/*
 * The bar's structure and its inline/expanded behaviour are
 * EchoMusicApp/Echo-Music's AppFloatingNavBar + FloatingMiniPlayer (GPL-3.0),
 * over the FloatingTabBar vendored in [com.music.ochord.ui.components.floatingtabbar].
 * BitChord's own tabs, song model, transport and haptics are wired through it in
 * place of Echo's Screens routing and PlayerConnection.
 */
@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.music.ochord.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.music.ochord.ui.player.miniControlsAlpha
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.R
import com.music.ochord.data.model.Song
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.ui.components.floatingtabbar.FloatingTabBar
import com.music.ochord.ui.components.floatingtabbar.FloatingTabBarDefaults
import com.music.ochord.ui.components.floatingtabbar.FloatingTabBarScrollConnection
import com.music.ochord.ui.haptics.Haptic
import com.music.ochord.ui.haptics.rememberHaptics
import com.music.ochord.playback.MusicOnlyPlayback
import com.music.ochord.ui.player.PlayerDock
import com.music.ochord.ui.player.rememberPlayerSkipMotion
import com.music.ochord.ui.player.PlayerPlayPauseGlyph
import com.music.ochord.ui.player.rememberPlayerPlayPauseMotion
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.fillMaxSize

/**
 * The liquid glass navigation bar: the iOS 26 shape where the now playing
 * controls and the tabs are one component rather than two stacked bars.
 *
 * Expanded, it is a full width now playing pill sitting over the tab pill, with
 * Search as the pill's last tab. Scrolling down collapses it inline — the tabs
 * fold down to just the selected one, the now playing controls narrow into the
 * gap between it and Search, and the whole thing becomes a single row the width
 * of the screen. Scrolling back up expands it. The fold is driven by
 * [scrollConnection], which the page's scroll has to be dispatched into for any
 * of this to move; see MainActivity's `nestedScroll`.
 *
 * Every surface here samples the app backdrop through [Modifier.liquidGlass], so
 * this is only ever used where that is supported and switched on — off either,
 * MainActivity draws [MiniPlayer] and [FloatingBottomBar] instead.
 *
 * [song] null means nothing is playing, and the accessory is simply absent: the
 * bar is then the tab pill and Search alone, and the collapse still works.
 */
@Composable
fun GlassNavBar(
    position: com.music.ochord.playback.PlaybackPosition? = null,
    durationMs: Long = 0L,
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    scrollConnection: FloatingTabBarScrollConnection,
    song: Song?,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    /** @see com.music.ochord.data.listentogether.ListenTogether.State.controlsLocked */
    controlsLocked: Boolean = false,
    onBlockedControl: () -> Unit = {},
    /** Where the player's artwork lands when it closes into this bar. */
    dock: PlayerDock? = null,
    /** Dragging the bar's player up into the full player. */
    pull: MiniPlayerPull? = null,
    /** False while the expanded player covers either accessory density. */
    animationsActive: Boolean = true,
    /** Universal split reveal callback (0 = player open, 1 = bars resting). */
    navReveal: () -> Float = { 1f },
    /** Slides nav bar off the top edge when floating at top center in Tablet Mode. */
    navBarAtTop: Boolean = false,
    /** Renders Apple Music–style single-row horizontal tablet tab labels inside the pill. */
    horizontalPill: Boolean = false,
    /** Hide tabs (bottom Mini-Player-only instance when Navigation Bar is at Top). */
    hideTabs: Boolean = false,
    /** Hide accessory (top Navigation-Bar-only instance when Navigation Bar is at Top). */
    hideAccessory: Boolean = false,
    /** Extra horizontal clearance on both sides so top pill never collides with Settings back button. */
    extraHorizontalClearance: Dp = 0.dp,
    /** Bottom lift above floatingBarInsets (higher when solo Mini-Player sits at bottom in Top Nav mode). */
    bottomLift: Dp = NAV_BAR_LIFT,
    /** Optional callback adding Apple Music's far-left `≡` sidebar button inside the top tablet pill. */
    onOpenSidebar: (() -> Unit)? = null,
    /** Tablet Mode extra controls (Shuffle/Repeat/Menu/Lyrics/Autoplay). */
    tabletState: TabletMiniPlayerState? = null,
    modifier: Modifier = Modifier,
    /** Called when the user taps the currently active tab (scroll-to-top). */
    onActiveTabTap: () -> Unit = {},
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)? = null,
) {
    // Held for the same reason [tabs] is. The glass factory below closes over
    // this shape, and a fresh RoundedCornerShape each pass means a fresh factory
    // lambda, which the tab bar sees as a changed argument and recomposes on.
    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val contentColor = glassContentColor()
    val selectedColor = com.music.ochord.ui.theme.LocalAccentColor.current
    val selectedTint by rememberUpdatedState(selectedColor)
    val inactiveTint by rememberUpdatedState(contentColor.copy(alpha = 0.86f))
    val haptics = rememberHaptics()

    // The tab content lambdas below are captured once per contentKey and held
    // until it changes, so a click handler that reached back to this call's
    // `onTabSelected` would go stale the moment anything it closes over moved.
    // Held through a state that is always current instead, which also keeps the
    // handler out of the key.
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)
    val currentActiveTap by rememberUpdatedState(onActiveTabTap)

    // Search is the odd one out when collapsed: a circle of its own at the end
    // of the row. It is the last tab in BitChord's order, which is where the
    // shape wants it anyway. Expanded, it is folded back into the pill.
    val standaloneIndex = tabs.lastIndex

    // A factory, not a value — see the note in FloatingTabBar's header. Each of
    // the three surfaces gets its own glass modifier and so its own shape cache.
    // The theme's own glass tint, as the liquid top bar has it — no white wash.
    val glassSurface: @Composable () -> Modifier = { Modifier.liquidGlass(shape = pillShape) }

    val tabletMode by AppSettings.tabletMode.collectAsStateWithLifecycle()
    val navWidthDp by AppSettings.navBarWidthDp.collectAsStateWithLifecycle()
    val navHeightDeltaDp by AppSettings.navBarHeightDp.collectAsStateWithLifecycle()
    val tabletNavHeightDp by AppSettings.tabletNavBarHeightDp.collectAsStateWithLifecycle()
    val topNavDepth by AppSettings.topNavSizeDepth.collectAsStateWithLifecycle()
    val miniWidthDp by AppSettings.miniPlayerWidthDp.collectAsStateWithLifecycle()
    val navVerticalPadding = if (tabletMode) 0.dp else (TAB_VERTICAL_PADDING + (navHeightDeltaDp / 2f).dp).coerceAtLeast(2.dp)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val navSlidePx = with(density) { 76.dp.toPx() }
    BoxWithConstraints(
        contentAlignment = if (navBarAtTop) Alignment.TopCenter else Alignment.BottomCenter,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (navBarAtTop) {
                    Modifier
                        .windowInsetsPadding(com.music.ochord.ui.theme.stableStatusBarInsets())
                        .padding(horizontal = NAV_BAR_GUTTER + extraHorizontalClearance)
                        .padding(top = 6.dp)
                } else {
                    Modifier
                        .windowInsetsPadding(floatingBarInsets)
                        .padding(horizontal = NAV_BAR_GUTTER)
                        .padding(bottom = bottomLift)
                },
            ),
    ) {
    val maxInnerWidth = maxWidth
    val navTargetWidth = navWidthDp.dp.coerceAtMost(maxInnerWidth)
    val miniTargetWidth = miniWidthDp.dp.coerceAtMost(maxInnerWidth)
    val inlineMaxWidth = maxOf(navTargetWidth, miniTargetWidth).coerceAtMost(maxInnerWidth)
    val sidebarButton: (@Composable () -> Unit)? = if (horizontalPill && onOpenSidebar != null) {
        {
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
                    tint = contentColor,
                    modifier = Modifier.size((18f + 6f * topNavDepth).dp),
                )
            }
        }
    } else {
        null
    }
    FloatingTabBar(
        selectedTabKey = selectedIndex,
        scrollConnection = scrollConnection,
        modifier = Modifier.fillMaxWidth(),
        tabBarContentModifier = glassSurface,
        expandedTabBarWidth = navTargetWidth,
        expandedTabBarHeight = if (tabletMode) tabletNavHeightDp.dp else null,
        expandedAccessoryWidth = miniTargetWidth,
        leadingPillAction = sidebarButton,
        inlineMaxWidth = inlineMaxWidth,
        navReveal = navReveal,
        navBarAtTop = navBarAtTop,
        accessoryReveal = { if (dock == null) navReveal() else miniControlsAlpha(dock.openFraction()) },
        navSlidePx = navSlidePx,
        hideTabs = hideTabs,
        hideAccessory = hideAccessory,
        inlineAccessory = song?.let { current ->
            { accessoryModifier, _ ->
                GlassNowPlaying(
                    song = current,
                    position = position,
                    durationMs = durationMs,
                    isInline = true,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    animationsActive = animationsActive,
                    contentColor = contentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onExpand = onExpand,
                    controlsLocked = controlsLocked,
                    onBlockedControl = onBlockedControl,
                    dock = dock,
                    pull = pull,
                    tabletState = tabletState,
                    modifier = accessoryModifier.then(glassSurface()),
                    autoMixArtwork = autoMixArtwork,
                )
            }
        },
        expandedAccessory = song?.let { current ->
            { accessoryModifier, _ ->
                GlassNowPlaying(
                    song = current,
                    position = position,
                    durationMs = durationMs,
                    isInline = false,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    animationsActive = animationsActive,
                    contentColor = contentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onExpand = onExpand,
                    controlsLocked = controlsLocked,
                    onBlockedControl = onBlockedControl,
                    dock = dock,
                    pull = pull,
                    tabletState = tabletState.takeIf { miniTargetWidth >= 520.dp },
                    modifier = accessoryModifier.fillMaxWidth().then(glassSurface()),
                    autoMixArtwork = autoMixArtwork,
                )
            }
        },
        // Transparent: the glass surface underneath is the background, and a
        // colour over it would be the thing you saw instead of the backdrop.
        colors = FloatingTabBarDefaults.colors(
            backgroundColor = Color.Transparent,
            accessoryBackgroundColor = Color.Transparent,
            indicatorColor = Color.Transparent,
        ),
        // Flat, because the glass is not. Every surface here already draws its
        // own [Shadow.Default] as part of the backdrop pass, and the library's
        // Modifier.shadow on top of that is a second offscreen layer and a
        // second shadow render for each of them — three at rest, six mid-fold,
        // paying twice for a shadow you can only see once.
        elevations = FloatingTabBarDefaults.elevations(
            inlineElevation = 0.dp,
            expandedElevation = 0.dp,
        ),
        // Expanded, this is meant to be the plain [FloatingBottomBar] with a
        // different material — same outer width, same pill inset, same tab
        // padding, same glyph — so the two bars measure identically and the
        // toggle changes the surface rather than the layout. The horizontal tab
        // padding is gone with it: the tabs divide the pill by weight now, the
        // way the plain bar's do, so a per-tab horizontal padding would only
        // inset the ripple.
        sizes = FloatingTabBarDefaults.sizes(
            tabBarContentPadding = PaddingValues(PILL_INSET),
            tabExpandedContentPadding = PaddingValues(vertical = navVerticalPadding),
            // Collapsed, Apple's row is narrower and more spaced: 48pt circles
            // 28pt in from the screen's sides, 14pt apart, centred on the line
            // the expanded bar's middle runs along.
            inlineComponentSpacing = INLINE_SPACING,
            inlineBarPadding = PaddingValues(
                start = INLINE_GUTTER - NAV_BAR_GUTTER,
                end = INLINE_GUTTER - NAV_BAR_GUTTER,
                bottom = INLINE_LIFT,
            ),
        ),
        // Held too: this is declared `Any?`, so a fresh list every pass is a
        // changed argument by identity and defeats skipping on its own.
        contentKey = remember(selectedIndex, tabs, horizontalPill, topNavDepth) {
            listOf(selectedIndex, tabs, horizontalPill, topNavDepth)
        },
        // Expanded, Search shares the tab pill; collapsed, it is the circle at
        // the end of the row.
        mergeStandaloneWhenExpanded = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = index == selectedIndex
            val onClick = {
                if (isSelected) {
                    currentActiveTap()
                } else {
                    haptics.play(Haptic.Select)
                }
                currentOnTabSelected(index)
            }
            val isSearchTab = tab.label.equals("Search", ignoreCase = true)
            val topLabelSp = (12.5f + 5.0f * topNavDepth).sp
            val topIconDp = (18.0f + 6.0f * topNavDepth).dp
            val topActiveWeight = FontWeight((500 + 300 * topNavDepth).roundToInt().coerceIn(400, 900))
            val topInactiveWeight = FontWeight((400 + 250 * topNavDepth).roundToInt().coerceIn(400, 800))
            val icon = @Composable {
                val tint = if (isSelected) selectedTint else inactiveTint
                if (!horizontalPill || isSearchTab) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(if (horizontalPill) topIconDp else TAB_ICON_SIZE),
                    )
                } else {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = topLabelSp,
                            fontWeight = if (isSelected) topActiveWeight else topInactiveWeight,
                        ),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val title = @Composable {
                val tint = if (isSelected) selectedTint else inactiveTint
                if (!horizontalPill) {
                    Text(
                        text = tab.label,
                        style = tabLabelStyle(),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP),
                    )
                }
            }
            if (index == standaloneIndex) {
                // Titled for the expanded bar, where it is the pill's last tab.
                standaloneTab(key = index, icon = icon, onClick = onClick, title = title, indication = null)
            } else {
                tab(key = index, icon = icon, title = title, onClick = onClick, indication = null)
            }
        }
    }
    }
}

/**
 * The now playing controls docked into [GlassNavBar] as its accessory.
 *
 * Two densities of the same row rather than two components, so the shared
 * element carrying it between the bar's states has one thing to interpolate:
 * [isInline] drops the skip button and draws the play button smaller. The
 * artwork and the type are the same at both, as they are in Apple's accessory,
 * which only changes width between its two placements.
 *
 * The content is [MiniPlayer]'s — same artwork, same transport, same haptics —
 * and not Echo's, which reaches into a player connection this app doesn't have.
 * The press response is Echo's, and belongs to the glass rather than the row:
 * a surface you can push on is the whole point of the material.
 */
@Composable
private fun GlassNowPlaying(
    position: com.music.ochord.playback.PlaybackPosition?,
    durationMs: Long,
    song: Song,
    isInline: Boolean,
    isPlaying: Boolean,
    isLoading: Boolean,
    animationsActive: Boolean,
    contentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    controlsLocked: Boolean,
    onBlockedControl: () -> Unit,
    dock: PlayerDock?,
    pull: MiniPlayerPull?,
    tabletState: TabletMiniPlayerState? = null,
    modifier: Modifier = Modifier,
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)?,
) {
    val haptics = rememberHaptics()
    val pressSource = remember { MutableInteractionSource() }
    val nextMotion = rememberPlayerSkipMotion(active = animationsActive, reduceMotion = false)
    val prevMotion = rememberPlayerSkipMotion(active = animationsActive, reduceMotion = false)
    val playPauseMotion = rememberPlayerPlayPauseMotion(
        isPlaying = isPlaying,
        active = animationsActive && !isLoading,
        reduceMotion = false,
    )
    val titleStyle = MaterialTheme.typography.titleMedium.copy(
        fontSize = ACCESSORY_TITLE_SIZE,
        fontWeight = ACCESSORY_TITLE_WEIGHT,
        letterSpacing = ACCESSORY_TITLE_TRACKING,
    )
    val artistStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = ACCESSORY_ARTIST_SIZE,
        letterSpacing = ACCESSORY_ARTIST_TRACKING,
    )
    val miniHeightDp by AppSettings.miniPlayerHeightDp.collectAsStateWithLifecycle()
    val contentOffsetDp by AppSettings.miniPlayerContentOffsetDp.collectAsStateWithLifecycle()
    val navHeightDeltaDp by AppSettings.navBarHeightDp.collectAsStateWithLifecycle()
    val tabletMode by AppSettings.tabletMode.collectAsStateWithLifecycle()
    val showShuffleRepeat by AppSettings.tabletMiniShowShuffleRepeat.collectAsStateWithLifecycle()
    val showMenu by AppSettings.tabletMiniShowMenu.collectAsStateWithLifecycle()
    val showLyrics by AppSettings.tabletMiniShowLyrics.collectAsStateWithLifecycle()
    val showAutoplay by AppSettings.tabletMiniShowAutoplay.collectAsStateWithLifecycle()
    val artStyle by AppSettings.miniPlayerArtStyle.collectAsStateWithLifecycle()
    val artSizeDp by AppSettings.miniPlayerArtSizeDp.collectAsStateWithLifecycle()
    val miniIconSizeDp by AppSettings.miniPlayerIconSizeDp.collectAsStateWithLifecycle()
    val spinningArt by AppSettings.miniPlayerSpinningArt.collectAsStateWithLifecycle()
    val barHeightDp = if (isInline) 48 else miniHeightDp.coerceIn(
        AppSettings.MIN_MINI_PLAYER_HEIGHT_DP,
        AppSettings.MAX_MINI_PLAYER_HEIGHT_DP,
    )
    val heightT = if (isInline) 1f else ((barHeightDp - 20f) / 40f).coerceIn(0f, 1f)
    val effectiveArtDp = if (isInline) {
        artSizeDp.coerceIn(28, (44 + navHeightDeltaDp.coerceAtLeast(0)))
    } else {
        minOf(artSizeDp, (barHeightDp - 4).coerceAtLeast(14))
    }
    val artSize = effectiveArtDp.dp
    val artShape = miniPlayerArtShape(artStyle, artSize)
    val hideArtistLine = !isInline && barHeightDp < 28
    val maxFitIcon = if (isInline) 24f else (barHeightDp - 6).coerceAtLeast(12).toFloat()
    val baseIcon = minOf(miniIconSizeDp.toFloat(), maxFitIcon)
    val glyphSlotW = if (isInline) 30.dp else (baseIcon + 4f + 6f * heightT).dp
    val glyphSlotH = if (isInline) 32.dp else (barHeightDp - 2).coerceAtLeast(18).dp
    val glyphSize = if (isInline) minOf(24f, baseIcon + 2f).dp else minOf(baseIcon * 1.18f, (barHeightDp - 4).coerceAtLeast(12).toFloat()).dp
    val nextGlyphSize = baseIcon.dp
    val spinnerSize = (baseIcon * 0.82f).coerceAtLeast(11f).dp
    val contentOffsetPx = with(androidx.compose.ui.platform.LocalDensity.current) { contentOffsetDp.dp.toPx() }
    val useTabletLayout = !isInline && tabletMode && tabletState != null
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .miniPlayerGestures(
                pull = pull,
                onNext = {
                    haptics.play(Haptic.SkipNext)
                    onNext()
                },
                onPrevious = {
                    haptics.play(Haptic.SkipPrevious)
                    onPrevious()
                },
                locked = controlsLocked,
                onBlocked = onBlockedControl,
            )
            .playerDockPill(dock)
            .then(modifier)
            .clickable(
                interactionSource = pressSource,
                indication = null,
                onClick = onExpand,
            ),
    ) {
        PlaybackProgress(position, durationMs, animationsActive)
        if (useTabletLayout && tabletState != null) {
            TabletMiniPlayerContent(
                song = song,
                isPlaying = isPlaying,
                isLoading = isLoading,
                controlsLocked = controlsLocked,
                contentColor = contentColor,
                secondaryColor = contentColor.copy(alpha = 0.7f),
                accentColor = com.music.ochord.ui.theme.LocalAccentColor.current,
                barHeightDp = barHeightDp,
                artSize = artSize,
                artStyle = artStyle,
                artShape = artShape,
                spinning = spinningArt && isPlaying && animationsActive,
                contentOffsetPx = contentOffsetPx,
                showShuffleRepeat = showShuffleRepeat,
                showMenu = showMenu,
                showLyrics = showLyrics,
                showAutoplay = showAutoplay,
                tabletState = tabletState,
                playPauseMotion = playPauseMotion,
                nextMotion = nextMotion,
                prevMotion = prevMotion,
                dock = dock,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                autoMixArtwork = autoMixArtwork,
            )
        } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isInline) Modifier else Modifier.height(barHeightDp.dp))
                .padding(
                    start = if (isInline) 12.dp else (8f + 6f * heightT).dp,
                    end = if (isInline) 8.dp else (8f + 4f * heightT).dp,
                ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { translationX = if (isInline) 0f else contentOffsetPx },
            ) {
                Box(
                    modifier = Modifier
                        .size(artSize)
                        .playerDockArt(dock, miniPlayerArtCorner(artStyle, artSize), Modifier.clip(artShape))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    MiniPlayerArtwork(
                        song = song,
                        autoMixArtwork = autoMixArtwork,
                        spinning = spinningArt && isPlaying && animationsActive,
                    )
                }
                Spacer(Modifier.width(if (isInline) 6.dp else (6f + 3f * heightT).dp))
                Column(Modifier.weight(1f)) {
                    val secondary = contentColor.copy(alpha = 0.7f)
                    val titleSp = if (isInline) ACCESSORY_TITLE_SIZE.value else (10.5f + 2.5f * heightT)
                    ExplicitSongTitle(
                        song = song,
                        style = titleStyle.copy(
                            fontSize = titleSp.sp,
                            lineHeight = (titleSp + 2f).sp,
                        ),
                        color = contentColor,
                        badgeColor = secondary,
                        fadeOverflow = true,
                    )
                    if (!hideArtistLine) {
                        val artistSp = if (isInline) ACCESSORY_ARTIST_SIZE.value else (9f + 3f * heightT)
                        FadingLine(
                            text = song.artist,
                            style = artistStyle.copy(
                                fontSize = artistSp.sp,
                                lineHeight = (artistSp + 2f).sp,
                            ),
                            color = secondary,
                        )
                    }
                }
            }
            if (isLoading) {
                Box(Modifier.size(width = glyphSlotW, height = glyphSlotH), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = contentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(spinnerSize),
                    )
                }
            } else {
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                        playPauseMotion.onTap()
                        onPlayPause()
                    },
                    modifier = Modifier.size(width = glyphSlotW, height = glyphSlotH),
                ) {
                    PlayerPlayPauseGlyph(
                        motion = playPauseMotion,
                        play = Icons.Rounded.PlayArrow,
                        pause = Icons.Rounded.Pause,
                        playPainter = rememberVectorPainter(Icons.Rounded.PlayArrow),
                        pausePainter = rememberVectorPainter(Icons.Rounded.Pause),
                        contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                        tint = contentColor,
                        modifier = Modifier.size(glyphSize),
                    )
                }
            }
            if (!isInline) {
                Spacer(Modifier.width((2f + 4f * heightT).dp))
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(Haptic.SkipNext)
                        nextMotion.onTap()
                        onNext()
                    },
                    enabled = !controlsLocked,
                    modifier = Modifier.size(width = glyphSlotW, height = glyphSlotH),
                ) {
                    MiniPlayerNextGlyph(
                        motion = nextMotion,
                        tint = contentColor.copy(alpha = if (controlsLocked) 0.3f else 1f),
                        glyphSize = nextGlyphSize,
                    )
                }
            }
        }
        }
    }
}

/** The collapsed row's margin at either side of the screen, and its items' spacing. */
private val INLINE_GUTTER = 28.dp
private val INLINE_SPACING = 14.dp

/**
 * Half the difference between the expanded tab row, 62dp, and the collapsed
 * one, 48 — a 28dp glyph in 10dp of padding — so the one folds onto the
 * other's centre line.
 */
private val INLINE_LIFT = 7.dp

/**
 * The accessory's type, measured off Apple's, collapsed and expanded alike:
 * 13pt over 12pt, set looser than the scale's 16 and 14 as SF Pro Text spaces
 * these sizes — the title less so than measured, tuned by eye on device: in
 * Semibold +0.4 read loose and the cut's own spacing tight.
 */
private val ACCESSORY_TITLE_SIZE = 13.sp

/**
 * W700, which in this app's family draws the Semibold cut (see SFProDisplay):
 * Apple's accessory sets its title in Semibold, and the scale's W600 — the
 * Medium cut — read thin at 13sp.
 */
private val ACCESSORY_TITLE_WEIGHT = FontWeight.W700
private val ACCESSORY_TITLE_TRACKING = 0.15.sp
private val ACCESSORY_ARTIST_SIZE = 12.sp
private val ACCESSORY_ARTIST_TRACKING = 0.35.sp

/** The accessory's artwork, about Apple's 30pt at both densities, and its corner. */
private val ACCESSORY_ART_SIZE = 30.4.dp
private val ACCESSORY_ART_CORNER = 5.7.dp

/** The expanded play glyph: its triangle about Apple's 15pt tall. */
private val EXPANDED_GLYPH_SIZE = 29.dp
