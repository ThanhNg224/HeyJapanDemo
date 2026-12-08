# HeyJapanDemo

A native Android demo of a Japanese-learning app, built around a lesson catalog and a download manager. The main screens use Kotlin, XML layouts, View Binding, and AndroidX Navigation.

## What to explore

- **Lessons:** Follow data from Retrofit/OkHttp and Room through a repository and use case into a ViewModel, then into lesson rows in the UI.
- **Downloads:** Follow the separate lesson-detail request, file storage, and per-lesson download state in the download manager.
- **Other screens:** Browse the search, profile, notification, and payment UI. The payment screen is a demo and does not establish production billing support.

Read the [lesson data-flow walkthrough](DATA_FLOW_DOCUMENTATION.md), then jump into [feature code](app/src/main/java/com/example/demoHeyJapan/feature/), [shared data and dependency setup](app/src/main/java/com/example/demoHeyJapan/core/), or [screen resources](app/src/main/res/).

## Build and test

Use **JDK 17**, **Android SDK Platform 36**, and the included checksum-pinned **Gradle 8.13** wrapper. The app requires **Android 10 (API 29)** or newer.

```sh
bash ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The APK is generated under `app/build/outputs/apk/debug/`. For the instrumentation suite, connect an API 29+ emulator or device and run:

```sh
bash ./gradlew :app:connectedDebugAndroidTest
```

Catalog and download flows depend on the configured HeyJapan endpoints. A static build or unit test does not establish API availability, offline playback, or billing behavior.
