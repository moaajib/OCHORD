package com.music.ochord.desktop.os

import java.awt.MenuItem
import java.awt.PopupMenu
import java.awt.SystemTray
import java.awt.TrayIcon
import javax.imageio.ImageIO

/** Windows System Tray integration using the unmodified OCHORD Crimson Red icon. */
class WindowsTray(
    private val onShow: () -> Unit,
    private val onPlayPause: () -> Unit,
    private val onPrevious: () -> Unit,
    private val onNext: () -> Unit,
    private val onQuit: () -> Unit,
) {
    private var trayIcon: TrayIcon? = null

    fun install() {
        if (!SystemTray.isSupported() || trayIcon != null) return
        val image = object {}.javaClass.getResourceAsStream("/ochord_app_256.png")?.use { ImageIO.read(it) } ?: return
        val menu = PopupMenu().apply {
            add(MenuItem("Show OCHORD").apply { addActionListener { onShow() } })
            addSeparator()
            add(MenuItem("Play / Pause").apply { addActionListener { onPlayPause() } })
            add(MenuItem("Previous").apply { addActionListener { onPrevious() } })
            add(MenuItem("Next").apply { addActionListener { onNext() } })
            addSeparator()
            add(MenuItem("Quit OCHORD").apply { addActionListener { onQuit() } })
        }
        val icon = TrayIcon(image, "OCHORD", menu).apply {
            isImageAutoSize = true
            addActionListener { onShow() }
        }
        runCatching {
            SystemTray.getSystemTray().add(icon)
            trayIcon = icon
        }
    }

    fun updateTooltip(text: String) {
        trayIcon?.toolTip = text.take(120)
    }

    fun remove() {
        trayIcon?.let { runCatching { SystemTray.getSystemTray().remove(it) } }
        trayIcon = null
    }
}
