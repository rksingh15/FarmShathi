package com.example.agriverse.ai

import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiPlantDoctor {

    private val model = Firebase.ai(
        backend = GenerativeBackend.googleAI()
    ).generativeModel(
        modelName = "gemini-2.5-flash-lite"
    )


    private var cachedResult: String? = null

    suspend fun analyzePlant(originalBitmap: Bitmap): String =
        withContext(Dispatchers.IO) {


            cachedResult?.let {
                return@withContext it
            }


            val bitmap = Bitmap.createScaledBitmap(
                originalBitmap,
                512,
                512,
                true
            )

            val prompt = """
                You are an agriculture expert.
                Analyze the plant image and tell:
                1. Disease name
                2. Treatment
                3. Care tips
                
              
           
           - Keep the response simple and easy for farmers to understand.
           - Use left alignment.
           - Provide the crop names and advice in English and Hindi.
            """.trimIndent()

            val inputContent = content {
                image(bitmap)
                text(prompt)
            }

            try {
                val response = model.generateContent(inputContent)
                val result = response.text ?: "No diagnosis available."

                // 🔹 Save result in cache
                cachedResult = result
                result

            } catch (e: Exception) {


                if (e.message?.contains("quota", true) == true ||
                    e.message?.contains("exceeded", true) == true
                ) {
                    "⚠️ Daily AI limit reached. Please try again tomorrow."
                } else {
                    "❌ Error: ${e.localizedMessage}"
                }
            }
        }


    fun clearCache() {
        cachedResult = null
    }
}
