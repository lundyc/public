package com.matchdaymedia.app.util.pdf

import android.content.Context
import android.net.Uri
import com.matchdaymedia.app.domain.model.ParsedTeamSheet
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class PdfBoxCometPdfParser @Inject constructor(
    @ApplicationContext private val context: Context,
) : CometPdfParser {
    override suspend fun parse(uri: Uri): Result<ParsedTeamSheet> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                PDDocument.load(stream.readBytes()).use { doc ->
                    val text = PDFTextStripper().getText(doc)
                    parseText(text)
                }
            } ?: ParsedTeamSheet(
                starters = emptyList(),
                substitutes = emptyList(),
                warnings = listOf("Could not open PDF input stream."),
            )
        }
    }

    override fun parseText(rawText: String): ParsedTeamSheet {
        val lines = rawText
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toList()

        val starters = mutableListOf<String>()
        val subs = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        val normalized = lines.map { it.lowercase() }
        val startIndex = normalized.indexOfFirst { it.contains("starting xi") || it.contains("starting 11") }
        val subIndex = normalized.indexOfFirst { it.contains("substitutes") || it.contains("subs") }

        if (startIndex >= 0 && subIndex > startIndex) {
            starters += extractNames(lines.subList(startIndex + 1, subIndex)).take(11)
            subs += extractNames(lines.subList(subIndex + 1, lines.size)).take(12)
        } else {
            warnings += "Structured sections not found. Applied heuristic name extraction."
            val allNames = extractNames(lines)
            starters += allNames.take(11)
            subs += allNames.drop(11).take(12)
        }

        if (starters.isEmpty()) {
            warnings += "No clear starting XI detected. Please confirm manually."
        }
        if (subs.isEmpty()) {
            warnings += "No substitutes detected. Please complete manually if required."
        }

        return ParsedTeamSheet(
            starters = starters.distinct(),
            substitutes = subs.distinct().filterNot { it in starters },
            warnings = warnings,
        )
    }

    private fun extractNames(lines: List<String>): List<String> {
        return lines.mapNotNull { line ->
            val cleaned = line
                .replace(Regex("^\\d+[\\.)-]\\s*"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (looksLikeName(cleaned)) cleaned else null
        }
    }

    private fun looksLikeName(value: String): Boolean {
        if (value.length !in 4..40) return false
        if (value.any { it.isDigit() }) return false
        if (value.contains(":")) return false
        val words = value.split(" ")
        return words.size in 2..3 && words.all { token ->
            token.length >= 2 && token.first().isLetter()
        }
    }
}

