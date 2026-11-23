package com.example.mp4videosplitter.data

/** MIME configuration for the single-document Android system picker. */
object VideoPicker {
    const val MP4_MIME_TYPE = "video/mp4"
    fun acceptedMimeTypes(): Array<String> = arrayOf(MP4_MIME_TYPE)
}
