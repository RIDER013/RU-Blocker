package com.rider.rublocker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Placeholder only. Android does not allow an AccessibilityService to change
 * the alpha/visibility of another app's private View hierarchy.
 * No overlay is drawn.
 */
class XRayAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally no-op: an overlay cannot make the target app's own UI transparent.
    }

    override fun onInterrupt() {}
}
