package com.example.mp4videosplitter.util

object FileNameHelper {
    fun segmentName(sourceDisplayName: String, segmentNumber: Int, duplicateNumber: Int? = null): String {
        val cleanName = sourceDisplayName.substringAfterLast('/').ifBlank { "Video.mp4" }
        val base = cleanName.substringBeforeLast('.', cleanName).ifBlank { "Video" }
        val segmentBase = "${base}_${segmentNumber.toString().padStart(3, '0')}"
        val collisionSuffix = duplicateNumber?.takeIf { it >= 2 }?.let { "_$it" }.orEmpty()
        return "$segmentBase$collisionSuffix.mp4"
    }

    fun baseName(sourceDisplayName: String): String =
        sourceDisplayName.substringBeforeLast('.', sourceDisplayName).ifBlank { "Video" }
}
