package com.zisstrim.app.engine.media

data class CubeLut(
    val title: String,
    val size: Int,
    val table: FloatArray
) {
    fun sample(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
        val maxIdx = (size - 1).coerceAtLeast(1)
        val ri = (r.coerceIn(0f, 1f) * maxIdx).toInt()
        val gi = (g.coerceIn(0f, 1f) * maxIdx).toInt()
        val bi = (b.coerceIn(0f, 1f) * maxIdx).toInt()
        val offset = ((bi * size + gi) * size + ri) * 3
        if (offset + 2 >= table.size) return Triple(r, g, b)
        return Triple(table[offset], table[offset + 1], table[offset + 2])
    }
}

object LutCubeParser {
    fun parse(content: String, fallbackName: String = "Custom LUT"): CubeLut? {
        var title = fallbackName
        var size = 0
        val values = mutableListOf<Float>()

        for (rawLine in content.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            if (line.startsWith("TITLE", ignoreCase = true)) {
                title = line.substringAfter(" ").trim('"')
                continue
            }
            if (line.startsWith("LUT_3D_SIZE", ignoreCase = true)) {
                size = line.substringAfter(" ").trim().toIntOrNull() ?: 0
                continue
            }
            if (line.firstOrNull()?.isLetter() == true) continue
            val parts = line.split(Regex("\\s+"))
            if (parts.size >= 3) {
                val r = parts[0].toFloatOrNull() ?: continue
                val g = parts[1].toFloatOrNull() ?: continue
                val b = parts[2].toFloatOrNull() ?: continue
                values.add(r.coerceIn(0f, 1f))
                values.add(g.coerceIn(0f, 1f))
                values.add(b.coerceIn(0f, 1f))
            }
        }

        val expected = size * size * size * 3
        if (size < 2 || values.size < expected) return null
        return CubeLut(title = title, size = size, table = values.toFloatArray())
    }
}
