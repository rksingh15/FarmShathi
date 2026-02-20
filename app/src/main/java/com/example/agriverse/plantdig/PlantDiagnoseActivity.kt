package com.example.agriverse.plantdig

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Html
import android.text.Spanned
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.agriverse.R
import com.example.agriverse.ai.GeminiPlantDoctor
import kotlinx.coroutines.launch

class PlantDiagnoseActivity : AppCompatActivity() {

    private val CAMERA_PERMISSION_CODE = 101
    private val CAMERA_REQUEST_CODE = 102

    private lateinit var imgPlant: ImageView
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_diagnose)

        imgPlant = findViewById(R.id.imgPlant)
        tvStatus = findViewById(R.id.tvStatus)

        checkCameraPermission()
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
        } else {
            openCamera()
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, CAMERA_REQUEST_CODE)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            val bitmap = data?.extras?.get("data") as Bitmap
            imgPlant.setImageBitmap(bitmap)
            tvStatus.text = "Analyzing plant... ⏳"

           //Ai call hua hai GeminiPlantDoctor
            val gemini = GeminiPlantDoctor()


            lifecycleScope.launch {
                val result = gemini.analyzePlant(bitmap)
                val cropsHtml = result
                    .replace(Regex("\\*\\*([^*]+)\\*\\*"), "<b>$1</b>") // Only crop name bold
                    .replace(Regex("\\* "), "<br>• ")                   // Bullet + line break
                    .replace("###", "<br><b>")             // Section headers

                val text = "<b>🌾 Problem :</b><br>$cropsHtml"


                tvStatus.text = fromHtmlCompat(text)

            }
        }
    }
    private fun fromHtmlCompat(html: String): Spanned {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(html)
        }
    }
}