package com.cat.colonize

import android.app.Activity
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.widget.*

fun Context.setCatIcon(cat: Boolean) {
    fun set(name: String, on: Boolean) = packageManager.setComponentEnabledSetting(
        ComponentName(this, "$packageName.$name"),
        if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP)
    set(if (cat) "Cat" else "Normal", true)
    set(if (cat) "Normal" else "Cat", false)
}

class MainActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        val size = (220 * resources.displayMetrics.density).toInt()
        fun round() = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.RED) }
        val title = TextView(this).apply { text = "колонизировать"; textSize = 30f; gravity = Gravity.CENTER; setPadding(0, 0, 0, 40) }
        val go = Button(this).apply { background = round(); setOnClickListener { start() } }
        val stop = Button(this).apply {
            text = "Остановить"
            setOnClickListener { stopService(Intent(context, CatService::class.java)); setCatIcon(false) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            addView(title)
            addView(go, LinearLayout.LayoutParams(size, size))
            addView(stop, LinearLayout.LayoutParams(-2, -2).apply { topMargin = 80 })
            addView(Button(context).apply {
                text = "Включить котоиконки"
                setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
            }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = 30 })
        })
    }

    private fun start() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Разреши показ поверх других окон и нажми снова", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        startForegroundService(Intent(this, CatService::class.java))
        setCatIcon(true)
    }
}
