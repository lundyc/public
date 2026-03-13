package com.matchdaymedia.app.util.graphics

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.BrandingConfig
import com.matchdaymedia.app.domain.model.GraphicType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GraphicBitmapRenderer @Inject constructor(
    private val templateRegistry: GraphicTemplateRegistry,
    private val logoLoader: LogoLoader,
) {
    fun render(
        type: GraphicType,
        aspect: AspectRatioType,
        branding: BrandingConfig,
        payload: GraphicRenderPayload,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(aspect.width, aspect.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val template = templateRegistry.getTemplate(type)
        template.draw(
            canvas = canvas,
            bounds = Rect(0, 0, aspect.width, aspect.height),
            payload = payload,
            branding = branding,
            logos = GraphicLogos(
                clubLogo = logoLoader.load(payload.clubBadgeUri),
                opponentLogo = logoLoader.load(payload.opponentBadgeUri),
            ),
        )
        return bitmap
    }
}

