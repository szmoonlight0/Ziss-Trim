package com.zisstrim.app.engine.media

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.Transformer
import com.zisstrim.app.domain.model.ExportConfig
import com.zisstrim.app.domain.model.ProjectDocument
import com.zisstrim.app.domain.model.VideoClip

@OptIn(UnstableApi::class)
class Media3VideoEngine(private val context: Context) {

    fun buildComposition(project: ProjectDocument): Composition {
        val editedItems = project.videoClips.map { clip -> buildEditedMediaItem(clip) }
        val videoSequence = EditedMediaItemSequence.Builder(editedItems).build()
        val sequences = mutableListOf(videoSequence)

        if (project.audioClips.isNotEmpty() && !project.audioTrackMuted) {
            val audioItems = project.audioClips.map { audio ->
                val item = MediaItem.Builder()
                    .setUri(Uri.parse(audio.uri))
                    .setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(audio.trimStartMs)
                            .setEndPositionMs(audio.trimEndMs)
                            .build()
                    )
                    .build()
                EditedMediaItem.Builder(item).setRemoveVideo(true).build()
            }
            sequences.add(EditedMediaItemSequence.Builder(audioItems).setIsLooping(false).build())
        }

        return Composition.Builder(sequences).build()
    }

    private fun buildEditedMediaItem(clip: VideoClip): EditedMediaItem {
        val mediaItem = MediaItem.Builder()
            .setUri(Uri.parse(clip.uri))
            .setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clip.trimStartMs)
                    .setEndPositionMs(clip.trimEndMs)
                    .build()
            )
            .build()

        val videoEffects = mutableListOf<Effect>()

        if (clip.rotationDegrees != 0 || clip.flipHorizontal || clip.flipVertical) {
            videoEffects.add(
                ScaleAndRotateTransformation.Builder()
                    .setRotationDegrees(clip.rotationDegrees.toFloat())
                    .setScale(
                        if (clip.flipHorizontal) -1f else 1f,
                        if (clip.flipVertical) -1f else 1f
                    )
                    .build()
            )
        }

        if (clip.effects.brightness != 0f) {
            videoEffects.add(Brightness(clip.effects.brightness.coerceIn(-1f, 1f)))
        }

        if (clip.effects.contrast != 1f) {
            videoEffects.add(Contrast((clip.effects.contrast - 1f).coerceIn(-1f, 1f)))
        }

        if (clip.effects.temperature != 0f) {
            val temp = clip.effects.temperature.coerceIn(-0.4f, 0.4f)
            videoEffects.add(
                RgbAdjustment.Builder()
                    .setRedScale(1f + temp)
                    .setBlueScale(1f - temp)
                    .build()
            )
        }

        if (clip.chromaKey.enabled) {
            videoEffects.add(ChromaKeyGlEffect(clip.chromaKey))
        }

        val audioProcessors = mutableListOf<androidx.media3.common.audio.AudioProcessor>()
        if (clip.speed != 1f) {
            audioProcessors.add(SonicAudioProcessor().apply { setSpeed(clip.speed) })
        }

        return EditedMediaItem.Builder(mediaItem)
            .setEffects(Effects(audioProcessors, videoEffects))
            .build()
    }

    fun createTransformer(config: ExportConfig, listener: Transformer.Listener): Transformer {
        val mime = if (config.useHevc &&
            DeviceCodecChecker.checkVideoEncoder(MimeTypes.VIDEO_H265, config.width, config.height, config.fps)
        ) {
            MimeTypes.VIDEO_H265
        } else {
            MimeTypes.VIDEO_H264
        }

        return Transformer.Builder(context)
            .setVideoMimeType(mime)
            .addListener(listener)
            .build()
    }
}
