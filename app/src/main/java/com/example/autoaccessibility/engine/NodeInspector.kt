package com.example.autoaccessibility.engine

import android.view.accessibility.AccessibilityNodeInfo

object NodeInspector {
    fun findMatchingNodes(root: AccessibilityNodeInfo?, label: String): List<AccessibilityNodeInfo> {
        if (root == null || label.isBlank()) return emptyList()
        val matches = mutableListOf<AccessibilityNodeInfo>()
        val needle = label.trim()
        walk(root, needle, matches, 0)
        return matches
    }

    private fun walk(
        node: AccessibilityNodeInfo,
        needle: String,
        output: MutableList<AccessibilityNodeInfo>,
        depth: Int
    ) {
        if (depth > 40 || output.size >= 100) return
        val text = node.text?.toString().orEmpty()
        val description = node.contentDescription?.toString().orEmpty()
        if (node.isVisibleToUser &&
            (text.equals(needle, ignoreCase = true) ||
             description.equals(needle, ignoreCase = true))) {
            output.add(AccessibilityNodeInfo.obtain(node))
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            try { walk(child, needle, output, depth + 1) }
            finally { child.recycle() }
        }
    }

    fun clickableAncestor(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        var current = node?.let { AccessibilityNodeInfo.obtain(it) }
        var depth = 0
        while (current != null && depth < 12) {
            if (current.isClickable && current.isEnabled && current.isVisibleToUser) return current
            val parent = current.parent
            current.recycle()
            current = parent
            depth++
        }
        current?.recycle()
        return null
    }
}
