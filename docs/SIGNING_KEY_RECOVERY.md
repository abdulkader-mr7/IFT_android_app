# Signing Key Recovery

The local upload keystore is private release infrastructure.

## Files To Protect

- `keystores/ift-release-upload.jks`
- `release-keystore.properties`

Both files are ignored by git. Back them up in a secure password manager or encrypted storage.

## Password-Protected Backup Zip

Create a password-protected backup zip:

```bash
scripts/backup-release-secrets.sh
```

The default output folder is ignored by git:

```text
release-secrets-backups/
```

Restore from a backup zip:

```bash
scripts/restore-release-secrets.sh path/to/ift-release-secrets.zip
```

Store the zip in cloud storage only if the password is strong and kept somewhere separate from that cloud account. Do not share the zip link and the password through the same channel.

## If The Keystore Is Lost

If the app uses Google Play App Signing, request an upload key reset from Play Console. Google can continue signing installed app updates with the app signing key, but future uploads will need a new upload key registered with Play.

If the app does not use Google Play App Signing and the production signing key is lost, future updates to the same package may not be possible.

## Creating A Replacement Upload Key

Only do this when Play Console asks for a new upload key:

```bash
keytool -genkeypair \
  -v \
  -keystore keystores/ift-release-upload.jks \
  -storetype JKS \
  -alias ift-release \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

After generating a replacement key, update `release-keystore.properties` with the new passwords.
