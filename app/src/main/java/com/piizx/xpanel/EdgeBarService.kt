package com.piizx.xpanel

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class EdgeBarService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var prefs: XpanelPrefs
    private var edgeView: View? = null
    private var panelView: View? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        prefs = XpanelPrefs(this)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForegroundServiceNotification()
        renderEdgeBar()
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun renderEdgeBar() {
        edgeView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        edgeView = null

        val cfg = prefs.getEdgeConfig()
        val bar = View(this).apply {
            setBackgroundColor(Color.parseColor("#22D3EE"))
            alpha = cfg.alpha
            setOnClickListener { toggleCommandPanel() }
        }

        val horizontalGravity = if (cfg.side == "LEFT") Gravity.START else Gravity.END
        val params = WindowManager.LayoutParams(
            dp(cfg.widthDp),
            dp(cfg.heightDp),
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or horizontalGravity
            x = dp(2)
            y = dp(cfg.topMarginDp)
        }

        edgeView = bar
        windowManager.addView(edgeView, params)
    }

    private fun toggleCommandPanel() {
        if (panelView != null) {
            try {
                windowManager.removeView(panelView)
            } catch (_: Exception) {
            }
            panelView = null
            return
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val scroll = ScrollView(this)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(Color.parseColor("#F20F172A"))
        }

        val header = TextView(this).apply {
            text = "Xpanel v1.9.0 • Prefix: /ai <teks> atau /g <cari>"
            setTextColor(Color.parseColor("#22D3EE"))
            textSize = 13f
        }

        val input = EditText(this).apply {
            hint = "Contoh: /ai jelasin kotlin atau /g cara buat apk"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }

        val result = TextView(this).apply {
            text = "Ketik perintah lalu tekan Jalankan."
            setTextColor(Color.WHITE)
            setPadding(0, dp(8), 0, dp(8))
        }

        val webView = WebView(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(320)
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
        }

        val runBtn = Button(this).apply {
            text = "Jalankan"
            setOnClickListener {
                val raw = input.text.toString().trim()
                if (raw.isEmpty()) return@setOnClickListener

                when {
                    raw.startsWith("/g ", ignoreCase = true) -> {
                        val query = raw.substring(3).trim()
                        if (query.isEmpty()) {
                            result.text = "Masukkan kata kunci setelah /g"
                            return@setOnClickListener
                        }
                        result.text = "Membuka hasil Google: $query"
                        webView.visibility = View.VISIBLE
                        val encoded = Uri.encode(query)
                        webView.loadUrl("https://www.google.com/search?q=$encoded")
                    }

                    raw.startsWith("/ai ", ignoreCase = true) -> {
                        val prompt = raw.substring(4).trim()
                        if (prompt.isEmpty()) {
                            result.text = "Masukkan pertanyaan setelah /ai"
                            return@setOnClickListener
                        }
                        webView.visibility = View.GONE
                        result.text = "Memproses Groq AI (${prefs.groqModel})..."
                        serviceScope.launch {
                            result.text = GroqClient.ask(prefs.groqApiKey, prefs.groqModel, prompt)
                        }
                    }

                    else -> {
                        // Default ke Groq AI kalau tidak pakai prefix /g
                        webView.visibility = View.GONE
                        result.text = "Memproses Groq AI (${prefs.groqModel})..."
                        serviceScope.launch {
                            result.text = GroqClient.ask(prefs.groqApiKey, prefs.groqModel, raw)
                        }
                    }
                }
            }
        }

        val closeBtn = Button(this).apply {
            text = "Tutup Panel"
            setOnClickListener { toggleCommandPanel() }
        }

        container.addView(header)
        container.addView(input)
        container.addView(result)
        container.addView(webView)
        container.addView(runBtn)
        container.addView(closeBtn)
        scroll.addView(container)

        panelView = scroll
        windowManager.addView(panelView, params)
    }

    private fun startForegroundServiceNotification() {
        val channelId = "xpanel_v190_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Xpanel Bilah Samping",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val notif = Notification.Builder(this, channelId)
            .setContentTitle("Xpanel v1.9.0 Aktif")
            .setContentText("Bilah samping siap (/ai & /g)")
            .setSmallIcon(R.drawable.ic_xpanel_logo)
            .build()

        startForeground(190, notif)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "ACTION_RELOAD_EDGE") {
            renderEdgeBar()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        panelView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        edgeView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
