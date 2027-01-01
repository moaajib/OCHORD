package com.music.ochord.ui.screens

import android.content.Context
import com.music.ochord.ui.icons.SfIcons
import com.music.ochord.ui.components.lightweightLiquidGlass
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.music.ochord.data.model.DetailPage
import com.music.ochord.data.stats.ListeningStats
import com.music.ochord.data.stats.ReplayPeriod
import com.music.ochord.ui.components.IosSwitch
import com.music.ochord.ui.theme.ArtworkPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class ArtOption(val title: String, val hint: String) {
    Tablet("Adjustable split player", "Center playback on a landscape tablet and open Lyrics, Up Next or Info beside it."),
}

private val ArtOption.symbol get() = when(this) {
    ArtOption.Tablet -> SfIcons.Fullscreen
}

internal object ArtPreferences {
    private var revision by mutableIntStateOf(0)
    private fun store(c: Context) = c.getSharedPreferences("ochord_art_styles", Context.MODE_PRIVATE)
    @Composable fun enabled(option: ArtOption): Boolean {
        val c = LocalContext.current
        return remember(revision, option) { store(c).getBoolean(option.name, false) }
    }
    fun toggle(c: Context, option: ArtOption, value: Boolean) {
        store(c).edit().putBoolean(option.name, value).apply()
        revision++
    }
}

@Composable internal fun ArtOptionRow(option: ArtOption) {
    val c = LocalContext.current
    val checked = ArtPreferences.enabled(option)
    Column {
    SettingsRow(icon = option.symbol, title = option.title, subtitle = option.hint,
        onClick = { ArtPreferences.toggle(c, option, !checked) },
        trailing = { IosSwitch(checked = checked, onCheckedChange = { ArtPreferences.toggle(c, option, it) }) })
    }
}

