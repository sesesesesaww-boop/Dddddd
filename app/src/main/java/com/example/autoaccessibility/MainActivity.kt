package com.example.autoaccessibility

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.autoaccessibility.model.AccessibilityConfig

class MainActivity : Activity() {
    private val prefs by lazy {
        getSharedPreferences(AccessibilityConfig.PREFS, MODE_PRIVATE)
    }

    private lateinit var labelInput: EditText
    private lateinit var packageInput: EditText
    private lateinit var enabledCheck: CheckBox
    private lateinit var scrollCheck: CheckBox
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        loadSettings()
        updateStatus()
    }

    private fun buildUi() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val scroll = ScrollView(this).apply {
            addView(content)
        }
        setContentView(scroll)

        content.addView(TextView(this).apply {
            text = "AutoAccessibility"
            textSize = 26f
            setTextColor(0xFF172554.toInt())
        })

        content.addView(TextView(this).apply {
            text = "Configure a text label and restrict automation to one app package."
            textSize = 14f
        })

        status = TextView(this).apply {
            textSize = 15f
            setPadding(0, 18, 0, 18)
        }
        content.addView(status)

        content.addView(label("Exact text to detect"))
        labelInput = EditText(this).apply {
            hint = "Example: Open details"
            setSingleLine(true)
        }
        content.addView(labelInput, matchWidth())

        content.addView(label("Target app package name (required)"))
        packageInput = EditText(this).apply {
            hint = "Example: com.example.target"
            setSingleLine(true)
        }
        content.addView(packageInput, matchWidth())

        enabledCheck = CheckBox(this).apply {
            text = "Enable automatic matching and clicking"
        }
        content.addView(enabledCheck)

        scrollCheck = CheckBox(this).apply {
            text = "Scroll forward when the text is not found"
        }
        content.addView(scrollCheck)

        content.addView(Button(this).apply {
            text = "Save settings"
            setOnClickListener { saveSettings() }
        }, matchWidth())

        content.addView(Button(this).apply {
            text = "Open Accessibility Settings"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }, matchWidth())

        content.addView(Button(this).apply {
            text = "Refresh service status"
            setOnClickListener { updateStatus() }
        }, matchWidth())

        content.addView(TextView(this).apply {
            text = "\nSafety: This app only acts in the package name you enter. Do not configure it to click payment, permission, security, consent, deletion or other consequential controls. Keep automation disabled unless you are testing an app you own or are authorized to control."
            textSize = 13f
        })
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 16f
        setPadding(0, 18, 0, 4)
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun loadSettings() {
        labelInput.setText(prefs.getString(AccessibilityConfig.KEY_LABEL, ""))
        packageInput.setText(prefs.getString(AccessibilityConfig.KEY_PACKAGE, ""))
        enabledCheck.isChecked =
            prefs.getBoolean(AccessibilityConfig.KEY_ENABLED, false)
        scrollCheck.isChecked =
            prefs.getBoolean(AccessibilityConfig.KEY_SCROLL_AFTER_MISS, false)
    }

    private fun saveSettings() {
        val label = labelInput.text.toString().trim()
        val packageName = packageInput.text.toString().trim()

        if (label.isBlank() || packageName.isBlank() || !packageName.contains('.')) {
            status.text = "Enter a text label and a valid target package name."
            return
        }

        prefs.edit()
            .putString(AccessibilityConfig.KEY_LABEL, label)
            .putString(AccessibilityConfig.KEY_PACKAGE, packageName)
            .putBoolean(AccessibilityConfig.KEY_ENABLED, enabledCheck.isChecked)
            .putBoolean(AccessibilityConfig.KEY_SCROLL_AFTER_MISS, scrollCheck.isChecked)
            .putLong(AccessibilityConfig.KEY_DELAY, 1200L)
            .apply()

        status.text = "Settings saved. ${
            if (enabledCheck.isChecked) "Automation is armed."
            else "Automation is disabled."
        }"
    }

    private fun updateStatus() {
        val manager = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager

        val enabled = manager.getEnabledAccessibilityServiceList(
            android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        ).any { service ->
            service.resolveInfo.serviceInfo.packageName == packageName &&
                service.resolveInfo.serviceInfo.name ==
                "com.example.autoaccessibility.service.AutoAccessibilityService"
        }

        status.text = if (enabled) {
            "Accessibility service: ENABLED"
        } else {
            "Accessibility service: NOT ENABLED"
        }
    }
}
