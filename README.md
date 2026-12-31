# Black Box

Black Box is the Android companion app for the ESP32-S3 "Black Box" wearable locket prototype. The app shows device status, voice and SOS logs, and settings for local-only capture. All audio work is designed to stay on the phone and the locket. No cloud is needed.

This repository holds the new Black Box version (Compose, Kotlin). It replaces the old prototype.

## Download the APK

**Direct download for your phone:**

https://github.com/yuvraj-sw/tech-expo/releases/download/latest/app-release.apk

Or open the release page and tap `app-release.apk`:

https://github.com/yuvraj-sw/tech-expo/releases/latest

Each push to `main` builds a new APK and replaces the file in the `latest` release, so this link always gives the newest build.

## Install on your phone

1. Open the download link on your phone.
2. Download `app-release.apk`.
3. Open the file from your Downloads or notification bar.
4. If Android asks, allow "Install unknown apps" for your browser.
5. Tap **Install** and then **Open**.

The app needs Android 7.0 (API 24) or newer. It asks for Nearby Devices (Bluetooth) and Notification permission at first start.

This APK is signed with a test key, not a store key. It is good for testing on your own phone. It is not ready for Google Play.

## What the app does

- **Dashboard**: shows locket connection, battery, recording state, pending SD files, and a manual sync button. It has demo switches to test the connection and recording states.
- **Logs**: shows sample voice, manual, and SOS entries. You can search, filter, bookmark, delete (hold to confirm), expand, play a waveform, and make a local summary.
- **Settings**: sets the BLE address, Wi-Fi transfer IP, sample rate, auto-sync, storage limit, SOS contact and action, voice trigger, and local AI options.

The locket link, the file sync, and the local summary are **simulated** in this version. You can test all screens without hardware. The BLE and Wi-Fi code from the protocol notes in `LocketSyncRepository.kt` is not connected yet.

## Not ready yet

- Real Bluetooth LE and Wi-Fi transfer to the ESP32-S3 locket.
- Real audio recording, playback, and WAV export.
- On-device transcription and summaries.
- A release signing key for the Play Store.
- Saving logs and settings changes across app restarts (settings use DataStore, logs are sample data in memory).

## Build from source

You need Android Studio (or JDK 17 and the Android SDK) with Android SDK Platform 37.

```bash
git clone https://github.com/yuvraj-sw/tech-expo.git
cd tech-expo
./gradlew assembleRelease
```

The APK is written to `app/build/outputs/apk/release/app-release.apk`.

The GitHub Actions workflow in `.github/workflows/build.yml` does the same steps on every push to `main` and adds the APK to the `latest` release.

## Project layout

```
app/src/main/java/com/example/
  MainActivity.kt          Entry screen
  BlackBoxApp.kt           Application class and channels
  data/model/              Data classes
  data/preferences/        DataStore settings
  data/repository/         Locket sync stub and sample logs
  service/                 Foreground sync service
  ui/                      Root navigation, theme, components
  ui/screens/              Dashboard, Logs, Settings screens and ViewModels
app/src/main/res/          Icons, fonts, strings, theme
```

## Tech stack

Kotlin, Jetpack Compose with Material 3, Navigation Compose, DataStore Preferences, Kotlin Coroutines, Gradle 9.3.1, Android Gradle Plugin 9.1.1.

## License

MIT License. See [LICENSE](LICENSE).
