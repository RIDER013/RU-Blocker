package com.rider.rublocker

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.graphics.Rect
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class XRayAccessibilityService : AccessibilityService() {
    companion object {
        const val PREFS = "ru_blocker_settings"
        const val KEY_TARGET = "target_package"
    }

    private lateinit var windowManager: WindowManager
    private var overlay: XRayOverlayView? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !::windowManager.isInitialized) return
        val target = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_TARGET, null)
        if (target.isNullOrBlank()) {
            clearOverlay()
            return
        }
        // Use the active window's package, not the event package: system UI can
        // emit events while the selected app is still the foreground window.
        val root = rootInActiveWindow
        if (root == null || root.packageName?.toString() != target) {
            clearOverlay()
            return
        }
        val rectangles = ArrayList<Rect>()
        collectVisibleBounds(root, rectangles, 0)
        showOverlay(rectangles)
    }

    private fun collectVisibleBounds(
        node: AccessibilityNodeInfo,
        output: MutableList<Rect>,
        depth: Int
    ) {
        if (depth > 18 || output.size >= 180) return
        if (node.isVisibleToUser) {
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            if (bounds.width() >= 3 && bounds.height() >= 3) output.add(bounds)
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectVisibleBounds(child, output, depth + 1)
        }
    }

    private fun showOverlay(rectangles: List<Rect>) {
        val view = overlay ?: XRayOverlayView(this).also { overlay = it }
        view.setBounds(rectangles)
        if (view.parent == null) {
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP or Gravity.START }
            windowManager.addView(view, params)
        } else {
            view.invalidate()
        }
    }

    private fun clearOverlay() {
        val view = overlay ?: return
        if (view.parent != null) runCatching { windowManager.removeView(view) }
        overlay = null
    }

    override fun onInterrupt() {
        clearOverlay()
    }

    override fun onDestroy() {
        clearOverlay()
        super.onDestroy()
    }
}
