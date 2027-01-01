package com.music.ochord.ui.replay

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.music.ochord.R
import com.music.ochord.data.model.CARD_ART_PX
import com.music.ochord.data.model.artworkAt
import com.music.ochord.data.stats.ReplaySummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.Locale

import androidx.compose.ui.graphics.toArgb

internal suspend fun renderReplayPoster(
    context: Context, s: ReplaySummary, holder: String, page: ReplayStoryPage?, p: ReplayPrintPalette,
): Bitmap = withContext(Dispatchers.Default) {
    val out = Bitmap.createBitmap(1080,1920,Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val fonts = Fonts(context)
    val ink = p.ink.toArgb()
    val muted = p.muted.toArgb()
    val accent = p.accent.toArgb()
    canvas.drawColor(p.paper.toArgb())
    canvas.drawPaint(Paint().apply {
        shader = BitmapShader(paperNoise,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT)
        alpha = (255*p.grainAlpha).toInt()
    })
    fun text(value:String,y:Float,paint:Paint,x:Float=72f,width:Float=936f,center:Boolean=false) {
        val line=ellipsised(value,paint,width)
        canvas.drawText(line,if(center) x+(width-paint.measureText(line))/2 else x,y,paint)
    }
    fun rule(y:Float,x:Float=72f,w:Float=936f) =
        canvas.drawRect(x,y,x+w,y+2f,Paint().apply { color=p.rule.toArgb() })
    fun label(id:Int,y:Float) = text(context.getString(id).uppercase(),y,fonts.label(34f,muted),center=true)
    fun number(y:Float,w:Float,size:Float) {
        val value=formatMinutes(s.totalMs)
        val font=fonts.heading(size,ink)
        font.textSize *= minOf(1f,w/font.measureText(value))
        text(value,y,font,width=w,center=w==936f)
    }
    val time=formatListening(context,s.totalMs)
    val plays=s.playsText(context)
    val period=s.period.localizedChip(context)
    when(page) {
        ReplayStoryPage.MINUTES -> {
            label(R.string.minutes_listened,650f)
            number(975f,936f,264f)
            text("$time · $plays",1080f,fonts.body(44f,accent),center=true)
            rule(1150f,468f,144f)
            text(s.counts(context),1240f,fonts.body(38f,muted),center=true)
        }
        ReplayStoryPage.SONGS,ReplayStoryPage.ARTISTS,ReplayStoryPage.ALBUMS -> {
            val rows=s.printRows(page)
            val image=rows.firstOrNull()?.artworkUrl?.let { loadBitmap(context,it) }
            val circle=page==ReplayStoryPage.ARTISTS
            label(ledger.first { it.first==page }.second,145f)
            if(rows.isEmpty()) text("—",940f,fonts.heading(80f,ink),center=true)
            rows.forEachIndexed { i,row ->

                if(i==0) {
                    canvas.saveLayer(300f,205f,780f,685f,null)
                    if(image!=null) drawArtwork(canvas,image,row.title,300f,205f,480f,circle)
                    else text("♪",510f,fonts.heading(180f,muted),300f,480f,true)
                    canvas.drawRect(300f,205f,780f,685f,Paint().apply {
                        shader=RadialGradient(540f,445f,240f,
                            intArrayOf(Color.BLACK,Color.BLACK,Color.TRANSPARENT),floatArrayOf(0f,.54f,1f),Shader.TileMode.CLAMP)
                        xfermode=android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
                    })
                    canvas.restore()
                    val heading=fonts.heading(76f,ink)
                    val end=heading.breakText(row.title,true,936f,null)
                    val split=if(end==row.title.length) end else row.title.lastIndexOf(' ',end).takeIf { it>0 } ?: end
                    text(row.title.take(split),780f,heading,center=true)
                    if(split<row.title.length) text(row.title.drop(split).trim(),864f,heading,center=true)
                    row.subtitle?.let { text(it,930f,fonts.body(43f,muted),center=true) }
                    text(formatListening(context,row.ms),996f,fonts.body(42f,accent),center=true)
                } else {
                    val y=1060f+(i-1)*174f
                    rule(y)
                    text("0"+row.rank,y+100f,fonts.body(38f,muted))
                    val duration=formatListening(context,row.ms)
                    val font=fonts.body(36f,muted)
                    val right=1008f-font.measureText(duration)
                    text(duration,y+100f,font,right)
                    text(row.title,y+100f,fonts.body(46f,ink,true),156f,right-190f)
                }
            }
        }
        else -> {
            label(R.string.print_summary,200f)
            number(528f,690f,178f)
            text(context.getString(R.string.minutes)+" · "+period,606f,fonts.body(42f,accent))
            val lead=s.songRows(1).firstOrNull()
            val cover=lead?.artworkUrl?.let { loadBitmap(context,it) }
            if(cover!=null) drawArtwork(canvas,cover,lead?.title.orEmpty(),816f,407f,192f,false)
            else text("♪",532f,fonts.heading(86f,muted),816f,192f,true)
            ledger.forEachIndexed { i,(category,id) ->
                val y=716f+i*183f
                rule(y)
                text(context.getString(id),y+108f,fonts.body(38f,muted),width=248f)
                text(s.printRows(category).firstOrNull()?.title ?: "—",y+108f,
                    fonts.body(48f,if(i==3) accent else ink,true),340f,668f)
            }
            rule(1448f)
            text("$plays · $time",1558f,fonts.body(40f,ink),width=528f)
            text(s.printDate(context),1620f,fonts.body(36f,muted),width=528f)
            text(holder,1682f,fonts.body(36f,muted),width=528f)
            val digits=s.digits()
            val pen=Paint().apply { color=muted }
            bars(digits) { i,guard ->
                val x=628f+i*4f
                canvas.drawRect(x,1520f,x+4f,if(guard) 1650f else 1634f,pen)
            }
            text(digits,1700f,fonts.label(32f,muted),628f,380f,true)
        }
    }
    text("OCHORD",1840f,fonts.label(34f,muted))
    drawLogo(canvas,context,1008f,1840f)
    out
}

private const val LOGO_H = 44f
internal fun drawArtwork(
    canvas: Canvas,
    bitmap: Bitmap?,
    fallback: String,
    x: Float,
    y: Float,
    size: Float,
    circular: Boolean,
) {
    val bounds = RectF(x, y, x + size, y + size)
    val radius = if (circular) size / 2f else size * 0.10f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    if (bitmap != null) {
        val scale = size / minOf(bitmap.width, bitmap.height).toFloat()
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(
                x - (bitmap.width * scale - size) / 2f,
                y - (bitmap.height * scale - size) / 2f,
            )
        }
        paint.shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            .apply { setLocalMatrix(matrix) }
        canvas.drawRoundRect(bounds, radius, radius, paint)
        paint.shader = null
    } else {
        val hue = (fallback.hashCode().toFloat() % 360f + 360f) % 360f
        paint.color = ColorUtils.HSLToColor(floatArrayOf(hue, 0.55f, 0.45f))
        canvas.drawRoundRect(bounds, radius, radius, paint)
    }
}
internal fun drawLogo(canvas: Canvas, context: Context, right: Float, baseline: Float) {
    val logo = runCatching {
        ResourcesCompat.getDrawable(context.resources, R.drawable.ochord_silver_logo, null)
    }.getOrNull() ?: return
    val size = LOGO_H.coerceAtLeast(28f)
    val left = right - size
    val top = baseline - size
    logo.setBounds(left.toInt(), top.toInt(), (left + size).toInt(), (top + size).toInt())
    logo.draw(canvas)
}

/** Trims [text] to [width], with an ellipsis, the way a single-line row would. */
internal fun ellipsised(text: String, paint: Paint, width: Float): String {
    if (paint.measureText(text) <= width) return text
    var end = text.length
    while (end > 1 && paint.measureText(text.take(end) + "…") > width) end--
    return text.take(end).trimEnd() + "…"
}

/**
 * The app's own face, on a canvas.
 *
 * The poster is the one thing from this app that ends up somewhere else, so it
 * has more reason than any screen to be set in the type the app is set in.
 * Falls back to the platform sans if a weight can't be loaded, which keeps a
 * missing font resource a slightly plainer picture rather than a crash on the
 * share button.
 */
internal class Fonts(context: Context) {
    private val isPersian = context.resources.configuration.locales.get(0)?.language == "fa"
    private val heavy = font(
        context,
        if (isPersian) R.font.vazirmatn_extrabold else R.font.sf_pro_display_heavy,
    ) ?: Typeface.DEFAULT_BOLD
    private val semibold = font(
        context,
        if (isPersian) R.font.vazirmatn_semibold else R.font.sf_pro_display_semibold,
    ) ?: Typeface.DEFAULT_BOLD
    private val regular = font(
        context,
        if (isPersian) R.font.vazirmatn_regular else R.font.sf_pro_display_regular,
    ) ?: Typeface.DEFAULT

    fun heading(size: Float, color: Int) = paint(heavy, size, color)

    fun body(size: Float, color: Int, bold: Boolean = false) =
        paint(if (bold) semibold else regular, size, color)

    fun label(size: Float, color: Int, tracking: Float = 0.10f) =
        paint(semibold, size, color).apply { letterSpacing = if (isPersian) 0f else tracking }

    private fun paint(face: Typeface, size: Float, color: Int) =
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = face
            textSize = size
            this.color = color
        }

    private fun font(context: Context, id: Int): Typeface? =
        runCatching { ResourcesCompat.getFont(context, id) }.getOrNull()
}

internal suspend fun loadBitmap(context: Context, url: String): Bitmap? = runCatching {
    val request = ImageRequest.Builder(context)
        .data(url.artworkAt(CARD_ART_PX))
        // Palette needs pixel access, and a hardware bitmap cannot be drawn
        // into a software canvas at all — which is the whole of this file.
        .allowHardware(false)
        .build()
    (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image?.toBitmap()
}.getOrNull()
