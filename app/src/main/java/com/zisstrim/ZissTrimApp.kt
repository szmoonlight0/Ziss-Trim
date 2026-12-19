package com.zisstrim.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.zisstrim.app.data.local.ZissTrimDatabase
import com.zisstrim.app.engine.media.ThumbnailCache

class ZissTrimApp : Application() {
    lateinit var database: ZissTrimDatabase
        private set

    lateinit var thumbnailCache: ThumbnailCache
        private set

    override fun onCreate() {
        super.onCreate()
        database = ZissTrimDatabase.getInstance(this)
        thumbnailCache = ThumbnailCache(this)
        createExportNotificationChannel()
    }

    private fun createExportNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                EXPORT_CHANNEL_ID,
                getString(R.string.export_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_MODERATE) {
            thumbnailCache.clearMemoryCache()
        }
    }

    companion object {
        const val EXPORT_CHANNEL_ID = "zisstrim_export_channel"
    }
}
