
package com.example.frostedwidgets

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Full-screen frosted app-folder panel.
 * Tapping an icon plays a spring scale animation on the icon alone
 * (not on the surrounding widget/card), then launches the target app.
 */
class FolderPreviewActivity : AppCompatActivity() {

    data class Item(val label: String, val pkg: String)

    private val topApps = listOf(
        Item("Calculator", "com.android.calculator2"),
        Item("Play Store", "com.android.vending"),
        Item("Card", "com.android.settings"),
        Item("Maps", "com.google.android.apps.maps"),
        Item("Messenger", "com.facebook.orca"),
        Item("Gmail", "com.google.android.gm"),
        Item("WhatsApp", "com.whatsapp"),
        Item("YouTube", "com.google.android.youtube"),
        Item("Weather", "com.android.settings")
    )

    private val bottomApps = listOf(
        Item("Calculator", "com.android.calculator2"),
        Item("Calendar", "com.android.calendar"),
        Item("Tasks", "com.android.settings"),
        Item("Drive", "com.google.android.apps.docs"),
        Item("Gallery", "com.android.gallery3d"),
        Item("Play", "com.android.vending"),
        Item("Maps", "com.google.android.apps.maps"),
        Item("Gmail", "com.google.android.gm"),
        Item("Messenger", "com.facebook.orca")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_folder_preview)

        val folder = intent.getStringExtra(EXTRA_FOLDER) ?: "top"
        val items = if (folder == "bottom") bottomApps else topApps

        val grid = findViewById<GridLayout>(R.id.appGrid)
        grid.removeAllViews()

        items.forEach { item ->
            val view = layoutInflater.inflate(R.layout.item_app_icon, grid, false)
            val container = view.findViewById<View>(R.id.iconContainer)
            val icon = view.findViewById<ImageView>(R.id.ivAppIcon)
            val label = view.findViewById<TextView>(R.id.tvAppLabel)

            label.text = item.label
            try {
                icon.setImageDrawable(packageManager.getApplicationIcon(item.pkg))
            } catch (_: Exception) {
                icon.setImageResource(android.R.drawable.ic_menu_compass)
            }

            container.setOnClickListener {
                // Enlarge only the icon, not the parent view/widget
                val scaleX = ObjectAnimator.ofFloat(icon, View.SCALE_X, 1f, 1.35f, 1f)
                val scaleY = ObjectAnimator.ofFloat(icon, View.SCALE_Y, 1f, 1.35f, 1f)
                listOf(scaleX, scaleY).forEach {
                    it.duration = 280
                    it.interpolator = OvershootInterpolator()
                    it.start()
                }

                icon.postDelayed({
                    val launch = packageManager.getLaunchIntentForPackage(item.pkg)
                    if (launch != null) {
                        startActivity(launch)
                    } else {
                        Toast.makeText(
                            this, "${item.label} not installed", Toast.LENGTH_SHORT
                        ).show()
                    }
                }, 120)
            }

            grid.addView(view)
        }
    }

    companion object {
        const val EXTRA_FOLDER = "folder"
    }
}
