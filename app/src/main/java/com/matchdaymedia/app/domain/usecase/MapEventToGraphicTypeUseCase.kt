package com.matchdaymedia.app.domain.usecase

import com.matchdaymedia.app.domain.model.EventType
import com.matchdaymedia.app.domain.model.GraphicType
import javax.inject.Inject

class MapEventToGraphicTypeUseCase @Inject constructor() {
    operator fun invoke(eventType: EventType): GraphicType? {
        return when (eventType) {
            EventType.KICK_OFF -> GraphicType.KICK_OFF
            EventType.GOAL -> GraphicType.GOAL
            EventType.SUBSTITUTION -> GraphicType.SUBSTITUTION
            EventType.YELLOW_CARD -> GraphicType.YELLOW_CARD
            EventType.RED_CARD -> GraphicType.RED_CARD
            EventType.HALF_TIME -> GraphicType.HALF_TIME
            EventType.FULL_TIME -> GraphicType.FULL_TIME
            EventType.MAN_OF_THE_MATCH -> GraphicType.MAN_OF_THE_MATCH
            EventType.CUSTOM -> null
        }
    }
}

