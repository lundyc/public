package com.matchdaymedia.app.util.pdf

import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PdfParserFallbackHandlingTest {
    private val parser = PdfBoxCometPdfParser(
        context = ApplicationProvider.getApplicationContext(),
    )

    @Test
    fun `fallback extraction returns likely names and warning when headings missing`() {
        val text = """
            COMET Match Sheet
            St Peter's FC
            1 Sam O'Neill
            2 Mikey Hart
            3 Jamie Porter
            4 Craig Fulton
            5 Dylan Reilly
            6 Scott Allen
            7 Fraser Muir
            8 Lewis Kerr
            9 Callum Sawyers
            10 Ryan McBride
            11 Ewan Boyd
            12 Connor Reid
            14 Gregor Shaw
        """.trimIndent()

        val result = parser.parseText(text)

        assertThat(result.starters).isNotEmpty()
        assertThat(result.warnings).isNotEmpty()
    }
}

