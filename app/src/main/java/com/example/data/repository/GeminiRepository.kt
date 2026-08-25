package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.Candidate
import com.example.data.api.Content
import com.example.data.api.GeminiApiService
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Part
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

class GeminiRepository(
    private val apiService: GeminiApiService
) {
    suspend fun generateContent(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.Error("API Key is missing or invalid. Please check your AI Studio secrets.")
            }

            val request = GenerateContentRequest(
                contents = listOf(
                    Content(
                        parts = listOf(Part(text = prompt))
                    )
                )
            )

            val response = apiService.generateContent(apiKey, request)
            val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            
            if (responseText != null) {
                Result.Success(responseText)
            } else {
                Result.Error("No response text found from Gemini.")
            }
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Unknown network error occurred.")
        }
    }
}
