package com.example.mp4videosplitter.media

import com.example.mp4videosplitter.R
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
        if (duration <= 0L) return PlanResult.Failure(R.string.bad_duration)

        val keyframes = keyframeTimesUs.asSequence()
            .filter { it >= 0L && it < duration }
            .distinct()
            .sorted()
            .toList()

        if (keyframes.isEmpty()) {
            return PlanResult.Failure(R.string.no_keyframes)
        }

        // A stream-copy output must begin with a sync sample. A non-zero first keyframe
        // would leave the opening portion without a decodable entry point.
        if (keyframes.first() > 100_000L) {
            return PlanResult.Failure(R.string.late_start)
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
            return PlanResult.Failure(R.string.sparse)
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
                R.string.far_keyframes
            )
        }

        val allBoundaries = listOf(0L) + ordered + duration
        if (allBoundaries.zipWithNext().any { (a, b) -> b - a < MIN_SEGMENT_US }) {
            return PlanResult.Failure(R.string.overlap)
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
