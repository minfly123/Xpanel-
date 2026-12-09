package com.piizx.xpanel

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: XpanelPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = XpanelPrefs(this)

        val root = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 60)
        }

        val logoView = ImageView(this).apply {
            setImageResource(R.drawable.ic_xpanel_logo)
            layoutParams = LinearLayout.LayoutParams(180, 180)
        }

        val title = TextView(this).apply {
            text = "Xpanel — v1.9.0"
            textSize = 22f
            setPadding(0, 16, 0, 24)
        }

        val apiLabel = TextView(this).apply { text = "Pengaturan Groq API Key (gsk_...)" }
        val etApiKey = EditText(this).apply {
            hint = "Masukkan Groq API Key"
            setText(prefs.groqApiKey)
        }

        val modelLabel = TextView(this).apply {
            text = "Model Groq Gratis (2026)"
            setPadding(0, 16, 0, 8)
        }
        val spinnerModel = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                GroqClient.FREE_MODELS_2026
            )
            val idx = GroqClient.FREE_MODELS_2026.indexOf(prefs.groqModel)
            if (idx >= 0) setSelection(idx)
        }

        val currentEdge = prefs.getEdgeConfig()
        val edgeTitle = TextView(this).apply {
            text = "Pengaturan Bilah Samping"
            textSize = 18f
            setPadding(0, 28, 0, 12)
        }

        val etSide = EditText(this).apply {
            hint = "Posisi: LEFT atau RIGHT"
            setText(currentEdge.side)
        }
        val etWidth = EditText(this).apply {
            hint = "Lebar bilah (dp), misal 10"
            setText(currentEdge.widthDp.toString())
        }
        val etHeight = EditText(this).apply {
            hint = "Tinggi bilah (dp), misal 160"
            setText(currentEdge.heightDp.toString())
        }
        val etTopMargin = EditText(this).apply {
            hint = "Jarak atas (dp), misal 220"
            setText(currentEdge.topMarginDp.toString())
        }
        val etAlpha = EditText(this).apply {
            hint = "Transparansi 0.15 - 1.0, misal 0.65"
            setText(currentEdge.alpha.toString())
        }

        val btnSaveAndStart = Button(this).apply {
            text = "Simpan Pengaturan & Aktifkan Xpanel"
            setOnClickListener {
                if (!ensureOverlayPermission()) return@setOnClickListener

                prefs.groqApiKey = etApiKey.text.toString()
                prefs.groqModel = spinnerModel.selectedItem.toString()

                val sideInput = etSide.text.toString().trim().uppercase()
                val validSide = if (sideInput == "LEFT") "LEFT" else "RIGHT"

                prefs.saveEdgeConfig(
                    EdgeConfig(
                        side = validSide,
                        widthDp = etWidth.text.toString().toIntOrNull()?.coerceIn(4, 48) ?: 10,
                        heightDp = etHeight.text.toString().toIntOrNull()?.coerceIn(40, 500) ?: 160,
                        topMarginDp = etTopMargin.text.toString().toIntOrNull()?.coerceIn(0, 900) ?: 220,
                        alpha = etAlpha.text.toString().toFloatOrNull()?.coerceIn(0.15f, 1.0f) ?: 0.65f
                    )
                )

                val intent = Intent(this@MainActivity, EdgeBarService::class.java).apply {
                    action = "ACTION_RELOAD_EDGE"
                }
                ContextCompat.startForegroundService(this@MainActivity, intent)
                Toast.makeText(this@MainActivity, "Xpanel v1.9.0 disimpan & aktif", Toast.LENGTH_SHORT).show()
            }
        }

        val infoBox = TextView(this).apply {
            text = """
                === INFO APLIKASI ===
                Aplikasi : Xpanel
                Versi    : 1.9.0
                Info     : apliaksi ini gratis, apliaksi ini dibuat oleh piizx, jangan pernah menjualbelikan atau menyebarluaskan secara komersial dsb tanpa izin resmi piizx.
            """.trimIndent()
            setPadding(0, 32, 0, 16)
        }

        layout.addView(logoView)
        layout.addView(title)
        layout.addView(apiLabel)
        layout.addView(etApiKey)
        layout.addView(modelLabel)
        layout.addView(spinnerModel)
        layout.addView(edgeTitle)
        layout.addView(etSide)
        layout.addView(etWidth)
        layout.addView(etHeight)
        layout.addView(etTopMargin)
        layout.addView(etAlpha)
        layout.addView(btnSaveAndStart)
        layout.addView(infoBox)

        root.addView(layout)
        setContentView(root)
    }

    private fun ensureOverlayPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            Toast.makeText(this, "Aktifkan izin Tampil di atas aplikasi lain dulu", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }
}
