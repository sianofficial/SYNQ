# SYNQ Android Player — starter project

SYNQ is an Android video-player project. This first source build includes a dark landing screen, Android document-picker video selection, and Media3/ExoPlayer playback with standard playback controls.

## Current status
- [x] Android project structure (Kotlin)
- [x] Choose a local video using Android's document picker
- [x] Play selected video with Media3/Exoplayer
- [x] Standard player controls supplied by Media3
- [x] In-app video history and custom gesture controls
- [x] Subtitle/audio-track selection UI
- [ ] Real-time AI frame interpolation (not implemented in this starter)

The recent-video list stores document-picker permissions on-device, keeps the
20 most recently opened videos, and can be cleared from the home screen.
During playback, double-tap the left/right side to seek 10 seconds; swipe
horizontally to seek, swipe vertically on the left to adjust brightness, and
swipe vertically on the right to adjust volume. The lower control area is
reserved for the standard Media3 controls. When the selected video has audio
or subtitle tracks, the **Tracks** button opens Media3's track selector; the
subtitle selector also offers a disable option.

**Important:** The 30/48/60 FPS AI interpolation feature is not present yet. A selector alone would not create frames. Real interpolation requires integrating and optimizing an actual model/runtime (for example a RIFE-family model) and validating supported device acceleration, memory, latency, and thermal performance on the target phone.

## Build
Open this folder in Android Studio (recent version), allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile SDK 35, and Media3 1.5.1.
