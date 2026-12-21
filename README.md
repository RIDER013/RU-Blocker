# RU Blocker — Transparent Terminal Launcher

RU Blocker is an Android home-launcher style terminal interface. It uses the device wallpaper as the background and displays a text-only command prompt.

## Features
- Can be selected as the Android default Home app.
- Wallpaper-visible translucent terminal screen with no solid dashboard panels.
- Lists launchable apps with `apps`.
- Launches an installed app by its visible name with `open <app name>`.
- `activity` reports the most recent foreground app event available through Android Usage Access. It does not reveal every background process or what another app is doing internally.
- `wallpaper` opens Android wallpaper settings.
- Includes an optional text-only transparent keyboard input method. The user must enable/select it in Android Settings; Android does not allow an app to silently replace the default keyboard.

## Commands
- `help`
- `apps`
- `open <app name>`
- `activity`
- `wallpaper`
- `clear`

## First-time setup
1. Install RU Blocker and open it.
2. When Android asks which Home app to use, choose RU Blocker and select Always. If no chooser appears, open Settings > Apps > Default apps > Home app and select RU Blocker.
3. To use the optional transparent keyboard, open Settings > System > Languages & input > On-screen keyboard (wording varies by device), enable **RU Transparent Terminal Keyboard**, then select it as the current keyboard.
4. Run `activity` and grant Usage Access only if you want the recent foreground-app report.

## Android limitations
- Android requires the user to choose the default launcher and keyboard in system settings; RU Blocker cannot set either silently.
- The terminal can launch apps but is not an unrestricted PC shell and cannot run arbitrary Android/Linux system commands.
- Android restricts visibility into background processes. The activity command reports available recent foreground-app events, not every app's private activity or internal work.
- Wallpaper visibility and transparent IME rendering can vary by Android version and device vendor. Verify on the target phone before relying on it.

## Build
GitHub Actions builds the debug APK using JDK 17, Gradle 8.9, and Android SDK 35.
