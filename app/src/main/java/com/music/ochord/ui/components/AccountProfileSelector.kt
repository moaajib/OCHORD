package com.music.ochord.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import com.music.ochord.ui.icons.SfIcons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.ochord.R
import com.music.ochord.auth.GoogleAccountSession
import com.music.ochord.auth.YouTubeProfile
import com.music.ochord.data.settings.AppSettings
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import kotlinx.coroutines.launch

/** Shared compact selector for every visible YouTube account avatar. */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun AccountProfileSelector(
    accounts: List<GoogleAccountSession>,
    activeAccountId: String?,
    activeProfileId: String?,
    hazeState: HazeState,
    onSelect: (GoogleAccountSession, YouTubeProfile) -> Unit,
    onAddAccount: () -> Unit,
    onRemoveAccount: (GoogleAccountSession) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    anchorBottomStart: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var managing by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    val reduceDynamicBlur = AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle().value || AppSettings.disableBlendEffects.collectAsStateWithLifecycle().value
    val menuOpacity by AppSettings.menuOpacity.collectAsStateWithLifecycle()
    val motionLevel by AppMotion.level.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val enterScale = remember { Animatable(0.88f) }
    val enterAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { enterScale.animateTo(1f, AppMotion.popupSpring(motionLevel)) }
        enterAlpha.animateTo(1f, AppMotion.enterTween(motionLevel))
    }

    val dismissWithMotion: (() -> Unit) -> Unit = { after ->
        if (!closing) {
            closing = true
            scope.launch {
                val exit = AppMotion.exitTween<Float>(motionLevel)
                launch { enterScale.animateTo(0.90f, exit) }
                enterAlpha.animateTo(0f, exit)
                after()
            }
        }
    }

    val shape = IosMenuShape
    val surface = MaterialTheme.colorScheme.surface
    val dark = surface.luminance() < 0.5f
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = enterAlpha.value.coerceIn(0f, 1f) }
            .background(Color.Black.copy(alpha = if (dark) 0.30f else 0.14f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { dismissWithMotion(onDismiss) },
            ),
    ) {
        Surface(
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = shape,
            modifier = Modifier
                .align(if (anchorBottomStart) Alignment.BottomStart else Alignment.TopEnd)
                .then(
                    if (anchorBottomStart) {
                        Modifier
                            .windowInsetsPadding(floatingBarInsets)
                            .padding(start = 18.dp, bottom = 76.dp)
                    } else {
                        Modifier
                            .statusBarsPadding()
                            .padding(top = 50.dp, end = PAGE_GUTTER)
                    },
                )
                .widthIn(min = 248.dp, max = 276.dp)
                .heightIn(max = 460.dp)
                .graphicsLayer {
                    val s = enterScale.value
                    scaleX = s
                    scaleY = s
                    transformOrigin = if (anchorBottomStart) {
                        TransformOrigin(0.15f, 1.0f)
                    } else {
                        TransformOrigin(0.92f, 0.0f)
                    }
                }
                .iosMenuShadow(shape)
                .clip(shape)
                .deepFrostedGlass(
                    shape = shape,
                    isLight = !dark,
                    opacity = menuOpacity,
                    hazeState = hazeState,
                    fallbackColor = if (dark) Color(0xFF1C1C1E) else Color.White,
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                item {
                    Text(
                        text = stringResource(R.string.switch_account),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
                accounts.forEach { account ->
                    item {
                        Text(
                            text = account.email.ifBlank { account.name.ifBlank { stringResource(R.string.accounts) } },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 2.dp),
                        )
                    }
                    items(account.profiles.size) { index ->
                        val profile = account.profiles[index]
                        ProfileRow(
                            profile = profile,
                            selected = account.accountId == activeAccountId && profile.profileId == activeProfileId,
                            managing = managing,
                            onClick = { dismissWithMotion { onSelect(account, profile); onDismiss() } },
                            onRemove = { onRemoveAccount(account) },
                        )
                    }
                }
                item { IosMenuSeparator() }
                item { SelectorAction(SfIcons.Add, stringResource(R.string.add_account), iconSize = 20.dp, onClick = { dismissWithMotion(onAddAccount) }) }
                item { SelectorAction(SfIcons.Close, stringResource(R.string.manage_accounts), iconSize = 20.dp) { managing = !managing } }
                item { SelectorAction(SfIcons.Settings, stringResource(R.string.settings), iconSize = 20.dp, onClick = { dismissWithMotion(onOpenSettings) }) }
            }
        }
    }
}

@Composable private fun ProfileRow(profile: YouTubeProfile, selected: Boolean, managing: Boolean,
    onClick: () -> Unit, onRemove: () -> Unit) {
    val description = stringResource(if (selected) R.string.selected_account else R.string.switch_account)
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.RadioButton, onClick = if (managing) onRemove else onClick)
        .semantics { contentDescription = description }
        .padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (profile.avatar != null) AsyncImage(profile.avatar, null, Modifier.size(32.dp).clip(MaterialTheme.shapes.extraLarge))
        else Icon(SfIcons.AccountPlaceholder, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) {
            Text(profile.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(profile.handle.ifBlank { stringResource(if (profile.isBrandAccount) R.string.brand_account else R.string.personal) },
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (selected && !managing) Icon(Icons.Rounded.Check, stringResource(R.string.selected_account), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        if (managing) Text(stringResource(R.string.sign_out), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
    }
}

@Composable private fun SelectorAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    iconSize: Dp = 20.dp,
    onClick: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 42.dp).clickable(role = Role.Button, onClick = onClick)
        .semantics { contentDescription = label }.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(32.dp), contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(iconSize)) }
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
