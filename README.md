<p align="center"><img src="docs/images/mark.svg" alt="MP4 Video Splitter" width="76"></p>

<h1 align="center">MP4 Video Splitter</h1>

<p align="center"><strong>English</strong>  ·  <a href="docs/README.zh-TW.md">繁體中文</a>  ·  <a href="docs/README.zh-CN.md">简体中文</a>  ·  <a href="docs/README.ja.md">日本語</a>  ·  <a href="docs/README.ko.md">한국어</a>  ·  <a href="docs/README.fr.md">Français</a>  ·  <a href="docs/README.es.md">Español</a></p>

<p align="center"><strong>Split an MP4 into shorter clips on Android. Keep the original video and audio streams without re-encoding.</strong></p>

<p align="center"><a href="https://github.com/7mentori/MP4VideoSplitter/releases/download/v1.1.0/MP4VideoSplitter-v1.1.0.apk"><strong>↓ Download APK · v1.1.0</strong></a> &nbsp; · &nbsp; <a href="https://github.com/7mentori/MP4VideoSplitter/releases/tag/v1.1.0">Release notes</a> &nbsp; · &nbsp; Android 10+</p>

| Choose a video | Preview and split | Settings |
| :---: | :---: | :---: |
| ![Select an MP4 on the home screen](docs/images/en/home.png) | ![Preview Sunset.mp4 and set the number of clips](docs/images/en/preview.png) | ![Language and appearance settings in dark mode](docs/images/en/settings.png) |

_These screenshots show a 12-second demo video, `Sunset.mp4`, on an Android 15 emulator._

## Install

Download the signed APK above on an Android 10 or newer device. Open it and approve installation for this source if Android asks.

> The stable release uses the tested Beta 4 APK unchanged. Android displays `1.1.0-beta.4`. Beta 4 users already have this build. Beta 3 can update directly. For v1.0.1, back up important videos and uninstall the old app first because the signing key changed. Beta 1 and 2 are separate preview installs.

## Make your first cut

1. Tap **Choose video** and select an MP4 from the system picker. Play or pause the preview. Tap the filename for resolution, frame rate and track details.
2. Pick **Equal parts** (2–10 clips) or **Duration** (seconds per clip). Adjust the slider and review the timeline before you start.
3. Tap **Start splitting**. Keep the app visible and the screen on. Open `Movies/VideoSplitter/` in your file manager to play the saved clips.

### Try it with 12 seconds

| Mode | Setting | Approximate clip lengths |
| --- | --- | --- |
| Equal parts | 3 clips | 4 s + 4 s + 4 s |
| Duration | 5 seconds | 5 s + 5 s + 2 s |

<details>
<summary>See the two split modes and the result</summary>

| Equal parts | Fixed duration | Saved clips |
| :---: | :---: | :---: |
| ![Three equal sections on the timeline](docs/images/en/plan.png) | ![Five-second clips and a shorter final clip](docs/images/en/duration.png) | ![Confirmation and output directory after splitting](docs/images/en/done.png) |

</details>

The last clip keeps any remaining time. With three clips, look for these files. A suffix such as `_2` avoids overwriting an existing name.

```text
Movies/VideoSplitter/
├── Sunset_001.mp4
├── Sunset_002.mp4
└── Sunset_003.mp4
```

## Language and appearance

Tap the gear at the top right. Choose **Light**, **Dark** or **Follow system**. The language can follow Android independently or use English, Traditional Chinese, Simplified Chinese or Japanese. Changes are saved automatically. On Android 13 and up, the language also syncs with Android’s per-app settings.

## What to expect

- **Input** — One H.264/AVC or H.265/HEVC video track in MP4, with optional AAC audio. Encrypted samples, other audio formats and multiple video tracks are unsupported.
- **Timing** — Cuts align to keyframes. Actual lengths and AAC boundaries may differ slightly. If keyframes are too far apart, use fewer or longer clips. Backward timestamps, sometimes caused by B-frames, can prevent export.
- **Output** — Cancelling, switching apps or locking the screen can stop the job. Finished clips remain and the unfinished clip is removed. The app checks tracks, initial keyframes and duration. Check playback and sync before deleting the source. Camera metadata and HDR information may not be preserved.

## Build and test

Use JDK 17+, Android SDK 37 and an installed Gradle 9.7.0 from the project root. The repository has no Gradle wrapper.

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

Debug APK → `app/build/outputs/apk/debug/app-debug.apk`

Release signing uses local Gradle properties. Keep credentials out of the repository.

```text
~/.gradle/gradle.properties
  MP4SPLITTER_STORE_FILE
  MP4SPLITTER_STORE_PASSWORD
  MP4SPLITTER_KEY_ALIAS
  MP4SPLITTER_KEY_PASSWORD
```

[Android · 技術說明（繁體中文）](docs/android.zh-TW.md)
