package com.example.mp4videosplitter.media

import com.example.mp4videosplitter.model.PlanResult
import com.example.mp4videosplitter.model.SegmentPlan
import com.example.mp4videosplitter.model.SplitMode
import com.example.mp4videosplitter.model.SplitPlan
import com.example.mp4videosplitter.model.SplitSettings
import com.example.mp4videosplitter.model.VideoInfo

object SplitPlanCalculator {
    private const val MIN_SEGMENT_US = 1_000L
    private const val ABSOLUTE_ALIGNMENT_TOLERANCE_US = 1_500_000L

    fun calculate(info: VideoInfo, settings: SplitSettings): PlanResult =
        calculate(info.durationUs, info.keyframeTimesUs, settings)

    /** Pure planning entry point, also used by JVM unit tests without Android media classes. */
    fun calculate(durationUs: Long, keyframeTimesUs: List<Long>, settings: SplitSettings): PlanResult {
        val duration = durationUs
        if (duration <= 0L) return PlanResult.Failure("無法取得有效的影片總時長。")

        val keyframes = keyframeTimesUs.asSequence()
            .filter { it >= 0L && it < duration }
            .distinct()
            .sorted()
            .toList()

        if (keyframes.isEmpty()) {
            return PlanResult.Failure("找不到可用的影片關鍵影格，無法安全切割。")
        }

        // A stream-copy output must begin with a sync sample. A non-zero first keyframe
        // would leave the opening portion without a decodable entry point.
        if (keyframes.first() > 100_000L) {
            return PlanResult.Failure("來源影片開頭沒有足夠接近 0 秒的關鍵影格，為避免輸出黑畫面，已停止切割。")
        }

        val idealBoundaries = when (settings.mode) {
            SplitMode.EQUAL_PARTS -> {
                val count = settings.segmentCount.coerceIn(2, 10)
                (1 until count).map { i -> roundRatio(duration, i, count) }
            }
            SplitMode.FIXED_INTERVAL -> {
                val intervalUs = settings.intervalSeconds.coerceAtLeast(1).toLong() * 1_000_000L
                if (intervalUs >= duration) emptyList()
                else buildList {
                    var boundary = intervalUs
                    while (boundary < duration) {
                        add(boundary)
                        if (Long.MAX_VALUE - boundary < intervalUs) break
                        boundary += intervalUs
                    }
                }
            }
        }

        if (idealBoundaries.isEmpty()) {
            return PlanResult.Success(
                SplitPlan(
                    segments = listOf(SegmentPlan(1, 0L, duration)),
                    idealBoundaryTimesUs = emptyList(),
                    alignedBoundaryTimesUs = emptyList()
                )
            )
        }

        val aligned = idealBoundaries.map { ideal -> nearestKeyframe(keyframes, ideal) }
        val ordered = aligned.distinct().sorted()
        if (ordered.size != idealBoundaries.size) {
            return PlanResult.Failure("來源影片的關鍵影格太稀疏，無法產生指定數量的獨立片段。請減少段數或調整每段時長。")
        }

        val idealGap = when (settings.mode) {
            SplitMode.EQUAL_PARTS -> duration / settings.segmentCount.coerceIn(2, 10)
            SplitMode.FIXED_INTERVAL -> settings.intervalSeconds.coerceAtLeast(1).toLong() * 1_000_000L
        }
        val allowedDeviation = maxOf(ABSOLUTE_ALIGNMENT_TOLERANCE_US, idealGap / 4L)
        val tooFar = idealBoundaries.zip(aligned).firstOrNull { (ideal, actual) ->
            kotlin.math.abs(ideal - actual) > allowedDeviation
        }
        if (tooFar != null) {
            return PlanResult.Failure(
                "來源影片的關鍵影格間隔過長，無法在合理誤差內對齊切割點。" +
                    "請改用較少段數或較長的每段時長。"
            )
        }

        val allBoundaries = listOf(0L) + ordered + duration
        if (allBoundaries.zipWithNext().any { (a, b) -> b - a < MIN_SEGMENT_US }) {
            return PlanResult.Failure("對齊關鍵影格後會產生過短或重疊的片段，已停止切割。")
        }

        val segments = allBoundaries.zipWithNext().mapIndexed { index, pair ->
            SegmentPlan(index + 1, pair.first, pair.second)
        }
        return PlanResult.Success(
            SplitPlan(
                segments = segments,
                idealBoundaryTimesUs = idealBoundaries,
                alignedBoundaryTimesUs = ordered
            )
        )
    }

    private fun nearestKeyframe(keyframes: List<Long>, targetUs: Long): Long {
        val insertion = keyframes.binarySearch(targetUs).let { if (it >= 0) it else -it - 1 }
        val before = keyframes.getOrNull(insertion - 1)
        val after = keyframes.getOrNull(insertion)
        return when {
            before == null -> after ?: keyframes.first()
            after == null -> before
            targetUs - before <= after - targetUs -> before
            else -> after
        }
    }

    /** Exact integer rounding without converting a potentially long duration to Double. */
    private fun roundRatio(value: Long, numerator: Int, denominator: Int): Long {
        val quotient = value / denominator
        val remainder = value % denominator
        return quotient * numerator + (remainder * numerator + denominator / 2L) / denominator
    }
}
