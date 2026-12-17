# FPS Unlocker (Android)

A small, no-root Android utility that detects supported display modes and requests a preferred refresh rate through Android's writable system settings.

## Important limitation
This does **not** bypass per-game FPS caps, modify game files, overclock the GPU, or guarantee a particular frame rate. Android/vendor firmware may ignore the global settings. A 144 Hz display can show at most 144 distinct refreshes per second, and the game must render frames fast enough.

## Build
GitHub Actions builds a debug APK automatically when code is pushed to the main branch. Open the **Actions** tab, select the latest successful **Build Android APK** run, then download the `FPSUnlocker-debug-apk` artifact.

## Install and use
1. Download and extract the APK artifact on your Android phone.
2. Install the APK. Android may ask you to allow installation from your browser or file manager.
3. Open it and tap **Grant system settings access**.
4. Allow modifying system settings.
5. Choose the highest reported refresh rate and tap **Apply**.
6. Check the phone's own display/game-space settings too.

On some phones, the vendor gaming mode controls refresh rate and overrides these values. No-root apps cannot force every game's internal FPS limit to change.
