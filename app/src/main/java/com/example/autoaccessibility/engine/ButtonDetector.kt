package com.example.autoaccessibility.engine

import android.view.accessibility.AccessibilityNodeInfo

object ButtonDetector {
    fun findClickableMatch(root: AccessibilityNodeInfo?, label: String): AccessibilityNodeInfo? {
        val matches = NodeInspector.findMatchingNodes(root, label)
        try {
            for (match in matches) {
                val clickable = NodeInspector.clickableAncestor(match)
                if (clickable != null) return clickable
            }
        } finally {
            matches.forEach { it.recycle() }
        }
        return null
    }
}
