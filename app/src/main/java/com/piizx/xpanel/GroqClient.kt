package com.piizx.xpanel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GroqClient {
    val FREE_MODELS_2026 = listOf(
        "openai/gpt-oss-120b",
        "openai/gpt-oss-20b",
        "qwen/qwen3.8-27b"
    )

    suspend fun ask(apiKey: String, model: String, prompt: String): String =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) {
                return@withContext "API Key Groq belum diisi di pengaturan Xpanel."
            }

            return@withContext try {
                val url = URL("https://api.groq.com/openai/v1/chat/completions")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 25000
                    doOutput = true
                    setRequestProperty("Authorization", "Bearer $apiKey")
                    setRequestProperty("Content-Type", "application/json")
                }

                val body = JSONObject().apply {
                    put("model", model)
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        })
                    })
                    put("temperature", 0.7)
                }

                OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val responseText = stream.bufferedReader().use { it.readText() }
                conn.disconnect()

                if (code !in 200..299) {
                    "Error Groq ($code): $responseText"
                } else {
                    val json = JSONObject(responseText)
                    val choices = json.optJSONArray("choices")
                    val content = choices
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content", "")
                        ?.trim()
                    if (content.isNullOrEmpty()) "Tidak ada balasan dari model." else content
                }
            } catch (e: Exception) {
                "Gagal terhubung ke Groq: ${e.localizedMessage ?: "Kesalahan jaringan"}"
            }
        }
}
