package com.fpsunlocker

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var ratePicker: Spinner
    private var rates: List<Float> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(10, 14, 20)
        window.navigationBarColor = android.graphics.Color.rgb(10, 14, 20)
        buildUi()
        loadRates()
    }

    private fun buildUi() {
        val bg = android.graphics.Color.rgb(10, 14, 20)
        val panel = android.graphics.Color.rgb(22, 29, 39)
        val white = android.graphics.Color.WHITE
        val green = android.graphics.Color.rgb(70, 235, 155)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 24)
            setBackgroundColor(bg)
        }
        root.addView(TextView(this).apply {
            text = "FPS UNLOCKER"
            textSize = 25f
            setTextColor(green)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Display performance control"
            textSize = 14f
            setTextColor(0xFFADB8C7.toInt())
            setPadding(0, 4, 0, 24)
        })
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(panel)
        }
        card.addView(TextView(this).apply {
            text = "Preferred refresh rate"
            textSize = 18f
            setTextColor(white)
        })
        ratePicker = Spinner(this)
        card.addView(ratePicker)
        card.addView(Button(this).apply {
            text = "APPLY MAX REFRESH RATE"
            setOnClickListener { applyRate() }
        })
        root.addView(card)
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(white)
            setPadding(0, 20, 0, 12)
        }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Grant system settings access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName")))
            }
        })
        root.addView(TextView(this).apply {
            text = "IMPORTANT\nThis app can request Android's preferred display refresh-rate settings. Android and phone manufacturers may ignore these settings, and games can still enforce their own FPS caps. It cannot create extra GPU power or guarantee unlimited FPS. Keep your phone cool."
            textSize = 13f
            setTextColor(0xFFADB8C7.toInt())
            setPadding(0, 24, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun loadRates() {
        val currentDisplay = if (android.os.Build.VERSION.SDK_INT >= 30) display else null
        rates = currentDisplay?.supportedModes?.map { it.refreshRate }?.distinct()
            ?.sorted() ?: listOf(60f)
        val labels = rates.map { "${it.toInt()} Hz" }
        ratePicker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        val max = rates.maxOrNull() ?: 60f
        ratePicker.setSelection(rates.indexOf(max).coerceAtLeast(0))
        status.text = "Detected display modes: ${labels.joinToString(", ")}\nMaximum reported refresh rate: ${max.toInt()} Hz"
    }

    private fun applyRate() {
        if (!Settings.System.canWrite(this)) {
            status.text = "Permission needed. Tap 'Grant system settings access', allow it, then apply again."
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName")))
            return
        }
        val selected = rates.getOrNull(ratePicker.selectedItemPosition) ?: rates.maxOrNull() ?: 60f
        val okPeak = Settings.System.putString(contentResolver, "peak_refresh_rate", selected.toString())
        val okMin = Settings.System.putString(contentResolver, "min_refresh_rate", selected.toString())
        status.text = if (okPeak && okMin) {
            "Requested ${selected.toInt()} Hz. Android/manufacturer software may override this. Check your display settings and test each game."
        } else {
            "Android did not accept the refresh-rate setting on this device."
        }
    }
}
