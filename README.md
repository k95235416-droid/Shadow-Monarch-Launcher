# Shadow Monarch Launcher

Native Android launcher foundation for Minecraft Java Edition with an original Shadow Monarch-inspired visual theme.

**Current status: Stage 2 in progress.** The app can fetch Mojang's official release/snapshot version manifest and persist a selected version. Version selection does not install game files or make PLAY launchable.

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
- Persistent nickname, RAM allocation, graphics preset, resolution, and selected version
- Persistent local offline profiles with profile selection and creation
- Settings screen
- Safe RAM slider with a 1–2 GB recommendation for 4 GB devices
- Official Mojang release and snapshot catalog with explicit loading and retry errors
- PLAY remains unavailable until a compatible Android Java runtime, installed game files, and renderer are implemented

## Explicit limitations

- Selecting a catalog version only saves its ID; it does not install or launch Minecraft.
- No Microsoft account authentication is implemented; profiles are offline only.
- Version metadata, client JARs, libraries, assets, native libraries, and checksums are not downloaded yet.
- No compatible Java runtime, game process, renderer, or input bridge is installed.
- Mods, resource packs, shaders, and HUD controls are not yet implemented.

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

## Next implementation steps

Continue toward a real launch by downloading and verifying official version metadata and game files, then integrate and validate an Android-compatible Java runtime and renderer. Do not mark PLAY available until an actual game launch succeeds.
