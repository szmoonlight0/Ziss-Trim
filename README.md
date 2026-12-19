# ZissTrim — Native Android Video Editor

A production-structured native Android video editing application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Android Media3 (ExoPlayer + Transformer + Effect)**, **Room**, **WorkManager**, and **Coroutines/Flow**.

## Requirements
- Android Studio Ladybug (2024.2.1+) or newer
- JDK 17
- Android SDK API 35 (compileSdk 35, targetSdk 35, minSdk 26)
- Gradle 8.9+ (via wrapper)

## Build APK Instructions

### Debug APK
```bash
cd ZissTrim-Android-Project
./gradlew assembleDebug
```
Output APK:
`app/build/outputs/apk/debug/app-debug.apk`

### Install to Connected Device
```bash
./gradlew installDebug
```

### Signed Release APK
1. Create a keystore:
```bash
keytool -genkey -v -keystore zisstrim-release.jks -alias zisstrim -keyalg RSA -keysize 2048 -validity 10000
```
2. Configure `signingConfigs.release` in `app/build.gradle.kts` using environment variables (never commit secrets).
3. Run:
```bash
./gradlew assembleRelease
```

## Architecture Overview
- `data/local/`: Room database (v2) storing persistent projects, drafts, autosave snapshots, export history records, and media relinking metadata.
- `domain/model/`: Immutable serializable models for multi-track timelines, keyframes with easing curves, speed ramp points, masks, blend modes, creative effects, LUT names, Unicode/gradient text, audio ducking/NR, chroma key, and export history.
- `engine/media/`:
  - `Media3VideoEngine.kt`: ExoPlayer composition builder with trim, clip reordering, speed control (0.1x–10x with `SonicAudioProcessor` pitch preservation), flip/rotate, and live effect preview.
  - `TransformerExportWorker.kt`: WorkManager background export worker using Media3 Transformer with cancellation, storage-space checks, and Gallery save via MediaStore.
  - `DeviceCodecChecker.kt`: Real `MediaCodecList` hardware/software encoder capability check (H.264 / HEVC, 480p–4K, 24–60 FPS).
  - `ChromaKeyGlEffect.kt`: OpenGL ES shader `GlEffect` for real-time green-screen & custom color keying.
  - `MaskAndBlendGlEffect.kt`: OpenGL ES shader `GlEffect` architecture for geometric masking (rect, circle, linear gradient with feather/invert) and layer blend modes.
  - `LutCubeParser.kt`: Real `.cube` 3D LUT parser computing RGB trilinear lookup samples for color grading.
  - `SceneDetector.kt`: On-device frame-difference histogram detector for automatic scene split suggestions.
  - `SrtParser.kt`: Real SRT subtitle import/export parser and serializer supporting Sinhala, Tamil, English, and full Unicode.
  - `SilenceDetector.kt`: PCM RMS energy silence detector for automatic jump-cut suggestions.
  - `ThumbnailCache.kt`: LRU disk/memory video frame extractor using `MediaMetadataRetriever`.
- `engine/ai/`: Proxy client calling your ZissTrim server endpoints (`/api/ai/suggestions`, `/api/ai/transcribe`, `/api/ai/tts`, `/api/ai/translate`). **No API keys are embedded in the Android client.**
- `ui/`: Jetpack Compose Material 3 dark/light theme with all 13 screens and thumb-friendly editing controls.

## Limitations & Engineering Notes
- **Speed & Slow Motion**: Uses Media3 playback speed scaling (`0.1x`–`10x`) with `SonicAudioProcessor` pitch preservation. Optical-flow frame interpolation is **not** claimed or simulated.
- **Export Codecs & Resolution**: 4K/60fps and HEVC export options are dynamically enabled only when `DeviceCodecChecker` confirms encoder support on the device.
- **AI Features**: Transcription, TTS, Unicode caption translation, and editing suggestions require running the ZissTrim server proxy with `GEMINI_API_KEY` configured.
- **Layered SVG Generation**: Nano Banana 3 layered SVG generation requires a paid Gemini API key on the server proxy; built-in SVG templates and local `.svg` import/export work offline.
