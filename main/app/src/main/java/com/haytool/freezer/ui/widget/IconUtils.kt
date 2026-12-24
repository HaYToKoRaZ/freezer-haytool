package com.haytool.freezer.ui.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

object IconUtils {

    fun createRoundedBgBitmap(colorWithAlpha: Int, widthPx: Int = 160, heightPx: Int = 160, radiusPx: Float = 28f): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorWithAlpha
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat()), radiusPx, radiusPx, paint)
        return bmp
    }

    fun drawableToBitmap(drawable: Drawable, sizePx: Int = 128, frozen: Boolean = false): Bitmap {
        val base = if (drawable is BitmapDrawable && drawable.bitmap != null && !frozen) {
            Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        } else {
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
            bmp
        }

        if (!frozen) return base

        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cm = ColorMatrix().apply {
            setSaturation(0.18f)
        }
        val frostTint = ColorMatrix(
            floatArrayOf(
                0.85f, 0f, 0f, 0f, 10f,
                0f, 0.95f, 0f, 0f, 22f,
                0f, 0f, 1.15f, 0f, 38f,
                0f, 0f, 0f, 0.85f, 0f
            )
        )
        cm.postConcat(frostTint)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(base, 0f, 0f, paint)
        return out
    }
}
