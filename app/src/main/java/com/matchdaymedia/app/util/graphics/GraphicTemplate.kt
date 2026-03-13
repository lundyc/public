package com.matchdaymedia.app.util.graphics

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import com.matchdaymedia.app.domain.model.BrandingConfig
import com.matchdaymedia.app.domain.model.GraphicType

interface GraphicTemplate {
    val type: GraphicType
    fun draw(
        canvas: Canvas,
        bounds: Rect,
        payload: GraphicRenderPayload,
        branding: BrandingConfig,
        logos: GraphicLogos,
    )
}

data class GraphicLogos(
    val clubLogo: Bitmap?,
    val opponentLogo: Bitmap?,
)

