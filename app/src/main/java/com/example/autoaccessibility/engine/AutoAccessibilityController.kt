package com.example.autoaccessibility.engine

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.autoaccessibility.model.AccessibilityConfig

/**
 * Runs a user-authored sequence against exactly one configured package.
 * Commands: TAP|label, TOGGLE|label, SCROLL, WAIT|milliseconds.
 */
class AutoAccessibilityController(private val service: AccessibilityService) {
    private val handler = Handler(Looper.getMainLooper())
    private var busy = false

    fun onEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val prefs = service.getSharedPreferences(AccessibilityConfig.PREFS, 0)
        if (!prefs.getBoolean(AccessibilityConfig.KEY_ENABLED, false)) return

        val targetPackage = prefs.getString(AccessibilityConfig.KEY_PACKAGE, "").orEmpty()
        if (targetPackage.isBlank() || event.packageName?.toString() != targetPackage) return
        if (!busy) runCurrentStep()
    }

    private fun runCurrentStep() {
        val prefs = service.getSharedPreferences(AccessibilityConfig.PREFS, 0)
        if (!prefs.getBoolean(AccessibilityConfig.KEY_ENABLED, false) || busy) return

        val targetPackage = prefs.getString(AccessibilityConfig.KEY_PACKAGE, "").orEmpty()
        val root = service.rootInActiveWindow ?: return
        try {
            if (root.packageName?.toString() != targetPackage) return

            val steps = prefs.getString(AccessibilityConfig.KEY_STEPS, "").orEmpty()
                .lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
            val index = prefs.getInt(AccessibilityConfig.KEY_STEP_INDEX, 0)

            if (index >= steps.size) {
                prefs.edit().putBoolean(AccessibilityConfig.KEY_ENABLED, false).apply()
                return
            }

            val parts = steps[index].split("|", limit = 2)
            val command = parts[0].uppercase()
            val argument = parts.getOrNull(1).orEmpty().trim()

            when (command) {
                "WAIT" -> {
                    val delay = (argument.toLongOrNull() ?: 500L).coerceIn(0L, 10000L)
                    advanceAfter(delay)
                }
                "SCROLL" -> {
                    if (ScrollController.scrollForward(root)) advanceAfter(450L)
                }
                "TAP", "TOGGLE" -> performLabelAction(root, command, argument)
            }
        } finally {
            root.recycle()
        }
    }

    private fun performLabelAction(root: AccessibilityNodeInfo, command: String, label: String) {
        if (label.isBlank() || label.lowercase() in AccessibilityConfig.blockedLabels) return

        val matches = NodeInspector.findMatchingNodes(root, label)
        try {
            val candidates = linkedMapOf<String, AccessibilityNodeInfo>()
            for (match in matches) {
                val clickable = NodeInspector.clickableAncestor(match) ?: continue
                val key = clickable.uniqueKey()
                if (candidates.containsKey(key)) clickable.recycle() else candidates[key] = clickable
            }

            // Never guess when the same label appears on multiple controls.
            if (candidates.size != 1) {
                candidates.values.forEach { it.recycle() }
                return
            }

            val clickable = candidates.values.first()
            try {
                if (!clickable.isEnabled) return

                if (command == "TOGGLE") {
                    val checkable = findCheckableAncestor(matches.firstOrNull(), clickable)
                    try {
                        if (!checkable.isCheckable) return
                        // Idempotent: don't turn an already-enabled switch off.
                        if (checkable.isChecked) {
                            advanceAfter(100L)
                            return
                        }
                    } finally {
                        checkable.recycle()
                    }
                }

                if (clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    advanceAfter(300L)
                }
            } finally {
                clickable.recycle()
            }
        } finally {
            matches.forEach { it.recycle() }
        }
    }

    private fun findCheckableAncestor(
        match: AccessibilityNodeInfo?,
        fallback: AccessibilityNodeInfo
    ): AccessibilityNodeInfo {
        var current = match?.let { AccessibilityNodeInfo.obtain(it) }
            ?: AccessibilityNodeInfo.obtain(fallback)
        var depth = 0
        while (depth < 10) {
            if (current.isCheckable) return current
            val parent = current.parent ?: return current
            current.recycle()
            current = parent
            depth++
        }
        return current
    }

    private fun AccessibilityNodeInfo.uniqueKey(): String {
        val rect = Rect()
        getBoundsInScreen(rect)
        return "${viewIdResourceName}|${className}|${text}|${contentDescription}|$rect"
    }

    private fun advanceAfter(delay: Long) {
        val prefs = service.getSharedPreferences(AccessibilityConfig.PREFS, 0)
        busy = true
        prefs.edit().putInt(
            AccessibilityConfig.KEY_STEP_INDEX,
            prefs.getInt(AccessibilityConfig.KEY_STEP_INDEX, 0) + 1
        ).apply()
        handler.postDelayed({
            busy = false
            if (prefs.getBoolean(AccessibilityConfig.KEY_ENABLED, false)) runCurrentStep()
        }, delay)
    }
}
