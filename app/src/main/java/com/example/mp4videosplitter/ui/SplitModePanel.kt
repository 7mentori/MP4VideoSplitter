package com.example.mp4videosplitter.ui

import com.example.mp4videosplitter.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mp4videosplitter.model.SplitMode
import com.example.mp4videosplitter.model.SplitSettings

@Composable
fun SplitModePanel(
    settings: SplitSettings,
    durationUs: Long,
    enabled: Boolean,
    onSettingsChange: (SplitSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxIntervalSeconds = maxOf(1, (durationUs / 1_000_000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
    val interval = settings.intervalSeconds.coerceIn(1, maxIntervalSeconds)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(stringResource(R.string.mode), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val colors = MaterialTheme.colorScheme
            Row(Modifier.fillMaxWidth().selectableGroup()
                .background(colors.surfaceVariant, RoundedCornerShape(16.dp)).padding(4.dp)) {
                SplitMode.entries.forEach { mode ->
                    val selected = settings.mode == mode
                    Box(
                        Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (selected) colors.primary else colors.surfaceVariant)
                            .selectable(selected, enabled, Role.RadioButton) {
                                onSettingsChange(settings.copy(mode = mode))
                            }.padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (mode == SplitMode.EQUAL_PARTS) stringResource(R.string.equal) else stringResource(R.string.interval),
                            style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant)
                    }
                }
            }

            when (settings.mode) {
                SplitMode.EQUAL_PARTS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.clip_count), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.count_value, settings.segmentCount), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = settings.segmentCount.coerceIn(2, 10).toFloat(),
                        onValueChange = { onSettingsChange(settings.copy(segmentCount = it.toInt().coerceIn(2, 10))) },
                        valueRange = 2f..10f,
                        steps = 7,
                        enabled = enabled
                    )
                    Text(
                        stringResource(R.string.equal_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SplitMode.FIXED_INTERVAL -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.clip_length), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.seconds, interval), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    if (maxIntervalSeconds > 1) {
                        Slider(
                            value = interval.toFloat(),
                            onValueChange = { onSettingsChange(settings.copy(intervalSeconds = it.toInt().coerceIn(1, maxIntervalSeconds))) },
                            valueRange = 1f..maxIntervalSeconds.toFloat(),
                            steps = (maxIntervalSeconds - 2).coerceAtLeast(0),
                            enabled = enabled
                        )
                    } else {
                        Text(stringResource(R.string.short_video), style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        stringResource(R.string.remainder),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
