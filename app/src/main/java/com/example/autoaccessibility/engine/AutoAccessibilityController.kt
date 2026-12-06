package com.example.autoaccessibility.engine

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.autoaccessibility.model.AccessibilityConfig

class AutoAccessibilityController(private val service: AccessibilityService) {
    private var lastActionAt = 0L
    private var lastSignature = ""

    fun onEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val prefs = service.getSharedPreferences(AccessibilityConfig.PREFS, 0)
        if (!prefs.getBoolean(AccessibilityConfig.KEY_ENABLED, false)) return

        val label = prefs.getString(AccessibilityConfig.KEY_LABEL, "").orEmpty().trim()
        val allowedPackage = prefs.getString(AccessibilityConfig.KEY_PACKAGE, "").orEmpty().trim()
        if (label.isBlank() || allowedPackage.isBlank()) return
        if (event.packageName?.toString() != allowedPackage) return

        val normalized = label.lowercase()
        if (normalized in AccessibilityConfig.blockedLabels) return

        val root = service.rootInActiveWindow ?: return
        try {
            val matches = NodeInspector.findMatchingNodes(root, label)
            if (matches.isNotEmpty()) {
                tryClick(matches, label, prefs.getLong(AccessibilityConfig.KEY_DELAY, 1200L))
                matches.forEach { it.recycle() }
            } else if (prefs.getBoolean(AccessibilityConfig.KEY_SCROLL_AFTER_MISS, false) &&
                       event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
                ScrollController.scrollForward(root)
            }
        } finally {
            root.recycle()
        }
    }

    private fun tryClick(matches: List<AccessibilityNodeInfo>, label: String, delay: Long) {
        val now = System.currentTimeMillis()
        val node = matches.firstOrNull { it.isVisibleToUser } ?: return
        val clickable = NodeInspector.clickableAncestor(node) ?: return
        try {
            val signature = "${clickable.viewIdResourceName}:${clickable.text}:${clickable.contentDescription}:$label"
            if (signature == lastSignature && now - lastActionAt < 5000L) return
            if (now - lastActionAt < delay.coerceIn(500L, 10000L)) return
            // Never invoke a generic click on a blocked/high-consequence label.
            if (label.lowercase() in AccessibilityConfig.blockedLabels) return
            if (clickable.isEnabled) {
                val performed = clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                if (performed) {
                    lastSignature = signature
                    lastActionAt = now
                }
            }
        } finally {
            clickable.recycle()
        }
    }
}
