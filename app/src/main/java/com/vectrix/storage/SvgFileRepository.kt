package com.vectrix.storage

import android.content.ContentResolver
import android.net.Uri

class SvgFileRepository(private val contentResolver: ContentResolver) {
    fun readText(uri: Uri): Result<String> = runCatching {
        contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Unable to open SVG file.")
    }

    fun writeText(uri: Uri, text: String): Result<Unit> = runCatching {
        contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use { it.write(text) }
            ?: error("Unable to write SVG file.")
    }
}
