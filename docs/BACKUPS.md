# Backups and recovery

[Overview](../README.md) · [Privacy guide](../PRIVACY_FIXES.md)

## Choose the destination

Each drive uses a Telegram channel. Keep it private, with your account as the only member and no linked discussion group. If an upload pauses because TeleDrive cannot confirm the destination, check the signed-in account and the channel membership before retrying.

You can use separate drives for different folders. Check the destination and encryption setting on each drive.

## Protect your files

In 1.8.2, check **Settings → Security → Encrypt uploads** for each drive before uploading. The setting applies to manual uploads and automatic backups.

- **Off** is the default for a new drive. Files keep their original contents and names. Telegram can read them and their previews. Version 1.8.1 also requires **Allow unencrypted uploads** the first time.
- **On** encrypts files on your device. Set a recovery passphrase or restore the existing key. If the key becomes unavailable, uploads stop until you restore it or explicitly turn the switch off.

Keep the passphrase separately. On another device, sign in to the same Telegram account and restore the drive key with that passphrase. Test recovery with a small file before relying on the backup.

- **In the channel** · Encryption covers new uploads, names, captions and folder details. File sizes and message times can still be visible. Changing the setting does not rewrite earlier uploads.
- **On Android** · The local file index contains readable names, paths and hashes inside the app’s storage. Anyone with a copy of this database may see those details.
- **On a new phone** · Keep access to the old device and a separate copy of your files until you can open a restored file. The recovery passphrase cannot be reset.

The app uses Telegram for backups. Its optional update check contacts GitHub. You can turn off automatic update checks in Settings.

## Control background work

Start with a manual upload. For automatic backups, select folders and choose the schedule. The unmetered network setting follows Android’s network classification. You can also require the phone to be charging.

Instant backup is a separate option that works with automatic backup. Turning automatic backup off can still leave manual transfers, Telegram sync and maintenance running.

## Bring existing files into a drive

You can forward a Telegram **document** from Saved Messages or another chat to the drive channel and refresh TeleDrive. Compressed media messages may be skipped.

Forwarding bypasses TeleDrive’s upload encryption. To encrypt an existing file, download the original and upload it through TeleDrive with encryption enabled.

Forwarded documents appear at the drive root. The first move, rename or trash action can overwrite the original caption. Because TeleDrive did not read the file during forwarding, its duplicate check may miss a later upload of the same file.

## Large files and transfers

TeleDrive splits large uploads across Telegram messages and reassembles them when you download through the app. A paused upload can restart its current part. For a single-part file, that can mean starting again.

After restoring, check the downloaded file, including its size and contents, before removing any original.
