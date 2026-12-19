package com.zisstrim.app.engine.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

object SceneDetector {
    suspend fun detectCutsMs(
        context: Context,
        uri: Uri,
        stepMs: Long = 500L,
        diffThreshold: Double = 28.0
    ): List<Long> = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        val cuts = mutableListOf<Long>()
        try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: return@withContext emptyList()
            var prevLuma: DoubleArray? = null
            var timeMs = 0L
            while (timeMs < durationMs) {
                val frame = retriever.getFrameAtTime(timeMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (frame != null) {
                    val thumb = Bitmap.createScaledBitmap(frame, 32, 18, true)
                    val luma = computeLumaGrid(thumb)
                    if (thumb != frame) thumb.recycle()
                    frame.recycle()

                    if (prevLuma != null) {
                        var sumDiff = 0.0
                        for (i in luma.indices) sumDiff += abs(luma[i] - prevLuma!![i])
                        val avgDiff = sumDiff / luma.size
                        if (avgDiff >= diffThreshold) cuts.add(timeMs)
                    }
                    prevLuma = luma
                }
                timeMs += stepMs
            }
        } catch (_: Exception) {
            return@withContext cuts
        } finally {
            retriever.release()
        }
        cuts
    }

    private fun computeLumaGrid(bmp: Bitmap): DoubleArray {
        val out = DoubleArray(bmp.width * bmp.height)
        var idx = 0
        for (y in 0 until bmp.height) {
            for (x in 0 until bmp.width) {
                val p = bmp.getPixel(x, y)
                out[idx++] = 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p)
            }
        }
        return out
    }
}
