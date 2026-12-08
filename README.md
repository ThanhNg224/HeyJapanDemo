# HeyJapanDemo

Kotlin Android learning-app demo with lessons, search, downloads, notifications and profile screens. The app uses XML/View Binding and includes Compose support, Hilt and Retrofit. Payment-related screens are examples, not a production billing integration.

## Build and test

Use JDK 17 for Gradle and install Android SDK Platform 36. The app supports devices on API 29 or later. Use the included Gradle 8.13 wrapper, which verifies the distribution checksum.

```sh
bash ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. Run `bash ./gradlew :app:connectedDebugAndroidTest` with an emulator or device on API 29+ for instrumentation tests. Building or running JVM unit tests does not verify network integrations or device behavior.
