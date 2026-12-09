package com.piizx.xpanel

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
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

        val root = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B1120"))
        }

        val mainColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 44, 36, 64)
        }

        // --- HEADER LOGO + JUDUL ---
        val headerCard = createCard()
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logoView = ImageView(this).apply {
            setImageResource(R.drawable.ic_xpanel_logo)
            layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
        }

        val tvAppName = TextView(this).apply {
            text = "Xpanel"
            textSize = 22f
            setTextColor(Color.WHITE)
        }

        val tvVersionBadge = TextView(this).apply {
            text = "Versi 1.9.0 • Overlay + Groq + Google WebView"
            textSize = 12f
            setTextColor(Color.parseColor("#22D3EE"))
        }

        titleCol.addView(tvAppName)
        titleCol.addView(tvVersionBadge)
        headerRow.addView(logoView)
        headerRow.addView(titleCol)
        headerCard.addView(headerRow)

        // --- KARTU 1: PENGATURAN GROQ AI ---
        val aiCard = createCard()
        aiCard.addView(createSectionTitle("Pengaturan Groq AI"))

        val apiLabel = TextView(this).apply {
            text = "Groq API Key"
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 13f
            setPadding(0, dp(8), 0, dp(4))
        }

        val etApiKey = EditText(this).apply {
            hint = "Tempel API Key (gsk_...)"
            setText(prefs.groqApiKey)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }

        val modelLabel = TextView(this).apply {
            text = "Model Groq Gratis (2026)"
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 13f
            setPadding(0, dp(12), 0, dp(4))
        }

        val spinnerContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(dp(8), dp(4), dp(8), dp(4))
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
        spinnerContainer.addView(spinnerModel)

        aiCard.addView(apiLabel)
        aiCard.addView(etApiKey)
        aiCard.addView(modelLabel)
        aiCard.addView(spinnerContainer)

        // --- KARTU 2: PENGATURAN BILAH SAMPING ---
        val currentEdge = prefs.getEdgeConfig()
        val edgeCard = createCard()
        edgeCard.addView(createSectionTitle("Pengaturan Bilah Samping"))

        val sideLabel = TextView(this).apply {
            text = "Posisi Sisi Layar"
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 13f
            setPadding(0, dp(8), 0, dp(6))
        }

        val rbLeft = RadioButton(this).apply {
            text = "Kiri"
            setTextColor(Color.WHITE)
            id = 1001
        }
        val rbRight = RadioButton(this).apply {
            text = "Kanan"
            setTextColor(Color.WHITE)
            id = 1002
        }

        val radioSide = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            addView(rbLeft)
            addView(rbRight)
            if (currentEdge.side == "LEFT") check(rbLeft.id) else check(rbRight.id)
        }

        // Slider Lebar (4 - 48 dp)
        val minWidth = 4
        val initWidth = currentEdge.widthDp.coerceIn(minWidth, 48)
        val tvWidthLabel = TextView(this).apply {
            text = "Lebar Bilah: ${initWidth} dp"
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 13f
            setPadding(0, dp(12), 0, dp(4))
        }
        val seekWidth = SeekBar(this).apply {
            max = 48 - minWidth
            progress = initWidth - minWidth
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    tvWidthLabel.text = "Lebar Bilah: ${minWidth + progress} dp"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        // Slider Tinggi (40 - 480 dp)
        val minHeight = 40
        val initHeight = currentEdge.heightDp.coerceIn(minHeight, 480)
        val tvHeightLabel = TextView(this).apply {
            text = "Tinggi Bilah: ${initHeight} dp"
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 13f
            setPadding(0, dp(12), 0, dp(4))
        }
        val seekHeight = SeekBar(this).apply {
            max = 480 - minHeight
            progress = initHeight - minHeight
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    tvHeightLabel.text = "Tinggi Bilah: ${minHeight + progress} dp"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        // Slider Posisi Vertikal / Jarak Atas (0 - 800 dp)
        val initTop = currentEdge.topMarginDp.coerceIn(0, 800)
        val tvTopLabel = TextView(this).apply {
            text = "Posisi Atas: ${initTop} dp"
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 13f
            setPadding(0, dp(12), 0, dp(4))
        }
        val seekTop = SeekBar(this).apply {
            max = 800
            progress = initTop
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    tvTopLabel.text = "Posisi Atas: ${progress} dp"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        // Slider Transparansi (15% - 100%)
        val minAlphaPercent = 15
        val initAlphaPercent = ((currentEdge.alpha * 100f).toInt()).coerceIn(minAlphaPercent, 100)
        val tvAlphaLabel = TextView(this).apply {
            text = "Transparansi (Opasitas): ${initAlphaPercent}%"
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 13f
            setPadding(0, dp(12), 0, dp(4))
        }
        val seekAlpha = SeekBar(this).apply {
            max = 100 - minAlphaPercent
            progress = initAlphaPercent - minAlphaPercent
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    tvAlphaLabel.text = "Transparansi (Opasitas): ${minAlphaPercent + progress}%"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        edgeCard.addView(sideLabel)
        edgeCard.addView(radioSide)
        edgeCard.addView(tvWidthLabel)
        edgeCard.addView(seekWidth)
        edgeCard.addView(tvHeightLabel)
        edgeCard.addView(seekHeight)
        edgeCard.addView(tvTopLabel)
        edgeCard.addView(seekTop)
        edgeCard.addView(tvAlphaLabel)
        edgeCard.addView(seekAlpha)

        // --- TOMBOL SIMPAN & AKTIFKAN ---
        val btnSaveAndStart = Button(this).apply {
            text = "Simpan & Terapkan Xpanel"
            setBackgroundColor(Color.parseColor("#0284C7"))
            setTextColor(Color.WHITE)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = dp(14)
            layoutParams = lp
            setOnClickListener {
                if (!ensureOverlayPermission()) return@setOnClickListener

                prefs.groqApiKey = etApiKey.text.toString()
                prefs.groqModel = spinnerModel.selectedItem.toString()

                val chosenSide = if (radioSide.checkedRadioButtonId == rbLeft.id) "LEFT" else "RIGHT"
                val chosenWidth = minWidth + seekWidth.progress
                val chosenHeight = minHeight + seekHeight.progress
                val chosenTop = seekTop.progress
                val chosenAlpha = (minAlphaPercent + seekAlpha.progress) / 100f

                prefs.saveEdgeConfig(
                    EdgeConfig(
                        side = chosenSide,
                        widthDp = chosenWidth,
                        heightDp = chosenHeight,
                        topMarginDp = chosenTop,
                        alpha = chosenAlpha
                    )
                )

                val intent = Intent(this@MainActivity, EdgeBarService::class.java).apply {
                    action = "ACTION_RELOAD_EDGE"
                }
                ContextCompat.startForegroundService(this@MainActivity, intent)
                Toast.makeText(this@MainActivity, "Pengaturan Xpanel v1.9.0 diterapkan", Toast.LENGTH_SHORT).show()
            }
        }

        // --- KARTU 3: INFO APLIKASI & WATERMARK ---
        val infoCard = createCard()
        infoCard.addView(createSectionTitle("Info Aplikasi"))

        val tvInfo = TextView(this).apply {
            text = """
                Nama Aplikasi : Xpanel
                Versi         : 1.9.0

                apliaksi ini gratis, apliaksi ini dibuat oleh piizx, jangan pernah menjualbelikan atau menyebarluaskan secara komersial dsb tanpa izin resmi piizx.
            """.trimIndent()
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 13f
            setPadding(0, dp(8), 0, 0)
        }
        infoCard.addView(tvInfo)

        mainColumn.addView(headerCard)
        mainColumn.addView(createSpacer())
        mainColumn.addView(aiCard)
        mainColumn.addView(createSpacer())
        mainColumn.addView(edgeCard)
        mainColumn.addView(btnSaveAndStart)
        mainColumn.addView(createSpacer())
        mainColumn.addView(infoCard)

        root.addView(mainColumn)
        setContentView(root)
    }

    private fun createCard(): LinearLayout {
        val bg = GradientDrawable().apply {
            setColor(Color.parseColor("#111827"))
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), Color.parseColor("#1E293B"))
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
    }

    private fun createSectionTitle(textValue: String): TextView =
        TextView(this).apply {
            text = textValue
            textSize = 16f
            setTextColor(Color.parseColor("#22D3EE"))
        }

    private fun createSpacer(): TextView =
        TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(12)
            )
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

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
