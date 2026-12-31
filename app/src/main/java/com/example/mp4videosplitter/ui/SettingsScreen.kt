package com.example.mp4videosplitter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mp4videosplitter.AppLanguage
import com.example.mp4videosplitter.Appearance
import com.example.mp4videosplitter.R

@Composable
fun SettingsScreen(
    appearance: Appearance,
    language: AppLanguage,
    onAppearance: (Appearance) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Scaffold(containerColor = colors.background) { padding ->
        val wash = Brush.verticalGradient(listOf(colors.primaryContainer, colors.background, colors.background))
        Box(Modifier.fillMaxSize().background(wash).padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(Modifier.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back))
                    }
                    Text(stringResource(R.string.settings_title), Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionTitle(stringResource(R.string.appearance))
                            AppearanceOptions(appearance, onAppearance)
                        }
                    }
                    Surface(shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Language, null, Modifier.padding(end = 8.dp).size(20.dp),
                                    tint = colors.primary)
                                SectionTitle(stringResource(R.string.language))
                            }
                            Column(Modifier.selectableGroup()) {
                                AppLanguage.entries.forEach { option ->
                                    val selected = language == option
                                    Row(
                                        Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) colors.primaryContainer else colors.surface)
                                            .selectable(selected, role = Role.RadioButton) {
                                                if (!selected) onLanguage(option)
                                            }.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            if (option == AppLanguage.SYSTEM) stringResource(R.string.follow_system)
                                            else option.nativeName,
                                            Modifier.weight(1f),
                                            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        RadioButton(selected, onClick = null)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(label: String) {
    Text(label, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold)
}

@Composable
private fun AppearanceOptions(current: Appearance, onChange: (Appearance) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Appearance.entries.forEach { option ->
            val (icon, label) = when (option) {
                Appearance.SYSTEM -> Icons.Outlined.BrightnessAuto to R.string.follow_system
                Appearance.LIGHT -> Icons.Outlined.LightMode to R.string.theme_light
                Appearance.DARK -> Icons.Outlined.DarkMode to R.string.theme_dark
            }
            val selected = option == current
            val tint = if (selected) colors.onPrimary else colors.onSurfaceVariant
            Column(
                Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(16.dp))
                    .background(if (selected) colors.primary else colors.surfaceVariant)
                    .selectable(selected, role = Role.RadioButton) { if (!selected) onChange(option) }
                    .padding(horizontal = 6.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                Icon(icon, null, tint = tint)
                Text(stringResource(label), textAlign = TextAlign.Center, color = tint,
                    style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
