package com.nadir.liquidglass

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.*
import android.net.Uri
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

open class GlassWidgetBase : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    protected open fun title() = "LIQUID GLASS"
    protected open fun detail(context: Context): String = "Your glass widget"
    protected open fun clockMode() = false

    protected fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val prefs = context.getSharedPreferences("glass_settings", Context.MODE_PRIVATE)
        val views = RemoteViews(context.packageName, R.layout.widget_glass)
        views.setTextViewText(R.id.widget_title, title())
        views.setTextViewText(R.id.widget_detail, detail(context))
        val bgOn = prefs.getBoolean("background_on", true)
        val alpha = prefs.getInt("alpha", 65)
        views.setInt(R.id.widget_glass_overlay, "setBackgroundColor",
            if (bgOn) Color.argb(alpha, 255, 255, 255) else Color.TRANSPARENT)
        views.setInt(R.id.widget_root, "setBackgroundColor", Color.TRANSPARENT)
        views.setTextColor(R.id.widget_title, prefs.getInt("text_color", Color.WHITE))
        views.setTextColor(R.id.widget_detail, prefs.getInt("text_color", Color.WHITE))
        views.setTextViewTextSize(R.id.widget_title, 0, prefs.getInt("font_size", 30).toFloat())
        views.setTextViewTextSize(R.id.widget_detail, 0, prefs.getInt("small_size", 14).toFloat())
        val font = prefs.getString("font_family", "sans-serif") ?: "sans-serif"
        views.setInt(R.id.widget_title, "setTypeface", Typeface.create(font, Typeface.NORMAL))
        views.setInt(R.id.widget_detail, "setTypeface", Typeface.create(font, Typeface.NORMAL))
        if (clockMode()) {
            views.setViewVisibility(R.id.widget_clock, android.view.View.VISIBLE)
            views.setViewVisibility(R.id.widget_title, android.view.View.GONE)
            views.setViewVisibility(R.id.widget_detail, android.view.View.GONE)
            views.setTextColor(R.id.widget_clock, prefs.getInt("text_color", Color.WHITE))
        } else {
            views.setViewVisibility(R.id.widget_clock, android.view.View.GONE)
            views.setViewVisibility(R.id.widget_title, android.view.View.VISIBLE)
            views.setViewVisibility(R.id.widget_detail, android.view.View.VISIBLE)
        }
        val wallpaper = prefs.getString("wallpaper_uri", null)
        if (bgOn && wallpaper != null) {
            try {
                val uri = Uri.parse(wallpaper)
                val bitmap = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                }
                if (bitmap != null) {
                    val blur = prefs.getInt("wallpaper_blur", 0)
                    val processed = if (blur > 0) WallpaperTools.blur(bitmap, blur) else bitmap
                    views.setImageViewBitmap(R.id.widget_wallpaper, processed)
                    views.setViewVisibility(R.id.widget_wallpaper, android.view.View.VISIBLE)
                } else views.setViewVisibility(R.id.widget_wallpaper, android.view.View.GONE)
            } catch (_: Exception) {
                views.setViewVisibility(R.id.widget_wallpaper, android.view.View.GONE)
            }
        } else {
            views.setViewVisibility(R.id.widget_wallpaper, android.view.View.GONE)
        }
        manager.updateAppWidget(id, views)
    }
}
object WallpaperTools {
    fun blur(source: Bitmap, radius: Int): Bitmap {
        val scale = 0.18f
        val w = (source.width * scale).toInt().coerceAtLeast(1)
        val h = (source.height * scale).toInt().coerceAtLeast(1)
        val small = Bitmap.createScaledBitmap(source, w, h, true).copy(Bitmap.Config.ARGB_8888, true)
        val r = radius.coerceIn(1, 20)
        val pixels = IntArray(w * h)
        small.getPixels(pixels, 0, w, 0, 0, w, h)
        for (pass in 0..1) {
            for (y in 0 until h) {
                for (x in 0 until w) {
                    var aa=0; var rr=0; var gg=0; var bb=0; var count=0
                    for (k in -r..r) {
                        val xx = (x+k).coerceIn(0,w-1)
                        val c = pixels[y*w+xx]
                        aa += Color.alpha(c); rr += Color.red(c); gg += Color.green(c); bb += Color.blue(c); count++
                    }
                    pixels[y*w+x] = Color.argb(aa/count, rr/count, gg/count, bb/count)
                }
            }
            for (x in 0 until w) {
                for (y in 0 until h) {
                    var aa=0; var rr=0; var gg=0; var bb=0; var count=0
                    for (k in -r..r) {
                        val yy = (y+k).coerceIn(0,h-1)
                        val c = pixels[yy*w+x]
                        aa += Color.alpha(c); rr += Color.red(c); gg += Color.green(c); bb += Color.blue(c); count++
                    }
                    pixels[y*w+x] = Color.argb(aa/count, rr/count, gg/count, bb/count)
                }
            }
        }
        small.setPixels(pixels,0,w,0,0,w,h)
        return Bitmap.createScaledBitmap(small, source.width.coerceAtMost(900), source.height.coerceAtMost(900), true)
    }
}
class DigitalClockWidget : GlassWidgetBase() { override fun clockMode() = true }
class AnalogClockWidget : GlassWidgetBase() {
    override fun title() = "ANALOG CLOCK"
    override fun detail(context: Context) = "Analog clock preview"
}
class DateWidget : GlassWidgetBase() {
    override fun title() = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    override fun detail(context: Context) = SimpleDateFormat("EEEE • dd/MM/yyyy", Locale.getDefault()).format(Date())
}
class TextWidget : GlassWidgetBase() {
    override fun title() = "YOUR TEXT"
    override fun detail(context: Context) = context.getSharedPreferences("glass_settings", Context.MODE_PRIVATE)
        .getString("custom_text", "Make it yours") ?: "Make it yours"
}
class WeatherWidget : GlassWidgetBase() {
    override fun title() = "WEATHER"
    override fun detail(context: Context) = "Weather provider setup is needed"
}
class BatteryWidget : GlassWidgetBase() {
    override fun title() = "BATTERY"
    override fun detail(context: Context) = "Battery level updates when widget refreshes"
}
class CalendarWidget : GlassWidgetBase() {
    override fun title() = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    override fun detail(context: Context) = "Today: " + SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
}
