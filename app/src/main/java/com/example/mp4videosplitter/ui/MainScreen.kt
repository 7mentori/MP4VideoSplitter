package com.example.mp4videosplitter.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import com.example.mp4videosplitter.R
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mp4videosplitter.media.SplitPlanCalculator
import com.example.mp4videosplitter.model.MainUiState
import com.example.mp4videosplitter.model.PlanResult
import com.example.mp4videosplitter.model.SplitMode
import com.example.mp4videosplitter.model.SplitSettings
import com.example.mp4videosplitter.model.VideoInfo
import com.example.mp4videosplitter.util.TimeFormatter

private val settingsSaver = listSaver<SplitSettings, Any>(
    save = { listOf(it.mode.name, it.segmentCount, it.intervalSeconds) },
    restore = { SplitSettings(SplitMode.valueOf(it[0] as String), it[1] as Int, it[2] as Int) }
)

@Composable
fun MainScreen(
    state: MainUiState,
    onChooseVideo: () -> Unit,
    onStartSplit: (SplitSettings) -> Unit,
    onCancelSplit: () -> Unit,
    onReset: () -> Unit
) {
    var settings by rememberSaveable(stateSaver = settingsSaver) { mutableStateOf(SplitSettings()) }
    val info = when (state) {
        is MainUiState.Ready -> state.info
        is MainUiState.Running -> state.info
        is MainUiState.Completed -> state.info
        is MainUiState.Cancelled -> state.info
        is MainUiState.Failed -> state.info
        else -> null
    }
    val isRunning = state is MainUiState.Running
    var showCancelDialog by rememberSaveable(isRunning) { mutableStateOf(false) }
    LaunchedEffect(info?.uri) {
        if (info != null) {
            val maxSeconds = maxOf(1, (info.durationUs / 1_000_000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
            if (settings.intervalSeconds > maxSeconds) {
                settings = settings.copy(intervalSeconds = maxSeconds)
            }
        }
    }
    val planResult = remember(info, settings) {
        info?.let { SplitPlanCalculator.calculate(it, settings) }
    }

    if (showCancelDialog && isRunning) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("確定取消影片切割嗎？") },
            text = { Text("已完成的片段將會保留，尚未完成的片段將會刪除。") },
            confirmButton = {
                TextButton(onClick = {
                    showCancelDialog = false
                    onCancelSplit()
                }) { Text("確定取消") }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("繼續切割") }
            }
        )
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { scaffoldPadding ->
        val colors = MaterialTheme.colorScheme
        val wash = Brush.verticalGradient(listOf(colors.primaryContainer, colors.background, colors.background))
        Box(modifier = Modifier.fillMaxSize().background(wash).padding(scaffoldPadding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = if (state is MainUiState.Empty) 520.dp else 680.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Header()

                when {
                    state is MainUiState.Empty -> EmptyPanel(onChooseVideo)
                    state is MainUiState.LoadingVideo -> LoadingPanel()
                    info != null -> {
                        VideoPlayer(info)
                        VideoInfoPanel(info)

                        if (!info.hasAudio) {
                            MessageCard(
                                title = "來源沒有音訊軌道",
                                message = "輸出片段將只包含影片，不會額外建立音訊。",
                                isError = false
                            )
                        }

                        SplitModePanel(
                            settings = settings,
                            durationUs = info.durationUs,
                            enabled = !isRunning && state !is MainUiState.Completed,
                            onSettingsChange = { settings = it }
                        )

                        if (planResult is PlanResult.Success) {
                            PlanSummary(info, settings, planResult)
                        } else if (planResult is PlanResult.Failure) {
                            MessageCard("無法建立切割計畫", planResult.reason, isError = true)
                        }

                        when (state) {
                            is MainUiState.Running -> {
                                SplitProgressPanel(state.progress)
                                OutlinedButton(
                                    onClick = { showCancelDialog = true },
                                    modifier = Modifier.fillMaxWidth().height(54.dp),
                                    enabled = true
                                ) { Text("取消切割") }
                            }
                            is MainUiState.Completed -> {
                                MessageCard(
                                    title = "影片切割完成！",
                                    message = "成功輸出 ${state.successCount} 支影片\n儲存位置：Movies/VideoSplitter/",
                                    isError = false
                                )
                                OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
                                    Text("返回待切割狀態")
                                }
                            }
                            is MainUiState.Cancelled -> {
                                MessageCard(
                                    title = "已取消切割",
                                    message = "已保留 ${state.successCount} 支完成的影片，未完成的片段已清除。",
                                    isError = false
                                )
                            }
                            is MainUiState.Failed -> {
                                MessageCard(
                                    title = if (state.successCount > 0) "切割中止（部分完成）" else "切割失敗",
                                    message = buildString {
                                        append(state.message)
                                        if (state.successCount > 0) append("\n已保留 ${state.successCount} 支成功輸出的影片。")
                                    },
                                    isError = true
                                )
                            }
                            else -> Unit
                        }

                        if (!isRunning && state !is MainUiState.Completed && planResult is PlanResult.Success) {
                            Button(
                                onClick = { onStartSplit(settings) },
                                modifier = Modifier.fillMaxWidth().height(58.dp),
                                shape = RoundedCornerShape(16.dp),
                                enabled = true,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Outlined.ContentCut, null, Modifier.padding(end = 10.dp).size(20.dp))
                                Text(
                                    if (state is MainUiState.Cancelled || state is MainUiState.Failed) "重新開始切割" else "開始切割",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                settings = SplitSettings()
                                onChooseVideo()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isRunning
                        ) { Text("更換影片") }
                    }
                    state is MainUiState.Failed -> {
                        MessageCard("無法載入影片", state.message, isError = true)
                        Button(onClick = onChooseVideo, modifier = Modifier.fillMaxWidth()) { Text("重新選擇影片") }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FolderOpen, null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                    Text("Movies/VideoSplitter/", Modifier.padding(start = 6.dp),
                        style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(Modifier.padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(14.dp)) {
            Box(Modifier.size(44.dp)) {
                Image(painterResource(R.drawable.launcher_background), null, Modifier.fillMaxSize())
                Image(painterResource(R.drawable.launcher_foreground), null, Modifier.fillMaxSize().scale(1.18f))
            }
        }
        Text("MP4 Video Splitter", Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyPanel(onChooseVideo: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(painterResource(R.drawable.clip_landscape), null, Modifier.fillMaxWidth().heightIn(max = 192.dp))
            Text("分割 MP4 影片", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "依段數均分，或指定每段時長。\n保留原始畫質，不重新編碼。",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onChooseVideo, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Outlined.Add, null, Modifier.padding(end = 8.dp))
                Text("選擇影片", style = MaterialTheme.typography.titleMedium)
            }
            Text("支援 H.264 / H.265 + AAC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LoadingPanel() {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator()
            Text("正在分析影片與關鍵影格…", style = MaterialTheme.typography.bodyLarge)
            Text("長影片可能需要較長的分析時間。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun VideoInfoPanel(info: VideoInfo) {
    var expanded by rememberSaveable(info.uri) { mutableStateOf(false) }
    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(info.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("${info.width} × ${info.height}  ·  ${if (info.videoMime == "video/hevc") "H.265" else "H.264"}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    if (expanded) "收合影片資訊" else "展開影片資訊", tint = MaterialTheme.colorScheme.primary)
            }
            if (!expanded) return@Column
            InfoRow("總長度", TimeFormatter.formatUs(info.durationUs))
            InfoRow("解析度", "${info.width} × ${info.height}")
            InfoRow("影片編碼", if (info.videoMime == "video/hevc") "H.265 / HEVC" else "H.264 / AVC")
            InfoRow("幀率", info.frameRate?.let { "%.2f fps".format(it) } ?: "來源未提供")
            InfoRow("音訊", if (info.hasAudio) info.audioMimeTypes.joinToString { "AAC" } else "無音訊")
            InfoRow("方向", "${info.rotationDegrees}°")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PlanSummary(info: VideoInfo, settings: SplitSettings, result: PlanResult.Success) {
    val plan = result.plan
    val segmentCount = plan.segments.size
    val mainDuration = when (settings.mode) {
        SplitMode.EQUAL_PARTS -> info.durationUs / segmentCount
        SplitMode.FIXED_INTERVAL -> settings.intervalSeconds.toLong() * 1_000_000L
    }
    val lastDuration = plan.segments.lastOrNull()?.durationUs ?: 0L
    val showRemainder = settings.mode == SplitMode.FIXED_INTERVAL &&
        segmentCount > 1 && lastDuration < mainDuration - 100_000L

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("預計輸出 ${segmentCount} 支影片", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            val primary = MaterialTheme.colorScheme.primary
            val secondary = MaterialTheme.colorScheme.secondary
            Canvas(Modifier.fillMaxWidth().padding(vertical = 5.dp).height(10.dp)) {
                // Avoid drawing thousands of sub-pixel segments for long recordings.
                if (segmentCount * 6.dp.toPx() > size.width) {
                    drawRoundRect(primary, cornerRadius = CornerRadius(size.height / 2))
                } else {
                    plan.segments.forEachIndexed { index, segment ->
                        val start = size.width * segment.startUs / info.durationUs
                        val width = size.width * segment.durationUs / info.durationUs
                        val gap = minOf(3.dp.toPx(), width / 3)
                        drawRoundRect(if (index % 2 == 0) primary else secondary,
                            Offset(start + gap / 2, 0f), Size(width - gap, size.height),
                            CornerRadius(3.dp.toPx()))
                    }
                }
            }
            when (settings.mode) {
                SplitMode.EQUAL_PARTS -> Text("每段理想時長約 ${TimeFormatter.formatUs(mainDuration)}")
                SplitMode.FIXED_INTERVAL -> Text("每段設定 ${TimeFormatter.formatSeconds(settings.intervalSeconds)}")
            }
            if (showRemainder) Text("最後一段約 ${TimeFormatter.formatUs(lastDuration)}")
            if (plan.alignedBoundaryTimesUs.isNotEmpty()) {
                Text(
                    "切割位置已依來源關鍵影格調整。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun MessageCard(title: String, message: String, isError: Boolean) {
    val container = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
    val content = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = content)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = content)
        }
    }
}
