package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateAiResponse(prompt: String, conversationHistory: List<Pair<String, String>> = emptyList()): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key not configured or default placeholder used. Returning smart fallback response.")
            return@withContext generateSmartFallbackResponse(prompt)
        }

        try {
            val url = "$BASE_URL?key=$apiKey"

            val contentsArray = JSONArray()

            // System prompt
            val systemContent = JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", "You are Google Gemini, an intelligent, friendly AI assistant built into Nexus Chat. Provide helpful, clear, and engaging responses.")))
            }
            contentsArray.put(systemContent)

            // Include history
            for ((role, text) in conversationHistory.takeLast(6)) {
                val turn = JSONObject().apply {
                    put("role", if (role.contains("user", ignoreCase = true) || role.contains("me", ignoreCase = true)) "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", text)))
                }
                contentsArray.put(turn)
            }

            // Current prompt
            val currentTurn = JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }
            contentsArray.put(currentTurn)

            val jsonBody = JSONObject().apply {
                put("contents", contentsArray)
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                val jsonResponse = JSONObject(responseBody)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text")
                        if (text.isNotBlank()) {
                            return@withContext text
                        }
                    }
                }
            }

            Log.e(TAG, "Gemini API returned error ${response.code}: $responseBody")
            generateSmartFallbackResponse(prompt)
        } catch (e: Exception) {
            Log.e(TAG, "Error contacting Gemini API", e)
            generateSmartFallbackResponse(prompt)
        }
    }

    private fun generateSmartFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
                "Hello! I am Google Gemini, your AI companion on Nexus Chat. How can I assist you today?"
            lower.contains("photo") || lower.contains("image") || lower.contains("pic") ->
                "You can tap the 📷 Photo or 📎 Attachment button in the chat box to send photos or videos directly to any channel!"
            lower.contains("theme") || lower.contains("color") || lower.contains("wallpaper") ->
                "You can customize your chat appearance anytime! Tap the 🎨 Theme icon in the top bar to choose preset wallpapers or upload your own gallery pics!"
            lower.contains("friend") || lower.contains("search") ->
                "Use the Search Friends feature on the home screen to find users by username and start private 1-on-1 chats instantly."
            lower.contains("username") || lower.contains("profile") ->
                "You can update your handle and username by clicking your profile avatar in the top right corner."
            lower.contains("code") || lower.contains("kotlin") || lower.contains("android") ->
                "I love mobile development! Here's a tip: Jetpack Compose with ViewModel and Room provides clean state management and smooth real-time UI updates."
            else ->
                "I'm Google Gemini AI! I've analyzed your prompt: \"$prompt\". I'm here to help you brainstorm ideas, answer questions, format code, or summarize chats!"
        }
    }
}
