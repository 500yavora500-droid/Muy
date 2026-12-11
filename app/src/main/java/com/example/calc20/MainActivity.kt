package com.example.calc20

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import android.os.Build

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(245, 247, 250))
        }

        val title = TextView(this).apply {
            text = "Calc20"
            textSize = 28f
            setTextColor(Color.rgb(25, 35, 55))
            gravity = Gravity.CENTER
        }
        val description = TextView(this).apply {
            text = "Плаваючий калькулятор: віднімає 20% від введеного числа."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 24)
            setTextColor(Color.DKGRAY)
        }
        val button = Button(this).apply {
            text = "Увімкнути плаваюче вікно"
            setOnClickListener { enableOverlay() }
        }

        layout.addView(title)
        layout.addView(description)
        layout.addView(button)
        setContentView(layout)

        if (Settings.canDrawOverlays(this)) startOverlay()
    }

    private fun enableOverlay() {
        if (Settings.canDrawOverlays(this)) {
            startOverlay()
        } else {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (Settings.canDrawOverlays(this)) {
            startOverlay()
        }
    }

    private fun startOverlay() {
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundServiceIfNeeded(intent)
        } else {
            startService(intent)
        }
        finish()
    }

    private fun startForegroundServiceIfNeeded(intent: Intent) {
        // The overlay is started while this Activity is in the foreground.
        // A regular service is sufficient for this short utility window.
        startService(intent)
    }
}
