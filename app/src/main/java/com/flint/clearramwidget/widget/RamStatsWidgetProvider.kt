package com.flint.clearramwidget.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.flint.clearramwidget.R
import com.flint.clearramwidget.core.RamMonitor
import com.flint.clearramwidget.core.RamStats

class RamStatsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val stats = RamMonitor(context).getCurrentStats()
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId, stats)
        }
    }

    companion object {
        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            stats: RamStats = RamMonitor(context).getCurrentStats()
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_ram_stats)
            views.setTextViewText(R.id.widget_ram_percent, "${stats.usedPercent}%")
            views.setProgressBar(R.id.widget_ram_progress, 100, stats.usedPercent, false)
            views.setTextViewText(
                R.id.widget_ram_detail,
                "${stats.usedGbFormatted} / ${stats.totalGbFormatted} Go"
            )

            val cleanIntent = Intent(context, CleanRamReceiver::class.java).apply {
                action = CleanRamReceiver.ACTION_CLEAN_RAM
            }
            val cleanPendingIntent = PendingIntent.getBroadcast(
                context,
                2001,
                cleanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_clean_button, cleanPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_clean_icon, cleanPendingIntent)

            val refreshIntent = Intent(context, CleanRamReceiver::class.java).apply {
                action = CleanRamReceiver.ACTION_REFRESH_RAM
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                2002,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_stats_info_container, refreshPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun refreshAll(context: Context, stats: RamStats = RamMonitor(context).getCurrentStats()) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, RamStatsWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id, stats)
            }
        }
    }
}
