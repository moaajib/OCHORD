package com.music.ochord.desktop.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.music.ochord.desktop.theme.LocalDesktopAccent
import com.music.ochord.desktop.theme.adaptiveGlassFill

enum class DesktopRoute(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    EXPLORE("Explore", Icons.Rounded.Explore),
    RADIO("Radio", Icons.Rounded.Radio),
    SEARCH("Search", Icons.Rounded.Search),
    LIBRARY("Library", Icons.Rounded.LibraryMusic),
    FAVOURITES("Favourites", Icons.Rounded.Star),
    LOCAL("Local Files", Icons.Rounded.Folder),
    SETTINGS("Settings", Icons.Rounded.Settings),
}

data class SidebarPinItem(
    val id: String,
    val title: String,
    val isAlbum: Boolean,
)

@Composable
fun DesktopSidebar(
    activeRoute: DesktopRoute,
    collapsed: Boolean,
    pins: List<SidebarPinItem>,
    artworkAccent: Color?,
    adaptiveGlassTint: Boolean,
    onToggleCollapse: () -> Unit,
    onSelectRoute: (DesktopRoute) -> Unit,
    onSelectPin: (SidebarPinItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val width by animateDpAsState(if (collapsed) 72.dp else 240.dp, tween(200), label = "sidebarW")
    val surface = adaptiveGlassFill(
        base = MaterialTheme.colorScheme.surface,
        artworkAccent = artworkAccent,
        enabled = adaptiveGlassTint,
        alpha = 0.72f,
    )

    Column(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(18.dp))
            .background(surface)
            .border(0.75.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp, horizontal = 10.dp),
    ) {
        // Collapse toggle header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleCollapse)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.SpaceBetween,
        ) {
            if (!collapsed) {
                Text(
                    "NAVIGATE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.W700,
                )
            }
            Icon(
                if (collapsed) Icons.Rounded.Menu else Icons.AutoMirrored.Rounded.MenuOpen,
                contentDescription = if (collapsed) "Expand sidebar" else "Collapse sidebar",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(6.dp))

        // Primary navigation
        listOf(
            DesktopRoute.HOME,
            DesktopRoute.EXPLORE,
            DesktopRoute.RADIO,
            DesktopRoute.SEARCH,
            DesktopRoute.LIBRARY,
        ).forEach { route ->
            SidebarRow(
                icon = route.icon,
                label = route.label,
                shortcut = if (route == DesktopRoute.SEARCH && !collapsed) "Ctrl+K" else null,
                selected = activeRoute == route,
                collapsed = collapsed,
                onClick = { onSelectRoute(route) },
            )
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        Spacer(Modifier.height(8.dp))

        SidebarRow(
            icon = Icons.Rounded.Star,
            label = "Favourite Songs",
            shortcut = null,
            selected = activeRoute == DesktopRoute.FAVOURITES,
            collapsed = collapsed,
            onClick = { onSelectRoute(DesktopRoute.FAVOURITES) },
        )
        SidebarRow(
            icon = Icons.Rounded.Folder,
            label = "Local Music",
            shortcut = null,
            selected = activeRoute == DesktopRoute.LOCAL,
            collapsed = collapsed,
            onClick = { onSelectRoute(DesktopRoute.LOCAL) },
        )

        if (!collapsed && pins.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                "PINNED",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(pins, key = { it.id }) { pin ->
                    SidebarRow(
                        icon = if (pin.isAlbum) Icons.Rounded.Album else Icons.Rounded.LibraryMusic,
                        label = pin.title,
                        shortcut = null,
                        selected = false,
                        collapsed = false,
                        onClick = { onSelectPin(pin) },
                    )
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        Spacer(Modifier.height(8.dp))

        SidebarRow(
            icon = Icons.Rounded.Settings,
            label = "Settings",
            shortcut = null,
            selected = activeRoute == DesktopRoute.SETTINGS,
            collapsed = collapsed,
            onClick = { onSelectRoute(DesktopRoute.SETTINGS) },
        )
    }
}

@Composable
private fun SidebarRow(
    icon: ImageVector,
    label: String,
    shortcut: String?,
    selected: Boolean,
    collapsed: Boolean,
    statusDotColor: Color? = null,
    onClick: () -> Unit,
) {
    val accent = LocalDesktopAccent.current
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f) else Color.Transparent,
        tween(150),
        label = "navBg",
    )
    val tint = if (selected) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = if (collapsed) 0.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start,
    ) {
        Box {
            Icon(icon, contentDescription = label, modifier = Modifier.size(19.dp), tint = tint)
            if (statusDotColor != null) {
                Box(
                    Modifier
                        .size(7.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(statusDotColor),
                )
            }
        }
        if (!collapsed) {
            Spacer(Modifier.width(12.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.W700 else FontWeight.W500,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (shortcut != null) {
                Text(
                    shortcut,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}
