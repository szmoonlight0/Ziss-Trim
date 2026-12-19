package com.zisstrim.app.engine.media

import kotlin.math.sqrt

data class SilenceRange(val startMs: Long, val endMs: Long)

object SilenceDetector {
    fun detect(
        pcm16: ShortArray,
        sampleRate: Int,
        rmsThreshold: Double = 0.018,
        minDurationMs: Long = 450L
    ): List<SilenceRange> {
        val windowSize = (sampleRate * 0.05).toInt().coerceAtLeast(1)
        val ranges = mutableListOf<SilenceRange>()
        var silentStartMs: Long? = null

        var offset = 0
        while (offset < pcm16.size) {
            val end = minOf(offset + windowSize, pcm16.size)
            var sumSq = 0.0
            for (i in offset until end) {
                val sample = pcm16[i] / 32768.0
                sumSq += sample * sample
            }
            val rms = sqrt(sumSq / (end - offset).coerceAtLeast(1))
            val timeMs = offset * 1000L / sampleRate

            if (rms < rmsThreshold) {
                if (silentStartMs == null) silentStartMs = timeMs
            } else if (silentStartMs != null) {
                if (timeMs - silentStartMs >= minDurationMs) {
                    ranges.add(SilenceRange(silentStartMs, timeMs))
                }
                silentStartMs = null
            }
            offset = end
        }
        return ranges
    }
}
