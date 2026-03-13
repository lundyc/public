package com.matchdaymedia.app.util.export

import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.GraphicType
import java.util.Locale

object SafeFilenameGenerator {
    fun matchFolderName(date: String, homeTeam: String, awayTeam: String): String {
        val matchPart = "${sanitize(homeTeam)}_vs_${sanitize(awayTeam)}"
        return "${sanitize(date)}_$matchPart"
    }

    fun graphicFileName(
        type: GraphicType,
        aspect: AspectRatioType,
        hint: String? = null,
    ): String {
        val base = sanitize(type.name)
        val suffix = hint?.takeIf { it.isNotBlank() }?.let(::sanitize)
        val withOptionalSuffix = generate(base = base, suffix = suffix)
        return "${withOptionalSuffix}_${sanitize(aspect.name)}.png"
    }

    fun generate(base: String, suffix: String? = null): String {
        return if (suffix != null) {
            "${base}_${suffix}"
        } else {
            base
        }
    }

    fun sanitize(value: String): String {
        return value
            .lowercase(Locale.UK)
            .replace(Regex("[^a-z0-9]+"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .ifBlank { "file" }
    }
}
