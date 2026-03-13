package com.matchdaymedia.app.util.pdf

import android.net.Uri
import com.matchdaymedia.app.domain.model.ParsedTeamSheet

interface CometPdfParser {
    suspend fun parse(uri: Uri): Result<ParsedTeamSheet>
    fun parseText(rawText: String): ParsedTeamSheet
}

