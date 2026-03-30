package com.appuiy67ghultra.taskora

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.appuiy67ghultra.taskora.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val appName = "Taskora"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Logo Pop Up Animation
        val popUp = AnimationUtils.loadAnimation(this, R.anim.pop_up)
        binding.ivLogo.startAnimation(popUp)

        // Typing Effect
        startTypingAnimation()

        // Transition to MainActivity after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 3000)
    }

    private fun startTypingAnimation() {
        val handler = Handler(Looper.getMainLooper())
        var index = 0
        val runnable = object : Runnable {
            override fun run() {
                if (index <= appName.length) {
                    binding.tvAppName.text = appName.substring(0, index)
                    index++
                    handler.postDelayed(this, 150)
                }
            }
        }
        handler.post(runnable)
    }
}
