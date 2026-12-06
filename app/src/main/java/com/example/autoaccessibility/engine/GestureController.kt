package com.example.autoaccessibility.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path

object GestureController {
    fun tap(service: AccessibilityService, x: Float, y: Float, callback: AccessibilityService.GestureResultCallback? = null): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        return service.dispatchGesture(gesture, callback, null)
    }
}
