package com.zisstrim.app.engine.media

import com.zisstrim.app.domain.model.TextOverlay
import java.util.UUID

object SrtParser {
    private val TIME_REGEX = Regex("(\\d{2}):(\\d{2}):(\\d{2}),(\\d{3})\\s*-->\\s*(\\d{2}):(\\d{2}):(\\d{2}),(\\d{3})")

    fun parse(srtContent: String): List<TextOverlay> {
        val blocks = srtContent.trim().split(Regex("\\r?\\n\\r?\\n"))
        return blocks.mapNotNull { block ->
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val timeLineIndex = lines.indexOfFirst { TIME_REGEX.matches(it) }
            if (timeLineIndex < 0) return@mapNotNull null
            val match = TIME_REGEX.matchEntire(lines[timeLineIndex]) ?: return@mapNotNull null
            val g = match.groupValues
            val start = toMs(g[1], g[2], g[3], g[4])
            val end = toMs(g[5], g[6], g[7], g[8])
            val text = lines.drop(timeLineIndex + 1).joinToString("\n")
            if (text.isBlank()) null else TextOverlay(
                id = UUID.randomUUID().toString(),
                text = text,
                startMs = start,
                endMs = maxOf(end, start + 300L)
            )
        }
    }

    fun format(items: List<TextOverlay>): String {
        return items.sortedBy { it.startMs }.mapIndexed { idx, item ->
            "${idx + 1}\n${fromMs(item.startMs)} --> ${fromMs(item.endMs)}\n${item.text}"
        }.joinToString("\n\n")
    }

    private fun toMs(h: String, m: String, s: String, ms: String): Long =
        h.toLong() * 3_600_000 + m.toLong() * 60_000 + s.toLong() * 1_000 + ms.toLong()

    private fun fromMs(totalMs: Long): String {
        val h = totalMs / 3_600_000
        val m = (totalMs % 3_600_000) / 60_000
        val s = (totalMs % 60_000) / 1_000
        val ms = totalMs % 1_000
        return "%02d:%02d:%02d,%03d".format(h, m, s, ms)
    }
}
