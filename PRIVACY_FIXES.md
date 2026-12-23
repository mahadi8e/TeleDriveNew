# TeleDrive 1.8.1 · Setup and privacy guide

[Download](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.1-review.1/TeleDrive-1.8.1-universal-review.apk) · [Release](https://github.com/mahadi8e/TeleDriveNew/releases/tag/v1.8.1-review.1) · [Home](README.md)

The 106.8 MB universal APK works on Android 8.0 or later. One download covers ARM64, ARMv7, x86 and x86_64. You can download it without a GitHub account.

## Install and sign in

1. Open the downloaded APK and install it. Look for **TeleDrive** on your phone.
2. Get your own **API ID** and **API hash** from [Telegram’s API development tools](https://my.telegram.org/apps). Enter them in TeleDrive and sign in to Telegram.
3. Keep login codes, API credentials, QR codes, recovery passphrases and private files out of public issues and screenshots.

> [!IMPORTANT]
> This preview uses a test signing key. Android may reject an update if the installed app uses a different signing key. Save your local files and recovery passphrase before removing an existing installation. Use [TeleDriveNew releases](https://github.com/mahadi8e/TeleDriveNew/releases) for this edition. The in-app update check still points to the original TeleDrive project.

## Back up your first file

These steps apply to the 1.8.1 download. In [1.8.2](docs/BACKUPS.md#protect-your-files), new drives upload normally with **Encrypt uploads** off. To encrypt your files, turn it on before starting a backup.

1. **Choose a channel.** Use a private Telegram channel that you own. Uploads stop if the channel has other members or a linked discussion group. Create a separate drive if needed.
2. **Choose encryption.** Open **Settings → Security → Encrypt uploads**. For an existing encrypted drive, restore the key with your original passphrase. Save the passphrase somewhere safe. Uploads pause until the app knows your choice and has any required key.
3. **Check what Telegram can read.** Choosing **Allow unencrypted uploads** sends future files, names and previews without TeleDrive encryption. Turning encryption on later leaves earlier uploads unchanged.
4. **Choose folders and network rules.** Enable automatic backup if you want a schedule. Instant backup requires a separate opt-in. With automatic backup off, you can still use **Backup now** or upload files manually.
5. **Test recovery.** Upload one small file, download it and open it. Keep a separate copy of important originals and your recovery passphrase.

[Backup and recovery details](docs/BACKUPS.md)

## How the backup checks work

- **Encryption.** TeleDrive checks the drive’s settings before sending files, file parts, previews, captions, copies, folders or indexes. Encrypted drives no longer publish a new plaintext index.
- **Destination.** Queued work must match the backup folder, session and destination. The Telegram client checks channel ownership, privacy and membership. If a check fails, the upload pauses instead of switching channels.
- **File replacement.** Scanning a changed file leaves the previous backup in place. Before replacing it, the app checks the size and a sample from the start of the uploaded parts. If verification is incomplete, the app keeps the previous copy.
- **Stopping backups.** Turning off automatic backup stops unfinished automatic jobs. Data that Telegram already received may remain there. Manual transfers, sync and maintenance can still run.
- **Background work.** The app checks charging, low battery, network and folder conditions. Android determines whether a connection counts as unmetered.
- **Sign-in and logs.** Android keeps the sign-in QR link inside the app. You can scan it from a device already signed in to Telegram. The app masks sensitive screens, login codes and the API hash. New debug log files omit raw messages and stack traces.
- **Storage.** The app retains Room schema 30 and the migration from 29 to 30. It also preserves download-folder exclusions, caption changes and checks for incomplete file parts.

## Verification and limits

The backup code review identified Telegram as the upload destination. The app separately contacts GitHub for update checks, which you can disable in Settings. These checks used synthetic files and simulated Telegram responses. Live network traffic, real Telegram accounts and phone battery use have not been tested.

The isolated JVM checks passed 408 shared and database tests, 18 selected Android module tests and 2 onboarding tests. Queue tests covered manual uploads behind 199, 200 and 201 automatic jobs. A synthetic version 30 database opened successfully. The Android and desktop Telegram clients and Android background workers also compiled separately. Some checks used test substitutes for generated resources.

## Published build

The [Android build](https://github.com/mahadi8e/TeleDriveNew/actions/runs/51266827004) verified the APK signature and package name. The package is `com.mahadi8e.teledrive`, version code `16`. Full lint, all UI screens, sign-in and a real backup on a physical phone still need testing.

[Source](https://github.com/mahadi8e/TeleDriveNew/tree/v1.8.1-review.1) · [SHA-256](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.1-review.1/TeleDrive-1.8.1-universal-review.apk.sha256) · [Build](docs/DEVELOPMENT.md)
