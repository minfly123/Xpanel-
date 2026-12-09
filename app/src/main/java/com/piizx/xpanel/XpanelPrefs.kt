package com.piizx.xpanel

import android.content.Context

data class EdgeConfig(
    val side: String,
    val widthDp: Int,
    val heightDp: Int,
    val topMarginDp: Int,
    val alpha: Float
)

class XpanelPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("xpanel_v190_prefs", Context.MODE_PRIVATE)

    var groqApiKey: String
        get() = prefs.getString("groq_api_key", "") ?: ""
        set(value) = prefs.edit().putString("groq_api_key", value.trim()).apply()

    var groqModel: String
        get() = prefs.getString("groq_model", "openai/gpt-oss-120b") ?: "openai/gpt-oss-120b"
        set(value) = prefs.edit().putString("groq_model", value).apply()

    fun saveEdgeConfig(config: EdgeConfig) {
        prefs.edit()
            .putString("edge_side", config.side)
            .putInt("edge_width", config.widthDp)
            .putInt("edge_height", config.heightDp)
            .putInt("edge_top", config.topMarginDp)
            .putFloat("edge_alpha", config.alpha)
            .apply()
    }

    fun getEdgeConfig(): EdgeConfig = EdgeConfig(
        side = prefs.getString("edge_side", "RIGHT") ?: "RIGHT",
        widthDp = prefs.getInt("edge_width", 10),
        heightDp = prefs.getInt("edge_height", 160),
        topMarginDp = prefs.getInt("edge_top", 220),
        alpha = prefs.getFloat("edge_alpha", 0.65f)
    )
}
