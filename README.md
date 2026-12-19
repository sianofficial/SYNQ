# SYNQ Android Player — starter project

SYNQ is an Android video-player project. This first source build includes a dark landing screen, Android document-picker video selection, and Media3/ExoPlayer playback with standard playback controls.

## Current status
- [x] Android project structure (Kotlin)
- [x] Choose a local video using Android's document picker
- [x] Play selected video with Media3/Exoplayer
- [x] Standard player controls supplied by Media3
- [ ] In-app video library/history and custom gesture controls
- [ ] Subtitle/audio-track selection UI
- [ ] Real-time AI frame interpolation (not implemented in this starter)

**Important:** The 30/48/60 FPS AI interpolation feature is not present yet. A selector alone would not create frames. Real interpolation requires integrating and optimizing an actual model/runtime (for example a RIFE-family model) and validating supported device acceleration, memory, latency, and thermal performance on the target phone.

## Build
Open this folder in Android Studio (recent version), allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile SDK 35, and Media3 1.5.1.
