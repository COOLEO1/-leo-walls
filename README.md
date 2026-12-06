# ChargeScope

A lightweight Android battery dashboard built with Kotlin and Jetpack Compose.

ChargeScope reads live battery information from Android's BatteryManager and ACTION_BATTERY_CHANGED broadcast. It starts with a 5,000 mAh capacity preset for the Huawei Y6p.

## Features

- Battery percentage and charging state
- Charging source: AC, USB, wireless, dock or battery
- Battery voltage and temperature
- Instantaneous and average battery current when exposed by the device
- Battery charge counter when exposed by the device
- Estimated time to full using measured current and a slowdown buffer above 80%
- Editable capacity setting, saved locally
- Custom ChargeScope launcher icon
- GitHub Actions debug APK build

## Technical details

- Minimum Android: 6.0 (API 23)
- Compile / target SDK: 35
- Kotlin, Jetpack Compose, Android Gradle Plugin 8.7.3
- Gradle 8.9 and JDK 17
- No special permissions are needed for these battery readings.
- Some manufacturers do not expose all current / charge-counter properties. Unsupported readings are shown as unavailable, not zero.
- The time estimate is approximate. It uses live current and applies a 1.7x buffer to the remaining portion above 80%, where charging commonly slows.
- Default battery capacity: 5,000 mAh. Change it in the app if needed.

## Build locally

Run `gradle assembleDebug`.

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

Push to `main` or manually run **Build ChargeScope APK** in the Actions tab. Download the `ChargeScope-debug` artifact.

## Personal project

This repository was repurposed from LEO WALLS. The wallpaper implementation has been removed from the active application.
