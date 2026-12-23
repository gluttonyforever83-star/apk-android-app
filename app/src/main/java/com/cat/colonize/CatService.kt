package com.cat.colonize

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.media.MediaPlayer
import android.os.*
import android.view.*
import android.widget.ImageView
import kotlin.random.Random

class CatService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val cats = ArrayDeque<View>()
    private var player: MediaPlayer? = null
    private val wm by lazy { getSystemService(WindowManager::class.java) }

    private val spawn = object : Runnable {
        override fun run() {
            val m = resources.displayMetrics
            val s = m.widthPixels / 3
            val view = ImageView(this@CatService).apply {
                setImageResource(R.drawable.cat); setBackgroundColor(-1); setPadding(6, 36, 6, 6)
            }
            val p = WindowManager.LayoutParams(s, s,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT)
            p.gravity = Gravity.TOP or Gravity.START
            p.alpha = 0.8f
            p.x = Random.nextInt(m.widthPixels - s)
            p.y = Random.nextInt(m.heightPixels - s)
            wm.addView(view, p)
            cats.addLast(view)
            if (cats.size > 40) wm.removeView(cats.removeFirst())
            handler.postDelayed(this, 300)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") { setCatIcon(false); stopSelf(); return START_NOT_STICKY }
        if (player != null) return START_NOT_STICKY
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("cat", "Коты", NotificationManager.IMPORTANCE_LOW))
        val stop = PendingIntent.getService(this, 0,
            Intent(this, CatService::class.java).setAction("STOP"), PendingIntent.FLAG_IMMUTABLE)
        startForeground(1, Notification.Builder(this, "cat")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Идёт колонизация")
            .addAction(Notification.Action.Builder(null, "Остановить", stop).build())
            .build())
        player = MediaPlayer.create(this, R.raw.song).apply { isLooping = true; start() }
        handler.post(spawn)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(spawn)
        cats.forEach { wm.removeView(it) }
        cats.clear()
        player?.release()
        player = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
