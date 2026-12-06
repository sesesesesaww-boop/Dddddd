package com.example.autoaccessibility.engine

import android.view.accessibility.AccessibilityNodeInfo

object TextIdentifier {
    fun containsExactLabel(root: AccessibilityNodeInfo?, label: String): Boolean =
        NodeInspector.findMatchingNodes(root, label).also { nodes ->
            nodes.forEach { it.recycle() }
        }.isNotEmpty()
}
