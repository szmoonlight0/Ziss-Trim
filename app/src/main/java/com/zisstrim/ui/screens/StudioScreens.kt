package com.zisstrim.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.zisstrim.app.domain.model.ExportConfig
import com.zisstrim.app.engine.media.DeviceCodecChecker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorStudioScreen(
    viewModel: EditorViewModel,
    onBack: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenText: () -> Unit,
    onOpenEffects: () -> Unit,
    onOpenAiTools: () -> Unit,
    onOpenExport: () -> Unit
) {
    val project by viewModel.project.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project.title, maxLines = 1) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { viewModel.undo() }) { Icon(Icons.Default.Undo, "Undo") }
                    IconButton(onClick = { viewModel.redo() }) { Icon(Icons.Default.Redo, "Redo") }
                    Button(onClick = onOpenExport, modifier = Modifier.padding(end = 8.dp)) { Text("Export") }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = false, onClick = onOpenAudio, icon = { Icon(Icons.Default.Audiotrack, null) }, label = { Text("Audio") })
                NavigationBarItem(selected = false, onClick = onOpenText, icon = { Icon(Icons.Default.Title, null) }, label = { Text("Text") })
                NavigationBarItem(selected = false, onClick = onOpenEffects, icon = { Icon(Icons.Default.Tune, null) }, label = { Text("Effects") })
                NavigationBarItem(selected = false, onClick = onOpenAiTools, icon = { Icon(Icons.Default.AutoAwesome, null) }, label = { Text("AI") })
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Video preview surface (hosted via AndroidView + Media3 PlayerView in production build)
            Box(
                Modifier.fillMaxWidth().weight(1f).background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${project.aspectRatio.label} Preview · ${project.videoClips.size} clips",
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            // Multi-track timeline strip
            LazyRow(
                Modifier.fillMaxWidth().height(110.dp).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(project.videoClips, key = { it.id }) { clip ->
                    Surface(tonalElevation = 2.dp, modifier = Modifier.width(120.dp).fillMaxHeight()) {
                        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Text(clip.displayName, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                            Text("${(clip.trimEndMs - clip.trimStartMs) / 1000f}s · ${clip.speed}x", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioStudioScreen(viewModel: EditorViewModel, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Audio Studio") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { p ->
        Column(Modifier.padding(p).padding(16.dp)) {
            Text("Voiceover recording, 5-band equalizer, fade curves, looping, and volume mixing.")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen(viewModel: EditorViewModel, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Text & Subtitles") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { p ->
        Column(Modifier.padding(p).padding(16.dp)) {
            Text("Custom overlays, animations, and SRT import/export powered by SrtParser.")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EffectsLibraryScreen(viewModel: EditorViewModel, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Effects & Chroma Key") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { p ->
        Column(Modifier.padding(p).padding(16.dp)) {
            Text("Color grading presets, exposure, temperature, vignette, and ChromaKeyGlEffect.")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiToolsScreen(viewModel: EditorViewModel, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("AI Tools") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { p ->
        Column(Modifier.padding(p).padding(16.dp)) {
            Text("Server-proxied transcription, TTS voiceover, editing suggestions, and on-device SilenceDetector.")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSettingsScreen(
    viewModel: EditorViewModel,
    onBack: () -> Unit,
    onStartExport: (ExportConfig) -> Unit
) {
    val capabilities = remember { DeviceCodecChecker.getSupportedCapabilities() }
    var useHevc by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Export Settings") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { p ->
        Column(Modifier.padding(p).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            capabilities.forEach { cap ->
                Text("${cap.mimeType}: ${if (cap.supported) "Supported up to ${cap.maxWidth}x${cap.maxHeight} @ ${cap.maxFrameRate}fps" else "Unavailable"}")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = useHevc, onCheckedChange = { useHevc = it })
                Text("Use HEVC (H.265) when supported by device")
            }
            Button(onClick = { onStartExport(ExportConfig(useHevc = useHevc)) }, modifier = Modifier.fillMaxWidth()) {
                Text("Export with ZissTrim")
            }
        }
    }
}

@Composable
fun ExportProgressScreen(viewModel: EditorViewModel, onDone: () -> Unit) {
    val workId by viewModel.exportWorkId.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }

    var statusText by remember { mutableStateOf("Preparing Media3 Transformer export...") }
    LaunchedEffect(workId) {
        val id = workId ?: return@LaunchedEffect
        workManager.getWorkInfoByIdFlow(id).collect { info ->
            statusText = when (info?.state) {
                WorkInfo.State.RUNNING -> "Encoding video in background..."
                WorkInfo.State.SUCCEEDED -> "Export complete! Saved to Movies/ZissTrim."
                WorkInfo.State.FAILED -> "Export failed: ${info.outputData.getString("error")}"
                WorkInfo.State.CANCELLED -> "Export cancelled."
                else -> "Queued..."
            }
        }
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(statusText, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onDone) { Text("Back to Studio") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { p ->
        Column(Modifier.padding(p).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Dark Studio Theme")
                Switch(checked = isDarkTheme, onCheckedChange = onToggleTheme)
            }
            Text("About ZissTrim (Ziss Trim) v1.0.0 — Fast, private mobile video editing with zero ads and no embedded API keys.")
        }
    }
}
