package com.music.ochord.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontFamily
import com.music.ochord.data.settings.AppFont
import com.music.ochord.data.settings.AppSettings
import java.io.File
import java.util.UUID
import kotlinx.coroutines.*

internal enum class Area(val label: String) {
    UI("App font"), ALBUM("Album title"), ARTIST("Artist name"), PLAYER("Player title"), LYRICS("Lyrics")
}

internal data class ImportedFace(val id: String, val label: String, val family: FontFamily)
internal data class TitleLayout(val percent: Int = 100, val alignment: Int = 0) {
    companion object {
        const val MIN = 75
        const val MAX = 300
        const val STEP = 5
        const val STEPS = (MAX - MIN) / STEP - 1
        fun restore(value: Int?) = (value ?: 100).coerceIn(MIN, MAX)
    }
    val scale get() = percent / 100f
    val textAlign get() = when (alignment) {
        1 -> androidx.compose.ui.text.style.TextAlign.Center
        2 -> androidx.compose.ui.text.style.TextAlign.Right
        else -> androidx.compose.ui.text.style.TextAlign.Left
    }
    val position get() = when (alignment) {
        1 -> androidx.compose.ui.Alignment.Center
        2 -> androidx.compose.ui.AbsoluteAlignment.CenterRight
        else -> androidx.compose.ui.AbsoluteAlignment.CenterLeft
    }
}

internal data class Studio(
    val faces: List<ImportedFace> = emptyList(),
    val picks: Map<Area,String> = emptyMap(),
    val marks: Boolean = false,
    val images: Map<String,String> = emptyMap(),
    val ready: Boolean = false,
    val album: TitleLayout = TitleLayout(),
    val artist: TitleLayout = TitleLayout(alignment = 1),
) {
    fun family(area: Area): FontFamily? = when(val id = picks[area]) {
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        "system" -> FontFamily.Default
        "script" -> FontFamily.Cursive
        else -> faces.find { it.id == id }?.family
    }
}

internal object TitleStudio {
    var state by mutableStateOf(Studio())
        private set
    private fun prefs(c: Context) = c.getSharedPreferences("title_studio_v1", Context.MODE_PRIVATE)
    private fun folder(c: Context) = File(c.noBackupFilesDir, "typography")
    private fun file(c: Context, id: String) = File(folder(c), UUID.fromString(id).toString())
    private fun face(f: File, name: String): ImportedFace {
        val type = requireNotNull(Typeface.Builder(f).build())
        return ImportedFace(f.name, name, FontFamily(type))
    }
    suspend fun load(c: Context) {
        if (state.ready) return
        val restored = withContext(Dispatchers.IO) {
            val data = prefs(c).all
            val faces = data.mapNotNull { (k,v) ->
                if (!k.startsWith("face_")) null else runCatching {
                    face(file(c,k.removePrefix("face_")), v as String)
                }.getOrNull()
            }.sortedBy { it.label }
            val images = data.mapNotNull { (k,v) ->
                if (!k.startsWith("mark_")) null else runCatching {
                    k.removePrefix("mark_") to file(c,v as String).also { require(it.isFile) }.absolutePath
                }.getOrNull()
            }.toMap()
            val picks = Area.entries.mapNotNull { a -> (data[a.name] as? String)?.let { a to it } }.toMap()
            fun layout(area: Area, alignment: Int) = TitleLayout(
                TitleLayout.restore(data[area.name + "_size"] as? Int),
                (data[area.name + "_align"] as? Int ?: alignment).coerceIn(0,2),
            )
            Studio(faces,picks.filterValues { id ->
                id in setOf("serif","mono","script","system") || faces.any { it.id == id }
            },data["enabled"] == true,images,true,layout(Area.ALBUM,0),layout(Area.ARTIST,1))
        }
        if (!state.ready) state = restored
    }
    fun choose(c: Context, a: Area, id: String?) {
        prefs(c).edit().putString(a.name,id).apply()
        state = state.copy(picks = if (id == null) state.picks - a else state.picks + (a to id))
    }
    fun layout(c: Context, area: Area, value: TitleLayout) {
        require(area == Area.ALBUM || area == Area.ARTIST)
        prefs(c).edit().putInt(area.name + "_size",value.percent)
            .putInt(area.name + "_align",value.alignment).apply()
        state = if (area == Area.ALBUM) state.copy(album = value) else state.copy(artist = value)
    }
    fun toggle(c: Context, enabled: Boolean) {
        prefs(c).edit().putBoolean("enabled",enabled).apply()
        state = state.copy(marks = enabled)
    }
    fun reset(c: Context) {
        val edit = prefs(c).edit()
        Area.entries.forEach { edit.remove(it.name).remove(it.name + "_size").remove(it.name + "_align") }
        edit.remove("enabled").apply()
        state = state.copy(picks = emptyMap(), marks = false, album = TitleLayout(), artist = TitleLayout(alignment = 1))
        AppSettings.setAppFont(AppFont.DEFAULT)
    }
    suspend fun delete(c: Context, id: String) {
        val edit = prefs(c).edit().remove("face_" + id)
        state.picks.filterValues { it == id }.keys.forEach { edit.remove(it.name) }
        edit.apply()
        state = state.copy(faces = state.faces.filterNot { it.id == id }, picks = state.picks.filterValues { it != id })
        withContext(Dispatchers.IO) { file(c,id).delete() }
    }
    private fun read(c: Context, uri: Uri): ByteArray {
        require(uri.scheme == "content")
        val input = requireNotNull(c.contentResolver.openInputStream(uri))
        return input.use {
            val out = java.io.ByteArrayOutputStream()
            val buf = ByteArray(32768)
            while (true) {
                val n = it.read(buf)
                if (n < 0) break
                require(out.size() + n <= 8 * 1024 * 1024)
                out.write(buf,0,n)
            }
            out.toByteArray()
        }
    }
    suspend fun importFont(c: Context, uri: Uri): ImportedFace {
        require(state.faces.size < 12)
        val imported = withContext(Dispatchers.IO) {
            val name = c.contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }?.substringBeforeLast('.')?.take(60)?.ifBlank { null } ?: "Custom font"
            val data = read(c,uri)
            val signature = java.nio.ByteBuffer.wrap(data).int
            require(signature == 0x00010000 || signature == 0x4f54544f)
            folder(c).mkdirs()
            val f = file(c,UUID.nameUUIDFromBytes(data).toString())
            state.faces.find { it.id == f.name } ?: try {
                f.writeBytes(data)
                face(f,name)
            } catch (e: Exception) { f.delete(); throw e }
        }
        prefs(c).edit().putString("face_" + imported.id,imported.label).apply()
        state = state.copy(faces = (state.faces + imported).distinctBy { it.id })
        return imported
    }
    suspend fun mark(c: Context, key: String, uri: Uri?) {
        val path = if (uri == null) null else withContext(Dispatchers.IO) {
            val data = read(c,uri)
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(data,0,data.size,opts)
            require(opts.outMimeType in listOf("image/png","image/webp"))
            require(opts.outWidth in 1..8192 && opts.outHeight in 1..8192)
            opts.inJustDecodeBounds = false
            opts.inSampleSize = 1
            while (maxOf(opts.outWidth,opts.outHeight) / opts.inSampleSize > 1200) opts.inSampleSize *= 2
            val bitmap = requireNotNull(BitmapFactory.decodeByteArray(data,0,data.size,opts))
            folder(c).mkdirs()
            val f = file(c,UUID.randomUUID().toString())
            try {
                f.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
                f
            } catch(e: Exception) { f.delete(); throw e } finally { bitmap.recycle() }
        }
        val old = state.images[key]
        prefs(c).edit().putString("mark_" + key,path?.name).apply()
        state = state.copy(images = if (path == null) state.images - key else state.images + (key to path.absolutePath))
        if (old != null) withContext(Dispatchers.IO) { File(old).delete() }
    }
}
