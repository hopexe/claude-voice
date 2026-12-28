# VoiceTap

**VoiceTap** is a small Android app that opens **Claude** or **ChatGPT** directly in **voice mode**, with a single tap or by saying "Hey Google, open Opus". It needs no root, Shizuku or accessibility permission, and your default assistant stays the same.

> This is a personal project. It is not affiliated with Anthropic or OpenAI. Claude, Opus, ChatGPT and the other model names belong to their owners.

## Why use it

Your default assistant, such as Gemini, stays in place for phone tasks like opening apps and changing settings. When you want to talk to Claude or ChatGPT, voice mode is one tap or one phrase away. It is useful if you want to:

- **Keep your current assistant** and still open Claude's or ChatGPT's voice mode directly.
- **Start it hands-free** by saying "Hey Google, open Opus" or "Hey Google, open Astra".
- **Automate it**, for example with MacroDroid when you connect your headphones or get in the car.

## What it does

Android only exposes the voice mode shortcut, shown when you long-press the Claude or ChatGPT icon, to the default home app and the default assistant. That is why apps such as MacroDroid can't start it directly. This app pins the shortcut to itself once, then turns it into an ordinary icon that anything can open.

## Setup

1. Download [`Claude-Voice.apk`](https://github.com/hopexe/claude-voice/raw/main/Claude-Voice.apk) and install it (Android 8.0 or later), or [build it yourself](#building).
2. Open the **VoiceTap** icon, tap "Open home app settings" and choose VoiceTap as your home app.
3. Go back to the home screen. From the list that appears, choose the shortcut that starts voice mode. If you have both Claude and ChatGPT, you can choose one for each.
4. Tap "Change home app back" and choose your own home app again.
5. Tap the **Opus** or **Astra** icon.

| Icon | What it does |
|---|---|
| Opus | Opens Claude in voice mode |
| Astra | Opens ChatGPT in voice mode. Appears once you choose a ChatGPT shortcut |
| VoiceTap | Opens the setup screen |

## Icon names

You can rename the two voice icons on the setup screen, for example if another app has the same name. Claude's can be Opus, Sonnet, Haiku or Fable, and ChatGPT's Astra, Sol, Terra or Luna. The name only changes the icon and what you say to Google Assistant or Gemini. It does not change which model answers.

After a change the old icon leaves the home screen, so add the new one from the app list. Automations that start the activities below keep working.

## Languages

The app is in English by default and switches to Turkish when the phone's language is Turkish. The shortcut names in the setup list come from the Claude and ChatGPT apps themselves.

## Automation

- **MacroDroid:** choose the icon in the "Launch Shortcut" or "Launch Application" action.
- **Others:** start the `app.voicelauncher/.Launch` activity for Claude or `app.voicelauncher/.LaunchChatGpt` for ChatGPT.

## How it works

On Android, `LauncherApps.startShortcut` is normally refused unless the calling app is the default home app. The exception is shortcuts that the calling app has itself pinned earlier. During setup this app briefly becomes the home app and pins the shortcut with `pinShortcuts`. After that it can start the shortcut without being the home app.

## Known limitations

- Claude has only been tested on Oppo (ColorOS). ChatGPT support is new and has not been tested on a phone yet.
- If the app is uninstalled or its data is cleared, setup has to be repeated. The same may apply if Claude or ChatGPT is uninstalled and reinstalled.
- It stops working if Claude or ChatGPT removes its shortcut.

## Permissions

It requests no permissions, does not access the internet and does not run in the background.

## Building

Requires `aapt`, `javac`, `dalvik-exchange` (dx), `zipalign`, `apksigner` and the Android 6.0 (API 23) `android.jar`.

```sh
KEYSTORE=/path/to/key.jks KEYSTORE_PASS=... ./build.sh /path/to/android.jar
```

This produces `Claude-Voice.apk`. You need to use your own signing key.
