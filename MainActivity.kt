package com.e79.helpermenu

import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.content.Context
import android.graphics.Color
import android.media.AudioManager
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val purple = Color.rgb(181, 108, 255)
    private val dark = Color.rgb(10, 7, 18)
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private var accentIndex = 0
    private val accents = intArrayOf(
        Color.rgb(181,108,255), Color.rgb(90,170,255),
        Color.rgb(255,105,180), Color.rgb(90,220,170)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = dark
        window.navigationBarColor = dark
        buildUi()
    }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 26, 22, 24)
            setBackgroundColor(dark)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(this).apply {
            text = "HELPER MENU"
            textSize = 30f
            setTextColor(accents[accentIndex])
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }
        content.addView(title, matchWrap())
        val by = TextView(this).apply {
            text = "BY E79  •  VERSION 1.0"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 24)
        }
        content.addView(by, matchWrap())

        status = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 14, 12, 14)
            setBackgroundColor(Color.rgb(32, 22, 45))
        }
        content.addView(status, matchWrap())
        updateStatus()

        section(content, "QUICK INFO")
        addAction(content, "Refresh clock and battery") { updateStatus() }
        addAction(content, "Volume controls") { showVolumeDialog() }

        section(content, "APPEARANCE")
        addAction(content, "Change accent colour") {
            accentIndex = (accentIndex + 1) % accents.size
            title.setTextColor(accents[accentIndex])
            Toast.makeText(this, "Accent updated", Toast.LENGTH_SHORT).show()
        }
        addAction(content, "Toggle starry background") {
            root.setBackgroundColor(if (root.tag == "stars") dark else Color.rgb(22, 12, 36))
            root.tag = if (root.tag == "stars") "plain" else "stars"
        }

        section(content, "TOOLS")
        addAction(content, "Help and controls") {
            AlertDialog.Builder(this)
                .setTitle("HELPER MENU")
                .setMessage("This is the standalone Android starter app. It does not overlay Animal Company, read game data, or intercept controller buttons. Those features require supported Quest system APIs.")
                .setPositiveButton("OK", null).show()
        }
        addAction(content, "Reset appearance") {
            accentIndex = 0
            title.setTextColor(accents[0])
            root.setBackgroundColor(dark)
            root.tag = "plain"
            Toast.makeText(this, "Appearance reset", Toast.LENGTH_SHORT).show()
        }
        val footer = TextView(this).apply {
            text = "E79  •  PRIVATE BUILD"
            textSize = 11f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 4)
        }
        content.addView(footer, matchWrap())
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun section(parent: LinearLayout, label: String) {
        val t = TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(accents[accentIndex])
            setPadding(0, 22, 0, 8)
            letterSpacing = 0.1f
        }
        parent.addView(t, matchWrap())
    }

    private fun addAction(parent: LinearLayout, label: String, action: () -> Unit) {
        val b = Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.WHITE)
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(65, 35, 92))
            setOnClickListener {
                android.media.ToneGenerator(android.media.AudioManager.STREAM_SYSTEM, 65)
                    .startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 70)
                action()
            }
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 5, 0, 5)
        parent.addView(b, lp)
    }

    private fun updateStatus() {
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val clock = SimpleDateFormat("EEE, dd MMM yyyy  •  HH:mm:ss", Locale.getDefault()).format(Date())
        status.text = "$clock\nBattery: ${if (battery >= 0) "$battery%" else "Unavailable"}"
    }

    private fun showVolumeDialog() {
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val seek = SeekBar(this).apply { this.max = max; progress = current }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
            addView(seek, matchWrap())
        }
        AlertDialog.Builder(this)
            .setTitle("Media volume")
            .setView(box)
            .setPositiveButton("Apply") { _, _ ->
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, seek.progress, 0)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}
