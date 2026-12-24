package com.haytool.freezer.ui.tile

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.haytool.freezer.R
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.profiles.FreezeProfile
import com.haytool.freezer.profiles.ProfileRepository
import com.haytool.freezer.profiles.ProfileRunner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ProfileTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileAppearance()
    }

    override fun onClick() {
        super.onClick()
        val profile = resolveSelectedProfile()
        if (profile == null) {
            Toast.makeText(this, R.string.qs_tile_no_profile, Toast.LENGTH_SHORT).show()
            return
        }

        val appCtx = applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val res = ProfileRunner.applyProfile(appCtx, profile)
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    appCtx,
                    appCtx.getString(R.string.toast_profile_applied, profile.name, res.frozenCount, res.unfrozenCount),
                    Toast.LENGTH_SHORT
                ).show()
                updateTileAppearance()
            }
        }
    }

    private fun resolveSelectedProfile(): FreezeProfile? {
        val id = PrefsStore.getQsTileProfileId(this)
        return id?.let { ProfileRepository.getById(this, it) }
            ?: ProfileRepository.getAll(this).firstOrNull()
    }

    private fun updateTileAppearance() {
        val tile = qsTile ?: return
        val profile = resolveSelectedProfile()
        tile.label = profile?.name ?: getString(R.string.profiles_title)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (profile != null) {
                getString(R.string.qs_tile_subtitle_ready)
            } else {
                getString(R.string.qs_tile_subtitle_empty)
            }
        }
        tile.state = if (profile != null) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
