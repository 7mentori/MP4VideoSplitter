package com.example.mp4videosplitter.viewmodel

import com.example.mp4videosplitter.R
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mp4videosplitter.data.MediaStoreExporter
import com.example.mp4videosplitter.media.Mp4SplitEngine
import com.example.mp4videosplitter.media.Mp4SplitException
import com.example.mp4videosplitter.media.VideoFormatException
import com.example.mp4videosplitter.media.VideoInfoReader
import com.example.mp4videosplitter.model.MainUiState
import com.example.mp4videosplitter.model.SplitProgress
import com.example.mp4videosplitter.model.SplitSettings
import com.example.mp4videosplitter.model.VideoInfo
import com.example.mp4videosplitter.model.PlanResult
import com.example.mp4videosplitter.media.SplitPlanCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val reader = VideoInfoReader()
    private val exporter = MediaStoreExporter(application.applicationContext)
    private val engine = Mp4SplitEngine(application.applicationContext)

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Empty)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var currentInfo: VideoInfo? = null
    private var loadJob: Job? = null
    private var splitJob: Job? = null

    fun loadVideo(uri: Uri) {
        currentInfo = null
        loadJob?.cancel()
        splitJob?.cancel()
        _uiState.value = MainUiState.LoadingVideo
        loadJob = viewModelScope.launch {
            try {
                // Clean app-owned pending files from a previously interrupted session
                // before this session can create new pending outputs.
                withContext(Dispatchers.IO) {
                    runCatching { exporter.cleanupAbandonedPendingFiles() }
                }
                val info = reader.read(getApplication(), uri)
                currentInfo = info
                _uiState.value = MainUiState.Ready(info)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (e: Exception) {
                _uiState.value = MainUiState.Failed(
                    info = null,
                    message = when (e) {
                        is VideoFormatException -> e.message ?: getApplication<Application>().getString(R.string.unsupported)
                        else -> getApplication<Application>().getString(R.string.read_error, e.message ?: getApplication<Application>().getString(R.string.unknown))
                    }
                )
            }
        }
    }

    fun startSplitting(settings: SplitSettings) {
        val info = currentInfo ?: return
        if (splitJob?.isActive == true) return

        val plan = when (val result = SplitPlanCalculator.calculate(info, settings)) {
            is PlanResult.Success -> result.plan
            is PlanResult.Failure -> {
                _uiState.value = MainUiState.Failed(info, getApplication<Application>().getString(result.reason))
                return
            }
        }

        splitJob = viewModelScope.launch {
            _uiState.value = MainUiState.Running(
                info,
                SplitProgress(totalSegments = plan.segments.size, message = getApplication<Application>().getString(R.string.preparing))
            )
            try {
                val result = engine.split(info, plan) { progress ->
                    _uiState.value = MainUiState.Running(info, progress)
                }
                _uiState.value = MainUiState.Completed(info, result.successCount)
            } catch (cancel: CancellationException) {
                val completed = (uiState.value as? MainUiState.Running)?.progress?.completedSegments ?: 0
                if (currentInfo == info) _uiState.value = MainUiState.Cancelled(info, completed)
                throw cancel
            } catch (e: Mp4SplitException) {
                _uiState.value = MainUiState.Failed(
                    info = info,
                    message = e.message ?: getApplication<Application>().getString(R.string.failed),
                    successCount = e.completedCount
                )
            } catch (e: Exception) {
                _uiState.value = MainUiState.Failed(
                    info = info,
                    message = getApplication<Application>().getString(R.string.split_error, e.message ?: getApplication<Application>().getString(R.string.unknown))
                )
            }
        }
    }

    fun cancelSplitting() {
        splitJob?.cancel()
    }

    fun returnToReady() {
        currentInfo?.let { _uiState.value = MainUiState.Ready(it) } ?: run { _uiState.value = MainUiState.Empty }
    }

    override fun onCleared() {
        loadJob?.cancel()
        splitJob?.cancel()
        super.onCleared()
    }
}
