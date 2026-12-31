package com.example.mp4videosplitter.model

data class SegmentPlan(
    val index: Int,
    val startUs: Long,
    val endUs: Long
) {
    val durationUs: Long get() = endUs - startUs
}

data class SplitPlan(
    val segments: List<SegmentPlan>,
    val idealBoundaryTimesUs: List<Long>,
    val alignedBoundaryTimesUs: List<Long>
)

sealed interface PlanResult {
    data class Success(val plan: SplitPlan) : PlanResult
    data class Failure(@androidx.annotation.StringRes val reason: Int) : PlanResult
}
