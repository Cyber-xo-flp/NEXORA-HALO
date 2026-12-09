# NEXORA HALO 2.0

A Kotlin + Jetpack Compose Android Studio project for a locally rendered, glass-style floating island.

## Build on a computer

1. Install Android Studio, JDK 17, and Android SDK Platform 35.
2. Open the `NexoraHalo` project folder.
3. Allow Gradle sync to download the Android Gradle Plugin, Kotlin plugin, and dependencies.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Build from GitHub on a phone

The included GitHub Actions workflow builds a debug APK whenever you push to `main`, or when you manually run the workflow from the Actions tab. Upload this project to a GitHub repository, then download the `NEXORA-HALO-APK` artifact from a successful workflow run.

## App identity

- App name: NEXORA HALO
- Version: 2.0 (versionCode 2)
- Application ID: `com.nexora.halo`
- Minimum Android: 8.0 (API 26)
- Compile/target SDK: 35
- Java: 17

## Included functionality

- Floating application overlay using `WindowManager` and `TYPE_APPLICATION_OVERLAY`.
- Compose home screen and customization studio.
- Local settings persistence, eight colour presets, custom HEX colour, transparency, blur-effect setting, glow, size, radius, offsets, and animation speed.
- Battery percentage, network transport and approximate device-wide traffic rate, media-session title/play-pause, volume readout/adjustment, notification preview, expandable panel, and a 60-second in-panel timer.
- Overlay permission, notification-listener access, and Android 13+ notification permission onboarding.
- No internet permission, analytics, account, or notification upload.

## Platform limitations (not faked)

Android does not provide a universal public API for another app to inspect global screen-recording state, detect every screenshot, or reliably position an overlay around every OEM camera cutout. Screenshot notifications may appear if the device posts one and notification access is enabled. Call-state details are not independently detected; incoming-call notifications can appear through the normal notification listener. Network rate is an approximate device-wide total, not per-app throughput. The glass appearance uses translucent gradients, edge highlights, and shadow; true backdrop blur behind another app is not consistently available to third-party overlays across Android versions and manufacturers. The blur slider is currently a visual setting/fallback, not a system-wide blur control.

Some manufacturers (including Xiaomi/Redmi/POCO, Samsung, and Realme) may restrict background services. If the island disappears, allow background activity/autostart for NEXORA HALO in system settings. Camera cutout placement may need manual adjustment in the studio.

## Privacy

Notification titles and snippets are stored only in the app's private preferences to display the latest preview. They are not transmitted. The app does not request internet access.
