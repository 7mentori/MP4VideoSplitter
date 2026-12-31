package com.example.mp4videosplitter

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mp4videosplitter.data.VideoPicker
import com.example.mp4videosplitter.ui.MainScreen
import com.example.mp4videosplitter.ui.SettingsScreen
import com.example.mp4videosplitter.ui.theme.MP4VideoSplitterTheme
import com.example.mp4videosplitter.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel
    private lateinit var preferences: AppPreferences

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        preferences = AppPreferences(newBase.applicationContext)
        applyOverrideConfiguration(preferences.overrides())
    }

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

                var showSettings by rememberSaveable { mutableStateOf(false) }
                val screens = rememberSaveableStateHolder()
                BackHandler(enabled = showSettings) { showSettings = false }
                if (showSettings) {
                    var language by remember { mutableStateOf(preferences.language) }
                    SettingsScreen(
                        appearance = preferences.appearance,
                        language = language,
                        onAppearance = {
                            preferences.appearance = it
                            recreate()
                        },
                        onLanguage = {
                            preferences.language = it
                            language = it
                            if (Build.VERSION.SDK_INT < 33) recreate()
                        },
                        onBack = { showSettings = false }
                    )
                } else {
                    screens.SaveableStateProvider("splitter") {
                        MainScreen(
                            state = state.value,
                            onSettings = { showSettings = true },
                            onChooseVideo = { videoPicker.launch(VideoPicker.acceptedMimeTypes()) },
                            onStartSplit = viewModel::startSplitting,
                            onCancelSplit = viewModel::cancelSplitting,
                            onReset = viewModel::returnToReady
                        )
                    }
                }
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
