package com.haytool.freezer.profiles

import com.haytool.freezer.R

enum class ProfileAction {
    FREEZE,
    UNFREEZE
}

enum class ProfileIcon(val key: String, val drawableRes: Int) {
    SNOWFLAKE("snowflake", R.drawable.ic_snowflake),
    HOME("home", R.drawable.ic_prof_home),
    WORK("work", R.drawable.ic_prof_work),
    GAME("game", R.drawable.ic_prof_game),
    NIGHT("night", R.drawable.ic_prof_night),
    BATTERY("battery", R.drawable.ic_prof_battery),
    SHIELD("shield", R.drawable.ic_prof_shield),
    TRAVEL("travel", R.drawable.ic_prof_travel);

    companion object {
        fun fromKey(key: String?): ProfileIcon {
            return entries.firstOrNull { it.key == key } ?: SNOWFLAKE
        }
    }
}

data class ProfileRule(
    val packageName: String,
    val label: String,
    val action: ProfileAction
)

data class FreezeProfile(
    val id: String,
    val name: String,
    val iconKey: String = ProfileIcon.SNOWFLAKE.key,
    val rules: List<ProfileRule>
)

data class ProfileRunResult(
    val frozenCount: Int,
    val unfrozenCount: Int,
    val alreadyMatchedCount: Int,
    val failedCount: Int
)
