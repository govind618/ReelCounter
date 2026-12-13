package com.example.reelcounter

import android.accessibilityservice.AccessibilityService
import android.content.SharedPreferences
import android.os.Build
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.inputmethod.InputMethodManager
import kotlin.math.abs

class ReelScrollService : AccessibilityService() {

    private var overlay: OverlayManager? = null
    private var lastCountAt = 0L
    private val lastIndexes = HashMap<String, Pair<Int, Int>>()
    private var imePackages: Set<String> = emptySet()

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        overlay?.updateCount(CounterStore.today(this))
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        overlay = OverlayManager(this)
        CounterStore.prefs(this).registerOnSharedPreferenceChangeListener(prefsListener)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> handleWindowChange(pkg)
            AccessibilityEvent.TYPE_VIEW_SCROLLED ->
                if (pkg in TARGET_PACKAGES) handleScroll(event, pkg)
        }
    }

    private fun handleWindowChange(pkg: String) {
        if (pkg in TARGET_PACKAGES) {
            overlay?.show(CounterStore.today(this))
            return
        }
        if (pkg == packageName || pkg == SYSTEM_UI_PACKAGE) return
        refreshImePackages()
        if (pkg in imePackages) return
        lastIndexes.clear()
        overlay?.hide()
    }

    private fun handleScroll(event: AccessibilityEvent, pkg: String) {
        val deltaY = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) event.scrollDeltaY else 0
        val deltaX = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) event.scrollDeltaX else 0

        // Horizontal carousels (photo albums, story rows) are never reel advances.
        if (deltaX != 0 && abs(deltaX) > abs(deltaY)) return
        if (event.maxScrollX > 0 && event.maxScrollY <= 0) return

        val from = event.fromIndex
        val to = event.toIndex
        val advanced: Boolean
        if (from >= 0 && to >= 0) {
            val previous = lastIndexes.put(pkg, from to to)
            advanced = previous != null &&
                (from > previous.first || to > previous.second) &&
                deltaY >= 0
        } else {
            advanced = deltaY >= MIN_FORWARD_DELTA_PX
        }
        if (!advanced) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastCountAt < DEBOUNCE_MS) return
        if (!isReelSurfaceVisible()) return

        lastCountAt = now
        CounterStore.increment(this)
    }

    // Breadth-first scan for view IDs that belong to the full-screen reel pager.
    private fun isReelSurfaceVisible(): Boolean {
        val root = rootInActiveWindow ?: return false
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited < MAX_NODES_SCANNED) {
            val node = queue.removeFirst()
            visited++
            val id = node.viewIdResourceName
            if (id != null && REEL_ID_MARKERS.any { id.contains(it) }) return true
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return false
    }

    private fun refreshImePackages() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imePackages = imm.enabledInputMethodList.map { it.packageName }.toSet()
    }

    override fun onInterrupt() {
        overlay?.hide()
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        CounterStore.prefs(this).unregisterOnSharedPreferenceChangeListener(prefsListener)
        overlay?.hide()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        overlay?.hide()
        super.onDestroy()
    }

    companion object {
        private const val DEBOUNCE_MS = 1500L
        private const val MIN_FORWARD_DELTA_PX = 100
        private const val MAX_NODES_SCANNED = 400
        private const val SYSTEM_UI_PACKAGE = "com.android.systemui"

        private val TARGET_PACKAGES = setOf(
            "com.instagram.android",
            "com.google.android.youtube"
        )

        private val REEL_ID_MARKERS = listOf(
            "clips_viewer",
            "reel_recycler",
            "reel_player",
            "reel_watch",
            "shorts_player"
        )
    }
}
