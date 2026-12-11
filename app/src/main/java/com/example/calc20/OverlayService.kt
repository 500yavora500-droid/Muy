package com.example.calc20

import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.DecimalFormat
import kotlin.math.max

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private lateinit var params: WindowManager.LayoutParams

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlayView == null) showOverlay()
        return START_NOT_STICKY
    }

    private fun showOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        @Suppress("DEPRECATION")
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            dp(300), WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(24)
            y = dp(120)
        }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(8))
            setBackgroundColor(Color.rgb(245, 248, 252))
            elevation = dp(10).toFloat()
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(6), dp(4), dp(6))
            setBackgroundColor(Color.rgb(35, 91, 160))
        }
        val title = TextView(this).apply {
            text = "Calc20"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f)
            gravity = Gravity.CENTER_VERTICAL
        }
        val close = TextView(this).apply {
            text = "✕"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { stopSelf() }
        }
        header.addView(title)
        header.addView(close)

        val inputLabel = TextView(this).apply {
            text = "Введіть число"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(12), 0, dp(4))
        }
        val input = EditText(this).apply {
            hint = "Наприклад, 100"
            textSize = 18f
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            singleLine = true
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        val resultLabel = TextView(this).apply {
            text = "Результат (80%)"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(12), 0, dp(4))
        }
        val result = TextView(this).apply {
            text = "—"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(20, 95, 55))
            setPadding(dp(10), dp(8), dp(10), dp(8))
            setBackgroundColor(Color.WHITE)
        }
        val copy = Button(this).apply {
            text = "Копіювати"
            setOnClickListener {
                val value = result.text.toString()
                if (value != "—") {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Calc20 result", value))
                    Toast.makeText(this@OverlayService, "Скопійовано", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val resize = TextView(this).apply {
            text = "↘"
            textSize = 22f
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
            setTextColor(Color.rgb(80, 90, 105))
            setPadding(0, dp(2), dp(4), 0)
        }

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val raw = s?.toString()?.replace(',', '.')?.trim().orEmpty()
                val number = raw.toDoubleOrNull()
                result.text = if (number == null) "—" else {
                    val formatted = DecimalFormat("0.########").format(number * 0.8)
                    formatted
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        panel.addView(header)
        panel.addView(inputLabel)
        panel.addView(input)
        panel.addView(resultLabel)
        panel.addView(result)
        panel.addView(copy)
        panel.addView(resize)

        header.setOnTouchListener(DragTouchListener())
        resize.setOnTouchListener(ResizeTouchListener(dp(220), dp(180)))

        overlayView = panel
        windowManager.addView(panel, params)
    }

    private inner class DragTouchListener : View.OnTouchListener {
        private var startX = 0
        private var startY = 0
        private var touchX = 0f
        private var touchY = 0f

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - touchX).toInt()
                    params.y = startY + (event.rawY - touchY).toInt()
                    updateWindow()
                    return true
                }
            }
            return event.action == MotionEvent.ACTION_UP
        }
    }

    private inner class ResizeTouchListener(
        private val minWidth: Int,
        private val minHeight: Int
    ) : View.OnTouchListener {
        private var startWidth = 0
        private var startHeight = 0
        private var touchX = 0f
        private var touchY = 0f

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startWidth = params.width
                    startHeight = overlayView?.height ?: minHeight
                    touchX = event.rawX
                    touchY = event.rawY
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.width = max(minWidth, startWidth + (event.rawX - touchX).toInt())
                    params.height = max(minHeight, startHeight + (event.rawY - touchY).toInt())
                    updateWindow()
                    return true
                }
            }
            return event.action == MotionEvent.ACTION_UP
        }
    }

    private fun updateWindow() {
        val view = overlayView ?: return
        try {
            windowManager.updateViewLayout(view, params)
        } catch (_: IllegalArgumentException) {
        }
    }

    override fun onDestroy() {
        overlayView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        overlayView = null
        super.onDestroy()
    }
}
