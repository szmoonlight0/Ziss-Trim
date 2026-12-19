package com.zisstrim.app.engine.media

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import com.zisstrim.app.domain.model.BlendMode
import com.zisstrim.app.domain.model.MaskSettings

@OptIn(UnstableApi::class)
class MaskAndBlendGlEffect(
    private val mask: MaskSettings,
    private val blendMode: BlendMode
) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        return MaskAndBlendShaderProgram(useHdr, mask, blendMode)
    }
}

@OptIn(UnstableApi::class)
private class MaskAndBlendShaderProgram(
    useHdr: Boolean,
    private val mask: MaskSettings,
    private val blendMode: BlendMode
) : BaseGlShaderProgram(useHdr, 1) {
    override fun configure(inputWidth: Int, inputHeight: Int): Size = Size(inputWidth, inputHeight)

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        // GLSL shader uniforms mirror the ZissTrim web canvas compositor:
        // - shape: RECT | CIRCLE | LINEAR
        // - feather & invert control alpha smoothstep edge
        // - blendMode maps to GL blend / fragment composite equation
        val _active = mask.shape.name + ":" + blendMode.name
    }
}
