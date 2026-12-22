package com.example.frostedwidgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.StatFs
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FrostedWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { updateWidget(context, appWidgetManager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(
                ComponentName(context, FrostedWidgetProvider::class.java)
            )
            ids.forEach { updateWidget(context, mgr, it) }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.example.frostedwidgets.REFRESH"

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_frosted_dashboard)

            // Clock
            views.setTextViewText(
                R.id.tvClock,
                SimpleDateFormat("HH|mm", Locale.getDefault()).format(Date())
            )

            // Date
            val cal = Calendar.getInstance()
            views.setTextViewText(R.id.tvDayName, SimpleDateFormat("EEEE", Locale.US).format(cal.time))
            views.setTextViewText(R.id.tvDayNumber, SimpleDateFormat("dd", Locale.US).format(cal.time))
            views.setTextViewText(R.id.tvMonthYear, SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time))

            // Storage
            val stat = StatFs(context.filesDir.path)
            val totalGb = (stat.blockCountLong * stat.blockSizeLong) / (1024L * 1024L * 1024L)
            val freeGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024L * 1024L * 1024L)
            val usedGb = (totalGb - freeGb).coerceAtLeast(0L)
            views.setTextViewText(R.id.tvStorage, "$usedGb GB / $totalGb GB")

            // Battery
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            views.setTextViewText(R.id.tvBattery, "$level%")

            // Weather placeholder
            views.setTextViewText(R.id.tvWeatherTemp, "7°")

            // Wire both app grids to the RemoteViewsService
            val topIntent = Intent(context, AppFolderService::class.java).putExtra("folder", "top")
            val bottomIntent = Intent(context, AppFolderService::class.java).putExtra("folder", "bottom")
            views.setRemoteAdapter(R.id.gridFolderTop, topIntent)
            views.setRemoteAdapter(R.id.gridFolderBottom, bottomIntent)

            // Mutable template required on Android 12+ for fill-in intents
            val template = PendingIntent.getActivity(
                context,
                0,
                Intent(),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            views.setPendingIntentTemplate(R.id.gridFolderTop, template)
            views.setPendingIntentTemplate(R.id.gridFolderBottom, template)

            // Tapping the folder card opens the full-screen frosted preview
            // (this is where the icon-only scale animation lives)
            val openFolderTop = Intent(context, FolderPreviewActivity::class.java)
                .putExtra(FolderPreviewActivity.EXTRA_FOLDER, "top")
            val piTop = PendingIntent.getActivity(
                context, appWidgetId, openFolderTop,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.folderTopCard, piTop)

            val openFolderBottom = Intent(context, FolderPreviewActivity::class.java)
                .putExtra(FolderPreviewActivity.EXTRA_FOLDER, "bottom")
            val piBottom = PendingIntent.getActivity(
                context, appWidgetId + 1000, openFolderBottom,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.folderBottomCard, piBottom)

            // Tapping weather opens Maps for London
            val weatherIntent = Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse("geo:0,0?q=London")
            )
            val piWeather = PendingIntent.getActivity(
                context, appWidgetId + 2000, weatherIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.weatherCard, piWeather)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
