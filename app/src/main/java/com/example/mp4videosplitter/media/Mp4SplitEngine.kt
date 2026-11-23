package com.example.mp4videosplitter.media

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
                throw Mp4SplitException("建立第 ${segment.index} 段輸出檔案失敗：${e.message}", completedNames.size, e)
            }

            try {
                onProgress(
                    SplitProgress(
                        completedSegments = completedNames.size,
                        totalSegments = plan.segments.size,
                        currentSegmentName = pending.displayName,
                        fraction = completedNames.size.toFloat() / plan.segments.size,
                        message = "正在切割"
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
                        message = "已完成 ${completedNames.size} / ${plan.segments.size} 段"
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
                    "第 ${segment.index} 段輸出或驗證失敗：${e.message ?: "未知錯誤"}",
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
                throw IllegalStateException("來源影片軌道已無法讀取。")
            }

            val videoFormat = extractor.getTrackFormat(info.videoTrackIndex)
            val currentMime = videoFormat.getString(MediaFormat.KEY_MIME)
            if (currentMime != info.videoMime) {
                throw IllegalStateException("來源影片格式在分析後發生變化。")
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
                    throw IllegalStateException("來源音訊軌道已無法讀取。")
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
                    throw IllegalStateException("不支援的音訊格式：$mime")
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
                        throw IllegalStateException("來源包含加密 Sample，無法使用一般 MP4 串流複製。")
                    }
                    if (flags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME != 0) {
                        throw IllegalStateException("來源包含非完整影格 Sample，無法保證分割後可獨立解碼。")
                    }
                    val sampleSizeLong = extractor.sampleSize
                    if (sampleSizeLong <= 0L) {
                        throw IllegalStateException("遇到無效的影音 Sample。")
                    }
                    if (sampleSizeLong > MAX_SAMPLE_BYTES) {
                        throw IllegalStateException("單一影音 Sample 過大，為避免記憶體不足已停止。")
                    }
                    val required = sampleSizeLong.toInt()
                    if (buffer.capacity() < required) buffer = ByteBuffer.allocateDirect(required)
                    buffer.clear()
                    val actualSize = extractor.readSampleData(buffer, 0)
                    if (actualSize <= 0) throw IllegalStateException("讀取影音 Sample 失敗。")
                    buffer.position(0)
                    buffer.limit(actualSize)

                    if (sourceTrack == info.videoTrackIndex && !firstVideoSampleWritten) {
                        if (flags and MediaExtractor.SAMPLE_FLAG_SYNC == 0) {
                            throw IllegalStateException("片段開頭不是 Sync Sample，無法保證獨立解碼。")
                        }
                        firstVideoSampleWritten = true
                    }

                    val previousPts = lastWrittenPtsByTrack[sourceTrack]
                    if (previousPts != null && sampleTimeUs < previousPts) {
                        throw IllegalStateException(
                            "來源軌道時間戳非遞增，MediaMuxer 無法安全複製（可能是 B-frame）。"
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
                            message = "正在切割"
                        )
                    )
                }

                if (!extractor.advance()) break
            }

            if (!firstVideoSampleWritten) throw IllegalStateException("片段沒有可輸出的影片 Sample。")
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
                throw IllegalStateException("MediaMuxer 無法正確完成 MP4 封裝：${e.message}", e)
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
                ?: throw IllegalStateException("無法重新開啟輸出檔案。")
            descriptor.use {
                if (it.statSize <= 0L) throw IllegalStateException("輸出檔案大小為 0。")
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
            val videoFormat = outputVideoFormat ?: throw IllegalStateException("輸出檔案沒有影片軌道。")
            if (videoFormat.getString(MediaFormat.KEY_MIME) != source.videoMime) {
                throw IllegalStateException("輸出影片編碼與來源不一致。")
            }
            if (videoFormat.getInteger(MediaFormat.KEY_WIDTH) != source.width ||
                videoFormat.getInteger(MediaFormat.KEY_HEIGHT) != source.height
            ) {
                throw IllegalStateException("輸出影片解析度與來源不一致。")
            }
            if (source.hasAudio && audioIndices.size != source.audioTrackIndices.size) {
                throw IllegalStateException("輸出音訊軌道數量與來源不一致。")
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
                            throw IllegalStateException("輸出影片第一個 Sample 的時間戳無效。")
                        }
                        if (extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC == 0) {
                            throw IllegalStateException("輸出影片第一個 Sample 不是 Sync Sample。")
                        }
                        isFirstVideoSample = false
                    }
                    videoSampleCount++
                }
                if (!extractor.advance()) break
            }
            if (videoSampleCount <= 0) throw IllegalStateException("輸出影片沒有可播放的影像資料。")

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
                    if (audioSamples <= 0) throw IllegalStateException("來源有音訊，但輸出檔案沒有有效音訊 Sample。")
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
            if (actualDurationUs <= 0L) throw IllegalStateException("無法驗證輸出影片時長。")

            val expected = segment.durationUs
            val tolerance = max(1_500_000L, expected / 10L)
            if (kotlin.math.abs(actualDurationUs - expected) > tolerance) {
                throw IllegalStateException(
                    "輸出時長與預期差異過大（預期 ${expected / 1_000_000.0}s，輸出 ${actualDurationUs / 1_000_000.0}s）。"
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
