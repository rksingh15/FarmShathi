package com.example.agriverse.cropframlearning

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiCropAdvisor {

    private val model = Firebase.ai(
        backend = GenerativeBackend.googleAI()
    ).generativeModel(
        modelName = "gemini-2.5-flash-lite"
    )

    suspend fun suggestCrop(
        location: String,
        temp: Double,
        humidity: Int,
        weather: String,
        month: String
    ): String = withContext(Dispatchers.IO) {

        val prompt = """
            You are an Indian agriculture expert.

            Weather details:
            Location: $location
            Temperature: $temp °C
            Humidity: $humidity %
            Weather: $weather
            Month: $month

           Please provide a response in the following format:
           0. Rain Prediction
           1. Best crops to grow
           2. Crops to avoid
           3. Short farming advice

           Guidelines:
           
           - Keep the response simple and easy for farmers to understand.
           - Use left alignment.
           - Provide the crop names and advice in English and Hindi.
           
          
        """.trimIndent()

        try {
            val response = model.generateContent(prompt)
            response.text ?: "No crop suggestion available."
        } catch (e: Exception) {
            e.printStackTrace()
            "⚠️ AI service unavailable. Try again later."
        }
    }
}
