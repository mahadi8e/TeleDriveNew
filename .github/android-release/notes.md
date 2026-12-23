[**Download the universal Android APK**](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.3/TeleDrive-1.8.3-universal.apk) · [Setup guide](https://github.com/mahadi8e/TeleDriveNew/blob/main/PRIVACY_FIXES.md) · [SHA-256](https://github.com/mahadi8e/TeleDriveNew/releases/download/v1.8.3/TeleDrive-1.8.3-universal.apk.sha256)

One APK for Android 8.0 and later, including ARM64, ARMv7, x86 and x86_64.

### What changed

- **Encrypt uploads** now controls manual uploads and automatic backups for each drive. New drives start with encryption off. Telegram can read the files, names and previews you send in this mode.
- Turn the switch on under **Settings → Security → Encryption** to encrypt new uploads on your device. If the key is missing, encrypted uploads stop until you restore it or turn encryption off.
- The Android app checks this repository for updates. Starting with 1.8.3, production releases use a dedicated signing key.

### Moving from a test build

The 1.8.1 and 1.8.2 review APKs use different test signatures. Save all local files, unfinished uploads and your recovery passphrase. Verify that you can recover your backups before removing a review build. Then install this APK and sign in again. The separate **TeleDrive Preview** can stay installed. Avoid running automatic backups for the same folders in both apps.

For future updates, install the newer signed APK over 1.8.3. Android will ask you to confirm the update.

### Verify

- Package `com.mahadi8e.teledrive` · version code `18`
- Signing certificate SHA-256 `74c355b1af820994322dbdbd482b30cef7afa3e1b2caa7bc3beb40b699a6bb9e`
- [Release build](https://github.com/mahadi8e/TeleDriveNew/actions/runs/51330717932)
