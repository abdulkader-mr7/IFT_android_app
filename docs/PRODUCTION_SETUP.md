# Production Setup

This project is configured to build a signed Android App Bundle for Google Play.

## App Identity

- App name: IFT Tamil Quran
- Application ID: `in.iftchennai.tamilquran`
- Namespace: `com.tamilquran.ift`
- Current version code: `6`
- Current version name: `2.0.0`
- Minimum Android version: API 26
- Target Android version: API 36

## Release Signing

Release signing is controlled by `release-keystore.properties` at the project root. That file is ignored by git and contains the private keystore credentials for this machine.

The checked-in template is:

```properties
IFT_RELEASE_STORE_FILE=keystores/ift-release-upload.jks
IFT_RELEASE_STORE_PASSWORD=replace-with-store-password
IFT_RELEASE_KEY_ALIAS=ift-release
IFT_RELEASE_KEY_PASSWORD=replace-with-key-password
```

The Gradle release build also accepts the same values as environment variables, which is useful for CI/CD.

## Local Production Files

- Keystore: `keystores/ift-release-upload.jks`
- Local signing credentials: `release-keystore.properties`
- Release AAB output: `app/build/outputs/bundle/release/app-release.aab`

Keep both the JKS file and the passwords backed up securely. Losing the upload key can block future app updates unless Play App Signing key reset is available for the app.

Create a password-protected backup zip for cloud storage:

```bash
scripts/backup-release-secrets.sh
```

Restore release signing files from a backup zip:

```bash
scripts/restore-release-secrets.sh path/to/ift-release-secrets.zip
```

Keep the zip password somewhere separate from the cloud account where the backup zip is stored. Do not share the zip link and the password through the same channel.

## Production Build Commands

Run tests:

```bash
./gradlew test
```

Build the signed Android App Bundle:

```bash
./gradlew bundleRelease
```

The bundle is generated at:

```text
app/build/outputs/bundle/release/app-release.aab
```

## Before Every Store Release

1. Increase `versionCode` in `app/build.gradle.kts`.
2. Update `versionName` if the public app version changes.
3. Run unit tests.
4. Build `bundleRelease`.
5. Upload the generated `.aab` file to Google Play Console.
6. Keep the generated release notes and final AAB checksum with the release record.
