package com.haytool.freezer.ui.about

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.haytool.freezer.BuildConfig
import com.haytool.freezer.R
import com.haytool.freezer.databinding.ActivityAboutBinding
import com.haytool.freezer.ui.theme.LauncherIconManager
import com.haytool.freezer.updater.UpdateChecker
import kotlinx.coroutines.launch

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }
        binding.ivAboutLogo.setImageResource(LauncherIconManager.getActiveIconRes(this))
        binding.tvAboutVersion.text = getString(R.string.version_label_format, BuildConfig.VERSION_NAME)

        binding.btnCheckUpdates.setOnClickListener { checkForUpdates() }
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

    private fun checkForUpdates() {
        binding.btnCheckUpdates.isEnabled = false
        binding.btnCheckUpdates.text = getString(R.string.update_checking)
        lifecycleScope.launch {
            val res = UpdateChecker.checkLatest(BuildConfig.VERSION_NAME)
            binding.btnCheckUpdates.isEnabled = true
            binding.btnCheckUpdates.text = getString(R.string.action_check_updates)

            when {
                !res.success -> {
                    Toast.makeText(
                        this@AboutActivity,
                        getString(R.string.update_check_failed, res.errorMessage ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
                res.hasUpdate -> {
                    MaterialAlertDialogBuilder(this@AboutActivity)
                        .setTitle(R.string.update_available_title)
                        .setMessage(
                            getString(
                                R.string.update_available_msg,
                                BuildConfig.VERSION_NAME,
                                res.latestVersion
                            )
                        )
                        .setPositiveButton(R.string.update_download_btn) { _, _ ->
                            openUrl(res.releaseUrl)
                        }
                        .setNegativeButton(android.R.string.cancel, null)
                        .show()
                }
                else -> {
                    Toast.makeText(
                        this@AboutActivity,
                        getString(R.string.update_up_to_date, BuildConfig.VERSION_NAME),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}
