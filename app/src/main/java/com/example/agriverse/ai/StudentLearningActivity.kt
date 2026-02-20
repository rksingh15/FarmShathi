package com.example.agriverse.ai

import android.os.Build
import android.os.Bundle
import android.text.Html
import android.text.Spanned
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.agriverse.R
import kotlinx.coroutines.launch

class StudentLearningActivity : AppCompatActivity() {

    private val studentAi = StudentAiExpert()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_learning)

        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnSearch = findViewById<ImageView>(R.id.btnSearch)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                searchTopic(query, tvResult, progressBar)
            }
        }
    }

    private fun searchTopic(query: String, tvResult: TextView, progressBar: ProgressBar) {
        progressBar.visibility = View.VISIBLE
        tvResult.text = "Consulting AI Research Professor..."

        lifecycleScope.launch {
            val response = studentAi.getResearchInsights(query)
            progressBar.visibility = View.GONE
            tvResult.text = formatMarkdownToHtml(response)
        }
    }

    private fun formatMarkdownToHtml(text: String): Spanned {
        // Convert **bold** to <b>bold</b> and \n to <br>
        val formattedText = text
            .replace(Regex("\\*\\*(.*?)\\*\\*"), "<b>$1</b>")
            .replace("\n", "<br>")

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(formattedText, Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(formattedText)
        }
    }
}