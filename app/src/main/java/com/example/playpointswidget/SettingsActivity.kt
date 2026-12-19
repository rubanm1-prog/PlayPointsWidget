package com.example.playpointswidget

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("points_widget", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        val title = TextView(this).apply {
            text = "Play Points Widget\n\nЕсли ты уже забрал еженедельную награду, отметь это здесь. Виджет не может проверить аккаунт Google автоматически."
            textSize = 18f
        }
        val button = Button(this)
        fun updateButton() {
            button.text = if (prefs.getBoolean("claimed_this_week", false)) "Сбросить отметку" else "Отметить награду полученной"
        }
        updateButton()
        button.setOnClickListener {
            val now = java.util.Calendar.getInstance()
            val weekKey = "${now.get(java.util.Calendar.YEAR)}-${now.get(java.util.Calendar.WEEK_OF_YEAR)}"
            val newValue = !prefs.getBoolean("claimed_this_week", false)
            prefs.edit().putString("claimed_week_key", weekKey).putBoolean("claimed_this_week", newValue).apply()
            updateButton()
            PointsWidgetProvider.refresh(this)
        }
        root.addView(title)
        root.addView(button)
        setContentView(root)
    }
}
