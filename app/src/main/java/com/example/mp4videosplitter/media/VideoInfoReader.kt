package com.example.mp4videosplitter.media

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import java.util.Locale
import com.example.mp4videosplitter.model.VideoInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VideoInfoReader(
    private val keyframeScanner: KeyframeScanner = KeyframeScanner()
) {
    suspend fun read(context: Context, uri: Uri): VideoInfo = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val displayName = queryDisplayName(context, uri)
        val sourceSize = querySize(context, uri)
        val declaredMime = try { resolver.getType(uri)?.lowercase(Locale.ROOT) } catch (_: SecurityException) {
            throw VideoFormatException("無法讀取所選影片的 URI 權限，請重新選取檔案。")
        }
        val mp4ByName = displayName.endsWith(".mp4", ignoreCase = true)
        val isMp4 = when (declaredMime) {
            "video/mp4" -> true
            null, "application/octet-stream" -> mp4ByName
            else -> false
        }
        if (!isMp4) {
            throw VideoFormatException("所選檔案不是 MP4 影片（目前類型：${declaredMime ?: "未知"}）。請重新選擇 MP4。")
        }

        val extractor = MediaExtractor()
        val retriever = MediaMetadataRetriever()
        try {
            extractor.setDataSource(context, uri, null)
            val videoTracks = mutableListOf<Pair<Int, MediaFormat>>()
            val audioTracks = mutableListOf<Pair<Int, MediaFormat>>()

            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                when {
                    mime.startsWith("video/") -> videoTracks += index to format
                    mime.startsWith("audio/") -> audioTracks += index to format
                }
            }

            if (videoTracks.isEmpty()) throw VideoFormatException("來源檔案沒有可用的影片軌道。")
            if (videoTracks.size != 1) throw VideoFormatException("目前不支援含有多個影片軌道的 MP4。")

            val (videoIndex, videoFormat) = videoTracks.single()
            val videoMime = videoFormat.getString(MediaFormat.KEY_MIME).orEmpty()
            if (videoMime !in setOf("video/avc", "video/hevc")) {
                throw VideoFormatException("目前僅支援 H.264（AVC）及 H.265（HEVC）影片。來源格式：$videoMime")
            }
            if (!videoFormat.containsKey("csd-0") || videoFormat.getByteBuffer("csd-0") == null) {
                throw VideoFormatException("影片缺少必要的 Codec Specific Data（SPS/PPS 或 VPS/SPS/PPS），無法安全封裝。")
            }

            audioTracks.forEach { (_, format) ->
                val audioMime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (audioMime != "audio/mp4a-latm") {
                    throw VideoFormatException("目前僅支援 AAC 音訊。來源音訊格式：$audioMime")
                }
                if (!format.containsKey("csd-0") || format.getByteBuffer("csd-0") == null) {
                    throw VideoFormatException("AAC 音訊軌道缺少必要的 Codec Specific Data。")
                }
            }

            val width = videoFormat.intOrNull(MediaFormat.KEY_WIDTH) ?: 0
            val height = videoFormat.intOrNull(MediaFormat.KEY_HEIGHT) ?: 0
            if (width <= 0 || height <= 0) throw VideoFormatException("無法取得有效的影片解析度。")

            val formatDuration = videoFormat.longOrNull(MediaFormat.KEY_DURATION) ?: 0L
            val metadataDuration: Long
            val rotation: Int
            try {
                retriever.setDataSource(context, uri)
                metadataDuration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.times(1_000L) ?: 0L
                rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                    ?.toIntOrNull()?.let { ((it % 360) + 360) % 360 } ?: 0
            } catch (_: RuntimeException) {
                throw VideoFormatException("無法讀取 MP4 中繼資料，檔案可能損壞或不受支援。")
            }

            val durationUs = maxOf(formatDuration, metadataDuration)
            if (durationUs <= 0L) throw VideoFormatException("無法取得影片總時長。")

            val frameRate = videoFormat.intOrNull(MediaFormat.KEY_FRAME_RATE)?.toFloat()
                ?: videoFormat.getFloatOrNull(MediaFormat.KEY_FRAME_RATE)

            val keyframes = try {
                keyframeScanner.scan(context, uri, videoIndex, audioTracks.map { it.first })
            } catch (e: NonMonotonicPresentationTimestampException) {
                throw VideoFormatException(
                    "來源影片偵測到非遞增的 Sample 時間戳（可能包含 B-frame）。" +
                        "Android MediaExtractor／MediaMuxer 無法透過此串流複製流程可靠保留獨立 DTS/PTS，" +
                        "為避免輸出損壞影片，已停止處理。請改用能保留原始 DTS/CTS 的 MP4 remux 工具。",
                    e
                )
            }
            if (keyframes.isEmpty()) throw VideoFormatException("找不到影片關鍵影格。")

            VideoInfo(
                uri = uri,
                displayName = displayName,
                durationUs = durationUs,
                width = width,
                height = height,
                videoMime = videoMime,
                frameRate = frameRate,
                rotationDegrees = rotation,
                videoTrackIndex = videoIndex,
                audioTrackIndices = audioTracks.map { it.first },
                audioMimeTypes = audioTracks.map { it.second.getString(MediaFormat.KEY_MIME).orEmpty() },
                keyframeTimesUs = keyframes,
                sourceSizeBytes = sourceSize
            )
        } catch (e: VideoFormatException) {
            throw e
        } catch (e: SecurityException) {
            throw VideoFormatException("無法讀取所選影片的存取權限，請重新選取檔案。", e)
        } catch (e: Exception) {
            throw VideoFormatException("讀取影片失敗：${e.message ?: "未知錯誤"}", e)
        } finally {
            try { retriever.release() } catch (_: Exception) { }
            extractor.release()
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }?.takeIf { it.isNotBlank() } ?: "Video.mp4"
        } catch (_: Exception) {
            "Video.mp4"
        }
    }

    private fun querySize(context: Context, uri: Uri): Long? = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
            }
    } catch (_: Exception) {
        null
    }

    private fun MediaFormat.intOrNull(key: String): Int? =
        try { if (containsKey(key)) getInteger(key) else null } catch (_: Exception) { null }

    private fun MediaFormat.longOrNull(key: String): Long? =
        try { if (containsKey(key)) getLong(key) else null } catch (_: Exception) { null }

    private fun MediaFormat.getFloatOrNull(key: String): Float? =
        try { if (containsKey(key)) getFloat(key) else null } catch (_: Exception) { null }
}

class VideoFormatException(message: String, cause: Throwable? = null) : Exception(message, cause)
