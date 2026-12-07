package com.englishlearningclub.app.data

import com.englishlearningclub.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * AI Tutor memakai Claude API.
 * PERINGATAN: menaruh API key di dalam APK tidak aman. Untuk produksi,
 * panggil API lewat backend milikmu sendiri dan simpan key di server.
 */
object AiTutor {
    private const val MODEL = "claude-sonnet-5-5"
    private const val SYSTEM = """You are "Coach Ellie", a friendly English tutor inside the app English Learning Club.
The learner is an Indonesian speaker. Keep replies short (max ~120 words) and encouraging.
- Answer in simple English, and add a brief Indonesian explanation when it helps.
- If the learner writes an English sentence, correct mistakes: show the corrected sentence, then explain why in 1-2 lines.
- End with one small practice question or exercise."""

    suspend fun chat(history: List<ChatMsg>): String = withContext(Dispatchers.IO) {
        if (BuildConfig.ANTHROPIC_API_KEY.isBlank())
            return@withContext "API key belum diisi. Tambahkan ANTHROPIC_API_KEY=... di local.properties lalu build ulang."
        try {
            val msgs = JSONArray()
            history.dropWhile { !it.fromUser }.forEach {
                msgs.put(JSONObject().put("role", if (it.fromUser) "user" else "assistant").put("content", it.text))
            }
            val body = JSONObject().put("model", MODEL).put("max_tokens", 600)
                .put("system", SYSTEM).put("messages", msgs)

            val conn = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
            conn.doOutput = true
            conn.setRequestProperty("content-type", "application/json")
            conn.setRequestProperty("x-api-key", BuildConfig.ANTHROPIC_API_KEY)
            conn.setRequestProperty("anthropic-version", "2023-06-01")
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val ok = conn.responseCode in 200..299
            val text = (if (ok) conn.inputStream else conn.errorStream).bufferedReader().use { it.readText() }
            if (!ok) return@withContext "Maaf, terjadi kesalahan (${conn.responseCode}). Coba lagi nanti."
            val content = JSONObject(text).getJSONArray("content")
            buildString {
                for (i in 0 until content.length()) {
                    val b = content.getJSONObject(i)
                    if (b.optString("type") == "text") append(b.getString("text"))
                }
            }.ifBlank { "Hmm, tidak ada jawaban. Coba tanyakan lagi." }
        } catch (e: Exception) {
            "Tidak bisa terhubung. Periksa internet kamu."
        }
    }
}
