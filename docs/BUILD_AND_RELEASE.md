# Build and Release — Native Android

> این سند تنظیمات و روند ساخت نسخهٔ Native اندروید درس‌یار را ثبت می‌کند.

## Project layout

The native Android Gradle project is rooted at `android/` and is implemented with Kotlin and Jetpack Compose.

## Current Android configuration

| Setting | Current value |
|---|---|
| Application ID | `com.mzarmehi1390.darsyar` |
| Namespace | `com.mzarmehi1390.darsyar` |
| minSdk | 23 (Android 6.0) |
| compileSdk | 37 |
| targetSdk | 36 |
| versionCode | 5 |
| versionName | 2.1.0 |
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

Two workflows gate `main`, where the native app lives:

`.github/workflows/android-fast-ci.yml` runs the feature-boundary script, `:app:assembleDebug`, `:app:assembleRelease`, `:app:compileDebugAndroidTestKotlin`, `:macrobenchmark:assembleDebug`, all unit tests and Lint. The release build there is a validation artifact shrunk with R8 like the release build and signed with the debug keystore because no signing secrets are supplied; it is uploaded as `darsyar-native-release-validation` for hands-on review, not as the published release.

`.github/workflows/android-native-ci.yml` (Full CI) repeats the build, unit tests and Lint, then enables KVM and runs `:app:connectedDebugAndroidTest` and `:macrobenchmark:connectedCheck` on an API 35 emulator, annotates JUnit failures, uploads emulator diagnostics, verifies the committed Room schema snapshots and uploads the debug APK. It builds the release APK and AAB too, so a green run always leaves the debug-signed validation artifact `darsyar-native-release-validation`.

`.github/workflows/android-release.yml` builds the installable release on demand, for a `v*` tag, or when `.github/release-trigger` changes; it publishes a GitHub release for the app's `versionName` (or the given tag) with `docs/RELEASE_NOTES.md`, creates the signing key on its first run, and retries only dependency downloads. Its versioned files are `DarsYar-<versionName>-release.apk`, `DarsYar-<versionName>-release.aab` and `DarsYar-<versionName>-mapping.txt`. See Release build and Create the signing key below.

The Android workflows validate only the Native Kotlin/Compose application.

### Required validation order for 2.1.0

1. Push the reviewed source change and wait for **Architecture, unit tests and lint** (Fast CI).
2. Require **Native Android Full CI** to pass on the exact same commit, including the API 35 emulator tests and Room schema check. If either gate is red, diagnose it before proceeding; an emulator infrastructure failure is not a pass.
3. Only after both gates pass, consider the signed release build. **Native Android Release** builds the APK/AAB and publishes a GitHub Release in the same run; it may also initialize the release signing identity on its first configured run. Do not run it merely as a validation step or publish until the checks pass and publication is explicitly requested. Fast/Full CI artifacts are debug-key-signed validation builds, not distributable releases.

A successful build alone does not establish release stability, signing continuity with the previously published app, or device-level data-migration readiness.

## Release build (APK and AAB)

`.github/workflows/android-release.yml` produces the installable native release.

1. Run it from **Actions → Native Android Release → Run workflow**, or change the
   number in `.github/release-trigger`. Without an explicit tag or a `v*` tag ref,
   the run publishes the GitHub release `v<versionName>` for the current commit
   (for this version `v2.1.0`) and takes its notes from `docs/RELEASE_NOTES.md`.
   A rerun replaces the assets and notes of an existing release, and when no
   explicit tag was given it moves that version tag to the commit the run built.
2. The run uploads one artifact, `darsyar-native-release`, holding the versioned
   `DarsYar-<versionName>-release.apk`, `DarsYar-<versionName>-release.aab`,
   `DarsYar-<versionName>-mapping.txt` and `RELEASE_NOTES.md`. Keep the mapping
   file: the release build is shrunk with R8, and a crash report can only be read
   back with it. The published release attaches the APK and AAB.
3. Download the artifact, unzip it on the phone and open the APK to install it.

The workflow retries only dependency downloads, because Maven Central and Google
Maven answer `429 Too Many Requests` on busy days; a compile, test, lint or
shrink failure stops the run instead of being retried.

## Create the signing key (once)

The keystore is never committed, and its passwords never enter the repository or
a chat. Only three repository secrets are needed:

1. In the repository open **Settings → Secrets and variables → Actions → New
   repository secret** and add the three values yourself, in the browser. Both name
   styles are accepted, so a secret created without the `DARSYAR_` prefix keeps
   working:

   | Value | Accepted secret names | Example |
   |---|---|---|
   | store password | `DARSYAR_KEYSTORE_PASSWORD`, `DARSHYAR_KEYSTORE_PASSWORD`, `KEYSTORE_PASSWORD` | a strong new password, at least 6 characters |
   | key alias | `DARSYAR_KEY_ALIAS`, `DARSHYAR_KEY_ALIAS`, `KEY_ALIAS` | `darsyar` |
   | key password | `DARSYAR_KEY_PASSWORD`, `DARSHYAR_KEY_PASSWORD`, `KEY_PASSWORD` | usually the same as the store password |

2. Start a release build (see Release build below). On its first run with those
   three secrets it creates `darshyar-release.keystore`, prints only its
   fingerprints, keeps it in the draft release `darshyar-signing-key`, and uploads
   it as the `darshyar-signing-key` artifact.
3. Download that artifact once and keep the keystore somewhere safe yourself. If
   the draft release or a secret is ever lost, only that copy can still sign the
   next update. Deleting the draft release and running the workflow again creates
   a brand new key, which no longer updates an app signed with the old one.

Every later release run downloads the keystore from the draft release and reads
the passwords from the secrets, so neither the file nor a password lives in the
project. `DARSYAR_KEYSTORE_BASE64`, `DARSHYAR_KEYSTORE_BASE64` or
`KEYSTORE_BASE64` is only needed when the keystore is supplied as a secret
instead of the draft release.

The first step of the run, **Check the signing secrets**, names exactly which of
the three values it did not receive and stops there instead of quietly building
with the debug key. When it reports a missing value, check that it was added on
the **Secrets** tab, not the **Variables** tab.

## Signing and in-place upgrade risk

The application ID remains unchanged, but Android only permits an in-place update when the new APK is signed with the same signing identity as the installed app (and version code is higher). The original release keystore is not assumed available in CI.

`android/app/build.gradle.kts` reads a release identity from four environment
variables and creates a `release` signing config only when all of them are present:

| Variable | Value |
|---|---|
| `DARSYAR_KEYSTORE_PATH` | keystore file, relative to `android/` or absolute |
| `DARSYAR_KEYSTORE_PASSWORD` | store password |
| `DARSYAR_KEY_ALIAS` | key alias inside the keystore |
| `DARSYAR_KEY_PASSWORD` | key password |

The `DARSHYAR_` spelling of each name is still read as a fallback.

For the release workflow the same identity is supplied as repository secrets:
`DARSYAR_KEYSTORE_PASSWORD`, `DARSYAR_KEY_ALIAS` and `DARSYAR_KEY_PASSWORD`,
or `DARSHYAR_KEYSTORE_PASSWORD`, `DARSHYAR_KEY_ALIAS` and
`DARSHYAR_KEY_PASSWORD`. Without them the run stops at its first step and names
the value it did not receive, instead of quietly signing with the debug key.

When the release APK has a different signing identity than the installed app,
Android refuses the update. Keep the data: in the installed app open
«تنظیمات» → «ساخت نسخهٔ پشتیبان», copy the JSON somewhere safe, uninstall the
app, install the release APK and restore the JSON from «بازیابی از فایل».

With all of them set, `gradle :app:assembleRelease` and `gradle :app:bundleRelease`
produce a build that can replace the published app in place, provided
`versionCode` is above the published one.

## Release checklist

- [ ] Gradle wrapper launcher and JAR committed and verified (only `gradle-wrapper.properties` is currently tracked).
- [ ] Room v5 schema export is committed and matches generated output.
- [ ] Fast CI and manually dispatched Full CI both pass on the final commit.
- [ ] minSdk/targetSdk support policy confirmed.
- [ ] Signing key created by a release run, and a copy kept outside GitHub.
- [ ] Data migration and update from the currently installed app tested on a device.
- [ ] Backup export and restore tested end-to-end on a real Android device.
- [ ] Release APK and AAB built and install-tested on supported Android versions.
- [ ] Native CI builds and validates the Kotlin/Compose app without a secondary runtime.
