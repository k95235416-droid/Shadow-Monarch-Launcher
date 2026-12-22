# Shadow Monarch Launcher

Android launcher foundation for Minecraft Java Edition with an original Shadow Monarch-inspired visual theme.

**Current status: Stage 1 foundation only.** The application has no Minecraft catalog, Java runtime, downloader, renderer, or real launch implementation.

## Technology

- Kotlin and native Android
- Jetpack Compose and Material 3
- Gradle Kotlin DSL
- DataStore for settings
- Room for local player profiles
- Coroutines
- Minimum SDK 26 (Android 8.0)
- Target SDK 35

## Current functionality

- Landscape-first Compose home screen and portrait-compatible layout
- Original dark purple/blue launcher theme, splash screen, and adaptive launcher icon
- Default offline profile: `SungJinWoo`
- Minecraft Java username validation
- Persistent nickname, RAM allocation, graphics preset, resolution, and version placeholder
- Persistent local offline profiles with profile selection and creation
- Settings screen
- Safe RAM slider with a 1–2 GB recommendation for 4 GB devices
- Clearly unavailable version catalog and PLAY status

## Explicit limitations

- PLAY does not start Minecraft.
- No Microsoft account authentication is implemented.
- No official Minecraft version metadata is downloaded.
- No Java runtime is installed or selected.
- No game files, libraries, assets, native libraries, renderer, or input bridge are installed.
- These components are intentionally deferred to later stages.

## Build locally

Requirements:

1. JDK 17
2. Android SDK platform 35 and build tools 35.0.0

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Memory guidance

For a 4 GB RAM Redmi 10C, use 1–2 GB for Minecraft Java. Do not allocate all device RAM. Android and system services need memory for stability and thermal control.

## Next stage

Stage 2 will add the official Minecraft version manifest, metadata parsing, download management, checksum verification, storage checks, and installed-version state.
