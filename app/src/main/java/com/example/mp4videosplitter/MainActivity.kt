package com.example.mp4videosplitter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mp4videosplitter.data.VideoPicker
import com.example.mp4videosplitter.ui.MainScreen
import com.example.mp4videosplitter.ui.theme.MP4VideoSplitterTheme
import com.example.mp4videosplitter.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setContent {
            MP4VideoSplitterTheme {
                val state = viewModel.uiState.collectAsStateWithLifecycle()
                val videoPicker = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        try {
                            contentResolver.takePersistableUriPermission(
                                uri,
                                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (_: SecurityException) {
                            // Some document providers grant a transient URI instead. The
                            // selected URI is still usable for this current app session.
                        }
                        viewModel.loadVideo(uri)
                    }
                }

                MainScreen(
                    state = state.value,
                    onChooseVideo = { videoPicker.launch(VideoPicker.acceptedMimeTypes()) },
                    onStartSplit = viewModel::startSplitting,
                    onCancelSplit = viewModel::cancelSplitting,
                    onReset = viewModel::returnToReady
                )
            }
        }
    }

    override fun onStop() {
        // This app is intentionally foreground-only. Cancelling here removes the
        // current pending segment while preserving already published segments.
        // A system theme change recreates the activity while the app stays in front.
        if (!isChangingConfigurations && ::viewModel.isInitialized) viewModel.cancelSplitting()
        super.onStop()
    }
}
