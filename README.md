# Claude Voice

**Claude Voice** is a small Android app that opens the Claude app directly in **voice mode**, with a single tap or by saying "Hey Google, open Opus". It needs no root, Shizuku or accessibility permission, and your default assistant stays the same.

> This is a personal project. It is not an official Anthropic app and is not affiliated with Anthropic. Claude and Opus are names used by Anthropic.

## Why use it

Your default assistant, such as Gemini, stays in place for phone tasks like opening apps and changing settings. When you want to talk to Claude, voice mode is one tap or one phrase away. It is useful if you want to:

- **Keep your current assistant** and still open Claude's voice mode directly.
- **Start it hands-free** by saying "Hey Google, open Opus".
- **Automate it**, for example with MacroDroid when you connect your headphones or get in the car.

If you already use Claude as your default assistant and that works for you, you probably don't need this app.

## What it does

Android only exposes the "Start voice mode" shortcut, shown when you long-press the Claude icon, to the default home app and the default assistant. That is why apps such as MacroDroid can't start it directly. This app pins the shortcut to itself once, then turns it into an ordinary icon that anything can open.

## Setup

1. Download [`Claude-Voice.apk`](https://github.com/hopexe/claude-voice/raw/main/Claude-Voice.apk) and install it (Android 8.0 or later), or [build it yourself](#building).
2. Open the **Claude Voice** icon, tap "Open home app settings" and choose Claude Voice as your home app.
3. Go back to the home screen. From the list that appears, choose the shortcut that starts voice mode.
4. Tap "Change home app back" and choose your own home app again.
5. Tap the **Opus** icon.

| Icon | What it does |
|---|---|
| Opus | Opens Claude in voice mode |
| Claude Voice | Opens the setup screen |

## Languages

The app is in English by default and switches to Turkish when the phone's language is Turkish. The shortcut names in the setup list come from the Claude app itself.

## Automation

- **MacroDroid:** choose Opus in the "Launch Application" or "Launch Shortcut" action.
- **Others:** start the `app.voicelauncher/.Launch` activity.

## How it works

On Android, `LauncherApps.startShortcut` is normally refused unless the calling app is the default home app. The exception is shortcuts that the calling app has itself pinned earlier. During setup this app briefly becomes the home app and pins the shortcut with `pinShortcuts`. After that it can start the shortcut without being the home app.

## Known limitations

- Only tested on Oppo (ColorOS).
- If the app is uninstalled or its data is cleared, setup has to be repeated. The same may apply if Claude is uninstalled and reinstalled.
- It stops working if Claude removes this shortcut.

## Permissions

It requests no permissions, does not access the internet and does not run in the background.

## Building

Requires `aapt`, `javac`, `dalvik-exchange` (dx), `zipalign`, `apksigner` and the Android 6.0 (API 23) `android.jar`.

```sh
KEYSTORE=/path/to/key.jks KEYSTORE_PASS=... ./build.sh /path/to/android.jar
```

This produces `Claude-Voice.apk`. You need to use your own signing key.
