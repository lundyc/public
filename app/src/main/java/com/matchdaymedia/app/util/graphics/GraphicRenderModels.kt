package com.matchdaymedia.app.util.graphics

import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.GraphicType

data class GraphicRenderPayload(
    val competition: String,
    val fixtureLine: String,
    val scoreLine: String? = null,
    val headline: String,
    val bodyLines: List<String> = emptyList(),
    val venueAndDate: String? = null,
    val sponsorText: String? = null,
    val clubBadgeUri: String? = null,
    val opponentBadgeUri: String? = null,
)

data class GraphicExportResult(
    val outputUri: String?,
    val displayName: String,
    val aspectRatio: AspectRatioType,
    val type: GraphicType,
)

