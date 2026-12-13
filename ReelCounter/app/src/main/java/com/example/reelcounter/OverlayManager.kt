package com.example.reelcounter

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView

class OverlayManager(context: Context) {

    private val appContext = context.applicationContext
    private val windowManager = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var pill: TextView? = null

    private var startX = 0
    private var startY = 0
    private var downRawX = 0f
    private var downRawY = 0f

    private val params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.END
        x = dp(16)
        y = dp(96)
    }

    fun show(count: Int) {
        if (!Settings.canDrawOverlays(appContext)) return
        val existing = pill
        if (existing != null) {
            existing.text = label(count)
            return
        }
        val view = buildPill(count)
        try {
            windowManager.addView(view, params)
            pill = view
        } catch (e: RuntimeException) {
            pill = null
        }
    }

    fun updateCount(count: Int) {
        pill?.text = label(count)
    }

    fun hide() {
        val view = pill ?: return
        try {
            windowManager.removeViewImmediate(view)
        } catch (e: RuntimeException) {
            // View was already detached; nothing left to remove.
        }
        pill = null
    }

    private fun buildPill(count: Int): TextView = TextView(appContext).apply {
        text = label(count)
        setTextColor(Color.WHITE)
        textSize = 14f
        setPadding(dp(14), dp(8), dp(14), dp(8))
        background = GradientDrawable().apply {
            setColor(Color.argb(170, 0, 0, 0))
            cornerRadius = dp(20).toFloat()
        }
        setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    // Gravity is TOP|END, so x grows toward the left edge.
                    params.x = startX - (event.rawX - downRawX).toInt()
                    params.y = startY + (event.rawY - downRawY).toInt()
                    try {
                        windowManager.updateViewLayout(v, params)
                    } catch (e: RuntimeException) {
                        // View was removed mid-drag.
                    }
                    true
                }
                else -> true
            }
        }
    }

    private fun label(count: Int) = "Reels: $count"

    private fun dp(value: Int): Int =
        (value * appContext.resources.displayMetrics.density).toInt()
}
