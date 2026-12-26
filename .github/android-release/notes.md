[**Download the universal Android APK**](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.5/TeleDrive-1.8.5-universal.apk) · [Setup guide](https://github.com/mahadi8e/TeleDriveNew/blob/main/PRIVACY_FIXES.md) · [SHA-256](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.5/TeleDrive-1.8.5-universal.apk.sha256)

One signed APK for Android 8.0 and later, including ARM64, ARMv7, x86 and x86_64.

### What's new

- **Hidden Files navigation:** authenticate once per hidden navigation session. Moving between folders, opening a preview, searching, or returning with Back no longer requires repeated fingerprint verification within the same session. Leaving Hidden Files or moving the app into the background locks it again. The device PIN, pattern or password remains supported as an alternative to fingerprint.
- **Update notice:** when the Android app enters the foreground, it checks for a newer release in this repository. Cold starts check promptly; repeated foreground entries use a short 60-second cooldown to avoid excessive network requests. The automatic-update check preference and skipped-version behavior are respected.
- The Hidden Files Lock controls access within the app; it does not independently encrypt stored files.

### Updating

Production versions 1.8.3 and 1.8.4 use the same signing certificate. Install this APK over your existing production app using Android's **Update** option; do not uninstall the working app. Keep a separate backup of important local files and recovery information. An installed older version must itself be updated to receive the improved foreground check.

The old 1.8.1 and 1.8.2 review APKs use different signatures. Save local files, unfinished uploads and the recovery passphrase, and verify backup recovery before removing a review build. The separate TeleDrive Preview may remain installed.

### Verification

- Package `com.mahadi8e.teledrive` · version code `20`
- Signing certificate SHA-256 `74c355b1af820994322dbdbd482b30cef7afa3e1b2caa7bc3beb40b699a6bb9e`
- [Regression tests and Android preview build](https://github.com/mahadi8e/TeleDriveNew/actions/runs/52005319406) · [Release build](https://github.com/mahadi8e/TeleDriveNew/actions/runs/52006669488)
