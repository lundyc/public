package com.matchdaymedia.app.util.graphics

import android.graphics.Paint

object TextFitHelper {
    fun fitTextSize(
        paint: Paint,
        text: String,
        maxWidth: Float,
        startSize: Float,
        minSize: Float = 24f,
    ): Float {
        var size = startSize
        paint.textSize = size
        while (paint.measureText(text) > maxWidth && size > minSize) {
            size -= 2f
            paint.textSize = size
        }
        return size
    }
}

