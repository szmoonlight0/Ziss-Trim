package com.zisstrim.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AspectRatio(val label: String, val widthRatio: Int, val heightRatio: Int) {
    PORTRAIT_9_16("9:16", 9, 16),
    LANDSCAPE_16_9("16:9", 16, 9),
    SQUARE_1_1("1:1", 1, 1),
    SOCIAL_4_5("4:5", 4, 5),
    CLASSIC_3_4("3:4", 3, 4),
    CINEMA_21_9("21:9", 21, 9),
    CUSTOM("Custom", 16, 9)
}

@Serializable
enum class TransitionType {
    NONE, FADE, DISSOLVE, ZOOM, SLIDE_LEFT, SLIDE_RIGHT, WIPE, ROTATE, SPIN, BLUR
}

@Serializable
enum class KeyframeEasing {
    LINEAR, EASE_IN, EASE_OUT, EASE_IN_OUT
}

@Serializable
enum class MaskShape {
    NONE, RECT, CIRCLE, LINEAR
}

@Serializable
enum class BlendMode {
    SOURCE_OVER, SCREEN, MULTIPLY, OVERLAY, DARKEN, LIGHTEN, COLOR_DODGE, DIFFERENCE
}

@Serializable
enum class SpecialEffect {
    NONE, GLITCH, RGB_SPLIT, VHS, GLOW, LIGHT_LEAK, SHAKE, FLASH, MOTION_BLUR
}

@Serializable
data class SpeedPoint(
    val progress: Float,
    val speed: Float
)

@Serializable
data class MaskSettings(
    val shape: MaskShape = MaskShape.NONE,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val width: Float = 0.7f,
    val height: Float = 0.7f,
    val feather: Float = 0.1f,
    val rotation: Float = 0f,
    val invert: Boolean = false
)

@Serializable
data class Keyframe(
    val timeMs: Long,
    val x: Float = 0f,
    val y: Float = 0f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val opacity: Float = 1f,
    val volume: Float = 1f,
    val filterIntensity: Float = 1f,
    val easing: KeyframeEasing = KeyframeEasing.LINEAR
)

@Serializable
data class EffectSettings(
    val preset: String = "Original",
    val intensity: Float = 1f,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val exposure: Float = 0f,
    val highlights: Float = 0f,
    val shadows: Float = 0f,
    val temperature: Float = 0f,
    val tint: Float = 0f,
    val hslHue: Float = 0f,
    val blur: Float = 0f,
    val vignette: Float = 0f,
    val fade: Float = 0f,
    val grain: Float = 0f,
    val sharpen: Float = 0f,
    val lutName: String? = null,
    val lutStrength: Float = 0.7f,
    val specialEffect: SpecialEffect = SpecialEffect.NONE,
    val specialEffectIntensity: Float = 0.5f
)

@Serializable
data class ChromaKeySettings(
    val enabled: Boolean = false,
    val keyColorHex: String = "#00D43C",
    val tolerance: Float = 0.28f,
    val edgeFeather: Float = 0.12f,
    val spillSuppression: Float = 0.4f,
    val replacementUri: String? = null
)

@Serializable
data class VideoClip(
    val id: String,
    val uri: String,
    val displayName: String,
    val isImage: Boolean = false,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val speed: Float = 1f,
    val speedRampPoints: List<SpeedPoint> = emptyList(),
    val freezeDurationMs: Long = 0L,
    val reversed: Boolean = false,
    val stabilized: Boolean = false,
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val volume: Float = 1f,
    val blendMode: BlendMode = BlendMode.SOURCE_OVER,
    val mask: MaskSettings = MaskSettings(),
    val transition: TransitionType = TransitionType.NONE,
    val transitionDurationMs: Long = 500L,
    val effects: EffectSettings = EffectSettings(),
    val chromaKey: ChromaKeySettings = ChromaKeySettings(),
    val keyframes: List<Keyframe> = emptyList()
)

@Serializable
data class AudioClip(
    val id: String,
    val uri: String,
    val label: String,
    val startOnTimelineMs: Long = 0L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val volume: Float = 1f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val loop: Boolean = false,
    val ducking: Boolean = false,
    val noiseReduction: Boolean = false,
    val eqBandsDb: List<Float> = listOf(0f, 0f, 0f, 0f, 0f)
)

@Serializable
data class TextOverlay(
    val id: String,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val x: Float = 0.5f,
    val y: Float = 0.8f,
    val fontSizeSp: Float = 24f,
    val fontFamily: String = "Sans",
    val fontUri: String? = null,
    val colorHex: String = "#FFFFFF",
    val useGradient: Boolean = false,
    val gradientEndHex: String = "#A78BFA",
    val backgroundHex: String? = null,
    val letterSpacing: Float = 0f,
    val lineHeight: Float = 1.25f,
    val bold: Boolean = true,
    val italic: Boolean = false,
    val animation: String = "fade"
)

@Serializable
data class ExportHistoryEntry(
    val id: String,
    val projectId: String,
    val fileName: String,
    val width: Int,
    val height: Int,
    val fps: Int,
    val codec: String,
    val sizeBytes: Long,
    val exportedAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
data class ProjectDocument(
    val id: String,
    val title: String,
    val aspectRatio: AspectRatio = AspectRatio.LANDSCAPE_16_9,
    val customWidth: Int = 1080,
    val customHeight: Int = 1350,
    val videoTrackLocked: Boolean = false,
    val audioTrackMuted: Boolean = false,
    val snapToClips: Boolean = true,
    val magneticTimeline: Boolean = false,
    val videoClips: List<VideoClip> = emptyList(),
    val audioClips: List<AudioClip> = emptyList(),
    val textOverlays: List<TextOverlay> = emptyList(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
data class ExportConfig(
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Int = 30,
    val bitrateBps: Int = 8_000_000,
    val useHevc: Boolean = false
)
