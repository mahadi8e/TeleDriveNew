# Developing TeleDriveNew

[Overview](../README.md) · [Privacy](../PRIVACY_FIXES.md) · [CI build](https://github.com/mahadi8e/TeleDriveNew/actions/runs/51266827004)

## Android

Use JDK 25 for the Gradle daemon, JDK 21 for the project toolchain, and Android SDK platform 37.2. The repository includes the Gradle wrapper. Keep personal Telegram credentials out of source files and enter them in the app.

```sh
git clone https://github.com/mahadi8e/TeleDriveNew.git
cd TeleDriveNew
./gradlew :android:assembleReview -PsplitAbis=false
```

The APK appears under `android/build/outputs/apk/review/`. The review variant uses release optimizations and a local debug signing key. A local build can have a different signature from the published APK.

For a side-by-side test, run `./gradlew :android:assemblePreview -PsplitAbis=false`. Install the APK in `android/build/outputs/apk/preview/`. **TeleDrive Preview** uses `com.mahadi8e.teledrive.preview` with separate local storage. Sign in again, select the correct drive and restore any existing key before testing encrypted backups. Keep automatic backups active in only one installation to avoid duplicate transfers.

The [APK workflow](../.github/workflows/android-apk.yml) builds and verifies both variants when the version catalog or workflow changes on main. You can also start it in GitHub Actions.

### Include the FFmpeg audio decoder

The command above uses the standard Android decoders. The published build also includes the optional FFmpeg extension for AC3, EAC3 and DTS. The [build workflow](https://github.com/mahadi8e/TeleDriveNew/blob/ad72446e7edca71b17be02f615af7e1a6b849cce/.github/workflows/android-apk.yml) runs the [decoder build](../.github/actions/build-ffmpeg-decoder/action.yml) first and installs the AAR into the runner’s local Maven repository. With that AAR available, run

```sh
./gradlew :android:assembleReview -PsplitAbis=false -PwithFfmpegDecoder
```

For the exact source used by the public APK, see the [review tag](https://github.com/mahadi8e/TeleDriveNew/tree/v1.8.1-review.1). The release contains the original CI binary and a separate SHA-256 checksum.

## Code map

| Module | Responsibilities |
| --- | --- |
| [android](../android) | Android entry point, Keystore, MediaStore, background workers and Media3 |
| [shared](../shared) | Storage, encryption, Telegram clients, transfers, sync and database |
| [ui](../ui) | Compose screens, view models, themes and translations |
| [desktop](../desktop) | Desktop shell, platform key storage, scheduling and packaging |

Keep Telegram client types inside the Telegram layer. Add tests alongside changes to backup decisions, recovery or transfers.

## Checks

Run the relevant tasks from the repository root. Connected tests require an emulator or device.

```sh
./gradlew :shared:desktopTest :ui:desktopTest
./gradlew :android:testDebugUnitTest :android:lintDebug
./gradlew :android:connectedDebugAndroidTest
./gradlew :desktop:test
```

## Desktop source

Run `./gradlew :desktop:run` on a supported desktop. The Android preview release includes only the Android installer.

## Desktop packaging

Desktop packaging requires a full JDK with `jpackage`.
Set the JDK path with a `desktopJavaHome` property in your global
`~/.gradle/gradle.properties`. Run the task for your platform.

```bash
./gradlew :desktop:packageMsi           # Windows installer
./gradlew :desktop:packageExe           # Windows installer as .exe
./gradlew :desktop:packageDebUser       # Linux .deb with system dependencies
./gradlew :desktop:packageRpmUser       # Linux .rpm with system dependencies
./gradlew :desktop:packageAppImage      # Linux AppImage for any distro
./gradlew :desktop:packageDmg           # macOS disk image
./gradlew :desktop:createDistributable  # portable app folder
```

`packageDebUser` produces `desktop/build/deb/teledrive_<version>_amd64.deb`. It
embeds a JVM runtime via jlink and declares its Debian dependencies, so end
users only need `sudo apt install ./teledrive_<version>_amd64.deb`. On Linux, the package manager installs libVLC as a dependency.

`packageAppImage` produces
`desktop/build/appimage/TeleDrive-<version>-x86_64.AppImage` from the same app
folder and bundles the libVLC installed on the build machine along with the
libraries its plugins need. It runs
[`desktop/packaging/linux/build-appimage.sh`](../desktop/packaging/linux/build-appimage.sh),
which needs `patchelf`, `desktop-file-utils`, the `libvlc5`, `libvlccore9`,
`vlc-plugin-base` and `vlc-plugin-video-output` packages,
[linuxdeploy](https://github.com/linuxdeploy/linuxdeploy) and
[appimagetool](https://github.com/AppImage/appimagetool). Put the last two on
the `PATH`, or pass `-Plinuxdeploy=/path/to/linuxdeploy` and
`-Pappimagetool=/path/to/appimagetool`. Build on the oldest distro you want to
support, since the bundled libraries set the minimum glibc. The upstream workflow uses Ubuntu 22.04.

## Original project guides

These translations describe the upstream project. Use [this repository’s releases](https://github.com/mahadi8e/TeleDriveNew/releases) for TeleDriveNew downloads.

<p><a href="README.id.md">Bahasa Indonesia</a> · <a href="README.de.md">Deutsch</a> · <a href="README.es.md">Español</a> · <a href="README.fr.md">Français</a> · <a href="README.it.md">Italiano</a> · <a href="README.pl.md">Polski</a> · <a href="README.pt-BR.md">Português (Brasil)</a> · <a href="README.vi.md">Tiếng Việt</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.ru.md">Русский</a> · <a href="README.uk.md">Українська</a> · <a href="README.ar.md">العربية</a> · <a href="README.fa.md">فارسی</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ja.md">日本語</a> · <a href="README.zh-CN.md">简体中文</a> · <a href="README.ko.md">한국어</a></p>
