package com.thientran.hack

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private var wm: WindowManager? = null
    private var root: LinearLayout? = null
    private val handler = Handler(Looper.getMainLooper())
    private var hueIndex = 0
    private var titleView: TextView? = null
    private var freezeActive = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 40
        params.y = 180

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CC000000"))
            setPadding(35, 35, 35, 35)
        }

        titleView = TextView(this).apply {
            text = "THIÊN TRẦN"
            textSize = 18f
            setTextColor(Color.parseColor("#00F2FE"))
            setPadding(0, 0, 0, 20)
        }

        val teleBtn = makeBtn("☄ Tele Infinity", Color.parseColor("#FF5555")) {
            val pid = RootHelper.findGamePid("com.garena.ffvn")
            if (pid > 0) {
                RootHelper.findLibBase("libil2cpp.so")
                RootHelper.teleportTo(100f, 50f, 100f)
            }
        }

        val freezeBtn = makeBtn("❄ Freeze Enemy", Color.parseColor("#33CCFF")) {
            val pid = RootHelper.findGamePid("com.garena.ffvn")
            if (pid > 0) {
                if (!freezeActive) {
                    RootHelper.freezeGame()
                    freezeActive = true
                } else {
                    RootHelper.unfreezeGame()
                    freezeActive = false
                }
            }
        }

        val ghostBtn = makeBtn("👻 Ghost Lag", Color.parseColor("#00FF88")) {
            ThienTranVpnService.ghostLag = !ThienTranVpnService.ghostLag
            ThienTranVpnService.lagDelayMs = if (ThienTranVpnService.ghostLag) 500L else 0L
        }

        root?.addView(titleView)
        root?.addView(teleBtn)
        root?.addView(freezeBtn)
        root?.addView(ghostBtn)
        wm?.addView(root, params)

        handler.post(object : Runnable {
            override fun run() {
                val hue = (hueIndex * 30) % 360
                titleView?.setTextColor(Color.HSVToColor(floatArrayOf(hue.toFloat(), 1f, 1f)))
                hueIndex = (hueIndex + 1) % 12
                handler.postDelayed(this, 150)
            }
        })
    }

    private fun makeBtn(text: String, color: Int, action: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(color)
            setBackgroundColor(Color.parseColor("#33FFFFFF"))
            setOnClickListener { action() }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        root?.let { wm?.removeView(it) }
    }
}