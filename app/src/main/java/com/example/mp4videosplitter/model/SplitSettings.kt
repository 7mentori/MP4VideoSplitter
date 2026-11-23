package com.example.mp4videosplitter.model

enum class SplitMode { EQUAL_PARTS, FIXED_INTERVAL }

data class SplitSettings(
    val mode: SplitMode = SplitMode.EQUAL_PARTS,
    val segmentCount: Int = 3,
    val intervalSeconds: Int = 15
)
