# Ballot Cipher

An offline, pass-the-phone Android prototype for casual polls. Write a question, add the choices, set the number of voters, then pass one device around. Each voter sees a fresh choice screen and the final screen shows totals only.

The app has no server, network permission, voter accounts or vote history. Polls are not saved to app storage or backed up. In-progress polls are lost if Android ends the process. This is not encrypted, identity-verified, coercion-resistant or designed for real elections. Use it for low-stakes group decisions only.

## Build and check

Use JDK 17 and install Android SDK Platform 36 and Build Tools 35.0.0 through Android Studio. Set `ANDROID_HOME` to the SDK path, or let Android Studio generate a local `local.properties` file. Run:

```sh
./gradlew assembleDebug lintDebug testDebugUnitTest
```

Install the debug APK at `app/build/outputs/apk/debug/app-debug.apk` on an Android 5.0 (API 21) or newer phone or emulator. On Windows, use `gradlew.bat`.

The older Corona SDK prototype remains under `corona/ballot-cipher` for reference. It is not part of the Android build.
