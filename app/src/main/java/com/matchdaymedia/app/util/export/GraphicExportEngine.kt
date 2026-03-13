package com.matchdaymedia.app.util.export

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class GraphicExportEngine @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun exportPng(
        rootTreeUri: Uri,
        matchFolderName: String,
        filename: String,
        bitmap: Bitmap,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val root = DocumentFile.fromTreeUri(context, rootTreeUri)
                ?: error("Invalid export folder.")

            val matchFolder = root.findFile(matchFolderName)
                ?: root.createDirectory(matchFolderName)
                ?: error("Could not create match folder.")

            val existing = matchFolder.findFile(filename)
            existing?.delete()

            val target = matchFolder.createFile("image/png", filename)
                ?: error("Could not create output file.")
            context.contentResolver.openOutputStream(target.uri)?.use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    "Bitmap compression failed."
                }
            } ?: error("Could not open output stream.")
            target.uri
        }
    }
}

