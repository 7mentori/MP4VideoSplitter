package com.example.mp4videosplitter.util

import java.util.Locale
import kotlin.math.roundToInt

object TimeFormatter {
    fun formatUs(valueUs: Long): String {
        val totalSeconds = (valueUs.coerceAtLeast(0L) / 1_000_000.0).roundToInt()
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
    }

    fun formatSeconds(seconds: Int): String = formatUs(seconds.toLong() * 1_000_000L)
}
