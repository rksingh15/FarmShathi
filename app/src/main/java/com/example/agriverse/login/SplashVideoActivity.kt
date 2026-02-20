package com.example.agriverse.login

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import com.example.agriverse.MainActivityWeather
import com.example.agriverse.R
import com.google.firebase.auth.FirebaseAuth

class SplashVideoActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_video)

        auth = FirebaseAuth.getInstance()

        val videoView = findViewById<VideoView>(R.id.videoView)

        // Video file in res/raw/agri.mp4
        val videoUri = Uri.parse("android.resource://$packageName/${R.raw.agri}")
        videoView.setVideoURI(videoUri)

        // Fullscreen crop
        videoView.setOnPreparedListener { mp ->
            mp.isLooping = false
            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
            videoView.start()
        }

        // Complete listener → decide next activity
        videoView.setOnCompletionListener {
            checkUserStatus()
        }
    }

    private fun checkUserStatus() {
        if (auth.currentUser != null) {
            // User is signed in, go to Home
            startActivity(Intent(this, MainActivityWeather::class.java))
        } else {
            // No user is signed in, go to Login
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}