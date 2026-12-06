package com.example.autoaccessibility.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.example.autoaccessibility.engine.AutoAccessibilityController

class AutoAccessibilityService : AccessibilityService() {
    private lateinit var controller: AutoAccessibilityController

    override fun onServiceConnected() {
        super.onServiceConnected()
        controller = AutoAccessibilityController(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (::controller.isInitialized) controller.onEvent(event)
    }

    override fun onInterrupt() = Unit
}
