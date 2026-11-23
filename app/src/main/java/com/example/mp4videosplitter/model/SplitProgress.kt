package com.example.mp4videosplitter.model

data class SplitProgress(
    val completedSegments: Int = 0,
    val totalSegments: Int = 0,
    val currentSegmentName: String = "",
    val fraction: Float = 0f,
    val message: String = "準備中"
)

sealed interface MainUiState {
    data object Empty : MainUiState
    data object LoadingVideo : MainUiState
    data class Ready(val info: VideoInfo) : MainUiState
    data class Running(val info: VideoInfo, val progress: SplitProgress) : MainUiState
    data class Completed(val info: VideoInfo, val successCount: Int) : MainUiState
    data class Cancelled(val info: VideoInfo, val successCount: Int) : MainUiState
    data class Failed(val info: VideoInfo?, val message: String, val successCount: Int = 0) : MainUiState
}
