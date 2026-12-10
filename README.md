# Adaptive Widgets

A lightweight Android app that creates independent, vertically scrollable app-grid widgets.

## Features
- Multiple independent widget instances, each configured by its own AppWidget ID.
- RemoteViews + RemoteViewsService + GridView collection for actual launcher-hosted scrolling.
- Per-widget app selection and search.
- 2–6 columns, app ordering controls, label visibility, icon size and spacing.
- Dark glass, AMOLED black and subtle transparent-style backgrounds.
- Launcher resize callbacks recalculate grid cell sizing and spacing.
- App package validation at refresh time; uninstalled apps are omitted safely.
- Android 8.0+ (API 26), Kotlin, Jetpack Compose configuration UI.

## Build
Open this repository in Android Studio (JDK 17, Android SDK 35), or run:
```bash
gradle assembleDebug
gradle assembleRelease
```
The GitHub Actions workflow builds both APK variants and publishes them as the `Adaptive-Widgets-APKs` artifact.

## Install and use
1. Install the debug APK or signed release APK.
2. Open **Adaptive Widgets** and tap **Add widget to Home Screen** (the launcher must support pinned widgets).
3. Select apps and configure columns, icon size, spacing, labels and background.
4. Resize the widget from the launcher. Tap the widget's blank area to edit its configuration.
5. Add more instances for separate app groups.

## Implementation notes
- Android App Widgets cannot host arbitrary Compose UI. The widget surface therefore uses RemoteViews collection widgets; Compose is used only for the app and configuration screens.
- GridView provides vertical scrolling within the widget's allocated bounds. Actual gesture/resize behavior remains launcher-dependent.
- API 31+ supports per-item icon layout resizing; Android 8–11 uses a compact fixed icon fallback.
- Release signing currently uses the local debug signing configuration for sideloadable test builds. Replace it with a private production keystore before publishing to an app store.
- This repository build has not been physically validated on every launcher/device combination. Honor MagicOS, One UI, HyperOS and Pixel Launcher still require device-level verification.

## Permissions
The app declares package visibility access so it can list launchable installed apps. It does not use background services, location, contacts, or network permissions.
