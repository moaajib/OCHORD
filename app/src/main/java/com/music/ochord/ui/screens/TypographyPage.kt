package com.music.ochord.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.ochord.ui.icons.SfIcons
import com.music.ochord.ui.components.IosSwitch
import com.music.ochord.ui.components.IosMenuRow
import com.music.ochord.ui.components.IosMenuSeparator
import kotlin.math.roundToInt
import com.music.ochord.ui.theme.*
import kotlinx.coroutines.*

@Composable
internal fun FontTools(onlyApp: Boolean = false) {
    val c = LocalContext.current
    val scope = rememberCoroutineScope()
    val studio = TitleStudio.state
    if (!studio.ready) return
    var area by rememberSaveable { mutableStateOf<Area?>(null) }
    var removal by remember { mutableStateOf<ImportedFace?>(null) }
    var busy by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                val face = TitleStudio.importFont(c,uri)
                if (onlyApp) area = Area.UI
                Toast.makeText(c,"Added " + face.label + ". Select it to apply.",Toast.LENGTH_SHORT).show()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                Toast.makeText(c,"Choose a valid TTF or OTF file up to 8 MB.",Toast.LENGTH_LONG).show()
            } finally { busy = false }
        }
    }
    fun open() = picker.launch(arrayOf("*/*"))
    if (!onlyApp) {
        SettingsGroup(header = "Prototype", footer = "Follow app uses your current interface font. Custom artist typography replaces the automatic artist logo.") {
            Area.entries.forEachIndexed { i,a ->
                if (i > 0) RowDivider()
                val pick = studio.picks[a]
                val label = studio.faces.find { it.id == pick }?.label ?: when (pick) {
                    "serif" -> "Serif"
                    "system" -> "System"
                    "mono" -> "Monospace"
                    "script" -> "Cursive"
                    else -> if (a == Area.UI) "Current built-in font" else "Follow app"
                }
                SettingsRow(title = a.label, subtitleContent = {
                    Text(label, style = MaterialTheme.typography.bodyMedium,
                        fontFamily = studio.family(a) ?: MaterialTheme.typography.bodyMedium.fontFamily, maxLines = 2)
                },onClick = { area = a })
            }
        }
        TitleControls(Area.ALBUM, studio.album)
        TitleControls(Area.ARTIST, studio.artist)
        SettingsGroup(footer = "Use the three-dot menu on an album or artist page to choose a PNG or WebP wordmark.") {
            SettingsRow(title = "Custom wordmarks", trailing = {
                IosSwitch(checked = studio.marks, onCheckedChange = { TitleStudio.toggle(c,it) })
            },onClick = { TitleStudio.toggle(c,!studio.marks) })
        }
    }
    SettingsGroup(header = if (onlyApp) "Custom font" else "Imported fonts",
        footer = "TTF or OTF · Up to 8 MB each · " + studio.faces.size + " of 12 saved on this device") {
        if (onlyApp && studio.faces.isNotEmpty()) {
            SettingsRow(title = "Choose custom font",onClick = { area = Area.UI })
            RowDivider()
        }
        SettingsRow(title = if (busy) "Importing…" else "Import font",enabled = !busy && studio.faces.size < 12,
            onClick = { open() })
        if (!onlyApp) studio.faces.forEach { face ->
            RowDivider()
            SettingsRow(title = face.label, subtitleContent = {
                Text("Afterglow · Aa 0123",fontFamily = face.family)
            },trailing = { TextButton(onClick = { removal = face }) { Text("Remove") } })
        }
    }
    if (!onlyApp) SettingsGroup(footer = "Restores OCHORD defaults and turns off custom wordmarks. Imported files stay available.") {
        SettingsRow(title = "Reset typography",onClick = { TitleStudio.reset(c) })
    }
    area?.let { a ->
        val options = buildList<Pair<String?,String>> {
            add(null to if (a == Area.UI) "Current built-in font" else "Follow app")
            if (a != Area.UI) {
                add("system" to "System")
                add("serif" to "Serif")
                add("mono" to "Monospace")
                add("script" to "Cursive")
            }
            studio.faces.forEach { add(it.id to it.label) }
        }
        AlertDialog(onDismissRequest = { area = null },title = { Text(a.label) },text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { (id,label) ->
                    val preview = if (id == null) null else studio.copy(picks = mapOf(a to id)).family(a)
                    TextButton(onClick = { TitleStudio.choose(c,a,id); area = null },modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text(label)
                            Text("Afterglow · Aa 0123",fontFamily = preview ?: MaterialTheme.typography.bodyMedium.fontFamily,
                                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        RadioButton(selected = studio.picks[a] == id,onClick = null)
                    }
                }
            }
        },confirmButton = { TextButton(onClick = { area = null }) { Text("Close") } },
            dismissButton = { TextButton(enabled = !busy && studio.faces.size < 12,onClick = { open() }) { Text("Import font") } })
    }
    removal?.let { face ->
        AlertDialog(onDismissRequest = { removal = null }, title = { Text("Remove " + face.label + "?") },
            text = { Text("Sections using this font will return to their default. Your original file stays on your device.") },
            confirmButton = { TextButton(onClick = { scope.launch { TitleStudio.delete(c,face.id) }; removal = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { removal = null }) { Text("Cancel") } })
    }
}

@Composable
private fun TitleControls(area: Area, layout: TitleLayout) {
    val context = LocalContext.current
    val album = area == Area.ALBUM
    val base = if (album) 24.sp else MaterialTheme.typography.displayLarge.fontSize
    SettingsGroup(header = if (album) "Album title" else "Artist name") {
        Text(if (album) "Afterglow" else "Ivy North",
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            style = if (album) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayLarge,
            fontFamily = TitleStudio.state.family(area) ?: MaterialTheme.typography.headlineMedium.fontFamily,
            color = MaterialTheme.colorScheme.onSurface, fontSize = base * layout.scale,
            lineHeight = base * (1.2f * layout.scale), textAlign = layout.textAlign,
            maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        RowDivider()
        SliderRow(icon = SfIcons.Font, title = "Size", value = "${layout.percent}%",
            sliderValue = layout.percent.toFloat(), valueRange = TitleLayout.MIN.toFloat()..TitleLayout.MAX.toFloat(),
            steps = TitleLayout.STEPS,
            onSliderValue = { TitleStudio.layout(context, area, layout.copy(percent = (it / TitleLayout.STEP).roundToInt() * TitleLayout.STEP)) })
        SegmentedControl(options = listOf("Left","Centre","Right"), selectedIndex = layout.alignment,
            onSelect = { TitleStudio.layout(context,area,layout.copy(alignment = it)) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp))
    }
}

@Composable
internal fun rememberWordmarkAction(): (String, Boolean) -> Unit {
    val c = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    fun update(target: String, uri: Uri?) {
        scope.launch {
            try { TitleStudio.mark(c,target,uri) }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { Toast.makeText(c,"Choose a PNG or WebP up to 8 MB and 8192 px per side.",Toast.LENGTH_LONG).show() }
        }
    }
    val picker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        val target = pending
        pending = null
        if (uri != null && target != null) update(target,uri)
    }
    return { key, remove ->
        if (remove) update(key,null) else {
            pending = key
            picker.launch(arrayOf("image/png","image/webp"))
        }
    }
}

@Composable
internal fun WordmarkRows(key: String, action: (String,Boolean) -> Unit, dismiss: () -> Unit) {
    val exists = key in TitleStudio.state.images
    IosMenuRow(if (exists) "Replace wordmark" else "Choose wordmark", SfIcons.Font, {
        dismiss()
        action(key,false)
    })
    if (exists) {
        IosMenuSeparator()
        IosMenuRow("Remove wordmark", SfIcons.DeleteSweep, {
            dismiss()
            action(key,true)
        })
    }
}
