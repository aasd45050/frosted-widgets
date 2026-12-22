
package com.example.frostedwidgets

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.widget.RemoteViews
import android.widget.RemoteViewsService

class AppFolderService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        AppFolderFactory(applicationContext, intent.getStringExtra("folder") ?: "top")
}

class AppFolderFactory(
    private val context: Context,
    private val folder: String
) : RemoteViewsService.RemoteViewsFactory {

    data class AppEntry(val label: String, val pkg: String)

    private val topApps = listOf(
        AppEntry("Calculator", "com.android.calculator2"),
        AppEntry("Play", "com.android.vending"),
        AppEntry("Card", "com.android.settings"),
        AppEntry("Maps", "com.google.android.apps.maps"),
        AppEntry("Messenger", "com.facebook.orca"),
        AppEntry("Gmail", "com.google.android.gm"),
        AppEntry("WhatsApp", "com.whatsapp"),
        AppEntry("YouTube", "com.google.android.youtube"),
        AppEntry("Weather", "com.android.settings")
    )

    private val bottomApps = listOf(
        AppEntry("Calculator", "com.android.calculator2"),
        AppEntry("Calendar", "com.android.calendar"),
        AppEntry("Tasks", "com.android.settings"),
        AppEntry("Drive", "com.google.android.apps.docs"),
        AppEntry("Gallery", "com.android.gallery3d"),
        AppEntry("Play", "com.android.vending"),
        AppEntry("Maps", "com.google.android.apps.maps"),
        AppEntry("Gmail", "com.google.android.gm"),
        AppEntry("Messenger", "com.facebook.orca")
    )

    private val apps: List<AppEntry>
        get() = if (folder == "bottom") bottomApps else topApps

    override fun onCreate() {}
    override fun onDataSetChanged() {}
    override fun onDestroy() {}

    override fun getCount(): Int = apps.size
    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = true

    override fun getViewAt(position: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.item_app_icon)
        val entry = apps[position]

        try {
            val d: Drawable = context.packageManager.getApplicationIcon(entry.pkg)
            rv.setImageViewBitmap(R.id.ivAppIcon, drawableToBitmap(d))
        } catch (_: Exception) {
            rv.setImageViewResource(R.id.ivAppIcon, android.R.drawable.ic_menu_compass)
        }

        // Fill-in intent is set on the icon cell only, so tapping launches the app directly
        val fillIn = Intent().apply {
            val launch = context.packageManager.getLaunchIntentForPackage(entry.pkg)
            if (launch != null) {
                component = launch.component
            }
        }
        rv.setOnClickFillInIntent(R.id.iconContainer, fillIn)

        return rv
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawable.setBounds(0, 0, c.width, c.height)
        drawable.draw(c)
        return bmp
    }
}
