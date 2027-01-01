package com.music.ochord.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.ui.haptics.Haptic
import com.music.ochord.ui.haptics.rememberHaptics
import com.music.ochord.ui.icons.SfIcons
import com.music.ochord.ui.theme.LocalAccentColor
import com.music.ochord.ui.theme.stableStatusBarInsets
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

private val SIDEBAR_WIDTH = 264.dp
private val SIDEBAR_CORNER = 28.dp
private val SIDEBAR_MARGIN = 10.dp

/**
 * Apple Music–style frosted floating Tablet Sidebar overlay triggered by the
 * `≡` button on the far left of the top Tablet Navigation Bar pill.
 */
@Composable
fun TabletSidebar(
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    accountName: String?,
    accountAvatarUrl: String?,
    onOpenAccountMenu: () -> Unit,
    hazeState: HazeState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceDynamicBlur = AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle().value || AppSettings.disableBlendEffects.collectAsStateWithLifecycle().value
    val menuOpacity by AppSettings.menuOpacity.collectAsStateWithLifecycle()
    val motionLevel by AppMotion.level.collectAsStateWithLifecycle()
    val useGlass = LocalLiquidGlassEnabled.current && isGlassSupported()
    val isLight = MaterialTheme.colorScheme.background.luminance() >= 0.5f
    val accent = LocalAccentColor.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val hiddenOffsetPx = with(density) { (SIDEBAR_WIDTH + SIDEBAR_MARGIN * 2).toPx() }

    val progress = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, AppMotion.popupSpring(motionLevel))
    }

    val closeWithMotion: (() -> Unit) -> Unit = { after ->
        if (!closing) {
            closing = true
            scope.launch {
                progress.animateTo(0f, AppMotion.exitTween<Float>(motionLevel))
                after()
            }
        }
    }

    val shape = RoundedCornerShape(SIDEBAR_CORNER)
    val ink = if (isLight) Color.Black else Color.White

    Box(modifier = modifier.fillMaxSize()) {
        // Dim scrim behind the sidebar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                .background(Color.Black.copy(alpha = if (isLight) 0.14f else 0.34f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { closeWithMotion(onDismiss) },
                ),
        )

        // Floating frosted sidebar card
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .windowInsetsPadding(stableStatusBarInsets())
                .windowInsetsPadding(floatingBarInsets)
                .padding(start = SIDEBAR_MARGIN, top = 6.dp, bottom = 10.dp)
                .width(SIDEBAR_WIDTH)
                .fillMaxHeight()
                .graphicsLayer {
                    val p = progress.value
                    translationX = -(1f - p) * hiddenOffsetPx
                    alpha = p.coerceIn(0f, 1f)
                }
                .iosMenuShadow(shape)
                .clip(shape)
                .then(
                    when {
                        reduceDynamicBlur -> Modifier.background(if (isLight) Color.White else MaterialTheme.colorScheme.surface)
                        useGlass -> Modifier.liquidGlass(
                            shape = shape,
                            surfaceTint = (if (isLight) Color(0xFFFAFAFA) else Color(0xFF161618))
                                .copy(alpha = menuOpacity.coerceIn(0.45f, 0.96f)),
                        )
                        else -> Modifier.deepFrostedGlass(
                            shape = shape,
                            isLight = isLight,
                            opacity = menuOpacity.coerceIn(0.55f, 0.96f),
                            hazeState = hazeState,
                            fallbackColor = if (isLight) Color.White else Color(0xFF1C1C1E),
                        )
                    },
                )

                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            // Top-left ≡ close button in accent blue (matches Apple Music tablet sidebar).
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = {
                            haptics.play(Haptic.Tap)
                            closeWithMotion(onDismiss)
                        },
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Close sidebar",
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.height(10.dp))

            // Primary navigation categories
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tabs.forEachIndexed { index, tab ->
                    val active = index == selectedIndex
                    val rowBg = if (active) accent else Color.Transparent
                    val rowTint = if (active) Color.White else ink
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(rowBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    haptics.play(Haptic.Select)
                                    onTabSelected(index)
                                    closeWithMotion(onDismiss)
                                },
                            )
                            .padding(horizontal = 16.dp),
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = rowTint,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = rowTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom user profile row → opens compact Account & Settings popup
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = {
                            haptics.play(Haptic.Tap)
                            onOpenAccountMenu()
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                if (!accountAvatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = accountAvatarUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .thumbnailBorder(CircleShape),
                    )
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ink.copy(alpha = 0.08f)),
                    ) {
                        Icon(
                            imageVector = SfIcons.AccountPlaceholder,
                            contentDescription = null,
                            tint = ink.copy(alpha = 0.8f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = accountName?.takeIf { it.isNotBlank() } ?: "Account",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "View Account & Settings",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = ink.copy(alpha = 0.58f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
