package darmayanti.aninda.uaskb

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeminiClient {

    // Kalau muncul error "model not found", ganti dengan nama model terbaru di AI Studio
    private const val MODEL = "gemini-3.5-flash"

    // history: pasangan (role, teks), role = "user" atau "model"
    fun ask(history: List<Pair<String, String>>, systemPrompt: String): String {
        val key = BuildConfig.GEMINI_API_KEY
        if (key.isBlank()) {
            throw IllegalStateException("API key belum diisi di local.properties")
        }

        val body = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put(
                    "parts", JSONArray().put(JSONObject().put("text", systemPrompt))
                )
            )
            put("contents", JSONArray().apply {
                history.forEach { (role, text) ->
                    put(
                        JSONObject()
                            .put("role", role)
                            .put("parts", JSONArray().put(JSONObject().put("text", text)))
                    )
                }
            })
        }

        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 40000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", key)
        }
        conn.outputStream.use { it.write(body.toString().toByteArray()) }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val response = stream.bufferedReader().use { it.readText() }

        if (code !in 200..299) {
            val msg = runCatching {
                JSONObject(response).getJSONObject("error").getString("message")
            }.getOrDefault(response)
            throw RuntimeException("Error $code: $msg")
        }

        val candidates = JSONObject(response).optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            return "Maaf, jawaban tidak tersedia untuk pertanyaan ini. Coba ubah pertanyaannya."
        }
        val parts = candidates.getJSONObject(0)
            .getJSONObject("content").getJSONArray("parts")
        val sb = StringBuilder()
        for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
        return sb.toString().trim()
    }
}