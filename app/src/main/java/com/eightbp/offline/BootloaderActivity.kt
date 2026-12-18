package com.eightbp.offline

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable

class BootloaderActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bootloader)

        val lottie = findViewById<LottieAnimationView>(R.id.lottieLogo)
        lottie.setAnimation("logo_anim.json") // si está en assets
        // o lottie.setAnimation(R.raw.logo_anim)

        lottie.playAnimation()

        lottie.addAnimatorListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                goToGame()
            }
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })

        // Fallback por si la animación no termina
        Handler(Looper.getMainLooper()).postDelayed({ goToGame() }, 3500)
    }

    private fun goToGame() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}
