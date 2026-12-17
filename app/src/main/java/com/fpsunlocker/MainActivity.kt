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

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateStatus()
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
            text = "Display refresh-rate control"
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
            text = "Preferred maximum refresh rate"
            textSize = 18f
            setTextColor(white)
        })
        ratePicker = Spinner(this)
        card.addView(ratePicker)
        card.addView(Button(this).apply {
            text = "APPLY REFRESH RATE"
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
        root.addView(Button(this).apply {
            text = "Open phone display settings"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            }
        })
        root.addView(TextView(this).apply {
            text = "WHAT THIS APP CAN AND CANNOT DO\\nIt can request Android to use a preferred screen refresh rate. It cannot change a game's internal FPS cap, force a game to render faster, or override REDMAGIC/Game Space policies. A 144 Hz screen does not mean every game supports 144 FPS. The status below checks the settings values Android reports, not the actual FPS inside a game."
            textSize = 13f
            setTextColor(0xFFADB8C7.toInt())
            setPadding(0, 24, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun loadRates() {
        val currentDisplay = if (android.os.Build.VERSION.SDK_INT >= 30) display else null
        rates = currentDisplay?.supportedModes?.map { it.refreshRate }?.distinct()?.sorted()
            ?: listOf(60f)
        val labels = rates.map { "${it.toInt()} Hz" }
        ratePicker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        val max = rates.maxOrNull() ?: 60f
        ratePicker.setSelection(rates.indexOf(max).coerceAtLeast(0))
        updateStatus()
    }

    private fun updateStatus() {
        val currentDisplay = if (android.os.Build.VERSION.SDK_INT >= 30) display else null
        val current = currentDisplay?.refreshRate
        val peak = Settings.System.getString(contentResolver, "peak_refresh_rate") ?: "not set"
        val min = Settings.System.getString(contentResolver, "min_refresh_rate") ?: "not set"
        val permission = if (Settings.System.canWrite(this)) "Granted" else "Not granted"
        val modes = rates.joinToString(", ") { "${it.toInt()} Hz" }
        status.text = "Supported screen modes: $modes\\nCurrent app display rate: ${current?.let { "${it.toInt()} Hz" } ?: "unavailable"}\\nAndroid peak setting: $peak\\nAndroid minimum setting: $min\\nModify system settings permission: $permission"
    }

    private fun applyRate() {
        if (!Settings.System.canWrite(this)) {
            status.text = "Permission required. Allow FPS Unlocker to modify system settings, return here, and tap Apply again."
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName")))
            return
        }

        val selected = rates.getOrNull(ratePicker.selectedItemPosition) ?: rates.maxOrNull() ?: 60f
        val peakWritten = Settings.System.putString(contentResolver, "peak_refresh_rate", selected.toString())
        val minWritten = Settings.System.putString(contentResolver, "min_refresh_rate", selected.toString())
        val savedPeak = Settings.System.getString(contentResolver, "peak_refresh_rate")
        val savedMin = Settings.System.getString(contentResolver, "min_refresh_rate")

        status.text = if (peakWritten && minWritten && savedPeak == selected.toString() && savedMin == selected.toString()) {
            "Android accepted the request for ${selected.toInt()} Hz. This confirms only the system settings were saved; it does NOT confirm a game is running at that FPS. Check the phone display settings and REDMAGIC Game Space, then reopen this screen to verify the current display rate."
        } else {
            "The phone did not save the requested refresh-rate values. Your manufacturer software may block these settings. Open phone display settings and select the highest refresh rate there."
        }
    }
}
