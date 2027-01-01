package com.music.ochord.desktop

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.music.ochord.data.Http
import com.music.ochord.desktop.audio.MpvAudioEngine
import com.music.ochord.desktop.canvas.DesktopCanvasService
import com.music.ochord.desktop.library.LocalLibraryIndex
import com.music.ochord.desktop.lyrics.DesktopLyricsService
import com.music.ochord.desktop.os.DiscordIpc
import com.music.ochord.desktop.os.WindowsSingleInstance
import com.music.ochord.desktop.os.WindowsTray
import com.music.ochord.desktop.settings.DesktopSettingsStore
import com.music.ochord.desktop.ui.DesktopApp
import com.music.ochord.desktop.ui.DesktopAppUiHost
import com.music.ochord.desktop.ui.DesktopPlayerHost
import com.music.ochord.ui.AppUi
import com.music.ochord.ui.player.PlayerPlatform
import kotlinx.coroutines.launch
import java.awt.Dimension
import javax.imageio.ImageIO
import javax.swing.SwingUtilities

fun main(args: Array<String>) {
    val initialArg = args.firstOrNull()
    var onActivateCallback: ((String?) -> Unit)? = null
    if (!WindowsSingleInstance.acquireOrForward(initialArg) { msg -> onActivateCallback?.invoke(msg) }) {
        return
    }

    // Configure Coil 3 once using :shared's OkHttp client
    SingletonImageLoader.setSafe { context ->
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { Http.client }))
            }
            .build()
    }

    val settings = DesktopSettingsStore()
    val localLibrary = LocalLibraryIndex()
    val engine = MpvAudioEngine(localLibrary, settings)
    val lyricsService = DesktopLyricsService(localLibrary)
    val canvasService = DesktopCanvasService()
    val discordIpc = DiscordIpc()
    val snackbarHostState = SnackbarHostState()


    AppUi.install(DesktopAppUiHost(settings, canvasService))
    PlayerPlatform.install(
        DesktopPlayerHost(
            settings = settings,
            engine = engine,
            canvasService = canvasService,
            onMessage = { /* surfaced via DesktopApp snackbar when active */ },
        ),
    )


    application {
        val prefs = settings.state.value
        val windowState = rememberWindowState(
            width = prefs.windowWidthDp.dp,
            height = prefs.windowHeightDp.dp,
            placement = if (prefs.windowMaximized) WindowPlacement.Maximized else WindowPlacement.Floating,
            position = WindowPosition.Aligned(Alignment.Center),
        )
        var visible by remember { mutableStateOf(true) }
        var isFullscreen by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        val appIcon = remember {
            object {}.javaClass.getResourceAsStream("/ochord_app_256.png")?.use { ImageIO.read(it) }?.toPainter()
        }
        val silverLogo = remember {
            object {}.javaClass.getResourceAsStream("/ochord_silver_logo.png")?.use { ImageIO.read(it) }?.toPainter()
        }

        val shutdownAll: () -> Unit = {
            settings.update {
                it.copy(
                    windowWidthDp = windowState.size.width.value.coerceAtLeast(960f),
                    windowHeightDp = windowState.size.height.value.coerceAtLeast(640f),
                    windowMaximized = windowState.placement == WindowPlacement.Maximized,
                )
            }
            discordIpc.shutdown()
            engine.shutdown()
            WindowsSingleInstance.release()
            exitApplication()
        }

        val tray = remember {
            WindowsTray(
                onShow = { SwingUtilities.invokeLater { visible = true } },
                onPlayPause = { engine.playPause() },
                onPrevious = { engine.previous() },
                onNext = { engine.next() },
                onQuit = shutdownAll,
            )
        }

        DisposableEffect(Unit) {
            tray.install()
            onActivateCallback = { arg ->
                SwingUtilities.invokeLater {
                    visible = true
                    if (arg != null && arg.startsWith("ochord://")) {
                        scope.launch { snackbarHostState.showSnackbar("Opened $arg") }
                    }
                }
            }
            onDispose { tray.remove() }
        }

        Window(
            onCloseRequest = {
                if (settings.state.value.closeToTray) visible = false else shutdownAll()
            },
            visible = visible,
            state = windowState,
            title = "OCHORD",
            icon = appIcon,
            undecorated = true,
        ) {
            window.minimumSize = Dimension(960, 640)
            DesktopApp(
                silverLogo = silverLogo,
                settings = settings,
                engine = engine,
                localLibrary = localLibrary,
                lyricsService = lyricsService,
                discordIpc = discordIpc,
                maximized = windowState.placement == WindowPlacement.Maximized,
                isFullscreen = isFullscreen,
                onToggleFullscreen = {
                    isFullscreen = !isFullscreen
                    windowState.placement = if (isFullscreen) WindowPlacement.Fullscreen else WindowPlacement.Floating
                },
                onMinimize = { windowState.isMinimized = true },
                onToggleMaximize = {
                    isFullscreen = false
                    windowState.placement = if (windowState.placement == WindowPlacement.Maximized) {
                        WindowPlacement.Floating
                    } else {
                        WindowPlacement.Maximized
                    }
                },
                onCloseRequested = {
                    if (settings.state.value.closeToTray) visible = false else shutdownAll()
                },
                snackbarHostState = snackbarHostState,
            )
        }
    }
}
