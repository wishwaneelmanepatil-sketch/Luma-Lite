# Luma Lite

**Luma Lite** (formerly *Victus Tune*) — a lightweight, fast Android music player and online streaming app built with **Kotlin**, **Jetpack Compose**, **Media3**, and an edge-to-edge **matte dark AMOLED** UI.

> Current release: **beta 0.5**

---

## Features

- **Unified Local & Online Audio**: Play local MediaStore audio files (MP3, FLAC, WAV, M4A, OGG) and stream YouTube Music online under a single unified domain model.
- **Online Discovery & Streaming (InnerTube + NewPipeExtractor)**:
  - Explore Trending music, Quick Picks, New Albums, Playlists, and Artists with auto-radio queuing.
  - Real-time stream resolution with selectable audio quality (`Auto`, `High`, `Medium`, `Low`) and `SimpleCache` offline disk caching (256MB / 512MB / 1GB).
- **InnerTube Synced Lyrics & Depth-of-Field UI**:
  - Two-step InnerTube lyrics resolution with synced timed lines, plain fallback, and Room offline caching.
  - Bold Apple Music–inspired typography with razor-sharp active line focus, smooth blur falloff, and vertical fade edges.
- **A-B Section Loop & Customizable Sliders**:
  - Seamless ExoPlayer `PlayerMessage` looping between draggable `A` and `B` markers with precision ±0.5s nudges.
  - Four Canvas scrubber styles (`Squiggly`, `Waveform`, `Minimal`, `Thick Pill`) with Dynamic cover-art vs Monochrome modes.
- **Matte Dark AMOLED Design**: Deep `#0B0B0E` canvas with elevated matte surfaces, floating pill navigation dock, queue drag-and-drop reordering, 5-band Equalizer, and Sleep Timer.

---

## Tech Stack

- **UI**: Kotlin, Jetpack Compose Material 3, Edge-to-Edge matte design
- **Audio Engine**: AndroidX Media3 (`ExoPlayer`, `MediaSession`, `SimpleCache`)
- **Online Streaming**: InnerTube API + NewPipeExtractor
- **Persistence**: Room Database (with KSP) & Jetpack DataStore Preferences
- **Image Loading**: Coil Compose + AndroidX Palette

---

## Building & Testing

```bash
./gradlew testDebugUnitTest assembleRelease
```

The signed release APK is output to `app/build/outputs/apk/release/app-release.apk`.
