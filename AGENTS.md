# Agent guide

I Hear You is a single-module Android app (Kotlin, Compose) for hearing-aid control and voice
notes. Read `README.md` (features, build), `PRODUCT.md` (what the app is for) and `DESIGN.md`
(look) before changing behaviour. `docs/VOICE-NOTES.md` covers the recording, transcription and
White Noise path.

## Toolchain

- **JDK 21** (17 also works). Gradle 8.x cannot run on Android Studio's bundled JDK 25; it fails
  with an error that is only the Java version number.
  `export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home`
- Android SDK with compileSdk 36 (`ANDROID_HOME`, usually `~/Library/Android/sdk`).
- MarmotKit (MDK's Kotlin bindings and native libraries, ~180 MB) is not committed. Fetch it
  first in every fresh checkout or worktree: `./tools/marmotkit/fetch.sh`. It verifies the
  sha256 pinned in `tools/marmotkit/marmotkit-<version>.sha256`.

## The check

Run this before every commit; it must end with `BUILD SUCCESSFUL`:

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease
```

The release APK is signed only when `~/.apk-signing-keystore/signing.properties` exists.
Verify the certificate of every release build:

```sh
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --print-certs app/build/outputs/apk/release/app-release.apk | grep SHA-256
# must be 79750fb49349ec3729be5a3e825507a15e47c6d987e854ae91d5d50a20b3a24d (the shared publisher key)
```

`app/lint.xml` ignores lint's "file too large" error for the generated MarmotKit binding only.

## Bumping MarmotKit

1. Read every integration guide between the two versions (`docs/integration/` in
   marmot-protocol/mdk): breaking Kotlin API changes, one-way account database migrations,
   wire changes.
2. Download `marmotkit-android-<version>.zip` from the `marmotkit-v<version>` release, check it
   against the release's `.zip.sha256`, and write that line to
   `tools/marmotkit/marmotkit-<version>.sha256`. Change the default `VERSION` in `fetch.sh`.
3. Bump Third Ear and Nostrautica's Android app in the same wave; the three apps share the pin.
4. Every MarmotKit release since 0.19 migrates the account database one way. A build with an
   older MarmotKit cannot open it again. Test the upgrade on a phone that already has groups:
   install the new APK over the old one, open a group, send and receive a voice note, restart.

## Releases

A release is a GitHub release with the signed APK attached as `i-hear-you-<version>.apk`
(there is no release CI). Zapstore reads it from there (`zapstore.yaml`). Bump `versionCode`
and `versionName` in `app/build.gradle.kts` first, and add the version to `CHANGELOG.md`.
