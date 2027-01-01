package com.music.ochord.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.ochord.data.settings.AudioQuality
import com.music.ochord.data.settings.PlayerTheme
import com.music.ochord.desktop.audio.AudioEngineStatus
import com.music.ochord.desktop.audio.MpvEqFilter
import com.music.ochord.desktop.settings.AppearanceMode
import com.music.ochord.desktop.settings.DesktopSettingsStore
import com.music.ochord.desktop.settings.GlassStyle
import com.music.ochord.desktop.settings.OutputMode
import com.music.ochord.desktop.theme.LocalDesktopAccent
import javax.swing.JFileChooser

/**
 * Curated, lean Windows Settings — 6 clean groups, ~18 essential controls only.
 * Preserves OCHORD v2.0 DNA (exact 10 themes, 4% adaptive glass tint, GPL-3.0).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopSettingsPage(
    settings: DesktopSettingsStore,
    engineStatus: AudioEngineStatus,
    onOutputModeChanged: (OutputMode) -> Unit,
    onCrossfadeChanged: (Int) -> Unit,
    onEqChanged: (String, List<Float>) -> Unit,
    onReplayGainChanged: (Boolean) -> Unit,
    onRescanFolders: () -> Unit,
    onCheckUpdates: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val prefs by settings.state.collectAsState()
    var newAddonUrl by remember { mutableStateOf("") }
    var deviceNameDraft by remember(prefs.deviceName) { mutableStateOf(prefs.deviceName) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 28.dp,
            end = 28.dp,
            top = contentPadding.calculateTopPadding() + 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 36.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 820.dp)) {
                Text("Settings", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.W800)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Curated desktop controls focused on sound quality, visuals, and seamless device sync.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 1. Audio & Output
        item {
            SettingsCard("Audio & Output") {
                SettingLabel("Engine Status", engineStatus.detail)
                Spacer(Modifier.height(10.dp))
                SettingLabel("WASAPI Output Mode", "Exclusive bypasses the Windows mixer for bit-perfect DAC playback.")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutputMode.entries.forEach { mode ->
                        ChoiceChip(mode.label, prefs.outputMode == mode) { onOutputModeChanged(mode) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SettingLabel("Streaming Quality", prefs.streamingQuality.detail)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(AudioQuality.LOW, AudioQuality.MEDIUM, AudioQuality.HIGH, AudioQuality.LOSSLESS, AudioQuality.HI_RES_LOSSLESS).forEach { q ->
                        ChoiceChip(q.label, prefs.streamingQuality == q) { settings.update { it.copy(streamingQuality = q) } }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SettingLabel("Crossfade", if (prefs.crossfadeSeconds == 0) "Gapless (0 s)" else "${prefs.crossfadeSeconds} seconds")
                Slider(
                    value = prefs.crossfadeSeconds.toFloat(),
                    onValueChange = { onCrossfadeChanged(it.toInt()) },
                    valueRange = 0f..12f,
                    steps = 11,
                )
                Spacer(Modifier.height(8.dp))
                SettingToggle("ReplayGain Normalization", "Keep loudness consistent across albums and tracks.", prefs.replayGainEnabled) {
                    onReplayGainChanged(it)
                }
                Spacer(Modifier.height(10.dp))
                SettingLabel("10-Band Equalizer", "Automatic headroom prevents clipping on boosts.")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Off", "Warm", "Vocal", "Bass", "Studio").forEach { preset ->
                        ChoiceChip(preset, prefs.eqPreset == preset) {
                            val bands = when (preset) {
                                "Warm" -> listOf(3f, 2.5f, 1.5f, 0.5f, 0f, 0f, -0.5f, -0.5f, 0f, 0f)
                                "Vocal" -> listOf(-1f, -0.5f, 0f, 1f, 2.5f, 3f, 2f, 0.5f, 0f, -0.5f)
                                "Bass" -> listOf(5f, 4f, 3f, 1.5f, 0f, 0f, 0f, 0.5f, 1f, 1f)
                                "Studio" -> listOf(1.5f, 1f, 0f, -0.5f, 0f, 0.5f, 1f, 1.5f, 2f, 2f)
                                else -> List(10) { 0f }
                            }
                            onEqChanged(preset, bands)
                        }
                    }
                }
                if (prefs.eqPreset != "Off") {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Bands: " + MpvEqFilter.BAND_FREQUENCIES_HZ.mapIndexed { i, hz ->
                            val lbl = if (hz >= 1000) "${hz / 1000}k" else "$hz"
                            "$lbl:${"%.1f".format(prefs.eqBandsDb.getOrElse(i) { 0f })}"
                        }.joinToString("  "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 2. Appearance & Player (exact 10 themes!)
        item {
            SettingsCard("Appearance & Player") {
                SettingLabel("App Appearance", "Matches OCHORD v2.0 System / Dark / AMOLED / Light palettes.")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppearanceMode.entries.forEach { mode ->
                        ChoiceChip(mode.label, prefs.appearanceMode == mode) { settings.update { it.copy(appearanceMode = mode) } }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SettingLabel("Player Backdrop Theme (10 exact OCHORD themes)", prefs.playerTheme.detail)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerTheme.entries.forEach { theme ->
                        ChoiceChip(theme.title, prefs.playerTheme == theme) { settings.update { it.copy(playerTheme = theme) } }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SettingLabel("Glass Style", "4% adaptive artwork tint mirrors OCHORD v2.0.")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassStyle.entries.forEach { style ->
                        ChoiceChip(style.label, prefs.glassStyle == style) { settings.update { it.copy(glassStyle = style) } }
                    }
                }
                Spacer(Modifier.height(10.dp))
                SettingToggle("Adaptive Artwork Glass Tint (4%)", "Subtly tints floating panels with the playing cover.", prefs.adaptiveGlassTint) {
                    settings.update { s -> s.copy(adaptiveGlassTint = it) }
                }
                SettingToggle("Artwork Motion & Canvas", "Pauses automatically when minimized to save battery.", prefs.artworkMotion) {
                    settings.update { s -> s.copy(artworkMotion = it) }
                }
            }
        }

        // 3. Lyrics
        item {
            SettingsCard("Lyrics") {
                SettingToggle("Synced Lyrics", "Prioritizes LyricsPlus syllable timing and LRCLIB.", prefs.syncedLyrics) {
                    settings.update { s -> s.copy(syncedLyrics = it) }
                }
                SettingToggle("Live Translation & Pronunciation", "Shows translated captions underneath active lines.", prefs.liveTranslation) {
                    settings.update { s -> s.copy(liveTranslation = it) }
                }
                Spacer(Modifier.height(8.dp))
                SettingLabel("Timing Offset", "${prefs.lyricsOffsetMs} ms")
                Slider(
                    value = prefs.lyricsOffsetMs.toFloat(),
                    onValueChange = { settings.setLyricsOffsetMs(it.toInt()) },
                    valueRange = -2000f..2000f,
                )
            }
        }

        // 4. Device name
        item {
            SettingsCard("Device name") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = deviceNameDraft,
                        onValueChange = { deviceNameDraft = it },
                        label = { Text("PC Device Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = { settings.update { it.copy(deviceName = deviceNameDraft.trim().ifBlank { "OCHORD-PC" }) } }) {
                        Text("Save")
                    }
                }
            }
        }

        // 5. Local Library & Add-ons
        item {
            SettingsCard("Local Library & Add-ons") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val chooser = JFileChooser().apply {
                            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                            dialogTitle = "Add Music Folder (played in-place)"
                        }
                        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                            val path = chooser.selectedFile.absolutePath
                            settings.update { s -> s.copy(watchedFolders = (s.watchedFolders + path).distinct()) }
                            onRescanFolders()
                        }
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Folder")
                    }
                    OutlinedButton(onClick = onRescanFolders) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Rescan")
                    }
                }
                if (prefs.watchedFolders.isEmpty()) {
                    Text(
                        "No local folders watched yet. Files are played in-place and never copied.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    prefs.watchedFolders.forEach { folder ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(folder, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                settings.update { s -> s.copy(watchedFolders = s.watchedFolders - folder) }
                                onRescanFolders()
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove folder", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newAddonUrl,
                        onValueChange = { newAddonUrl = it },
                        label = { Text("Add-on URL (stored locally)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = {
                        val trimmed = newAddonUrl.trim()
                        if (trimmed.startsWith("http")) {
                            settings.update { s -> s.copy(addonUrls = (s.addonUrls + trimmed).distinct()) }
                            newAddonUrl = ""
                        }
                    }) { Text("Add") }
                }
            }
        }

        // 6. Desktop Behavior & About
        item {
            SettingsCard("Desktop Behavior & About") {
                SettingToggle("Close to System Tray", "Keep music playing when closing the main window.", prefs.closeToTray) {
                    settings.update { s -> s.copy(closeToTray = it) }
                }
                SettingToggle("Global Media Keys", "Play/Pause, Previous, Next via keyboard.", prefs.globalMediaKeys) {
                    settings.update { s -> s.copy(globalMediaKeys = it) }
                }
                SettingToggle("Discord Rich Presence", "Uses native Windows Discord IPC (App ID 1587537499729821788).", prefs.discordRpcEnabled) {
                    settings.update { s -> s.copy(discordRpcEnabled = it) }
                }
                SettingToggle("Check Updates on Launch", "Checks GitHub releases at moaajib/OCHORD.", prefs.checkUpdatesOnLaunch) {
                    settings.update { s -> s.copy(checkUpdatesOnLaunch = it) }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("OCHORD Desktop v2.0.0", fontWeight = FontWeight.W700)
                        Text(
                            "Based on BitChord & OCHORD (GNU GPL v3.0). Source: github.com/moaajib/OCHORD",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(onClick = onCheckUpdates) { Text("Check Updates") }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .widthIn(max = 820.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
            .border(0.75.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.W700, fontSize = 17.sp)
        content()
    }
}

@Composable
private fun SettingLabel(title: String, subtitle: String) {
    Column {
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.W600)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingToggle(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.W600)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val accent = LocalDesktopAccent.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .border(
                0.75.dp,
                if (selected) accent.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
        )
    }
}
