package com.cat.colonize

import android.app.Activity
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.view.View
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
    private lateinit var status: TextView
    private lateinit var startButton: TextView
    private lateinit var stopButton: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun panel(color: Int, radius: Int = 22): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private fun action(text: String, color: Int, onClick: () -> Unit) = TextView(this).apply {
        this.text = text; textSize = 16f; gravity = Gravity.CENTER
        setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        background = panel(color, 17); setPadding(dp(18), dp(17), dp(18), dp(17))
        isClickable = true; isFocusable = true; setOnClickListener { onClick() }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.statusBarColor = Color.rgb(15, 17, 24)
        window.navigationBarColor = Color.rgb(15, 17, 24)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(15,17,24), Color.rgb(30,25,42), Color.rgb(17,25,34)))
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(root) }
        root.addView(label("🐈  CAT COLONIZE", 13f, Color.rgb(163, 153, 190), true))
        root.addView(label("Котофикация\nначинается здесь", 31f, Color.WHITE, true).apply {
            setPadding(0, dp(18), 0, dp(8))
        })
        root.addView(label("Запусти котов — они появятся поверх экрана и украсят иконки.", 15f, Color.rgb(184,188,202)).apply {
            setLineSpacing(dp(3).toFloat(), 1f)
        })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(18), dp(18), dp(18))
            background = panel(Color.rgb(35, 38, 51), 22)
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(label("СОСТОЯНИЕ", 12f, Color.rgb(160,165,184), true), LinearLayout.LayoutParams(0, -2, 1f))
        status = label("●  Не запущено", 13f, Color.rgb(255,179,112), true)
        top.addView(status)
        card.addView(top)
        card.addView(label("Готов к запуску", 22f, Color.WHITE, true).apply { setPadding(0, dp(14), 0, dp(4)) })
        card.addView(label("Музыка и коты будут работать, пока ты не остановишь колонизацию.", 13f, Color.rgb(180,184,199)))
        root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(26) })

        startButton = action("🐾   ЗАПУСТИТЬ КОЛОНИЗАЦИЮ", Color.rgb(116, 76, 202)) { startColonization() }
        root.addView(startButton, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(22) })
        stopButton = action("Остановить котов", Color.rgb(58, 61, 76)) { stopColonization() }
        root.addView(stopButton, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

        val icons = action("🐱   Настроить котоиконки", Color.rgb(43, 49, 65)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        root.addView(icons, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(22) })

        val help = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(17), dp(16), dp(17), dp(16))
            background = panel(Color.rgb(26, 29, 40), 18)
        }
        help.addView(label("КАК ВКЛЮЧИТЬ КОТОИКОНКИ", 12f, Color.rgb(177,159,230), true))
        help.addView(label("1. Нажми «Настроить котоиконки».\n2. Найди «Котоиконки» в списке служб.\n3. Разреши службу — коты появятся поверх значков на главном экране.", 13f, Color.rgb(196,199,211)).apply {
            setPadding(0, dp(10), 0, 0); setLineSpacing(dp(5).toFloat(), 1f)
        })
        root.addView(help, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(18) })
        root.addView(label("CAT COLONIZE  •  версия 2.0", 11f, Color.rgb(112,116,132)).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(22), 0, dp(6))
        })
        setContentView(scroll)
    }

    private fun startColonization() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Разреши показ поверх других окон и нажми запуск ещё раз", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        startForegroundService(Intent(this, CatService::class.java))
        setCatIcon(true)
        status.text = "●  Колонизация активна"; status.setTextColor(Color.rgb(119,224,170))
    }

    private fun stopColonization() {
        stopService(Intent(this, CatService::class.java)); setCatIcon(false)
        status.text = "●  Остановлено"; status.setTextColor(Color.rgb(255,179,112))
    }
}
