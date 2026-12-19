package com.example.playpointswidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PointsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PointsWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val prefs = context.getSharedPreferences("points_widget", Context.MODE_PRIVATE)
            val now = Calendar.getInstance()
            val weekKey = "${now.get(Calendar.YEAR)}-${now.get(Calendar.WEEK_OF_YEAR)}"
            if (prefs.getString("claimed_week_key", "") != weekKey) {
                prefs.edit().putString("claimed_week_key", weekKey).putBoolean("claimed_this_week", false).apply()
            }
            val claimed = prefs.getBoolean("claimed_this_week", false)
            val nextFriday = now.clone() as Calendar
            val days = (Calendar.FRIDAY - now.get(Calendar.DAY_OF_WEEK) + 7) % 7
            nextFriday.add(Calendar.DAY_OF_YEAR, if (days == 0) 7 else days)
            nextFriday.set(Calendar.HOUR_OF_DAY, 0)
            nextFriday.set(Calendar.MINUTE, 0)
            nextFriday.set(Calendar.SECOND, 0)
            nextFriday.set(Calendar.MILLISECOND, 0)
            val date = SimpleDateFormat("d MMMM", Locale("ru")).format(nextFriday.time)
            val status = if (claimed) "Отмечено: получено ✓" else "Проверь награду"
            val next = "Следующее обновление: пятница, $date"

            val views = RemoteViews(context.packageName, R.layout.points_widget)
            views.setTextViewText(R.id.status, status)
            views.setTextViewText(R.id.next_date, next)
            val open = Intent(context, OpenPointsActivity::class.java)
            val pending = PendingIntent.getActivity(context, 100 + id, open,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            manager.updateAppWidget(id, views)
        }
    }
}
