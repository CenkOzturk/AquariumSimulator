# AquaVille (MyAquariumSimulator)

Idle aquarium game. Kotlin + Jetpack Compose, single `:app` module.
Package: `com.kukurodev.mykukuroaquarium`. Save: DataStore + encrypted backup + Firestore (Google sign-in).

## Build

Use JDK 21. Android Studio's bundled JDK (25) does not work with this Gradle (8.13).

```bash
export JAVA_HOME=/Users/cenkozturk/.gradle/jdks/azul_systems__inc_-21-aarch64-os_x.2/zulu21.50.19-ca-jdk21.0.11-macosx_aarch64/Contents/Home
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/AquaVille-v<name>-v<code>-debug.apk
./gradlew :app:assembleRelease   # also runs R8; use it to check proguard-rules.pro
./gradlew :app:testDebugUnitTest # JVM unit tests (app/src/test)
```

`app/google-services.json` is required for the build and is gitignored. Never commit it.

## Emulator testing

```bash
ADB=~/Library/Android/sdk/platform-tools/adb
$ADB devices                                   # emulators the user already has open
$ADB -s <serial> emu avd name                  # which AVD a serial is
```

- Test on **Medium_Phone_API_36.1**. Never install on **Pixel_8a**: it has the Play Store build,
  a debug install needs an uninstall there, and that wipes its data.
- If the user already has an emulator open, use it; starting the same AVD twice fails.
- Install keeping data: `$ADB -s <serial> install -r <apk>`
- Launch: `$ADB -s <serial> shell monkey -p com.kukurodev.mykukuroaquarium -c android.intent.category.LAUNCHER 1`
- Screenshot: `$ADB -s <serial> exec-out screencap -p > shot.png` (screen is 1080x2400; scale tap coordinates
  from a resized image back to that size)
- Tap: `$ADB -s <serial> shell input tap <x> <y>`
- Crashes: `$ADB -s <serial> logcat -d -b crash`

## Decisions (intended, do not "fix")

- Reset progress (`GameManager.resetGame`) keeps `tutorialStep`, so the tutorial does not show again after a reset.
  It also keeps music and sound settings. Everything else goes back to `GameState()` defaults.
- Starting values live only in `data/GameDefaults.kt`. Cloud restore checks `coins == GameDefaults.STARTING_COINS`.
- Offline earnings: base fish income (no feed bonus) × dirt multiplier, one payout per whole minute (online stays every 15 s) since
  `GameState.lastIncomeTime`, capped at 2 h, nothing under 1 min. Credited on every return
  (`CoinLoop` → `OfflineEarningsManager`); the popup only shows it and offers x2 via a rewarded ad.
  Only coins the player taps count for the COLLECT_COIN daily task (counted in `AquariumView`, not in `addCoins`).
- `AdManager` is a stub until an ad SDK is added: debug grants the reward at once, release hides the ad button.
- Release builds strip all `android.util.Log` calls (`proguard-rules.pro`). The R8 warning about `java.lang.Object`
  methods for that rule is known and accepted.

## Known open issues (from the Nov 2026 audit, not fixed yet)

- Every `GameManager.update` writes to DataStore and Firestore, unordered (`SaveManager.save`).
- The game loop in `GameScreen` keeps running in the background (not lifecycle-aware).
- `MainMenuScreen` reloads the save from disk each time the menu is shown.
- Fish that were never fed never die (`FishLifeManager`).
- No real unit tests.
