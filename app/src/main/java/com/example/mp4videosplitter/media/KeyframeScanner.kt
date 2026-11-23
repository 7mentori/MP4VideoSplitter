package com.example.mp4videosplitter.media

import android.media.MediaExtractor
import android.net.Uri
import android.content.Context
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * Scans selected audio/video tracks without buffering sample payloads.
 * MediaExtractor exposes presentation timestamps, not a separate decode timestamp.
 * A decreasing timestamp in decode/sample order cannot be represented safely by the
 * MediaMuxer writeSampleData API, so this scanner rejects such sources (commonly B-frame
 * streams) before any output file is created.
 */
class KeyframeScanner {
    suspend fun scan(
        context: Context,
        uri: Uri,
        videoTrackIndex: Int,
        audioTrackIndices: List<Int>
    ): List<Long> {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, uri, null)
            val selectedTracks = listOf(videoTrackIndex) + audioTrackIndices
            selectedTracks.distinct().forEach(extractor::selectTrack)

            val keyframes = ArrayList<Long>()
            val lastPresentationTimeByTrack = HashMap<Int, Long>()

            // MediaExtractor is positioned on its current first sample after the data
            // source/tracks have been selected. Process that sample BEFORE calling
            // advance(); using `while (extractor.advance())` here would silently skip
            // the first sample, which is commonly the video's 0-us sync sample.
            while (extractor.sampleTrackIndex >= 0) {
                currentCoroutineContext().ensureActive()
                val track = extractor.sampleTrackIndex
                val timeUs = extractor.sampleTime
                if (timeUs >= 0L) {
                    val previous = lastPresentationTimeByTrack.put(track, timeUs)
                    if (previous != null && timeUs < previous) {
                        throw NonMonotonicPresentationTimestampException(track, previous, timeUs)
                    }
                    if (track == videoTrackIndex &&
                        extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0
                    ) {
                        keyframes.add(timeUs)
                    }
                }
                if (!extractor.advance()) break
            }
            return keyframes.distinct().sorted()
        } finally {
            extractor.release()
        }
    }
}

class NonMonotonicPresentationTimestampException(
    val trackIndex: Int,
    val previousTimeUs: Long,
    val currentTimeUs: Long
) : Exception(
    "Track $trackIndex presentation timestamp decreases from $previousTimeUs to $currentTimeUs microseconds."
)
