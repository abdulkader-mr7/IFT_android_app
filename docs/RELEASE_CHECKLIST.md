# Release Checklist

Use this checklist before uploading a production build.

## Build Readiness

- [ ] Confirm app name, launcher icon, and package ID are correct.
- [ ] Confirm `versionCode` is higher than the last Play Store release.
- [ ] Confirm `versionName` matches the planned public release.
- [ ] Confirm `release-keystore.properties` exists locally.
- [ ] Confirm `keystores/ift-release-upload.jks` exists locally.
- [ ] Run `./gradlew test`.
- [ ] Run `./gradlew bundleRelease`.

## Manual App QA

- [ ] Fresh install opens without crash.
- [ ] Quran database loads from bundled assets.
- [ ] Sura index opens and navigation works.
- [ ] Ayah reader displays Tamil and Arabic text correctly.
- [ ] Search works for Tamil input.
- [ ] Bookmarks/favorites persist after app restart.
- [ ] Settings persist after app restart.
- [ ] Books and Samarasam sections handle network success and failure.
- [ ] External links open expected destinations.

## Play Console Upload

- [ ] Upload `app/build/outputs/bundle/release/app-release.aab`.
- [ ] Review Play Console warnings.
- [ ] Add release notes.
- [ ] Complete content rating, data safety, target audience, and privacy policy requirements.
- [ ] Roll out first to internal testing before production.

## Release Archive

Store these outside the repository:

- Final `.aab`
- AAB SHA-256 checksum
- Release notes
- Screenshots used in the Play listing
- Keystore backup location confirmation
