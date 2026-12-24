package com.cat.colonize

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.*
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Рисует котов поверх иконок на домашнем экране. Сами иконки не меняются. */
class IconService : AccessibilityService() {
    companion object {
        var instance: IconService? = null
        var active = false
            set(value) { field = value; instance?.schedule() }
    }

    private val handler = Handler(Looper.getMainLooper())
    private var overlay: CatsView? = null
    private var pending = false
    private val refresh = Runnable { pending = false; update() }

    fun schedule() {
        if (pending) return
        pending = true
        handler.postDelayed(refresh, 120)
    }

    override fun onServiceConnected() { instance = this; schedule() }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { if (active) schedule() }
    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        handler.removeCallbacks(refresh)
        hide()
        instance = null
        return false
    }

    private fun update() {
        val home = packageManager.resolveActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)?.activityInfo?.packageName
        val root = rootInActiveWindow
        if (!active || root == null || root.packageName?.toString() != home) { hide(); return }
        val found = mutableListOf<Rect>()
        collect(root, found)
        val view = overlay ?: CatsView(this).also {
            val p = WindowManager.LayoutParams(-1, -1,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT)
            getSystemService(WindowManager::class.java).addView(it, p)
            overlay = it
        }
        view.icons = found
        view.invalidate()
    }

    private fun collect(node: AccessibilityNodeInfo, out: MutableList<Rect>) {
        if (!node.isVisibleToUser) return
        val m = resources.displayMetrics
        val r = Rect().also { node.getBoundsInScreen(it) }
        val named = !node.text.isNullOrBlank() || !node.contentDescription.isNullOrBlank()
        val small = r.width() in 1..m.widthPixels / 3 && r.height() in 1..m.heightPixels / 5
        if (named && small && (node.isClickable || node.isLongClickable)) {
            val side = (minOf(r.width(), r.height()) * 0.75f).toInt()
            val left = r.centerX() - side / 2
            val top = r.top + (r.height() - side) / 4
            out.add(Rect(left, top, left + side, top + side))
            return
        }
        for (i in 0 until node.childCount) node.getChild(i)?.let { collect(it, out) }
    }

    private fun hide() {
        overlay?.let { getSystemService(WindowManager::class.java).removeView(it) }
        overlay = null
    }

    private class CatsView(context: Context) : View(context) {
        init { setBackgroundColor(Color.TRANSPARENT); setLayerType(View.LAYER_TYPE_HARDWARE, null) }
        var icons: List<Rect> = emptyList()
        private val cat = BitmapFactory.decodeResource(resources, R.drawable.cat)
        private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        private val offset = IntArray(2)
        override fun onDraw(canvas: Canvas) {
            getLocationOnScreen(offset)
            canvas.translate(-offset[0].toFloat(), -offset[1].toFloat())
            icons.forEach { canvas.drawBitmap(cat, null, it, paint) }
        }
    }
}
