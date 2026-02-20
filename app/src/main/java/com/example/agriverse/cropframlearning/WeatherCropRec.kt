package com.example.agriverse.cropframlearning

import com.example.agriverse.MainActivityWeather



import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.content.Intent
import android.text.Html
import android.text.Spanned
import android.view.View
import android.widget.Button

import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.example.agriverse.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val WEATHER_API_KEY = "Put Api"

class WeatherCropRec : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val cropAdvisor = GeminiCropAdvisor()

    private lateinit var weatherCard: View
    private lateinit var aiCropCard: View
    private lateinit var tvWeatherResult: TextView
    private lateinit var tvAICropResult: TextView
    private lateinit var btnRefresh: Button
    private lateinit var btnAIAdvice: Button

    private lateinit var backButton: ImageView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather_crop_rec)

        // Initialize views
        weatherCard = findViewById(R.id.weatherCard)
        aiCropCard = findViewById(R.id.aiCropCard)
        tvWeatherResult = findViewById(R.id.tvWeatherResult)
        tvAICropResult = findViewById(R.id.tvAICropResult)
        btnRefresh = findViewById(R.id.btnRefresh)
        btnAIAdvice = findViewById(R.id.btnAIAdvice)

        backButton = findViewById(R.id.btnBack)



        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Weather click listener
        val weatherClick = View.OnClickListener {
            Toast.makeText(this, "🌦 Fetching weather...", Toast.LENGTH_SHORT).show()
            fetchWeather()
        }
        weatherCard.setOnClickListener(weatherClick)
        btnRefresh.setOnClickListener(weatherClick)

        // AI click listener
        val aiClick = View.OnClickListener {
            Toast.makeText(this, "🌾 Fetching AI crop advice...", Toast.LENGTH_SHORT).show()
            fetchAICropAdvice()
        }
        aiCropCard.setOnClickListener(aiClick)
        btnAIAdvice.setOnClickListener(aiClick)

        backButton.setOnClickListener {
            val intent = Intent(this, MainActivityWeather::class.java)

            startActivity(intent)
        }
    }


    private fun fetchWeather() {
        if (!checkLocationPermission()) return

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location == null) {
                tvWeatherResult.text = "❌ Location not found. Please try again."
                return@addOnSuccessListener
            }

            lifecycleScope.launch {
                try {
                    val weather = WeatherRetrofit.api.getWeather(
                        location.latitude,
                        location.longitude,
                        WEATHER_API_KEY
                    )

                    // Use fromHtmlCompat to support all Android versions
                    val text = "<b>📍 Location:</b> ${weather.name}<br>" +
                            "<b>🌡 Temperature:</b> ${weather.main.temp}°C<br>" +
                            "<b>💧 Humidity:</b> ${weather.main.humidity}%<br>" +
                            "<b>🌤 Weather:</b> ${weather.weather[0].description}"

                    tvWeatherResult.text = fromHtmlCompat(text)

                } catch (e: Exception) {
                    e.printStackTrace()
                    tvWeatherResult.text = "❌ Error fetching weather: ${e.localizedMessage}"
                }
            }
        }
    }

    private fun fetchAICropAdvice() {
        if (!checkLocationPermission()) return

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location == null) {
                tvAICropResult.text = "❌ Location not found. Please try again."
                return@addOnSuccessListener
            }

            lifecycleScope.launch {
                try {
                    val weather = WeatherRetrofit.api.getWeather(
                        location.latitude,
                        location.longitude,
                        WEATHER_API_KEY
                    )

                    val month = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
                    val crops = cropAdvisor.suggestCrop(
                        location = weather.name,
                        temp = weather.main.temp,
                        humidity = weather.main.humidity,
                        weather = weather.weather[0].description,
                        month = month
                    )

// Fix Markdown-style to HTML for TextView
                    val cropsHtml = crops
                        .replace(Regex("\\*\\*([^*]+)\\*\\*"), "<b>$1</b>") // Only crop name bold
                        .replace(Regex("\\* "), "<br>• ")                   // Bullet + line break
                        .replace("###", "<br><b>")             // Section headers

                    val text = "<b>🌾 Recommended Crops:</b><br>$cropsHtml"

// Set to TextView using fromHtmlCompat()
                    tvAICropResult.text = fromHtmlCompat(text)

                } catch (e: Exception) {
                    e.printStackTrace()
                    tvAICropResult.text = "❌ Error fetching AI crop advice: ${e.localizedMessage}"
                }
            }
        }
    }

    // Compatibility method for Html.fromHtml()
    private fun fromHtmlCompat(html: String): Spanned {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(html)
        }
    }

    // Check location permission
    private fun checkLocationPermission(): Boolean {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                101
            )
            return false
        }
        return true
    }

    // Handle permission result
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission granted. Try again!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permission denied! Cannot fetch location.", Toast.LENGTH_SHORT).show()
        }
    }


}
