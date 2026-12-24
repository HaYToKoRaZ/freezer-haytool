package com.haytool.freezer.data

import android.graphics.Color

data class WidgetStyle(
    val bgColorHex: String = "#000000",
    val bgAlphaPercent: Int = 20,
    val textColorHex: String = "#FFFFFFFF"
) {
    fun bgColorInt(): Int = runCatching { Color.parseColor(bgColorHex) }
        .getOrDefault(Color.BLACK)

    fun textColorInt(): Int = runCatching { Color.parseColor(textColorHex) }
        .getOrDefault(Color.WHITE)

    fun bgColorWithAlpha(): Int {
        val base = bgColorInt()
        val alpha = ((bgAlphaPercent.coerceIn(0, 100) * 255) / 100)
        return Color.argb(alpha, Color.red(base), Color.green(base), Color.blue(base))
    }
}
