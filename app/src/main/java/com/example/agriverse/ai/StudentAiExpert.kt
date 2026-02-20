package com.example.agriverse.ai

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudentAiExpert {

    private val model = Firebase.ai(
        backend = GenerativeBackend.googleAI()
    ).generativeModel(
        modelName = "gemini-2.5-flash-lite"
    )

    suspend fun getResearchInsights(topic: String): String = withContext(Dispatchers.IO) {
        val prompt = """
            You are an Agricultural Research Professor. 
            A student is asking about: "$topic".
            
            Please provide:
            1. Overview of this technology/topic.
            2. Current global research trends.
            3. Career opportunities for students in this field.
            4. 3 suggested project ideas for college students.
            
            Keep the tone academic yet encouraging. Use bullet points for readability.
        """.trimIndent()

        try {
            val response = model.generateContent(prompt)
            response.text ?: "No information found for this topic."
        } catch (e: Exception) {
            e.printStackTrace()
            "⚠️ Error connecting to AI tutor. Please check your internet."
        }
    }
}