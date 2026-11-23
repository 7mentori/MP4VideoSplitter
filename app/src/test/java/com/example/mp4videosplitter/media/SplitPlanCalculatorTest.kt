package com.example.mp4videosplitter.media

import com.example.mp4videosplitter.model.PlanResult
import com.example.mp4videosplitter.model.SplitMode
import com.example.mp4videosplitter.model.SplitSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitPlanCalculatorTest {
    @Test fun sixtySecondsEqualThreeParts() {
        val plan = success(60, SplitSettings(SplitMode.EQUAL_PARTS, segmentCount = 3))
        assertEquals(3, plan.segments.size)
        assertEquals(listOf(20L, 20L, 20L), plan.segments.map { it.durationUs / 1_000_000L })
    }

    @Test fun sixtyOneSecondsEqualThreePartsKeepsTotalDuration() {
        val plan = success(61, SplitSettings(SplitMode.EQUAL_PARTS, segmentCount = 3))
        assertEquals(3, plan.segments.size)
        assertEquals(61_000_000L, plan.segments.sumOf { it.durationUs })
        assertEquals(20L, plan.segments.first().durationUs / 1_000_000L)
        assertEquals(21L, plan.segments[1].durationUs / 1_000_000L)
    }

    @Test fun oneHundredSecondsEqualTenParts() {
        val plan = success(100, SplitSettings(SplitMode.EQUAL_PARTS, segmentCount = 10))
        assertEquals(10, plan.segments.size)
        assertTrue(plan.segments.all { it.durationUs == 10_000_000L })
    }

    @Test fun sixtyThreeSecondsWithFifteenSecondIntervalKeepsThreeSecondTail() {
        val plan = success(63, SplitSettings(SplitMode.FIXED_INTERVAL, intervalSeconds = 15))
        assertEquals(5, plan.segments.size)
        assertEquals(3_000_000L, plan.segments.last().durationUs)
    }

    @Test fun sixtyFiveSecondsWithFifteenSecondIntervalKeepsFiveSecondTail() {
        val plan = success(65, SplitSettings(SplitMode.FIXED_INTERVAL, intervalSeconds = 15))
        assertEquals(5, plan.segments.size)
        assertEquals(5_000_000L, plan.segments.last().durationUs)
    }

    @Test fun oneHundredTwentySecondsWithFifteenSecondIntervalCreatesEightParts() {
        val plan = success(120, SplitSettings(SplitMode.FIXED_INTERVAL, intervalSeconds = 15))
        assertEquals(8, plan.segments.size)
        assertEquals(120_000_000L, plan.segments.sumOf { it.durationUs })
    }

    @Test fun exactlyOneIntervalCreatesOneWholeOutput() {
        val plan = success(15, SplitSettings(SplitMode.FIXED_INTERVAL, intervalSeconds = 15))
        assertEquals(1, plan.segments.size)
        assertEquals(15_000_000L, plan.segments.single().durationUs)
    }

    private fun success(seconds: Int, settings: SplitSettings) =
        (SplitPlanCalculator.calculate(
            durationUs = seconds * 1_000_000L,
            keyframeTimesUs = (0 until seconds).map { it * 1_000_000L },
            settings = settings
        ) as PlanResult.Success).plan
}
