package com.zisstrim.app.ui.screens

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.zisstrim.app.ZissTrimApp
import com.zisstrim.app.data.local.ProjectEntity
import com.zisstrim.app.domain.model.*
import com.zisstrim.app.engine.media.TransformerExportWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class EditorViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = (application as ZissTrimApp).database.projectDao()
    private val undoStack = ArrayDeque<ProjectDocument>()
    private val redoStack = ArrayDeque<ProjectDocument>()

    private val _project = MutableStateFlow(
        ProjectDocument(id = UUID.randomUUID().toString(), title = "Untitled Project")
    )
    val project: StateFlow<ProjectDocument> = _project.asStateFlow()

    private val _exportWorkId = MutableStateFlow<UUID?>(null)
    val exportWorkId: StateFlow<UUID?> = _exportWorkId.asStateFlow()

    fun createDraft(title: String, ratio: AspectRatio) {
        _project.value = ProjectDocument(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { "Untitled Project" },
            aspectRatio = ratio
        )
        autosave()
    }

    fun loadProject(id: String) {
        viewModelScope.launch {
            dao.getById(id)?.let { entity ->
                _project.value = Json.decodeFromString(entity.documentJson)
            }
        }
    }

    fun importMediaUris(uris: List<Uri>) {
        pushUndo()
        val newClips = uris.mapIndexed { idx, uri ->
            VideoClip(
                id = UUID.randomUUID().toString(),
                uri = uri.toString(),
                displayName = "Clip ${_project.value.videoClips.size + idx + 1}"
            )
        }
        _project.value = _project.value.copy(
            videoClips = _project.value.videoClips + newClips,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        autosave()
    }

    fun updateProject(transform: (ProjectDocument) -> ProjectDocument) {
        pushUndo()
        _project.value = transform(_project.value).copy(updatedAtEpochMs = System.currentTimeMillis())
        autosave()
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(_project.value)
        _project.value = prev
        autosave()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(_project.value)
        _project.value = next
        autosave()
    }

    fun startExport(config: ExportConfig) {
        val data = Data.Builder()
            .putString(TransformerExportWorker.KEY_PROJECT_JSON, Json.encodeToString(_project.value))
            .putString(TransformerExportWorker.KEY_EXPORT_CONFIG, Json.encodeToString(config))
            .build()
        val req = OneTimeWorkRequestBuilder<TransformerExportWorker>()
            .setInputData(data)
            .build()
        WorkManager.getInstance(getApplication()).enqueue(req)
        _exportWorkId.value = req.id
    }

    private fun pushUndo() {
        undoStack.addLast(_project.value)
        if (undoStack.size > 40) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun autosave() {
        val doc = _project.value
        val duration = doc.videoClips.sumOf { (it.trimEndMs - it.trimStartMs).coerceAtLeast(0L) }
        viewModelScope.launch {
            dao.upsert(
                ProjectEntity(
                    id = doc.id,
                    title = doc.title,
                    aspectRatio = doc.aspectRatio.name,
                    thumbnailPath = doc.videoClips.firstOrNull()?.uri,
                    durationMs = duration,
                    documentJson = Json.encodeToString(doc),
                    isDraft = true,
                    updatedAtEpochMs = doc.updatedAtEpochMs
                )
            )
        }
    }
}
