package com.eightbp.offline

import android.animation.Animator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView

class BootloaderActivity : AppCompatActivity() {

    private var navigated = false
    private val handler = Handler(Looper.getMainLooper())
    private val fallbackRunnable = Runnable { goToGame() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bootloader)

        val lottie = findViewById<LottieAnimationView>(R.id.lottieLogo)
        lottie.setAnimation("logo_anim.json")
        lottie.playAnimation()

        lottie.addAnimatorListener(object : Animator.AnimatorListener {
            override fun onAnimationEnd(animation: Animator) {
                goToGame()
            }
            override fun onAnimationStart(animation: Animator) {}
            override fun onAnimationCancel(animation: Animator) {}
            override fun onAnimationRepeat(animation: Animator) {}
        })

        // Fallback por si la animación no termina en 3.5 segundos
        handler.postDelayed(fallbackRunnable, 3500)
    }

    private fun goToGame() {
        if (navigated) return
        navigated = true
        handler.removeCallbacks(fallbackRunnable)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onDestroy() {
        handler.removeCallbacks(fallbackRunnable)
        super.onDestroy()
    }
}
