package com.haytool.freezer.ui.about

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.haytool.freezer.BuildConfig
import com.haytool.freezer.R
import com.haytool.freezer.databinding.ActivityAboutBinding
import com.haytool.freezer.ui.theme.LauncherIconManager

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding
    private var glowAnim: AnimatorSet? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        com.haytool.freezer.ui.SystemBarInsets.apply(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }
        binding.ivAboutLogo.setImageResource(LauncherIconManager.getActiveIconRes(this))
        binding.tvAboutVersion.text = getString(R.string.version_label_format, BuildConfig.VERSION_NAME)

        binding.btnOpenPortal.setOnClickListener { openUrl("https://haytokoraz.github.io/") }
        binding.btnOpenGithub.setOnClickListener { openUrl("https://github.com/HaYToKoRaZ/freezer-haytool") }
        binding.btnSendEmail.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:korazhayto@gmail.com")
                putExtra(Intent.EXTRA_SUBJECT, "Freezer HaYTooL v${BuildConfig.VERSION_NAME}")
            }
            runCatching { startActivity(intent) }
        }

        playStageAnimations()
    }

    private fun playStageAnimations() {
        val density = resources.displayMetrics.density
        val container = binding.aboutContent
        val interp = DecelerateInterpolator()
        for (i in 0 until container.childCount) {
            val child = container.getChildAt(i)
            child.alpha = 0f
            child.translationY = 18f * density
            child.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(i * 65L)
                .setDuration(380L)
                .setInterpolator(interp)
                .start()
        }

        val scaleX = ObjectAnimator.ofFloat(binding.aboutLogoGlow, "scaleX", 0.88f, 1.18f).apply {
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            duration = 2200L
        }
        val scaleY = ObjectAnimator.ofFloat(binding.aboutLogoGlow, "scaleY", 0.88f, 1.18f).apply {
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            duration = 2200L
        }
        val alpha = ObjectAnimator.ofFloat(binding.aboutLogoGlow, "alpha", 0.25f, 0.72f).apply {
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            duration = 2200L
        }
        glowAnim = AnimatorSet().apply {
            playTogether(scaleX, scaleY, alpha)
            start()
        }
    }

    override fun onDestroy() {
        glowAnim?.cancel()
        glowAnim = null
        super.onDestroy()
    }

    private fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}
