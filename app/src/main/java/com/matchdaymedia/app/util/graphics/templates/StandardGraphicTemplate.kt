package com.matchdaymedia.app.util.graphics.templates

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import com.matchdaymedia.app.domain.model.BrandingConfig
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.util.graphics.GraphicLogos
import com.matchdaymedia.app.util.graphics.GraphicRenderPayload
import com.matchdaymedia.app.util.graphics.GraphicTemplate
import com.matchdaymedia.app.util.graphics.TextFitHelper

class StandardGraphicTemplate(
    override val type: GraphicType,
) : GraphicTemplate {

    override fun draw(
        canvas: Canvas,
        bounds: Rect,
        payload: GraphicRenderPayload,
        branding: BrandingConfig,
        logos: GraphicLogos,
    ) {
        val primary = branding.primaryColor.toInt()
        val secondary = branding.secondaryColor.toInt()
        val accent = branding.accentColor.toInt()
        val padding = bounds.width() * 0.06f

        val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                bounds.width().toFloat(),
                bounds.height().toFloat(),
                primary,
                secondary,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(bounds, backgroundPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(
            RectF(padding, padding, bounds.width() - padding, padding + 92f),
            20f,
            20f,
            headerPaint,
        )

        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.LEFT
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            textSize = 46f
        }
        canvas.drawText(type.name.replace('_', ' '), padding + 28f, padding + 64f, headerTextPaint)

        val badgeSize = bounds.width() * 0.17f
        val badgeTop = padding + 130f
        logos.clubLogo?.let {
            canvas.drawBitmap(it, null, RectF(padding, badgeTop, padding + badgeSize, badgeTop + badgeSize), null)
        }
        logos.opponentLogo?.let {
            canvas.drawBitmap(
                it,
                null,
                RectF(bounds.width() - padding - badgeSize, badgeTop, bounds.width() - padding, badgeTop + badgeSize),
                null,
            )
        }

        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        TextFitHelper.fitTextSize(white, payload.fixtureLine, bounds.width() - (padding * 2f), 68f)
        canvas.drawText(payload.fixtureLine, bounds.exactCenterX(), badgeTop + badgeSize + 86f, white)

        payload.scoreLine?.let {
            white.textSize = 74f
            canvas.drawText(it, bounds.exactCenterX(), badgeTop + badgeSize + 172f, white)
        }

        val headlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.LEFT
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        TextFitHelper.fitTextSize(
            headlinePaint,
            payload.headline,
            bounds.width() - (padding * 2f),
            66f,
        )
        var y = badgeTop + badgeSize + 260f
        canvas.drawText(payload.headline, padding, y, headlinePaint)
        y += 62f

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 42f
            typeface = android.graphics.Typeface.DEFAULT
        }
        payload.bodyLines.take(8).forEach { line ->
            canvas.drawText("• $line", padding, y, bodyPaint)
            y += 52f
        }

        payload.venueAndDate?.let {
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 34f
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(it, padding, bounds.height() - padding - 28f, footerPaint)
        }

        payload.sponsorText?.let {
            val sponsorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 30f
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(it, bounds.width() - padding, bounds.height() - padding - 28f, sponsorPaint)
        }
    }
}

