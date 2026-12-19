package com.zisstrim.app.engine.media

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.work.*
import com.zisstrim.app.ZissTrimApp
import com.zisstrim.app.domain.model.ExportConfig
import com.zisstrim.app.domain.model.ProjectDocument
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@OptIn(UnstableApi::class)
class TransformerExportWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val projectJson = inputData.getString(KEY_PROJECT_JSON) ?: return Result.failure()
        val configJson = inputData.getString(KEY_EXPORT_CONFIG) ?: return Result.failure()

        if (!hasEnoughStorage(200L * 1024L * 1024L)) {
            return Result.failure(workDataOf("error" to "Insufficient storage space (< 200 MB free)"))
        }

        val project = Json.decodeFromString<ProjectDocument>(projectJson)
        val config = Json.decodeFromString<ExportConfig>(configJson)
        val exportDir = File(applicationContext.cacheDir, "exports").apply { mkdirs() }
        val outputFile = File(exportDir, "zisstrim_${System.currentTimeMillis()}.mp4")

        setForeground(createForegroundInfo(0))

        return try {
            runExport(project, config, outputFile)
            saveToGallery(outputFile, "${project.title}.mp4")
            Result.success(workDataOf(KEY_OUTPUT_PATH to outputFile.absolutePath))
        } catch (e: Exception) {
            outputFile.delete()
            Result.failure(workDataOf("error" to (e.message ?: "Export failed")))
        }
    }

    private suspend fun runExport(
        project: ProjectDocument,
        config: ExportConfig,
        outputFile: File
    ) = suspendCancellableCoroutine { cont ->
        val engine = Media3VideoEngine(applicationContext)
        val transformer = engine.createTransformer(
            config,
            object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    if (cont.isActive) cont.resume(Unit)
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    if (cont.isActive) cont.resumeWithException(exportException)
                }
            }
        )
        transformer.start(engine.buildComposition(project), outputFile.absolutePath)
        cont.invokeOnCancellation { transformer.cancel() }
    }

    private fun hasEnoughStorage(requiredBytes: Long): Boolean {
        val stat = StatFs(applicationContext.cacheDir.absolutePath)
        return stat.availableBytes > requiredBytes
    }

    private fun saveToGallery(file: File, displayName: String) {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/ZissTrim")
        }
        val resolver = applicationContext.contentResolver
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return
        resolver.openOutputStream(uri)?.use { out ->
            file.inputStream().use { input -> input.copyTo(out) }
        }
    }

    private fun createForegroundInfo(progress: Int): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext, ZissTrimApp.EXPORT_CHANNEL_ID)
            .setContentTitle("Exporting ZissTrim Video")
            .setContentText("$progress% complete")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setProgress(100, progress, false)
            .build()
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }

    companion object {
        const val KEY_PROJECT_JSON = "project_json"
        const val KEY_EXPORT_CONFIG = "export_config"
        const val KEY_OUTPUT_PATH = "output_path"
        private const val NOTIFICATION_ID = 4401
    }
}
