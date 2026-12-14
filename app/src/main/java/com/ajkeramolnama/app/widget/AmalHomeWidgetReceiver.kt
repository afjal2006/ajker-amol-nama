package com.ajkeramolnama.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ajkeramolnama.app.MainActivity
import com.ajkeramolnama.app.R
import com.ajkeramolnama.app.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AmalHomeWidgetReceiver : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val day = AppDatabase.getInstance(context).dailyAmalDao().getDay(todayKey)
                val count = day?.completedFardCount ?: 0
                val pct = day?.prayerPercentage ?: 0

                val intent = Intent(context, MainActivity::class.java)
                val pi = PendingIntent.getActivity(
                    context,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                for (id in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_amal_summary).apply {
                        setTextViewText(
                            R.id.widget_prayer_summary,
                            "নামাজ: $count/5 ($pct%)"
                        )
                        setTextViewText(
                            R.id.widget_next_prayer,
                            "তাসবিহ: ${day?.tasbihCount ?: 0} · কুরআন: ${day?.quranPages ?: 0} পৃষ্ঠা"
                        )
                        setOnClickPendingIntent(R.id.widget_root, pi)
                    }
                    appWidgetManager.updateAppWidget(id, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
