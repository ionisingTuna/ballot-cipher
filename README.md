# Ballot Cipher

> Promo video: [Watch the 8 second promo](promo/promo.mp4)

An offline, pass-the-phone Android prototype for casual polls. Write a question, add the choices, set the number of voters, then pass one device around. Each voter sees a fresh choice screen and the final screen shows totals only.

The app has no server, network permission, voter accounts or vote history. Polls are not saved to app storage or backed up. In-progress polls are lost if Android ends the process. This is not encrypted, identity-verified, coercion-resistant or designed for real elections. Use it for low-stakes group decisions only.

## Screenshots

Set up a poll, cast a vote, then see the totals.

<p>
  <img src="./poll-setup.png" alt="Poll setup with three lunch choices and three voters" width="240">
  <img src="./cast-a-vote.png" alt="First voter selecting Tacos from three choices" width="240">
  <img src="./poll-results.png" alt="Results showing two votes for Tacos, one for Pizza and none for Falafel" width="240">
</p>

Captured from the app running in an Android emulator using a sample poll. Regular builds still block screenshots during polls and on the results screen.

## Build and check

Use JDK 17 and install Android SDK Platform 36 and Build Tools 35.0.0 through Android Studio. Set `ANDROID_HOME` to the SDK path, or let Android Studio generate a local `local.properties` file. Run:

```sh
./gradlew assembleDebug lintDebug testDebugUnitTest
```

Install the debug APK at `app/build/outputs/apk/debug/app-debug.apk` on an Android 5.0 (API 21) or newer phone or emulator. On Windows, use `gradlew.bat`.

The older Corona SDK prototype remains under `corona/ballot-cipher` for reference. It is not part of the Android build.

## Code architecture

```mermaid
flowchart TD
    Setup["MainActivity: enter question, choices and voter count"] --> Poll["Poll.java: validate choices and keep counts in memory"]
    Vote["MainActivity: one choice per turn on the same device"] --> Poll
    Poll -->|"When all votes are cast"| Results["ResultActivity: display aggregate counts"]
    Results -->|"New poll"| Setup
```

This describes the Java Android app. The separate `corona/ballot-cipher` prototype is not in the Gradle build.

## Local setup

```mermaid
flowchart TD
    Repo["Clone this repository"] --> SDK["Install JDK 17, Android SDK 36 and Build Tools 35.0.0"]
    SDK --> Gradle["Run the included Gradle wrapper"]
    Gradle --> Verify["assembleDebug, lintDebug and testDebugUnitTest"]
    Verify --> APK["Install the debug APK on Android API 21 or later"]
```
