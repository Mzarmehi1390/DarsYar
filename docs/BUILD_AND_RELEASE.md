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

`.github/workflows/android-release.yml` first requires Fast CI and Full CI to pass for the exact commit, then builds the signed APK/AAB, checks the published signing identity and version progression, and verifies install/update from v2.0.0 on an API 35 emulator. A manual run is validation-only by default and uploads artifacts without publishing; publishing requires the explicit `Publish release` input. The release-trigger file remains an explicit publish request. The original keystore is fetched from the unpublished signing-key draft into runner temporary storage; passwords and alias remain in Actions secrets. The keystore is never committed or uploaded as a build artifact. Its versioned files are `DarsYar-<versionName>-release.apk`, `DarsYar-<versionName>-release.aab` and `DarsYar-<versionName>-mapping.txt`. See Release build and Signing identity below.

The Android workflows validate only the Native Kotlin/Compose application.

### Required validation order for 2.1.0

1. Push the reviewed source change and require **Architecture, unit tests and lint** (Fast CI) to pass. The Full CI job waits for that exact commit's Fast CI result before building or testing.
2. Require **Native Android Full CI** to pass on the same commit, including API 35 navigation/process-recovery and compact/dark/high-text compatibility instrumentation, macrobenchmark and committed Room schema checks. Its test suite covers Room persistence, full/selective backup and restore, reminder scheduling and the granted notification-permission path. If either gate is red, diagnose it before proceeding; an emulator infrastructure failure is not a pass.
3. Only after both gates pass, run **Native Android Release** with **Publish release** unchecked. It validates version/signing continuity, installs published v2.0.0, then updates to the candidate on API 35, and uploads signed APK/AAB artifacts without publishing. Publish only in a later, explicitly requested run after inspecting those results. Fast/Full CI artifacts are debug-key-signed validation builds, not distributable releases.

A successful build alone does not establish release stability, signing continuity with the previously published app, or device-level data-migration readiness.

## Release build (APK and AAB)

`.github/workflows/android-release.yml` produces the installable native release.

1. After Fast and Full CI pass for the same commit, run **Actions → Native Android Release → Run workflow** with **Publish release** unchecked. This validation-only run must complete the v2.0.0-to-current APK install/update test on API 35 and uploads artifacts without creating a versioned GitHub Release. The current candidate is v2.1.0.
2. The artifact `darsyar-native-release` contains `DarsYar-<versionName>-release.apk`, `DarsYar-<versionName>-release.aab`, the R8 mapping and `RELEASE_NOTES.md`. Keep the mapping file: release crashes need it for deobfuscation. APK and AAB signatures are compared to the published v2.0.0 APK; a mismatch or non-increasing version code stops the run.
3. Review the artifacts and install/update results before any publication. Publish only after publication is explicitly requested, by selecting **Publish release** in a later run; release-trigger changes also publish after both CI gates and release validation pass. Then download the artifact, unzip it on the phone and open the APK to install it.

The workflow retries only dependency downloads, because Maven Central and Google
Maven answer `429 Too Many Requests` on busy days; a compile, test, lint or
shrink failure stops the run instead of being retried.

## Signing identity

The 2.1.0 candidate must update the published 2.0.0 app in place, so use the
original v2.0.0 keystore and do not generate a replacement key. The keystore is
attached as `darshyar-release.keystore` to the unpublished GitHub draft release
named **DarsYar signing key**. The release workflow downloads it only to the
runner's temporary directory, validates it with `keytool`, and never copies it
into the checkout or a build artifact. Keep this signing-key release as a draft.

In **Settings → Secrets and variables → Actions → Secrets**, keep these original
values:

| Value | Accepted secret names | Notes |
|---|---|---|
| Store password | `DARSYAR_KEYSTORE_PASSWORD`, `DARSHYAR_KEYSTORE_PASSWORD`, `KEYSTORE_PASSWORD` | The original store password. |
| Key alias | `DARSYAR_KEY_ALIAS`, `DARSHYAR_KEY_ALIAS`, `KEY_ALIAS` | The alias in the keystore. |
| Key password | `DARSYAR_KEY_PASSWORD`, `DARSHYAR_KEY_PASSWORD`, `KEY_PASSWORD` | The original key password. |

Keep an offline backup of the original keystore. Never put the file or any secret
value in chat, source files, workflow logs, or build artifacts. Do not publish or
delete the signing-key draft. If the original key or its credentials cannot be
recovered, stop: a new key will not update existing installs. Keep passwords and
the alias under **Secrets**, not **Variables**.

## Signing and in-place upgrade risk

The application ID remains unchanged, but Android permits an in-place update
only when the APK uses the same signing identity as the installed app and its
version code is higher. `android/app/build.gradle.kts` reads these four variables
when it configures release signing:

| Variable | Value |
|---|---|
| `DARSYAR_KEYSTORE_PATH` | Keystore file, relative to `android/` or absolute |
| `DARSYAR_KEYSTORE_PASSWORD` | Store password |
| `DARSYAR_KEY_ALIAS` | Key alias inside the keystore |
| `DARSYAR_KEY_PASSWORD` | Key password |

The `DARSHYAR_` spelling of each name is still read as a fallback. The release
workflow checks the APK certificate against the published v2.0.0 APK, checks the
AAB uses that same certificate, and verifies the version code increases from 4
to 5. It then installs the old APK and updates it with the candidate APK using
`adb install -r` on API 35. The AAB is signature-checked; Android installs the
APK, not the AAB.

When an APK has a different signing identity, Android refuses the update. If
that happens on a device, keep the data: in the installed app open
«تنظیمات» → «ساخت نسخهٔ پشتیبان», copy the JSON somewhere safe, uninstall the
app, install the release APK and restore the JSON from «بازیابی از فایل».

## Release checklist

- [ ] Gradle wrapper launcher and JAR committed and verified (only `gradle-wrapper.properties` is currently tracked).
- [ ] Room v5 schema export is committed and matches generated output.
- [ ] Fast CI passes, then Full CI passes on the same final commit.
- [ ] Published v2.0.0 versionCode 4 is verified; current v2.1.0 versionCode 5 is greater.
- [ ] Native Android Release verifies the signing identity and in-place update on API 35 without publishing.
- [ ] minSdk/targetSdk support policy confirmed.
- [ ] The unpublished signing-key draft retains the original keystore asset; its passwords and alias are Actions secrets, and no replacement key is generated.
- [ ] Data migration and update from the currently installed app tested on a device.
- [ ] Backup export and restore tested end-to-end on a real Android device.
- [ ] Release APK and AAB built and install-tested on supported Android versions.
- [ ] Native CI builds and validates the Kotlin/Compose app without a secondary runtime.
