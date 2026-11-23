package com.example.mp4videosplitter.model

import android.net.Uri

/** Metadata captured from the selected MP4 and its real MediaExtractor tracks. */
data class VideoInfo(
    val uri: Uri,
    val displayName: String,
    val durationUs: Long,
    val width: Int,
    val height: Int,
    val videoMime: String,
    val frameRate: Float?,
    val rotationDegrees: Int,
    val videoTrackIndex: Int,
    val audioTrackIndices: List<Int>,
    val audioMimeTypes: List<String>,
    val keyframeTimesUs: List<Long>,
    val sourceSizeBytes: Long? = null
) {
    val hasAudio: Boolean get() = audioTrackIndices.isNotEmpty()
}
