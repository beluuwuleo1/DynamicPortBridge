# Dynamic Port Bridge

A small Android companion that displays selected app notifications in a Dynamic Port-inspired floating pill. It is designed to **complement**, not replace or modify, TECNO's built-in Dynamic Port.

> **Important:** This app creates its own Android overlay. It does not inject content into TECNO's private Dynamic Port interface. Direct integration is not established and may require Transsion's private, signature-protected APIs.

## Features

- Reads notifications only after you explicitly enable Android Notification Access.
- Shows a black, camera-centered capsule at the top edge of the display, using Android's display-cutout window mode where supported.
- Animates from a compact camera-island state into an expanded notification state, then springs back to compact before dismissal.
- Tapping the compact pill expands it; tapping the expanded pill opens the originating notification when its PendingIntent is available.
- Uses a reserved center gap so notification text sits to either side of the front-camera area.
- Filters ongoing notifications, group summaries, calls, navigation, transport/media, service notifications, and Transsion/System UI/phone packages to reduce duplicate events.
- Notification text stays on-device; the app has no Internet permission.

## Install

1. Download **DynamicPortBridge-debug.apk** from the latest [GitHub Release](https://github.com/beluuwuleo1/DynamicPortBridge/releases).
2. Install it on Android 8.0 or newer.
3. Open **Dynamic Port Bridge**.
4. Tap **Grant notification access** and enable the app.
5. Tap **Allow display over other apps** and allow it.
6. Use **Show test pill** to verify overlay permission.

Android requires these permissions to be granted manually. Notification access can reveal private notification content, so only enable it if you trust the app.

## Duplicate filtering

The first version uses conservative heuristics: it skips ongoing notifications, group summaries, and call/navigation/transport/service categories, plus known Transsion, System UI, and phone packages. Android does not expose a universal flag saying "TECNO Dynamic Port already displayed this notification", so duplicate suppression cannot be perfect. The camera cutout's exact size and the overlay's top inset also vary by device and firmware; the camera-island alignment must be verified on the target TECNO phone.

## Build

Requires JDK 17, Android SDK 35, and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Every push to `main` runs the Android build and publishes the APK as a GitHub Release. You can also run the workflow manually from the Actions tab.

## Privacy

The app does not request Internet access, store notification content, or upload it. Notification content is read in memory to render the pill.

## Compatibility

- Minimum Android: 8.0 (API 26)
- Target SDK: 35
- Built with Android Gradle Plugin 8.7.3

## License

Apache License 2.0 (see [LICENSE](LICENSE)).
