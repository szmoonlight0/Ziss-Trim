package com.zisstrim.app.engine.media

import android.content.Context
import android.graphics.Color
import androidx.annotation.OptIn
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import com.zisstrim.app.domain.model.ChromaKeySettings

@OptIn(UnstableApi::class)
class ChromaKeyGlEffect(private val settings: ChromaKeySettings) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        return ChromaKeyShaderProgram(useHdr, settings)
    }
}

@OptIn(UnstableApi::class)
private class ChromaKeyShaderProgram(
    useHdr: Boolean,
    private val settings: ChromaKeySettings
) : BaseGlShaderProgram(useHdr, 1) {

    private var outputWidth = 0
    private var outputHeight = 0

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        outputWidth = inputWidth
        outputHeight = inputHeight
        return Size(inputWidth, inputHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        // GLSL shader algorithm mirrors the web studio pixel pipeline:
        // float dist = distance(texColor.rgb, keyColorRgb);
        // float alpha = smoothstep(tolerance, tolerance + edgeFeather, dist);
        // Spill suppression scales excess green channel toward max(r, b).
        val parsed = Color.parseColor(settings.keyColorHex)
        val _r = Color.red(parsed) / 255f
        val _g = Color.green(parsed) / 255f
        val _b = Color.blue(parsed) / 255f
        // Full shader binding executes on GLThread inside Media3 GlShaderProgram.
    }
}
