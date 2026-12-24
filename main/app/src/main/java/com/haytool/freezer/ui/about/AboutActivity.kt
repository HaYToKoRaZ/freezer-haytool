package com.haytool.freezer.ui.about

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.haytool.freezer.BuildConfig
import com.haytool.freezer.R
import com.haytool.freezer.databinding.ActivityAboutBinding
import com.haytool.freezer.ui.theme.LauncherIconManager

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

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
    }

    private fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}
