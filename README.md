<p align="center">
  <img src=".github/readme/cover.svg" width="100%" alt="TeleDriveNew · Back up your Android folders to a private channel in your Telegram account">
</p>

<p align="center">
  <a href="https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.1-review.1/TeleDrive-1.8.1-universal-review.apk"><img src=".github/readme/download.svg" width="310" alt="Download the Android APK (106.8 MB)"></a>
</p>

<p align="center">
  <strong>v1.8.1</strong> · Android 8+ · Preview
</p>

<p align="center">
  <a href="https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.1-review.1/TeleDrive-1.8.1-universal-review.apk" title="Download the APK"><img src=".github/readme/link-download.svg" alt="Download" width="28%" height="40"></a><a href="PRIVACY_FIXES.md" title="Setup and privacy guide"><img src=".github/readme/link-guide.svg" alt="Guide" width="20%" height="40"></a><a href="https://github.com/mahadi8e/TeleDriveNew/releases/tag/v1.8.1-review.1" title="Release notes"><img src=".github/readme/link-release.svg" alt="Release" width="25%" height="40"></a><a href="https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.1-review.1/TeleDrive-1.8.1-universal-review.apk.sha256" title="Download the SHA-256 checksum"><img src=".github/readme/link-checksum.svg" alt="SHA-256" width="26%" height="40"></a>
</p>

Choose the folders you want to back up, browse photos and files from one place, and restore them from your own private Telegram channel. You can start a backup manually or let Android wait for charging and an unmetered connection.

<p align="center">
  <a href="website/assets/screens/1-900.webp"><img src="website/assets/screens/1-480.webp" width="23%" alt="Home and backup status"></a>
  <a href="website/assets/screens/2-900.webp"><img src="website/assets/screens/2-480.webp" width="23%" alt="Files and folders"></a>
  <a href="website/assets/screens/3-900.webp"><img src="website/assets/screens/3-480.webp" width="23%" alt="Photo and video gallery"></a>
  <a href="website/assets/screens/4-900.webp"><img src="website/assets/screens/4-480.webp" width="23%" alt="Backup and security settings"></a>
</p>

## Your first backup

1. [Download the APK](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.1-review.1/TeleDrive-1.8.1-universal-review.apk) and open it on Android. The universal APK covers ARM64, ARMv7, x86 and x86_64. No GitHub account is required.
2. Get your own **API ID** and **API hash** from [Telegram’s API development tools](https://my.telegram.org/apps). Enter them in TeleDrive and sign in to Telegram.
3. Select a **private channel** you own, with no other members or linked discussion group.
4. Open **Settings → Security → Encrypt uploads**. Save the recovery passphrase somewhere safe. If you already have an encrypted drive, restore its key first.
5. Try one small file. Download it again and open it before enabling automatic backups for the rest of your folders.

> [!IMPORTANT]
> This preview uses a test signing key. Android may reject an update signed with a different key. Keep your local files and recovery passphrase safe before changing installations. For this edition, use [TeleDriveNew releases](https://github.com/mahadi8e/TeleDriveNew/releases). The built-in update check still points to the original TeleDrive project.

## What you control

| Setting | What it does |
| --- | --- |
| Uploads | In the 1.8.1 download, confirm your choice for each drive. In 1.8.2, new drives start with **Encrypt uploads** off. Telegram can read files, names and previews when it is off. [How the switch works](docs/BACKUPS.md#protect-your-files) |
| Scheduling | Choose folders, set network and charging rules, and enable automatic backup, then add instant backup if needed. Manual uploads work with automatic backup off. |
| Local data | Browse the local index while offline. File names and paths are stored in the app’s local database. Keep a separate copy of important originals. |

[Recovery](docs/BACKUPS.md) · [Setup and privacy](PRIVACY_FIXES.md)

<details>
<summary><strong>Verify the download</strong></summary>

The [Android build](https://github.com/mahadi8e/TeleDriveNew/actions/runs/51266827004) produced this APK from [`ad72446`](https://github.com/mahadi8e/TeleDriveNew/commit/ad72446e7edca71b17be02f615af7e1a6b849cce). The package is `com.mahadi8e.teledrive`, version code `16`. CI checked the APK signature and package name. This build has not been tested on a physical device.

Download the [checksum](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.1-review.1/TeleDrive-1.8.1-universal-review.apk.sha256) into the same folder as the APK. On Linux, run

```sh
sha256sum -c TeleDrive-1.8.1-universal-review.apk.sha256
```

The expected SHA-256 is

```text
162ebdb1648432f5d48115c47913894e4154ca05583d1827bcacad745c64af2e
```

</details>

## Project

[Build](docs/DEVELOPMENT.md) · [Bugs](https://github.com/mahadi8e/TeleDriveNew/issues/new?template=bug_report.yml) · [Feature requests](https://github.com/mahadi8e/TeleDriveNew/issues/new?template=feature_request.yml)

Please keep API credentials, sign-in codes, passphrases and personal files out of public issues.

TeleDriveNew builds on [TeleDrive by Mahmud0808](https://github.com/Mahmud0808/TeleDrive). This repository publishes the Android edition with changes to upload consent, channel checks and backup controls. It also includes the desktop source. The project is independent of Telegram.

[Apache 2.0](LICENSE) · [TDLib](https://github.com/tdlib/td) · [Wrapper](https://github.com/tdlibx/td)

TDLib uses BSL-1.0. Its Android wrapper uses Apache-2.0.
