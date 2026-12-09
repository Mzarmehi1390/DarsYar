# Build and Release — Native Android

> The native build foundation is under construction. This document records current configuration, not a release-ready claim.

## Project layout

The native Android Gradle project is rooted at `android/`. The legacy Flutter source remains in the repository as the functional reference and migration source; the new Gradle settings no longer include the Flutter Gradle plugin.

## Current Android configuration

| Setting | Current value |
|---|---|
| Application ID | `com.mzarmehi1390.darsyar` |
| Namespace | `com.mzarmehi1390.darsyar` |
| minSdk | 23 (Android 6.0) |
| compileSdk | 37 |
| targetSdk | 36 |
| versionCode | 2 |
| versionName | 1.1.0 |
| JDK | 17 |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.5.0 |
| Kotlin | 2.2.21 |

## Build from a developer machine

Requirements:
- JDK 17.
- Android SDK with API 37 platform and Build Tools 37.0.0.
- Gradle 9.6.0 available on PATH.
- Android SDK environment variables configured.

From repository root:

```bash
cd android
gradle --no-daemon :app:assembleDebug
gradle --no-daemon test
gradle --no-daemon lint
```

The repository currently contains Gradle wrapper properties but does not yet track the Gradle wrapper launcher scripts/JAR. Until the wrapper is added and verified, use an installed Gradle 9.6.0 distribution.

## CI

Two workflows gate this branch:

`.github/workflows/android-fast-ci.yml` runs the feature-boundary script, `:app:assembleDebug`, `:app:assembleRelease`, `:app:compileDebugAndroidTestKotlin`, `:macrobenchmark:assembleDebug`, all unit tests and Lint. The release build there is a validation artifact signed with the debug keystore and unminified; it is uploaded as `darsyar-native-release-validation` for hands-on review and is not distributable.

`.github/workflows/android-native-ci.yml` (Full CI) repeats the build, unit tests and Lint, then enables KVM and runs `:app:connectedDebugAndroidTest` and `:macrobenchmark:connectedCheck` on an API 35 emulator, annotates JUnit failures, uploads emulator diagnostics, verifies the committed Room schema snapshots and uploads the debug APK.

The old Flutter CI remains on main and is not evidence of native build health.

## Signing and in-place upgrade risk

The application ID remains unchanged, but Android only permits an in-place update when the new APK is signed with the same signing identity as the installed app (and version code is higher). The original release keystore is not assumed available in CI.

`android/app/build.gradle.kts` reads a release identity from four environment
variables and creates a `release` signing config only when all of them are present:

| Variable | Value |
|---|---|
| `DARSHYAR_KEYSTORE_PATH` | keystore file, relative to `android/` or absolute |
| `DARSHYAR_KEYSTORE_PASSWORD` | store password |
| `DARSHYAR_KEY_ALIAS` | key alias inside the keystore |
| `DARSHYAR_KEY_PASSWORD` | key password |

With them set, `gradle :app:assembleRelease` and `gradle :app:bundleRelease`
produce a build that can replace the published app in place, provided
`versionCode` is above the published one. Without them the same tasks still run
and produce the debug-signed validation artifact, which cannot replace a
store-signed install. Never commit the keystore or its passwords.

## Release checklist

- [ ] Gradle wrapper launcher and JAR committed and verified (only `gradle-wrapper.properties` is currently tracked).
- [ ] Room v5 schema export is committed and matches generated output.
- [ ] Fast CI and manually dispatched Full CI both pass on the final commit.
- [ ] minSdk/targetSdk support policy confirmed.
- [ ] Original release signing identity verified.
- [ ] Migration from the last Flutter release tested on a device.
- [ ] Backup export and restore tested end-to-end on a real Android device.
- [ ] Release APK and AAB built and install-tested on supported Android versions.
- [ ] No Flutter runtime or Dart build step is required by native CI.
