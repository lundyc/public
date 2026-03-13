package com.matchdaymedia.app.util.export

import com.google.common.truth.Truth.assertThat
import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.GraphicType
import org.junit.Test

class SafeFilenameGeneratorTest {
    @Test
    fun `match folder name is sanitized and structured`() {
        val value = SafeFilenameGenerator.matchFolderName(
            date = "2026-03-14",
            homeTeam = "St Peter's",
            awayTeam = "Saltcoats Victoria",
        )
        assertThat(value).isEqualTo("2026_03_14_st_peter_s_vs_saltcoats_victoria")
    }

    @Test
    fun `graphic filename contains type aspect and hint`() {
        val value = SafeFilenameGenerator.graphicFileName(
            type = GraphicType.GOAL,
            aspect = AspectRatioType.SQUARE,
            hint = "12 sawyers",
        )
        assertThat(value).isEqualTo("goal_12_sawyers_square.png")
    }
}

