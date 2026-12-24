package com.haytool.freezer.profiles

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ProfileRepository {

    private const val PREFS_NAME = "freezer_profiles_prefs"
    private const val KEY_PROFILES_JSON = "profiles_json"
    private const val PREFIX_WIDGET_PROFILE = "profile_widget_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAll(context: Context): List<FreezeProfile> {
        val raw = prefs(context).getString(KEY_PROFILES_JSON, null) ?: return emptyList()
        return runCatching { fromJsonArray(JSONArray(raw)) }.getOrDefault(emptyList())
    }

    fun getById(context: Context, id: String): FreezeProfile? {
        return getAll(context).firstOrNull { it.id == id }
    }

    fun save(context: Context, profile: FreezeProfile) {
        val list = getAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == profile.id }
        if (idx >= 0) list[idx] = profile else list.add(profile)
        replaceAll(context, list)
    }

    fun delete(context: Context, id: String) {
        val list = getAll(context).filterNot { it.id == id }
        replaceAll(context, list)
    }

    fun replaceAll(context: Context, profiles: List<FreezeProfile>) {
        prefs(context).edit()
            .putString(KEY_PROFILES_JSON, toJsonArray(profiles).toString())
            .apply()
    }

    fun saveProfileWidget(context: Context, appWidgetId: Int, profileId: String) {
        prefs(context).edit().putString(PREFIX_WIDGET_PROFILE + appWidgetId, profileId).apply()
    }

    fun getProfileIdForWidget(context: Context, appWidgetId: Int): String? {
        return prefs(context).getString(PREFIX_WIDGET_PROFILE + appWidgetId, null)
    }

    fun removeProfileWidget(context: Context, appWidgetId: Int) {
        prefs(context).edit().remove(PREFIX_WIDGET_PROFILE + appWidgetId).apply()
    }

    fun getAllProfileWidgetIds(context: Context): List<Int> {
        return prefs(context).all.keys
            .filter { it.startsWith(PREFIX_WIDGET_PROFILE) }
            .mapNotNull { it.removePrefix(PREFIX_WIDGET_PROFILE).toIntOrNull() }
    }

    fun toJsonArray(profiles: List<FreezeProfile>): JSONArray {
        val arr = JSONArray()
        for (p in profiles) {
            val rulesArr = JSONArray()
            for (r in p.rules) {
                rulesArr.put(
                    JSONObject().apply {
                        put("packageName", r.packageName)
                        put("label", r.label)
                        put("action", r.action.name)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("iconKey", p.iconKey)
                    put("rules", rulesArr)
                }
            )
        }
        return arr
    }

    fun fromJsonArray(arr: JSONArray): List<FreezeProfile> {
        val out = mutableListOf<FreezeProfile>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "")
            val name = obj.optString("name", "")
            if (id.isBlank() || name.isBlank()) continue
            val rules = mutableListOf<ProfileRule>()
            val rArr = obj.optJSONArray("rules")
            if (rArr != null) {
                for (j in 0 until rArr.length()) {
                    val ro = rArr.optJSONObject(j) ?: continue
                    val pkg = ro.optString("packageName", "")
                    if (pkg.isBlank()) continue
                    val act = runCatching {
                        ProfileAction.valueOf(ro.optString("action", ProfileAction.FREEZE.name))
                    }.getOrDefault(ProfileAction.FREEZE)
                    rules.add(ProfileRule(pkg, ro.optString("label", pkg), act))
                }
            }
            val iconKey = obj.optString("iconKey", ProfileIcon.SNOWFLAKE.key)
            out.add(FreezeProfile(id, name, iconKey, rules))
        }
        return out
    }
}
