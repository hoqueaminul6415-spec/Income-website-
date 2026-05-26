package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL = "gemini-3.5-flash"
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    suspend fun generateTaskSuggestions(existingTasks: List<String>): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API key is not configured. Please enter a valid API key in the Secrets panel."
        }

        val prompt = if (existingTasks.isEmpty()) {
            "Suggest 3 high-impact, specific, actionable productivity tasks for a developer/designer to do today. Keep them highly professional and concise, under 20 words each."
        } else {
            "Suggest 3 actionable and helpful next tasks based on my current tasks: ${existingTasks.joinToString(", ")}. Keep them brief and highly relevant, under 20 words each."
        }

        val jsonRequest = """
            {
              "contents": [
                {
                  "parts": [
                    {
                      "text": "${prompt.replace("\"", "\\\"")}"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val requestBody = jsonRequest.toRequestBody("application/json".toMediaType())
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "Error: Request failed with status code ${response.code}"
                }
                val bodyString = response.body?.string() ?: return@withContext "Error: Empty response body"
                parseTextFromResponse(bodyString)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini call failed", e)
            "Error: ${e.localizedMessage}"
        }
    }

    private fun parseTextFromResponse(json: String): String {
        return try {
            val jsonAdapter = moshi.adapter(Map::class.java)
            val root = jsonAdapter.fromJson(json) as? Map<*, *>
            val candidates = root?.get("candidates") as? List<*>
            val firstCandidate = candidates?.firstOrNull() as? Map<*, *>
            val content = firstCandidate?.get("content") as? Map<*, *>
            val parts = content?.get("parts") as? List<*>
            val firstPart = parts?.firstOrNull() as? Map<*, *>
            val text = firstPart?.get("text") as? String
            text ?: "No suggestions found in response."
        } catch (e: Exception) {
            "Failed to parse response: ${e.message}"
        }
    }
}
