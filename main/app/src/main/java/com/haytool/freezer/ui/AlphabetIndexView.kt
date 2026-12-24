package com.haytool.freezer.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.haytool.freezer.R

class AlphabetIndexView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val letters = listOf(
        "#", "A", "B", "C", "Ç", "D", "E", "F", "G", "H", "I", "İ",
        "J", "K", "L", "M", "N", "O", "Ö", "P", "R", "S", "Ş", "T",
        "U", "Ü", "V", "W", "X", "Y", "Z"
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textAlign = Paint.Align.CENTER
        textSize = 10f * resources.displayMetrics.scaledDensity
        isFakeBoldText = true
    }

    var onLetterSelected: ((String) -> Unit)? = null
    private var lastIndex = -1

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (height <= 0) return
        val step = height.toFloat() / letters.size
        val cx = width / 2f
        for (i in letters.indices) {
            val cy = step * i + step * 0.75f
            canvas.drawText(letters[i], cx, cy, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val idx = ((event.y / height) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                if (idx != lastIndex) {
                    lastIndex = idx
                    onLetterSelected?.invoke(letters[idx])
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                lastIndex = -1
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
