package com.example.autoaccessibility

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.example.autoaccessibility.model.AccessibilityConfig
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences(AccessibilityConfig.PREFS, MODE_PRIVATE) }
    private lateinit var taskSpinner: Spinner
    private lateinit var nameInput: EditText
    private lateinit var packageInput: EditText
    private lateinit var stepsInput: EditText
    private lateinit var status: TextView
    private val tasks = mutableListOf<JSONObject>()
    private var loadingTask = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        loadTasks()
        refreshTaskList()
        updateStatus()
    }

    private fun buildUi() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        setContentView(ScrollView(this).apply { addView(content) })

        content.addView(TextView(this).apply {
            text = "AutoAccessibility — Task Runner"
            textSize = 24f
        })
        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, 14, 0, 14)
        }
        content.addView(status)

        content.addView(label("Saved tasks"))
        taskSpinner = Spinner(this)
        content.addView(taskSpinner, matchWidth())
        taskSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (!loadingTask && position in tasks.indices) loadTaskIntoForm(position)
            }
        }

        content.addView(label("Task name"))
        nameInput = EditText(this).apply { hint = "Example: Choose A, B and C"; setSingleLine(true) }
        content.addView(nameInput, matchWidth())

        content.addView(label("Target app package"))
        packageInput = EditText(this).apply { hint = "com.example.target"; setSingleLine(true) }
        content.addView(packageInput, matchWidth())

        content.addView(label("Steps — one instruction per line"))
        stepsInput = EditText(this).apply {
            hint = "TOGGLE|Enable option\nTAP|A\nSCROLL\nTAP|B\nTAP|C"
            minLines = 6
            gravity = android.view.Gravity.TOP
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        content.addView(stepsInput, matchWidth())

        content.addView(TextView(this).apply {
            text = "Commands: TOGGLE|exact switch label, TAP|exact option text, SCROLL, WAIT|milliseconds. The runner advances only after it finds the requested control. If multiple matching controls exist, it will not guess."
            textSize = 13f
            setPadding(0, 10, 0, 10)
        })

        content.addView(button("New task") { clearForm() }, matchWidth())
        content.addView(button("Save task") { saveTask() }, matchWidth())
        content.addView(button("Delete selected task") { deleteSelectedTask() }, matchWidth())
        content.addView(button("Start selected task") { startTask() }, matchWidth())
        content.addView(button("Stop automation") {
            prefs.edit().putBoolean(AccessibilityConfig.KEY_ENABLED, false).apply()
            status.text = "Automation stopped."
        }, matchWidth())
        content.addView(button("Open Accessibility Settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }, matchWidth())
        content.addView(button("Refresh service status") { updateStatus() }, matchWidth())

        content.addView(TextView(this).apply {
            text = "\nUse only with apps you own or are authorized to test. Do not automate payments, purchases, transfers, permissions, security prompts, consent, deletion, or other consequential actions. Review every task before starting."
            textSize = 12f
        })
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 16f
        setPadding(0, 16, 0, 4)
    }

    private fun button(textValue: String, action: () -> Unit) =
        Button(this).apply { text = textValue; setOnClickListener { action() } }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun loadTasks() {
        tasks.clear()
        val raw = prefs.getString(AccessibilityConfig.KEY_TASKS, "[]").orEmpty()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) tasks.add(array.getJSONObject(i))
        } catch (_: Exception) {
            tasks.clear()
        }
    }

    private fun persistTasks() {
        val array = JSONArray()
        tasks.forEach { array.put(it) }
        prefs.edit().putString(AccessibilityConfig.KEY_TASKS, array.toString()).apply()
    }

    private fun refreshTaskList(select: Int = -1) {
        loadingTask = true
        val names = if (tasks.isEmpty()) listOf("No saved tasks") else tasks.map { it.optString("name") }
        taskSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
        if (select in tasks.indices) taskSpinner.setSelection(select)
        loadingTask = false
        if (select in tasks.indices) loadTaskIntoForm(select)
        else if (tasks.isEmpty()) clearForm()
    }

    private fun loadTaskIntoForm(index: Int) {
        if (index !in tasks.indices) return
        val task = tasks[index]
        nameInput.setText(task.optString("name"))
        packageInput.setText(task.optString("package"))
        stepsInput.setText(task.optString("steps"))
    }

    private fun clearForm() {
        taskSpinner.setSelection(0.coerceAtMost((tasks.size - 1).coerceAtLeast(0)))
        nameInput.setText("")
        packageInput.setText("")
        stepsInput.setText("")
    }

    private fun parseAndValidateSteps(raw: String): Boolean {
        val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
        if (lines.isEmpty()) return false
        return lines.all { line ->
            val parts = line.split("|", limit = 2)
            when (parts[0].uppercase()) {
                "SCROLL" -> parts.size == 1
                "TAP", "TOGGLE" -> parts.size == 2 && parts[1].isNotBlank()
                "WAIT" -> parts.size == 2 && (parts[1].toLongOrNull() ?: -1L) in 0L..10000L
                else -> false
            }
        }
    }

    private fun saveTask() {
        val name = nameInput.text.toString().trim()
        val targetPackage = packageInput.text.toString().trim()
        val rawSteps = stepsInput.text.toString().trim()
        if (name.isBlank() || targetPackage.count { it == '.' } < 1 || !parseAndValidateSteps(rawSteps)) {
            Toast.makeText(this, "Enter a task name, valid package, and valid steps.", Toast.LENGTH_LONG).show()
            return
        }
        val task = JSONObject().put("name", name).put("package", targetPackage).put("steps", rawSteps)
        val existing = tasks.indexOfFirst { it.optString("name") == name }
        if (existing >= 0) tasks[existing] = task else tasks.add(task)
        persistTasks()
        refreshTaskList(tasks.indexOfFirst { it.optString("name") == name })
        status.text = "Task saved: $name"
    }

    private fun deleteSelectedTask() {
        val index = taskSpinner.selectedItemPosition
        if (index !in tasks.indices) return
        tasks.removeAt(index)
        persistTasks()
        prefs.edit().putBoolean(AccessibilityConfig.KEY_ENABLED, false).apply()
        refreshTaskList()
        status.text = "Task deleted. Automation stopped."
    }

    private fun startTask() {
        val index = taskSpinner.selectedItemPosition
        if (index !in tasks.indices) {
            Toast.makeText(this, "Create and save a task first.", Toast.LENGTH_SHORT).show()
            return
        }
        val task = tasks[index]
        val name = task.optString("name")
        val targetPackage = task.optString("package")
        val rawSteps = task.optString("steps")
        if (!parseAndValidateSteps(rawSteps)) {
            status.text = "This task has invalid steps. Edit and save it again."
            return
        }
        prefs.edit()
            .putString(AccessibilityConfig.KEY_ACTIVE_TASK, name)
            .putString(AccessibilityConfig.KEY_PACKAGE, targetPackage)
            .putString(AccessibilityConfig.KEY_STEPS, rawSteps)
            .putInt(AccessibilityConfig.KEY_STEP_INDEX, 0)
            .putBoolean(AccessibilityConfig.KEY_ENABLED, true)
            .apply()
        status.text = "Running '$name'. Open the target app to begin."
    }

    private fun updateStatus() {
        val manager = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        val enabled = manager.getEnabledAccessibilityServiceList(
            android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        ).any {
            it.resolveInfo.serviceInfo.packageName == packageName &&
                it.resolveInfo.serviceInfo.name == "com.example.autoaccessibility.service.AutoAccessibilityService"
        }
        status.text = if (enabled) "Accessibility service: ENABLED" else "Accessibility service: NOT ENABLED"
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateStatus()
    }
}
