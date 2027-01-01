package com.music.ochord.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.oned.EAN13Writer
import com.music.ochord.R
import com.music.ochord.data.canvas.AlbumEdition
import com.music.ochord.data.canvas.ReleaseCodes
import com.music.ochord.data.canvas.validReleaseCode
import com.music.ochord.data.canvas.AlbumQuality
import com.music.ochord.data.canvas.AppleMusicCanvas
import com.music.ochord.data.localAlbumTags
import com.music.ochord.data.model.DetailPage
import com.music.ochord.data.model.Song
import com.music.ochord.data.model.durationMillis
import com.music.ochord.sharedui.resources.Res
import com.music.ochord.sharedui.resources.hi_res_lossless
import com.music.ochord.sharedui.resources.ic_lossless
import com.music.ochord.sharedui.resources.lossless
import com.music.ochord.ui.theme.ArtworkPalette
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun rememberAlbumEdition(page: DetailPage, artist: String, songs: List<Song>): AlbumEdition {
    val context = LocalContext.current.applicationContext
    val year = remember(page.subtitle) {
        page.subtitle.split("•", "·").map { it.trim() }.lastOrNull { it.length == 4 && it.all(Char::isDigit) }
    }
    val local = page.browseId.startsWith("local:")
    val online = !local && rememberIsOnline()
    val source = songs.firstOrNull()?.localUri
    val explicit = remember(songs) {
        when {
            songs.any { it.isExplicit == true } -> true
            songs.isNotEmpty() && songs.all { it.isExplicit == false } -> false
            else -> null
        }
    }
    var edition by remember(page.browseId, page.title, artist, year, songs.size, explicit, source) {
        mutableStateOf(AlbumEdition())
    }
    LaunchedEffect(page.browseId, page.title, artist, year, songs.size, explicit, source, online) {
        if (songs.isEmpty()) return@LaunchedEffect
        try {
            val prefs = context.getSharedPreferences("release_codes", 0)
            val key = listOf(page.browseId, page.title, artist, year, songs.size, explicit)
                .joinToString("\u001f")
            val cached = withContext(Dispatchers.IO) { validReleaseCode(prefs.getString(key, null)) }
            edition = edition.copy(code = cached)
            val apple = if (online && artist.isNotBlank()) withContext(Dispatchers.IO) {
                try { AppleMusicCanvas.albumEdition(page.title, artist, year, songs.size, explicit) }
                catch (e: CancellationException) { throw e }
                catch (_: Exception) { null }
            } else null
            val known = validReleaseCode(apple?.code) ?: cached
            edition = (apple ?: edition).copy(code = known)
            val fallback = if (known == null && online && artist.isNotBlank()) withContext(Dispatchers.IO) {
                ReleaseCodes.find(page.title, artist, year, songs.size, explicit)
            } else null
            val tags = if (source != null && (local || (known == null && fallback == null))) {
                withContext(Dispatchers.IO) { localAlbumTags(context, source) }
            } else null
            val code = if (local) validReleaseCode(tags?.code) else known ?: fallback ?: validReleaseCode(tags?.code)
            edition = (apple ?: tags ?: edition).copy(code = code)
            if (!local && code != null && code != cached) prefs.edit().putString(key, code).apply()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Inaccessible files and unavailable catalogue data never block playback.
        }
    }
    return remember(edition, songs, year) {
        edition.copy(year = year ?: edition.year, quality = albumQuality(songs, edition.quality))
    }
}

// Never infer quality from the user's playback preference or from just one track.
internal fun albumQuality(songs: List<Song>, catalogue: AlbumQuality?): AlbumQuality? {
    if (songs.isEmpty()) return null
    var allHigh = true
    for (song in songs) {
        val badge = song.downloadFormat?.substringBefore(" ")?.uppercase(Locale.ROOT)
        val extension = (song.localPath ?: song.localUri)?.substringAfterLast('.')?.uppercase(Locale.ROOT)
        val quality = when {
            badge != null || song.localUri != null -> {
                if ((badge ?: extension) !in setOf("FLAC", "ALAC", "WAV", "AIFF", "AIF")) return null
                if (song.sourceHiRes) AlbumQuality.HI_RES else AlbumQuality.LOSSLESS
            }
            song.sourceQuality == "LOSSLESS" -> if (song.sourceHiRes) AlbumQuality.HI_RES else AlbumQuality.LOSSLESS
            song.sourceQuality != null -> return null
            else -> catalogue ?: return null
        }
        if (quality != AlbumQuality.HI_RES) allHigh = false
    }
    return if (allHigh) AlbumQuality.HI_RES else AlbumQuality.LOSSLESS
}

internal fun albumDuration(songs: List<Song>): String? {
    if (songs.isEmpty()) return null
    val total = songs.sumOf { song -> song.durationMillis().takeIf { it > 0 } ?: return null } / 1000
    return if (total >= 3600) String.format(Locale.ROOT, "%d:%02d:%02d", total / 3600, total / 60 % 60, total % 60)
    else String.format(Locale.ROOT, "%d:%02d", total / 60, total % 60)
}

@Composable
private fun QualityMark(quality: AlbumQuality, color: Color, footer: Boolean) {
    val label = stringResource(if (quality == AlbumQuality.HI_RES) Res.string.hi_res_lossless else Res.string.lossless)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (footer) 6.dp else 3.dp)) {
        Icon(painterResource(Res.drawable.ic_lossless), null, tint = color,
            modifier = Modifier.size(if (footer) 22.dp else 16.dp))
        Text(if (footer) label.uppercase() else label, color = color,
            style = if (footer) MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp)
                else MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun AlbumByline(info: AlbumEdition, ink: Color, modifier: Modifier) {
    val text = listOfNotNull(info.genre, info.year).joinToString(" · ")
    if (text.isBlank() && info.quality == null) return
    Row(modifier.padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        if (text.isNotBlank()) {
            Text(text, style = MaterialTheme.typography.labelMedium, color = ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
            if (info.quality != null) Text(" · ", style = MaterialTheme.typography.labelMedium, color = ink)
        }
        info.quality?.let { QualityMark(it, ink, footer = false) }
    }
}

@Composable
internal fun AlbumCredits(
    songs: List<Song>, info: AlbumEdition, description: String?, palette: ArtworkPalette, modifier: Modifier,
) {
    val secondary = palette.onBackgroundVariant
    val duration = remember(songs) { albumDuration(songs) }
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(locale, info.date, info.year) {
        info.date?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale)) ?: info.year
    }
    val bars = remember(info.code) { barcodeBars(info.code) }
    Column(modifier.fillMaxWidth().padding(top = 22.dp, bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val count = pluralStringResource(R.plurals.song_count_plural, songs.size, songs.size)
        Text(listOfNotNull(count, duration).joinToString("    "), color = palette.onBackground,
            style = MaterialTheme.typography.bodyLarge)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                info.quality?.let { QualityMark(it, secondary, footer = true) }
                if (date != null) Text(date, color = secondary, style = MaterialTheme.typography.bodySmall)
                info.rights?.let { Text(it, color = secondary, style = MaterialTheme.typography.bodySmall) }
            }
            if (bars != null && info.code != null) Barcode(info.code, bars, secondary)
        }
        if (!description.isNullOrBlank() && description.trim() != info.rights) {
            Text(description.trim(), color = secondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// UPC-A is EAN-13 with a leading zero. Only pass complete codes to the writer
// so it validates the supplied check digit instead of appending a new one.
internal fun barcodeBars(code: String?): BooleanArray? {
    if (code == null || code.length !in 12..13 || !code.all { it in '0'..'9' }) return null
    return runCatching { EAN13Writer().encode(code.padStart(13, '0')) }.getOrNull()
}

@Composable
private fun Barcode(code: String, bars: BooleanArray, color: Color) {
    Column(Modifier.fillMaxWidth(.36f), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().height(40.dp)) {
            val unit = size.width / bars.size
            bars.forEachIndexed { index, bar ->
                if (bar) {
                    val x = (index * unit).roundToInt()
                    val end = ((index + 1) * unit).roundToInt()
                    val guard = index < 3 || index in 45..49 || index >= 92
                    drawRect(color, Offset(x.toFloat(), 0f), Size((end - x).toFloat(), size.height * if (guard) 1f else .91f))
                }
            }
        }
        Text(code, color = color, fontFamily = FontFamily.Monospace, fontSize = 10.sp,
            letterSpacing = 1.sp, style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr))
    }
}
