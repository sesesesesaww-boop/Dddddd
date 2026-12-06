package com.example.autoaccessibility.engine

import android.view.accessibility.AccessibilityNodeInfo

object ScrollController {
    fun scrollForward(root: AccessibilityNodeInfo?): Boolean = perform(root, AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
    fun scrollBackward(root: AccessibilityNodeInfo?): Boolean = perform(root, AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)

    private fun perform(root: AccessibilityNodeInfo?, action: Int): Boolean {
        if (root == null) return false
        return findScrollable(root, action, 0)
    }

    private fun findScrollable(node: AccessibilityNodeInfo, action: Int, depth: Int): Boolean {
        if (depth > 35) return false
        if (node.isScrollable && node.isEnabled && node.performAction(action)) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val done = try { findScrollable(child, action, depth + 1) }
                       finally { child.recycle() }
            if (done) return true
        }
        return false
    }
}
