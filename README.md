# SAHARA — Senior Care, Simplified

SAHARA is a frontend-only senior-care demo with a native Android app written in
Kotlin and Jetpack Compose, plus a browser-based HTML live preview.

## Android app

Open this project in Android Studio and run the `app` configuration, or build a
debug APK from the project root:

```sh
./gradlew assembleDebug
```

The Android app runs without a backend. Sign-in is a local demo flow: enter a
phone number and any six digits on the verification screen. Profiles, help
requests, and SOS actions are not sent to a server.

## HTML live preview

Open [`preview/index.html`](preview/index.html) in a browser. The preview keeps
its demo profile and help requests in that browser's local storage.

There are no backend services or database integrations in this project.
