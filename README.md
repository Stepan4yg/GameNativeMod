# GameNativeMod

GameNativeMod is a fork of [GameNative](https://github.com/utkarshdalal/GameNative) that adds touch and gamepad controls.
GameNative runs compatible PC games from Steam, Epic Games, GOG, and Amazon libraries locally on Android and supports cloud saves
for compatible games.

[GameNativeMod releases](https://github.com/Stepan4yg/GameNativeMod/releases) · [Upstream GameNative releases](https://github.com/utkarshdalal/GameNative/releases) · [Game compatibility](https://gamenative.app/compatibility)

## What this fork adds

- **Trackpad vibration.** Edit an on-screen **Trackpad** and enable **Vibrate on movement** to feel short pulses while sliding
  your finger. Each trackpad stores its own pulse duration and intensity. Vibration is off by default. Devices without amplitude
  control use the system vibration strength.
- **Long presses and swipes on on-screen buttons.** In the controls editor, assign separate actions to a short press, a long press,
  and each of the four swipe directions. A long press triggers after 300 ms. If you assign a long press or swipe, the short press
  triggers when you release the button. Assigning a swipe disables camera rotation from that button. Existing profiles keep their bindings.
- **Right-button dragging (experimental).** In the touch gesture settings, enable **Long Press**, select **Right Click** with **Hold**
  behavior, and turn on **Drag with the right mouse button held (experimental)**. Once the long press triggers, slide your finger to move
  the pointer while holding down the right mouse button.
- **Stick-controlled cursor with automatic return (experimental).** Open the **Experimental** tab in Settings or select **Experimental**
  in the in-game quick menu. Choose the screen center, a custom point, or **Free** (default). The stick moves the cursor relative to
  that point and returns it there on release. In **Free** mode, each tilt starts from the current cursor position. For a custom point,
  set X from the left and Y from the top as percentages of the game screen. You can choose the left or right stick and adjust the
  movement radius, dead zone, and vertical inversion. Tilt the selected stick or drag across the sensitivity graph to preview
  cursor travel as a percentage of the radius before screen-edge clipping. The curve applies to all three return modes. Use 1.0
  for linear movement, a higher value for finer control near center, or a lower value for a faster response.

## Installation

Download an APK from the [fork's releases page](https://github.com/Stepan4yg/GameNativeMod/releases) if a build is available, or build it
from source using the instructions below. After installing the APK, open the app, sign in to your store account, and install a game
from your library.

| Variant | Minimum Android version | APK architectures |
| --- | --- | --- |
| Modern | Android 10 (API 29) | `arm64-v8a` |
| Legacy | Android 8.0 (API 26) | `arm64-v8a`, `armeabi-v7a` |

## Build from source

You need Git, JDK 17, Android SDK Platform 36, Build Tools 35.0.0, NDK 27.3.13750724, and CMake 3.22.1.
Open the project in Android Studio or set `sdk.dir` to your Android SDK path in the root `local.properties` file.

Run the following commands in PowerShell.

```powershell
git clone https://github.com/Stepan4yg/GameNativeMod.git
cd GameNativeMod
git -c core.longpaths=true submodule update --init --recursive
.\gradlew.bat :app:assembleModernDebug
```

The Modern debug APK is written to `app/build/outputs/apk/modern/debug/app-modern-debug.apk`.
For Legacy, run `.\gradlew.bat :app:assembleLegacyDebug`. The APK is written to `app/build/outputs/apk/legacy/debug/app-legacy-debug.apk`.

On Linux and macOS, initialize submodules with `git submodule update --init --recursive` and use `./gradlew` for Gradle commands.

To run the unit tests in PowerShell, use the following command.

```powershell
.\gradlew.bat :app:testModernDebugUnitTest :app:testLegacyDebugUnitTest
```

## GameNative documentation and community

- [FAQ](FAQ.md)
- [Contributing guide](CONTRIBUTING.md)
- [Privacy policy](PrivacyPolicy/README.md)
- [Upstream GameNative Discord](https://discord.gg/2hKv4VfZfE)

AI tools assisted in the development of this fork.

## License

GameNative was developed by the upstream GameNative team and its contributors. The code is licensed under the [GNU GPL v3](LICENSE).
See [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES) for information about third-party components.
