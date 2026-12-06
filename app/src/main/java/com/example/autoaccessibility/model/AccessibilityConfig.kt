package com.example.autoaccessibility.model

object AccessibilityConfig {
    const val PREFS = "auto_accessibility_settings"
    const val KEY_ENABLED = "automation_enabled"
    const val KEY_LABEL = "target_label"
    const val KEY_PACKAGE = "target_package"
    const val KEY_AUTO_SCROLL = "auto_scroll"
    const val KEY_SCROLL_AFTER_MISS = "scroll_after_miss"
    const val KEY_DELAY = "click_delay_ms"
    const val KEY_TASKS = "saved_tasks_json"
    const val KEY_ACTIVE_TASK = "active_task_name"
    const val KEY_STEPS = "active_task_steps"
    const val KEY_STEP_INDEX = "active_task_step_index"

    // Generic labels that can trigger consequential actions are deliberately blocked.
    val blockedLabels = setOf(
        "allow", "deny", "accept", "agree", "confirm", "yes",
        "pay", "purchase", "buy", "send", "transfer", "delete",
        "remove", "install", "uninstall", "subscribe", "submit",
        "authorize", "approve", "continue"
    )
}
