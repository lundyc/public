package com.matchdaymedia.app.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.matchdaymedia.app.domain.model.EventType
import com.matchdaymedia.app.domain.model.GraphicType
import org.junit.Test

class MapEventToGraphicTypeUseCaseTest {
    private val useCase = MapEventToGraphicTypeUseCase()

    @Test
    fun `maps goal to goal graphic`() {
        assertThat(useCase(EventType.GOAL)).isEqualTo(GraphicType.GOAL)
    }

    @Test
    fun `maps custom to null`() {
        assertThat(useCase(EventType.CUSTOM)).isNull()
    }
}

