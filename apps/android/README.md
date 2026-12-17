# Android app

The Cdm Android client is a Kotlin and Jetpack Compose app for M8. Its screen follows the visual reference at `D:\CIBI\Personal\Task`: system-aware grouped surfaces, large titles, rounded cards, and indigo accents. The app has a searchable, filtered download list, Settings, and an add sheet that accepts up to 50 direct URLs or magnets pasted one per line.

The Rust `core-api` engine is connected through a versioned JSON JNI bridge. The app supports HTTP(S) downloads, magnet links, local and remote `.torrent` files, share intents, pause/resume/cancel, torrent restoration, Wi-Fi-only policy, foreground downloads, WorkManager recovery, SAF folder export, Media3 playback, torrent streaming, and picture-in-picture.

The in-app browser can open or search a page, capture direct download links, and probe the current page plus observed media URLs in the Video flavor. When yt-dlp finds supported downloadable media, Cdm shows the title and available quality choices. When it cannot, it explains that the site may be unsupported, require sign-in, or use protected media. WebView and yt-dlp do not share signed-in cookies, and DRM-protected media is not downloadable. Users should only save media they own or are authorized to download.

## Distribution flavors

| Variant | Application ID | Video-site downloads | Distribution use |
| --- | --- | --- | --- |
| `standard` | `com.cibi.cdm` | Excluded | F-Droid and direct APK; this is the no-video-site variant |
| `video` | `com.cibi.cdm.video` | yt-dlp plus FFmpeg | Direct sideload; do not publish this variant to Google Play |

The video flavor embeds the MIT `yt-dlp-android` library and the LGPL-3.0 `ffmpeg-kit-full` shared libraries. It offers 480p, 720p, and 1080p source selection, merges separate audio/video streams, and shows when a newer yt-dlp library version is available. The library does not support replacing yt-dlp in place; update the pinned dependency and publish a new Cdm Video APK. License and corresponding-source details are in `app/src/main/assets/opensource/THIRD-PARTY-NOTICES.txt` and `docs/adr/0001-license.md`.

## Build

Install JDK 17, Android SDK platform 36, Android NDK 27.2.12479018, Rust target `aarch64-linux-android`, and `cargo-ndk` 4.1.2 or newer. On Windows, set the SDK path and build either or both variants:

```powershell
$env:ANDROID_HOME = 'D:\Android\Sdk'
./gradlew.bat assembleStandardDebug
./gradlew.bat assembleVideoDebug
```

The Gradle `preBuild` task compiles and packages the Rust `arm64-v8a` library. Debug APKs are written to:

- `app/build/outputs/apk/standard/debug/app-standard-debug.apk`
- `app/build/outputs/apk/video/debug/app-video-debug.apk`

For signed release builds, set `CDM_ANDROID_KEYSTORE`, `CDM_ANDROID_STORE_PASSWORD`, `CDM_ANDROID_KEY_ALIAS`, and `CDM_ANDROID_KEY_PASSWORD` in the build environment, then run `assembleStandardRelease` or `assembleVideoRelease`. Without all four values, Gradle produces unsigned release APKs. Keep these values and the keystore outside the repository. F-Droid build metadata is provided for the standard flavor in `metadata/com.cibi.cdm.yml`.

## Checks

CI (`.github/workflows/android.yml`) runs these on every Android or Rust change:

```powershell
./gradlew.bat ktlintFormat                      # fix Kotlin formatting
./gradlew.bat ktlintCheck                       # verify Kotlin formatting and style
./gradlew.bat testStandardDebugUnitTest        # link parsing and bounded metadata reader
./gradlew.bat lintStandardDebug lintVideoDebug  # Android Lint
```

## Scope

Android phone-to-PC pairing, macOS/Linux ports, and the GPUI mobile experiment are M9 work, outside the M8 Android app.


## 1DM comparison and React Native migration

Use the [developer’s 1DM listing](https://play.google.com/store/apps/details?id=idm.internet.download.manager) as a workflow reference, not a claim of feature parity.

| Workflow | Cdm Android status |
| --- | --- |
| Direct files, pause/resume, magnets and torrent files | Existing native queue, Rust engine, foreground service, and recovery worker |
| Paste many URLs | The add sheet accepts up to 50 nonblank lines, validates the whole input, deduplicates exact URLs, and submits them in order. An item that the engine rejects does not prevent later items from being submitted. |
| Find downloads | File name search works with the All, Active, Done, Torrents, and Video filters. |
| Browser and authorized video | WebView direct-link capture and optional yt-dlp probing in the Video flavor. Cdm does not use browser sign-in cookies for yt-dlp or download DRM-protected media. |
| Text-file import, pattern-based batches, refreshing expired source URLs | Not implemented by this work. Pasting lines is not the same as file or pattern import. |
| Browser ad blocking and privacy modes | Do not claim 1DM parity. These need their own browser review and tests. |

The production Android UI is Kotlin/Compose. No React Native runtime or replacement UI is included here. For an incremental port, start with a read-only download queue screen inside the existing Android app, following [Integration with Existing Apps](https://reactnative.dev/docs/integration-with-existing-apps/). Expose snapshots and task events through one typed [Turbo Native Module](https://reactnative.dev/docs/turbo-native-modules-android), keeping the Kotlin repository as the sole owner of the Rust engine and persistence. Use decimal strings for byte counts and task IDs in the JavaScript contract to avoid 64-bit precision loss. Let Android keep foreground execution, WorkManager recovery, content grants/SAF, Wi-Fi policy, WebView, Media3/PiP, and flavor boundaries. Do not ship the RN screen by default until both flavors build, an ARM64 device passes queue/restart/offline/share checks, and APK size and launch time are measured against Compose.

Manual device checks for these changes: paste two authorized file URLs plus a repeated URL and verify one queue item per unique link; include an invalid line and confirm nothing is enqueued; paste two links while Wi-Fi-only is enabled and Wi-Fi is off; share one valid local torrent through a content URI; verify a file over 8 MiB is refused. Check queue search/filter combinations and the empty state with large font sizes. These checks require an Android device or emulator.
