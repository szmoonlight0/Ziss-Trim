package com.zisstrim.app.engine.ai

import com.zisstrim.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ZissTrimAiService(
    private val baseUrl: String = BuildConfig.AI_PROXY_URL
) {
    private val client = OkHttpClient.Builder()
        .readTimeout(120, TimeUnit.SECONDS)
        .connectTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun generateSuggestions(projectTitle: String, summary: String): Result<String> =
        postJson("/api/ai/suggestions", JSONObject().apply {
            put("title", projectTitle)
            put("description", summary)
        })

    suspend fun transcribeAudio(base64Audio: String, mimeType: String): Result<String> =
        postJson("/api/ai/transcribe", JSONObject().apply {
            put("audioBase64", base64Audio)
            put("mimeType", mimeType)
        })

    suspend fun synthesizeSpeech(text: String, voice: String = "Kore"): Result<String> =
        postJson("/api/ai/tts", JSONObject().apply {
            put("text", text)
            put("voice", voice)
        })

    suspend fun translateCaptions(lines: List<String>, targetLanguage: String): Result<String> =
        postJson("/api/ai/translate", JSONObject().apply {
            put("lines", org.json.JSONArray(lines))
            put("targetLanguage", targetLanguage)
        })

    private suspend fun postJson(path: String, payload: JSONObject): Result<String> =
        withContext(Dispatchers.IO) {
            if (baseUrl.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("AI proxy URL not configured. Set ZISSTRIM_AI_PROXY_URL in local.properties.")
                )
            }
            try {
                val req = Request.Builder()
                    .url(baseUrl.trimEnd('/') + path)
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(req).execute().use { res ->
                    val body = res.body?.string().orEmpty()
                    if (!res.isSuccessful) Result.failure(IllegalStateException(body.ifBlank { "HTTP ${res.code}" }))
                    else Result.success(body)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
