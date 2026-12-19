package com.zisstrim.app.engine.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ThumbnailCache(private val context: Context) {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024L / 8L).toInt().coerceAtLeast(4096)
    private val cache = object : LruCache<String, Bitmap>(maxKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    suspend fun getFrame(uri: Uri, timeUs: Long, widthPx: Int = 160): Bitmap? =
        withContext(Dispatchers.IO) {
            val key = "$uri@${timeUs / 100_000}"
            cache.get(key)?.let { return@withContext it }

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val raw = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: return@withContext null
                val aspect = raw.height.toFloat() / raw.width.coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(raw, widthPx, (widthPx * aspect).toInt().coerceAtLeast(1), true)
                if (scaled != raw) raw.recycle()
                cache.put(key, scaled)
                scaled
            } catch (_: Exception) {
                null
            } finally {
                retriever.release()
            }
        }

    fun clearMemoryCache() {
        cache.evictAll()
    }
}
