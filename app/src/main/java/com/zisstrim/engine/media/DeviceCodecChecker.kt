package com.zisstrim.app.engine.media

import android.media.MediaCodecList
import android.media.MediaFormat

data class CodecCapability(
    val mimeType: String,
    val supported: Boolean,
    val maxWidth: Int,
    val maxHeight: Int,
    val maxFrameRate: Int
)

object DeviceCodecChecker {
    fun checkVideoEncoder(mimeType: String, width: Int, height: Int, fps: Int): Boolean {
        val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
        val format = MediaFormat.createVideoFormat(mimeType, width, height).apply {
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
        }
        return list.findEncoderForFormat(format) != null
    }

    fun getSupportedCapabilities(): List<CodecCapability> {
        val candidates = listOf(MediaFormat.MIMETYPE_VIDEO_AVC, MediaFormat.MIMETYPE_VIDEO_HEVC)
        val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
        return candidates.map { mime ->
            val info = list.codecInfos.firstOrNull {
                it.isEncoder && it.supportedTypes.any { type -> type.equals(mime, ignoreCase = true) }
            }
            val videoCaps = info?.getCapabilitiesForType(mime)?.videoCapabilities
            CodecCapability(
                mimeType = mime,
                supported = videoCaps != null,
                maxWidth = videoCaps?.supportedWidths?.upper ?: 0,
                maxHeight = videoCaps?.supportedHeights?.upper ?: 0,
                maxFrameRate = videoCaps?.supportedFrameRates?.upper ?: 0
            )
        }
    }
}
