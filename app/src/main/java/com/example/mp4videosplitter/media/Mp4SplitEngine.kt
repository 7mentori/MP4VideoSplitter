package com.example.mp4videosplitter.media

import com.example.mp4videosplitter.R
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import com.example.mp4videosplitter.data.MediaStoreExporter
import com.example.mp4videosplitter.data.PendingMediaOutput
import com.example.mp4videosplitter.model.SegmentPlan
import com.example.mp4videosplitter.model.SplitPlan
import com.example.mp4videosplitter.model.SplitProgress
import com.example.mp4videosplitter.model.VideoInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import kotlin.math.max

class Mp4SplitEngine(context: Context) {
    private val appContext = context.applicationContext
    private val exporter = MediaStoreExporter(appContext)

    suspend fun split(
        info: VideoInfo,
        plan: SplitPlan,
        onProgress: (SplitProgress) -> Unit
    ): SplitResult = withContext(Dispatchers.IO) {
        val completedNames = mutableListOf<String>()
        for (segment in plan.segments) {
            currentCoroutineContext().ensureActive()
            val pending = try {
                exporter.createPending(info.displayName, segment.index)
            } catch (e: Exception) {
                throw Mp4SplitException(appContext.getString(R.string.create_clip, segment.index, e.message), completedNames.size, e)
            }

            try {
                onProgress(
                    SplitProgress(
                        completedSegments = completedNames.size,
                        totalSegments = plan.segments.size,
                        currentSegmentName = pending.displayName,
                        fraction = completedNames.size.toFloat() / plan.segments.size,
                        message = appContext.getString(R.string.splitting)
                    )
                )

                writeSegment(info, segment, plan, pending, completedNames.size, onProgress)
                pending.close()
                verifyOutput(pending.uri, info, segment)
                exporter.publish(pending.uri)
                completedNames += pending.displayName

                onProgress(
                    SplitProgress(
                        completedSegments = completedNames.size,
                        totalSegments = plan.segments.size,
                        currentSegmentName = pending.displayName,
                        fraction = completedNames.size.toFloat() / plan.segments.size,
                        message = appContext.getString(R.string.clips_done, completedNames.size, plan.segments.size)
                    )
                )
            } catch (cancel: CancellationException) {
                safeClose(pending)
                exporter.delete(pending.uri)
                throw cancel
            } catch (e: Exception) {
                safeClose(pending)
                exporter.delete(pending.uri)
                throw Mp4SplitException(
                    appContext.getString(R.string.verify_clip, segment.index, e.message ?: appContext.getString(R.string.unknown)),
                    completedNames.size,
                    e
                )
            }
        }
        SplitResult(completedNames)
    }

    private suspend fun writeSegment(
        info: VideoInfo,
        segment: SegmentPlan,
        plan: SplitPlan,
        pending: PendingMediaOutput,
        completedBefore: Int,
        onProgress: (SplitProgress) -> Unit
    ) {
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var firstVideoSampleWritten = false
        var lastReportedFraction = 0f
        try {
            extractor.setDataSource(appContext, info.uri, null)
            if (info.videoTrackIndex !in 0 until extractor.trackCount) {
                throw IllegalStateException(appContext.getString(R.string.video_unreadable))
            }

            val videoFormat = extractor.getTrackFormat(info.videoTrackIndex)
            val currentMime = videoFormat.getString(MediaFormat.KEY_MIME)
            if (currentMime != info.videoMime) {
                throw IllegalStateException(appContext.getString(R.string.format_changed))
            }

            // Seek from the preceding video sync sample for later segments. This gives
            // the extractor a chance to encounter audio packets close to the boundary
            // even when their MP4 interleave position precedes the boundary video frame.
            extractor.selectTrack(info.videoTrackIndex)
            val seekAnchor = info.keyframeTimesUs.lastOrNull { it < segment.startUs }
            if (segment.startUs > 0L && seekAnchor != null) {
                extractor.seekTo(seekAnchor, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            }
            info.audioTrackIndices.forEach { track ->
                if (track !in 0 until extractor.trackCount) {
                    throw IllegalStateException(appContext.getString(R.string.audio_unreadable))
                }
                extractor.selectTrack(track)
            }

            muxer = MediaMuxer(pending.descriptor.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            if (info.rotationDegrees in setOf(90, 180, 270)) {
                muxer.setOrientationHint(info.rotationDegrees)
            }

            val outputTrackBySource = LinkedHashMap<Int, Int>()
            outputTrackBySource[info.videoTrackIndex] = muxer.addTrack(videoFormat)
            info.audioTrackIndices.forEach { sourceTrack ->
                val format = extractor.getTrackFormat(sourceTrack)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime != "audio/mp4a-latm") {
                    throw IllegalStateException(appContext.getString(R.string.unsupported_audio, mime))
                }
                outputTrackBySource[sourceTrack] = muxer.addTrack(format)
            }
            muxer.start()
            muxerStarted = true

            val audioTracksPastEnd = mutableSetOf<Int>()
            val lastWrittenPtsByTrack = HashMap<Int, Long>()
            var sawEndVideoSync = false
            var buffer = ByteBuffer.allocateDirect(512 * 1024)

            while (true) {
                currentCoroutineContext().ensureActive()
                val sourceTrack = extractor.sampleTrackIndex
                if (sourceTrack < 0) break

                val sampleTimeUs = extractor.sampleTime
                val flags = extractor.sampleFlags

                if (sourceTrack == info.videoTrackIndex &&
                    sampleTimeUs >= segment.endUs &&
                    flags and MediaExtractor.SAMPLE_FLAG_SYNC != 0
                ) {
                    sawEndVideoSync = true
                }
                if (sourceTrack in info.audioTrackIndices && sampleTimeUs >= segment.endUs) {
                    audioTracksPastEnd += sourceTrack
                }

                // Video samples are encountered in decode order. Stop only after the
                // next boundary sync sample AND every audio track has advanced past the
                // boundary, so reordered video and interleaved AAC packets are not lost.
                if (sawEndVideoSync && audioTracksPastEnd.containsAll(info.audioTrackIndices)) {
                    break
                }

                val isSelectedOutputTrack = sourceTrack in outputTrackBySource
                if (isSelectedOutputTrack && sampleTimeUs >= segment.startUs && sampleTimeUs < segment.endUs) {
                    if (flags and MediaExtractor.SAMPLE_FLAG_ENCRYPTED != 0) {
                        throw IllegalStateException(appContext.getString(R.string.encrypted))
                    }
                    if (flags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME != 0) {
                        throw IllegalStateException(appContext.getString(R.string.partial))
                    }
                    val sampleSizeLong = extractor.sampleSize
                    if (sampleSizeLong <= 0L) {
                        throw IllegalStateException(appContext.getString(R.string.invalid_sample))
                    }
                    if (sampleSizeLong > MAX_SAMPLE_BYTES) {
                        throw IllegalStateException(appContext.getString(R.string.large_sample))
                    }
                    val required = sampleSizeLong.toInt()
                    if (buffer.capacity() < required) buffer = ByteBuffer.allocateDirect(required)
                    buffer.clear()
                    val actualSize = extractor.readSampleData(buffer, 0)
                    if (actualSize <= 0) throw IllegalStateException(appContext.getString(R.string.read_sample))
                    buffer.position(0)
                    buffer.limit(actualSize)

                    if (sourceTrack == info.videoTrackIndex && !firstVideoSampleWritten) {
                        if (flags and MediaExtractor.SAMPLE_FLAG_SYNC == 0) {
                            throw IllegalStateException(appContext.getString(R.string.not_sync))
                        }
                        firstVideoSampleWritten = true
                    }

                    val previousPts = lastWrittenPtsByTrack[sourceTrack]
                    if (previousPts != null && sampleTimeUs < previousPts) {
                        throw IllegalStateException(
                            appContext.getString(R.string.timestamp_order)
                        )
                    }
                    lastWrittenPtsByTrack[sourceTrack] = sampleTimeUs
                    val outputInfo = MediaCodec.BufferInfo().apply {
                        set(0, actualSize, sampleTimeUs - segment.startUs, flags)
                    }
                    muxer.writeSampleData(outputTrackBySource.getValue(sourceTrack), buffer, outputInfo)
                }

                val localFraction = ((sampleTimeUs - segment.startUs).toDouble() /
                    segment.durationUs.coerceAtLeast(1L).toDouble()).toFloat().coerceIn(0f, 1f)
                val monotonicFraction = max(lastReportedFraction, localFraction)
                if (monotonicFraction - lastReportedFraction >= 0.005f) {
                    lastReportedFraction = monotonicFraction
                    val fraction = (completedBefore + monotonicFraction) / plan.segments.size
                    onProgress(
                        SplitProgress(
                            completedSegments = completedBefore,
                            totalSegments = plan.segments.size,
                            currentSegmentName = pending.displayName,
                            fraction = fraction,
                            message = appContext.getString(R.string.splitting)
                        )
                    )
                }

                if (!extractor.advance()) break
            }

            if (!firstVideoSampleWritten) throw IllegalStateException(appContext.getString(R.string.empty_clip))
            if (info.audioTrackIndices.isNotEmpty() && audioTracksPastEnd.isEmpty() && segment.endUs < info.durationUs) {
                // The scan may still be valid for sparse/oddly interleaved streams, but
                // it did not observe any audio sample at the right side of the boundary.
                // Continue-to-EOS is preferable to silently assuming the track ended.
                while (extractor.sampleTrackIndex >= 0) {
                    currentCoroutineContext().ensureActive()
                    val track = extractor.sampleTrackIndex
                    val time = extractor.sampleTime
                    if (track in info.audioTrackIndices && time >= segment.endUs) audioTracksPastEnd += track
                    if (!extractor.advance()) break
                }
            }

            try {
                muxer.stop()
                muxerStarted = false
            } catch (e: Exception) {
                throw IllegalStateException(appContext.getString(R.string.mux_error, e.message), e)
            }
        } finally {
            if (muxer != null) {
                if (muxerStarted) {
                    try { muxer.stop() } catch (_: Exception) { }
                }
                try { muxer.release() } catch (_: Exception) { }
            }
            extractor.release()
        }
    }

    private fun verifyOutput(uri: Uri, source: VideoInfo, segment: SegmentPlan) {
        val extractor = MediaExtractor()
        val retriever = MediaMetadataRetriever()
        try {
            val descriptor = appContext.contentResolver.openFileDescriptor(uri, "r")
                ?: throw IllegalStateException(appContext.getString(R.string.reopen))
            descriptor.use {
                if (it.statSize <= 0L) throw IllegalStateException(appContext.getString(R.string.empty_file))
            }
            extractor.setDataSource(appContext, uri, null)
            var videoIndex = -1
            val audioIndices = mutableListOf<Int>()
            var outputVideoFormat: MediaFormat? = null
            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("video/") && videoIndex == -1) {
                    videoIndex = index
                    outputVideoFormat = format
                } else if (mime.startsWith("audio/")) {
                    audioIndices += index
                }
            }
            val videoFormat = outputVideoFormat ?: throw IllegalStateException(appContext.getString(R.string.missing_track))
            if (videoFormat.getString(MediaFormat.KEY_MIME) != source.videoMime) {
                throw IllegalStateException(appContext.getString(R.string.codec_mismatch))
            }
            if (videoFormat.getInteger(MediaFormat.KEY_WIDTH) != source.width ||
                videoFormat.getInteger(MediaFormat.KEY_HEIGHT) != source.height
            ) {
                throw IllegalStateException(appContext.getString(R.string.size_mismatch))
            }
            if (source.hasAudio && audioIndices.size != source.audioTrackIndices.size) {
                throw IllegalStateException(appContext.getString(R.string.audio_mismatch))
            }

            extractor.selectTrack(videoIndex)
            var videoSampleCount = 0
            var isFirstVideoSample = true
            // Validate the current first sample before advancing. Calling advance()
            // before inspecting it would skip the first encoded video sample and could
            // falsely report that a valid output does not begin with a sync sample.
            while (extractor.sampleTrackIndex >= 0) {
                if (extractor.sampleSize > 0L) {
                    if (isFirstVideoSample) {
                        if (extractor.sampleTime < 0L) {
                            throw IllegalStateException(appContext.getString(R.string.first_timestamp))
                        }
                        if (extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC == 0) {
                            throw IllegalStateException(appContext.getString(R.string.first_sync))
                        }
                        isFirstVideoSample = false
                    }
                    videoSampleCount++
                }
                if (!extractor.advance()) break
            }
            if (videoSampleCount <= 0) throw IllegalStateException(appContext.getString(R.string.no_frames))

            if (source.hasAudio) {
                val audioVerifier = MediaExtractor()
                try {
                    audioVerifier.setDataSource(appContext, uri, null)
                    audioIndices.forEach { audioVerifier.selectTrack(it) }
                    var audioSamples = 0
                    // Count the first AAC packet too; it is a valid sample and must not
                    // be skipped by an initial advance().
                    while (audioVerifier.sampleTrackIndex >= 0) {
                        if (audioVerifier.sampleTrackIndex in audioIndices && audioVerifier.sampleSize > 0L) {
                            audioSamples++
                        }
                        if (!audioVerifier.advance()) break
                    }
                    if (audioSamples <= 0) throw IllegalStateException(appContext.getString(R.string.no_samples))
                } finally {
                    audioVerifier.release()
                }
            }

            val trackDurationUs = try {
                if (videoFormat.containsKey(MediaFormat.KEY_DURATION)) videoFormat.getLong(MediaFormat.KEY_DURATION) else 0L
            } catch (_: Exception) { 0L }
            val metadataDurationUs = try {
                retriever.setDataSource(appContext, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.times(1_000L) ?: 0L
            } catch (_: Exception) { 0L }
            val actualDurationUs = max(trackDurationUs, metadataDurationUs)
            if (actualDurationUs <= 0L) throw IllegalStateException(appContext.getString(R.string.verify_duration))

            val expected = segment.durationUs
            val tolerance = max(1_500_000L, expected / 10L)
            if (kotlin.math.abs(actualDurationUs - expected) > tolerance) {
                throw IllegalStateException(
                    appContext.getString(R.string.duration_mismatch, expected / 1_000_000.0, actualDurationUs / 1_000_000.0)
                )
            }
        } finally {
            try { retriever.release() } catch (_: Exception) { }
            extractor.release()
        }
    }

    private fun safeClose(pending: PendingMediaOutput) {
        try { pending.close() } catch (_: Exception) { }
    }

    companion object {
        private const val MAX_SAMPLE_BYTES = 64L * 1024L * 1024L
    }
}

data class SplitResult(val outputNames: List<String>) {
    val successCount: Int get() = outputNames.size
}

class Mp4SplitException(
    message: String,
    val completedCount: Int,
    cause: Throwable? = null
) : Exception(message, cause)
