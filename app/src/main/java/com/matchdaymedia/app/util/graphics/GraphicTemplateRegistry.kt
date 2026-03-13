package com.matchdaymedia.app.util.graphics

import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.util.graphics.templates.StandardGraphicTemplate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GraphicTemplateRegistry @Inject constructor() {
    private val templates = GraphicType.entries.associateWith { StandardGraphicTemplate(it) }

    fun getTemplate(type: GraphicType): GraphicTemplate = templates.getValue(type)
}

