package com.nadir.liquidglass

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class SettingsActivity : Activity() {
    private val fontNames = listOf(
        "sans-serif", "sans-serif-light", "sans-serif-thin", "sans-serif-condensed",
        "sans-serif-medium", "sans-serif-black", "sans-serif-smallcaps",
        "sans-serif-rounded", "sans-serif-condensed-light", "sans-serif-condensed-medium",
        "serif", "serif-monospace", "monospace", "casual", "cursive",
        "normal", "sans", "serif", "monospace", "sans-serif-medium",
        "sans-serif-light", "sans-serif-black"
    )
    private val pickWallpaper = 401
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = getSharedPreferences("glass_settings", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(12, 18, 28))
        }
        fun label(s: String) = TextView(this).apply {
            text = s; textSize = 16f; setTextColor(Color.WHITE); setPadding(0, 14, 0, 6)
        }
        root.addView(TextView(this).apply {
            text = "LIQUID GLASS WIDGETS"; textSize = 24f
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        })
        root.addView(label("Widget background"))
        val bgSwitch = Switch(this).apply {
            text = "Enable background / wallpaper"
            setTextColor(Color.WHITE)
            isChecked = p.getBoolean("background_on", true)
        }
        root.addView(bgSwitch)
        val choose = Button(this).apply { text = "CHOOSE WALLPAPER FROM GALLERY" }
        root.addView(choose)
        choose.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "image/*"; addCategory(Intent.CATEGORY_OPENABLE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            startActivityForResult(intent, pickWallpaper)
        }
        root.addView(label("Wallpaper blur"))
        val blur = SeekBar(this).apply { max = 20; progress = p.getInt("wallpaper_blur", 0) }
        root.addView(blur)
        root.addView(label("Glass transparency"))
        val alpha = SeekBar(this).apply { max = 230; progress = p.getInt("alpha", 65) }
        root.addView(alpha)
        root.addView(label("Main font size"))
        val size = SeekBar(this).apply { max = 60; progress = p.getInt("font_size", 30) - 12 }
        root.addView(size)
        root.addView(label("Detail font size"))
        val small = SeekBar(this).apply { max = 30; progress = p.getInt("small_size", 14) - 8 }
        root.addView(small)
        root.addView(label("Font family (20+ styles)"))
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, fontNames)
        root.addView(spinner)
        root.addView(label("Custom widget text"))
        val custom = EditText(this).apply {
            setText(p.getString("custom_text", "Make it yours"))
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); hint = "Enter your text"
        }
        root.addView(custom)
        root.addView(label("Text colour"))
        val colors = listOf("White", "Ice Blue", "Mint", "Gold")
        val colorSpinner = Spinner(this)
        colorSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, colors)
        root.addView(colorSpinner)
        val save = Button(this).apply { text = "SAVE & UPDATE WIDGETS" }
        root.addView(save)
        root.addView(label("Add widgets: long-press home screen → Widgets → Liquid Glass Widgets."))
        setContentView(ScrollView(this).apply { addView(root) })
        save.setOnClickListener {
            val color = when (colorSpinner.selectedItemPosition) {
                1 -> Color.rgb(150, 220, 255)
                2 -> Color.rgb(150, 255, 210)
                3 -> Color.rgb(255, 220, 150)
                else -> Color.WHITE
            }
            p.edit().putBoolean("background_on", bgSwitch.isChecked)
                .putInt("wallpaper_blur", blur.progress)
                .putInt("alpha", alpha.progress)
                .putInt("font_size", size.progress + 12)
                .putInt("small_size", small.progress + 8)
                .putInt("text_color", color)
                .putString("font_family", fontNames[spinner.selectedItemPosition])
                .putString("custom_text", custom.text.toString()).apply()
            refreshAllWidgets()
            Toast.makeText(this, "Saved. Widgets refreshed.", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickWallpaper && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            getSharedPreferences("glass_settings", MODE_PRIVATE).edit()
                .putString("wallpaper_uri", uri.toString()).putBoolean("background_on", true).apply()
            Toast.makeText(this, "Wallpaper selected. Save settings to apply.", Toast.LENGTH_LONG).show()
        }
    }
    private fun refreshAllWidgets() {
        val manager = AppWidgetManager.getInstance(this)
        val receivers = listOf(
            DigitalClockWidget::class.java, AnalogClockWidget::class.java, DateWidget::class.java,
            TextWidget::class.java, WeatherWidget::class.java, BatteryWidget::class.java,
            CalendarWidget::class.java
        )
        receivers.forEach { cls ->
            val ids = manager.getAppWidgetIds(ComponentName(this, cls))
            if (ids.isNotEmpty()) {
                val intent = Intent(this, cls).apply { action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids) }
                sendBroadcast(intent)
            }
        }
    }
}
