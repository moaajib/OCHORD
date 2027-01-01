package com.music.ochord.desktop.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.WindowScope
import com.music.ochord.desktop.theme.OchordAccentRed

@Composable
fun WindowScope.DesktopTitleBar(
    silverLogo: Painter?,
    maximized: Boolean,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    transparentOverPlayer: Boolean = false,
) {
    val bg = if (transparentOverPlayer) Color.Black.copy(alpha = 0.22f)
    else MaterialTheme.colorScheme.background.copy(alpha = 0.88f)
    val fg = if (transparentOverPlayer) Color.White else MaterialTheme.colorScheme.onBackground

    WindowDraggableArea(modifier = Modifier.fillMaxWidth().height(36.dp).background(bg)) {
        Row(
            modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (silverLogo != null) {
                Image(
                    painter = silverLogo,
                    contentDescription = "OCHORD",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                "OCHORD",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.W700,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                color = fg.copy(alpha = 0.92f),
            )

            Spacer(Modifier.weight(1f))


            WindowCaptionButton(Icons.Rounded.Remove, "Minimize", fg, false, onMinimize)
            WindowCaptionButton(
                if (maximized) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare,
                if (maximized) "Restore" else "Maximize",
                fg,
                false,
                onToggleMaximize,
            )
            WindowCaptionButton(Icons.Rounded.Close, "Close", fg, true, onClose)
        }
    }
}

@Composable
private fun WindowCaptionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    isClose: Boolean,
    onClick: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val hoverBg = when {
        hovered && isClose -> OchordAccentRed
        hovered -> tint.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .width(46.dp)
            .fillMaxHeight()
            .hoverable(src)
            .background(hoverBg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = description,
            modifier = Modifier.size(if (isClose) 16.dp else 14.dp),
            tint = if (hovered && isClose) Color.White else tint.copy(alpha = 0.88f),
        )
    }
}
